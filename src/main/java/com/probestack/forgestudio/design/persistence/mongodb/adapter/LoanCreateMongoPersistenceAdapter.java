package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.LoanCreateDomainRepository;
import com.probestack.forgestudio.design.model.LoanCreate;
import com.probestack.forgestudio.design.persistence.mongodb.document.LoanCreateDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.LoanCreateMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class LoanCreateMongoPersistenceAdapter implements LoanCreateDomainRepository {
    private final LoanCreateMongoRepository repository;

    public LoanCreateMongoPersistenceAdapter(LoanCreateMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public LoanCreate save(LoanCreate loanCreate) {
        LoanCreateDocument document = toDocument(loanCreate);
        return toDomain(repository.save(document));
    }

    @Override
    public Optional<LoanCreate> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<LoanCreate> findAll() {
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

    private LoanCreateDocument toDocument(LoanCreate loanCreate) {
        LoanCreateDocument document = new LoanCreateDocument();
        BeanUtils.copyProperties(loanCreate, document);
        return document;
    }

    private LoanCreate toDomain(LoanCreateDocument document) {
        LoanCreate domain = new LoanCreate();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
