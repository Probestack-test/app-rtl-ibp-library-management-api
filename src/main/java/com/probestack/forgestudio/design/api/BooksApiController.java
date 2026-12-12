package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.Book;
import com.probestack.forgestudio.design.model.BookCreate;
import com.probestack.forgestudio.design.model.BookListResponse;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.BooksService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-12T10:22:47.840585348Z[GMT]")
@Controller
@RequestMapping("${openapi.libraryManagement.base-path:/v1}")
public class BooksApiController implements BooksApi {

    private static final Logger log = LoggerFactory.getLogger(BooksApiController.class);

    private final BooksService booksService;

    private final GeneratedRequestValidator generatedRequestValidator;

    @Autowired()
    public BooksApiController(BooksService booksService, GeneratedRequestValidator generatedRequestValidator) {
        this.booksService = booksService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    @Override()
    public ResponseEntity<Book> createBook(@RequestBody() BookCreate bookCreate) {
        log.info("Processing createBook request");
        try {
            generatedRequestValidator.validate("createBook", bookCreate);
            var response = booksService.createBook(bookCreate);
            log.info("createBook completed successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response.getBody());
        } catch (Exception e) {
            log.error("Failed to process createBook: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override()
    public ResponseEntity<Void> deleteBook(@PathVariable() UUID bookId) {
        log.info("Processing deleteBook request");
        try {
            var response = booksService.deleteBook(bookId);
            log.info("deleteBook completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process deleteBook: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override()
    public ResponseEntity<Book> getBook(@PathVariable() UUID bookId) {
        log.info("Processing getBook request");
        try {
            var response = booksService.getBook(bookId);
            log.info("getBook completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process getBook: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override()
    public ResponseEntity<BookListResponse> listBooks(@RequestParam(value = "search", required = false) String search, @RequestParam(value = "available", required = false) Boolean available, @RequestParam(value = "page", required = false, defaultValue = "1") Integer page, @RequestParam(value = "limit", required = false, defaultValue = "20") Integer limit) {
        log.info("Processing listBooks request");
        try {
            var response = booksService.listBooks(search, available, page, limit);
            log.info("listBooks completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process listBooks: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override()
    public ResponseEntity<Book> updateBook(@PathVariable() UUID bookId, @RequestBody() BookCreate bookCreate) {
        log.info("Processing updateBook request");
        try {
            generatedRequestValidator.validate("updateBook", bookCreate);
            var response = booksService.updateBook(bookId, bookCreate);
            log.info("updateBook completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process updateBook: {}", e.getMessage(), e);
            throw e;
        }
    }
}
