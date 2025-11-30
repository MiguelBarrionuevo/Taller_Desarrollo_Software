package com.library.loan.mapper;

import com.library.LoanDto;
import com.library.loan.model.Loan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LoanMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    Loan dtoToEntity(LoanDto dto);

    LoanDto entityToDto(Loan entity);
}
