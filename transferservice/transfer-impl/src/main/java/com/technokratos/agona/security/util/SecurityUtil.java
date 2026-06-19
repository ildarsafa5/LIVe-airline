package com.technokratos.agona.security.util;


import com.technokratos.agona.security.userdetails.AccountUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class SecurityUtil {

    public static UUID getCurrentUserId() {
        return UUID.fromString(((AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername());
    }

    public static String getCurrentUserEmail() {
        return ((AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getEmail();
    }
}
