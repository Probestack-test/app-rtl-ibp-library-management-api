package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.MemberCreateDomainRepository;
import com.probestack.forgestudio.design.model.MemberCreate;
import com.probestack.forgestudio.design.persistence.mongodb.document.MemberCreateDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.MemberCreateMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class MemberCreateMongoPersistenceAdapter implements MemberCreateDomainRepository {
    private final MemberCreateMongoRepository repository;

    public MemberCreateMongoPersistenceAdapter(MemberCreateMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public MemberCreate save(MemberCreate memberCreate) {
        MemberCreateDocument document = toDocument(memberCreate);
        return toDomain(repository.save(document));
    }

    @Override
    public Optional<MemberCreate> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<MemberCreate> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsById(String id) {
        return repository.existsById(id);
    }

    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }

    @Override
    public long count() {
        return repository.count();
    }

    private MemberCreateDocument toDocument(MemberCreate memberCreate) {
        MemberCreateDocument document = new MemberCreateDocument();
        BeanUtils.copyProperties(memberCreate, document);
        return document;
    }

    private MemberCreate toDomain(MemberCreateDocument document) {
        MemberCreate domain = new MemberCreate();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
