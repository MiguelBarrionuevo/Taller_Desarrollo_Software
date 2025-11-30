package com.library.loan.service;

import com.library.LoanDto;
import com.library.loan.mapper.LoanMapper;
import com.library.loan.model.Loan;
import com.library.loan.repository.LoanRepository;
import exceptions.InvalidInputException;
import exceptions.NotFoundException;
import http.ServiceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Service
public class LoanService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoanService.class);
    private final LoanRepository loanRepository;
    private final LoanMapper loanMapper;
    private final ServiceUtil serviceUtil;

    @Autowired
    public LoanService(LoanRepository loanRepository, LoanMapper loanMapper, ServiceUtil serviceUtil) {
        this.loanRepository = loanRepository;
        this.loanMapper = loanMapper;
        this.serviceUtil = serviceUtil;
    }

    public Mono<LoanDto> createLoan(LoanDto dto) {
        if (dto.getLoanId() < 1) {
            throw new InvalidInputException("ID de préstamo inválido: " + dto.getLoanId());
        }
        if (dto.getBookId() < 1) {
            throw new InvalidInputException("ID de libro inválido: " + dto.getBookId());
        }
        if (dto.getUserId() < 1) {
            throw new InvalidInputException("ID de usuario inválido: " + dto.getUserId());
        }

        Loan loan = loanMapper.dtoToEntity(dto);
        if (loan.getLoanDate() == null) {
            loan.setLoanDate(LocalDate.now());
        }
        if (loan.getStatus() == null) {
            loan.setStatus("ACTIVE");
        }
        
        return loanRepository.save(loan)
                .onErrorMap(DuplicateKeyException.class, 
                    ex -> new InvalidInputException("Ya existe un préstamo con ID: " + dto.getLoanId()))
                .map(l -> {
                    LoanDto result = loanMapper.entityToDto(l);
                    result.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Préstamo creado con ID: {}", result.getLoanId());
                    return result;
                });
    }

    public Mono<LoanDto> getLoan(int loanId) {
        if (loanId < 1) {
            throw new InvalidInputException("ID de préstamo inválido: " + loanId);
        }

        return loanRepository.findByLoanId(loanId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró préstamo con ID: " + loanId)))
                .map(loan -> {
                    LoanDto dto = loanMapper.entityToDto(loan);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Préstamo obtenido con ID: {}", dto.getLoanId());
                    return dto;
                });
    }

    public Flux<LoanDto> getAllLoans() {
        return loanRepository.findAll()
                .map(loan -> {
                    LoanDto dto = loanMapper.entityToDto(loan);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    return dto;
                });
    }

    public Flux<LoanDto> getLoansByBookId(int bookId) {
        if (bookId < 1) {
            throw new InvalidInputException("ID de libro inválido: " + bookId);
        }

        return loanRepository.findByBookId(bookId)
                .map(loan -> {
                    LoanDto dto = loanMapper.entityToDto(loan);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    return dto;
                });
    }

    public Flux<LoanDto> getLoansByUserId(int userId) {
        if (userId < 1) {
            throw new InvalidInputException("ID de usuario inválido: " + userId);
        }

        return loanRepository.findByUserId(userId)
                .map(loan -> {
                    LoanDto dto = loanMapper.entityToDto(loan);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    return dto;
                });
    }

    public Mono<LoanDto> updateLoan(int loanId, LoanDto dto) {
        if (loanId < 1) {
            throw new InvalidInputException("ID de préstamo inválido: " + loanId);
        }

        return loanRepository.findByLoanId(loanId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró préstamo con ID: " + loanId)))
                .flatMap(existingLoan -> {
                    existingLoan.setBookId(dto.getBookId());
                    existingLoan.setUserId(dto.getUserId());
                    existingLoan.setLoanDate(dto.getLoanDate());
                    existingLoan.setDueDate(dto.getDueDate());
                    existingLoan.setReturnDate(dto.getReturnDate());
                    existingLoan.setStatus(dto.getStatus());
                    
                    return loanRepository.save(existingLoan);
                })
                .map(loan -> {
                    LoanDto result = loanMapper.entityToDto(loan);
                    result.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Préstamo actualizado con ID: {}", result.getLoanId());
                    return result;
                });
    }

    public Mono<LoanDto> returnLoan(int loanId) {
        if (loanId < 1) {
            throw new InvalidInputException("ID de préstamo inválido: " + loanId);
        }

        return loanRepository.findByLoanId(loanId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró préstamo con ID: " + loanId)))
                .flatMap(existingLoan -> {
                    existingLoan.setReturnDate(LocalDate.now());
                    existingLoan.setStatus("RETURNED");
                    
                    return loanRepository.save(existingLoan);
                })
                .map(loan -> {
                    LoanDto result = loanMapper.entityToDto(loan);
                    result.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Préstamo devuelto con ID: {}", result.getLoanId());
                    return result;
                });
    }

    public Mono<Void> deleteLoan(int loanId) {
        if (loanId < 1) {
            throw new InvalidInputException("ID de préstamo inválido: " + loanId);
        }

        return loanRepository.findByLoanId(loanId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró préstamo con ID: " + loanId)))
                .flatMap(loan -> loanRepository.delete(loan))
                .doOnSuccess(v -> LOGGER.info("Préstamo eliminado con ID: {}", loanId));
    }
}
