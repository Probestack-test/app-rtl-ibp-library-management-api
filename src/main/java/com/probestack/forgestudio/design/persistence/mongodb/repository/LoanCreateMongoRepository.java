package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.LoanCreateDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for LoanCreate documents.
 */
public interface LoanCreateMongoRepository extends MongoRepository<LoanCreateDocument, String> {
}
