package com.claimsplatform.contract.service;

import com.claimsplatform.contract.domain.InsuranceContract;
import com.claimsplatform.contract.repository.InsuranceContractRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ContractQueryService {

    private final InsuranceContractRepository contractRepository;

    public ContractQueryService(InsuranceContractRepository contractRepository) {
        this.contractRepository = contractRepository;
    }

    public List<InsuranceContract> contractsOf(long holderId) {
        return contractRepository.findByHolderIdOrderByStartDateDesc(holderId);
    }
}
