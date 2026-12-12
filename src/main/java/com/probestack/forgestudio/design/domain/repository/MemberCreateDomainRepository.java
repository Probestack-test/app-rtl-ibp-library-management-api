package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.MemberCreate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for MemberCreate domain operations.
 */
public interface MemberCreateDomainRepository {
    MemberCreate save(MemberCreate memberCreate);

    Optional<MemberCreate> findById(String id);

    List<MemberCreate> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
