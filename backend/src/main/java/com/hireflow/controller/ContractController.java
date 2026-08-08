package com.hireflow.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.service.ContractService;

@RestController
@RequestMapping("/api/projects")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping("/{projectId}/contract")
    public ResponseEntity<byte[]> downloadContract(@AuthenticationPrincipal UserPrincipal principal,
                                                     @PathVariable Long projectId) {
        byte[] pdf = contractService.generateContractPdf(principal.getId(), projectId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("contract-project-" + projectId + ".pdf")
                .build());

        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
