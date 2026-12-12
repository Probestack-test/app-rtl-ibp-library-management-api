package com.probestack.forgestudio.design.persistence.mongodb.repository;

import com.probestack.forgestudio.design.persistence.mongodb.document.MemberCreateDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for MemberCreate documents.
 */
public interface MemberCreateMongoRepository extends MongoRepository<MemberCreateDocument, String> {
}
