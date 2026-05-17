package com.technokratos.agona.security.util;

import com.technokratos.agona.dtos.response.AccountResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class SecurityUtil {

    public static UUID getCurrentUserId() {
        return ((AccountResponse) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getAccountId();
    }

    public static String getCurrentUserEmail() {
        return ((AccountResponse) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getEmail();
    }
}