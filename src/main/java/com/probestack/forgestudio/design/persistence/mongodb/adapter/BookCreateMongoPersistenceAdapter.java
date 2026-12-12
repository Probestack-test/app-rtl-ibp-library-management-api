package com.probestack.forgestudio.design.persistence.mongodb.adapter;

import com.probestack.forgestudio.design.domain.repository.BookCreateDomainRepository;
import com.probestack.forgestudio.design.model.BookCreate;
import com.probestack.forgestudio.design.persistence.mongodb.document.BookCreateDocument;
import com.probestack.forgestudio.design.persistence.mongodb.repository.BookCreateMongoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class BookCreateMongoPersistenceAdapter implements BookCreateDomainRepository {
    private final BookCreateMongoRepository repository;

    public BookCreateMongoPersistenceAdapter(BookCreateMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public BookCreate save(BookCreate bookCreate) {
        BookCreateDocument document = toDocument(bookCreate);
        return toDomain(repository.save(document));
    }

    @Override
    public Optional<BookCreate> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<BookCreate> findAll() {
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

    private BookCreateDocument toDocument(BookCreate bookCreate) {
        BookCreateDocument document = new BookCreateDocument();
        BeanUtils.copyProperties(bookCreate, document);
        return document;
    }

    private BookCreate toDomain(BookCreateDocument document) {
        BookCreate domain = new BookCreate();
        BeanUtils.copyProperties(document, domain);
        return domain;
    }
}
