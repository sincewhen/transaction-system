package com.transactionsystem.merchant.web;

import com.transactionsystem.application.service.PartyRegistrationService;
import com.transactionsystem.foundation.web.dto.CreatedResourceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户注册 REST。
 */
@RestController
@RequestMapping("/api/v1/merchants")
@Validated
public class MerchantRegistrationController {

    private final PartyRegistrationService partyRegistrationService;

    public MerchantRegistrationController(PartyRegistrationService partyRegistrationService) {
        this.partyRegistrationService = partyRegistrationService;
    }

    /** POST — 创建商户。 */
    @PostMapping
    public ResponseEntity<CreatedResourceResponse> registerMerchant() {
        Long id = partyRegistrationService.registerMerchant();
        return ResponseEntity.status(HttpStatus.CREATED).body(new CreatedResourceResponse(id));
    }
}
