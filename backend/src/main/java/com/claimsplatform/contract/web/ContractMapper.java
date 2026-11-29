package com.claimsplatform.contract.web;

import com.claimsplatform.contract.domain.InsuranceContract;
import java.time.LocalDate;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface ContractMapper {

    @Mapping(target = "coverageEnd", expression = "java(contract.coverageEnd())")
    @Mapping(target = "status", expression = "java(contract.statusOn(today))")
    ContractResponse toResponse(InsuranceContract contract, @Context LocalDate today);
}
