package com.technokratos.agona.controller;

import com.technokratos.agona.api.TransferApi;
import com.technokratos.agona.dtos.request.TransferCreateRequest;
import com.technokratos.agona.dtos.response.TransferResponse;
import com.technokratos.agona.mapper.TransferMapper;
import com.technokratos.agona.security.util.SecurityUtil;
import com.technokratos.agona.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TransferController implements TransferApi {

    private final TransferService transferService;
    private final TransferMapper transferMapper;

    @Override
    public ResponseEntity<TransferResponse> create(TransferCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferMapper.toResponse(transferService.create(
                        request,
                        SecurityUtil.getCurrentUserId(),
                        SecurityUtil.getCurrentUserEmail()
                )));
    }

    @Override
    public ResponseEntity<List<TransferResponse>> getMy() {
        String email = SecurityUtil.getCurrentUserEmail();
        return ResponseEntity.ok(
                transferService.getMyTransfers(email).stream()
                        .map(transferMapper::toResponse)
                        .toList()
        );
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'TransferOrder', 'owner')")
    public ResponseEntity<TransferResponse> getById(UUID id) {
        return ResponseEntity.ok(transferMapper.toResponse(transferService.getById(id)));
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'TransferOrder', 'owner')")
    public ResponseEntity<TransferResponse> cancel(UUID id) {
        return ResponseEntity.ok(transferMapper.toResponse(transferService.cancel(id)));
    }
}
