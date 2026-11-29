package com.claimsplatform.contract.repository;

import com.claimsplatform.contract.domain.InsuranceContract;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsuranceContractRepository extends JpaRepository<InsuranceContract, Long> {

    List<InsuranceContract> findByHolderIdOrderByStartDateDesc(long holderId);
}
