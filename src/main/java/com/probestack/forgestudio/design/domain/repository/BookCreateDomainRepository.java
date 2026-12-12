package com.probestack.forgestudio.design.domain.repository;

import com.probestack.forgestudio.design.model.BookCreate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence-neutral repository port for BookCreate domain operations.
 */
public interface BookCreateDomainRepository {
    BookCreate save(BookCreate bookCreate);

    Optional<BookCreate> findById(String id);

    List<BookCreate> findAll();

    boolean existsById(String id);

    void deleteById(String id);

    long count();
}
