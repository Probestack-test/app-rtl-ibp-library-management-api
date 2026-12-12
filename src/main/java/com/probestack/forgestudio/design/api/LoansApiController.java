package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.Loan;
import com.probestack.forgestudio.design.model.LoanCreate;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.LoansService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-12T10:22:47.840585348Z[GMT]")
@Controller
@RequestMapping("${openapi.libraryManagement.base-path:/v1}")
public class LoansApiController implements LoansApi {

    private static final Logger log = LoggerFactory.getLogger(LoansApiController.class);

    private final LoansService loansService;

    private final GeneratedRequestValidator generatedRequestValidator;

    @Autowired()
    public LoansApiController(LoansService loansService, GeneratedRequestValidator generatedRequestValidator) {
        this.loansService = loansService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    @Override()
    public ResponseEntity<Loan> createLoan(@RequestBody() LoanCreate loanCreate) {
        log.info("Processing createLoan request");
        try {
            generatedRequestValidator.validate("createLoan", loanCreate);
            var response = loansService.createLoan(loanCreate);
            log.info("createLoan completed successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response.getBody());
        } catch (Exception e) {
            log.error("Failed to process createLoan: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override()
    public ResponseEntity<Loan> returnLoan(@PathVariable() UUID loanId) {
        log.info("Processing returnLoan request");
        try {
            var response = loansService.returnLoan(loanId);
            log.info("returnLoan completed successfully");
            return response;
        } catch (Exception e) {
            log.error("Failed to process returnLoan: {}", e.getMessage(), e);
            throw e;
        }
    }
}
