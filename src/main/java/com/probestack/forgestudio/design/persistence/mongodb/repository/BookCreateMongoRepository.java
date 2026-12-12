package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.BookCreateDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for BookCreate documents.
 */
public interface BookCreateMongoRepository extends MongoRepository<BookCreateDocument, String> {
}
