package com.transactionsystem.useraccount.web;

import com.transactionsystem.application.service.PartyRegistrationService;
import com.transactionsystem.foundation.web.dto.CreatedResourceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户注册 REST。
 */
@RestController
@RequestMapping("/api/v1/users")
@Validated
public class UserRegistrationController {

    private final PartyRegistrationService partyRegistrationService;

    public UserRegistrationController(PartyRegistrationService partyRegistrationService) {
        this.partyRegistrationService = partyRegistrationService;
    }

    /** POST — 创建用户。 */
    @PostMapping
    public ResponseEntity<CreatedResourceResponse> registerUser() {
        Long id = partyRegistrationService.registerUser();
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreatedResourceResponse(id));
    }
}
