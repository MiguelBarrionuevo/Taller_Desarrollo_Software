package com.library;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Schema(description = "DTO para información de préstamos")
public class LoanDto {
    
    @NotNull(message = "El ID del préstamo es obligatorio")
    @Positive(message = "El ID del préstamo debe ser positivo")
    @Schema(description = "ID único del préstamo", example = "1")
    private int loanId;
    
    @NotNull(message = "El ID del libro es obligatorio")
    @Positive(message = "El ID del libro debe ser positivo")
    @Schema(description = "ID del libro prestado", example = "5")
    private int bookId;
    
    @NotNull(message = "El ID del usuario es obligatorio")
    @Positive(message = "El ID del usuario debe ser positivo")
    @Schema(description = "ID del usuario que realizó el préstamo", example = "10")
    private int userId;
    
    @Schema(description = "Fecha de préstamo", example = "2025-11-30")
    private LocalDate loanDate;
    
    @Schema(description = "Fecha de devolución esperada", example = "2025-12-14")
    private LocalDate dueDate;
    
    @Schema(description = "Fecha de devolución real", example = "2025-12-10")
    private LocalDate returnDate;
    
    @Schema(description = "Estado del préstamo", example = "ACTIVE")
    private String status;

    @Schema(description = "Dirección del servicio")
    private String serviceAddress;

    public LoanDto() {
    }

    public LoanDto(int loanId, int bookId, int userId, LocalDate loanDate, LocalDate dueDate, String status) {
        this.loanId = loanId;
        this.bookId = bookId;
        this.userId = userId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public LoanDto(int loanId, int bookId, int userId, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate, String status) {
        this.loanId = loanId;
        this.bookId = bookId;
        this.userId = userId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getServiceAddress() {
        return serviceAddress;
    }

    public void setServiceAddress(String serviceAddress) {
        this.serviceAddress = serviceAddress;
    }
}
