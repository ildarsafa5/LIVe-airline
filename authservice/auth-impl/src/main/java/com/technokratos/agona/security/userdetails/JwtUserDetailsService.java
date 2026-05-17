package com.technokratos.agona.security.userdetails;

import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.mapper.AccountMapper;
import com.technokratos.agona.model.Account;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.AuthenticationUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class JwtUserDetailsService implements AuthenticationUserDetailsService<PreAuthenticatedAuthenticationToken> {

    @Override
    public UserDetails loadUserDetails(PreAuthenticatedAuthenticationToken token) throws UsernameNotFoundException {
        AccountResponse accountResponse = (AccountResponse) token.getPrincipal();
        return new AccountUserDetails(accountResponse.getRole(),accountResponse.getAccountId(),accountResponse.getEmail());
    }
}
