package com.technokratos.agona.security.userdetails;

import com.technokratos.agona.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;
import java.util.UUID;


public class AccountUserDetails implements UserDetails {

    private Role role;
    private UUID accountId;
    private String email;
    private String password;

    public AccountUserDetails(Role role, UUID accountId, String email,String password) {
        this.role = role;
        this.accountId = accountId;
        this.email = email;
        this.password = password;
    }

    public AccountUserDetails(Role role, UUID accountId, String email) {
        this.role = role;
        this.accountId = accountId;
        this.email = email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(String.format("ROLE_%s",role.name())));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return accountId.toString();
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
