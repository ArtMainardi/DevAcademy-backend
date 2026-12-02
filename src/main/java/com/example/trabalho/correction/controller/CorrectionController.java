package com.example.trabalho.correction.controller;

import com.example.trabalho.correction.dto.*;
import com.example.trabalho.correction.enums.CorrectionStatus;
import com.example.trabalho.correction.service.CorrectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/corrections")
@RequiredArgsConstructor
public class CorrectionController {

    private final CorrectionService correctionService;

    @PostMapping
    public ResponseEntity<CorrectionRequestResponseDTO> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody CreateCorrectionRequestDTO body) {
        CorrectionRequestResponseDTO created = correctionService.create(
                body.contentId(), principal.getUsername(), body.description());
        return ResponseEntity.created(URI.create("/api/corrections/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public CorrectionRequestResponseDTO get(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        return correctionService.get(id, principal.getUsername());
    }

    @GetMapping("/received")
    public List<CorrectionRequestResponseDTO> listReceived(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) CorrectionStatus status) {
        return correctionService.listReceived(principal.getUsername(), status);
    }

    @GetMapping("/sent")
    public List<CorrectionRequestResponseDTO> listSent(
            @AuthenticationPrincipal UserDetails principal) {
        return correctionService.listSent(principal.getUsername());
    }

    @GetMapping("/{id}/history")
    public List<CorrectionHistoryResponseDTO> history(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id) {
        return correctionService.history(id, principal.getUsername());
    }

    @GetMapping("/pending-count")
    public PendingCorrectionsResponseDTO pendingCount(
            @AuthenticationPrincipal UserDetails principal) {
        return new PendingCorrectionsResponseDTO(correctionService.countPending(principal.getUsername()));
    }

    @PostMapping("/{id}/accept")
    public CorrectionRequestResponseDTO accept(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
            @Valid @RequestBody(required = false) CorrectionActionDTO body) {
        return correctionService.accept(id, principal.getUsername(), noteOf(body));
    }

    @PostMapping("/{id}/postpone")
    public CorrectionRequestResponseDTO postpone(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
            @Valid @RequestBody(required = false) CorrectionActionDTO body) {
        return correctionService.postpone(id, principal.getUsername(), noteOf(body));
    }

    @PostMapping("/{id}/reject")
    public CorrectionRequestResponseDTO reject(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
            @Valid @RequestBody RejectCorrectionDTO body) {
        return correctionService.reject(id, principal.getUsername(), body.reason());
    }

    @PostMapping("/{id}/resume")
    public CorrectionRequestResponseDTO resume(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
            @Valid @RequestBody(required = false) CorrectionActionDTO body) {
        return correctionService.resume(id, principal.getUsername(), noteOf(body));
    }

    @PostMapping("/{id}/complete")
    public CorrectionRequestResponseDTO complete(
            @AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
            @Valid @RequestBody(required = false) CorrectionActionDTO body) {
        return correctionService.complete(id, principal.getUsername(), noteOf(body));
    }

    private static String noteOf(CorrectionActionDTO body) {
        return body == null ? null : body.note();
    }
}