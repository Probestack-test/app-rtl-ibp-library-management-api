package com.probestack.forgestudio.design.api;

import com.probestack.forgestudio.design.model.Member;
import com.probestack.forgestudio.design.model.MemberCreate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.constraints.*;
import jakarta.annotation.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.probestack.forgestudio.design.service.MembersService;
import com.probestack.forgestudio.design.validation.GeneratedRequestValidator;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-12-12T10:22:47.840585348Z[GMT]")
@Controller
@RequestMapping("${openapi.libraryManagement.base-path:/v1}")
public class MembersApiController implements MembersApi {

    private static final Logger log = LoggerFactory.getLogger(MembersApiController.class);

    private final MembersService membersService;

    private final GeneratedRequestValidator generatedRequestValidator;

    @Autowired()
    public MembersApiController(MembersService membersService, GeneratedRequestValidator generatedRequestValidator) {
        this.membersService = membersService;
        this.generatedRequestValidator = generatedRequestValidator;
    }

    @Override()
    public ResponseEntity<Member> createMember(@RequestBody() MemberCreate memberCreate) {
        log.info("Processing createMember request");
        try {
            generatedRequestValidator.validate("createMember", memberCreate);
            var response = membersService.createMember(memberCreate);
            log.info("createMember completed successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response.getBody());
        } catch (Exception e) {
            log.error("Failed to process createMember: {}", e.getMessage(), e);
            throw e;
        }
    }
}
