package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.LoanCreate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for LoanCreate domain operations.
 */
public interface LoanCreateDomainRepository {
    LoanCreate save(LoanCreate loanCreate);

    Optional<LoanCreate> findById(String id);

    List<LoanCreate> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
