package com.technokratos.agona.security.config.evaluator;

import com.technokratos.agona.repository.TransferOrderRepository;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TransferPermissionEvaluator implements PermissionEvaluator {

    private final TransferOrderRepository transferOrderRepository;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        return false;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        String currentEmail = ((AccountUserDetails) authentication.getPrincipal()).getEmail();
        return switch (targetType) {
            case "TransferOrder" -> transferOrderRepository.existsByIdAndUserEmail((UUID) targetId, currentEmail);
            default -> false;
        };
    }
}
