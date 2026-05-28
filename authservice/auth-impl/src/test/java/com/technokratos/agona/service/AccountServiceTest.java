package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.EmailRequest;
import com.technokratos.agona.dtos.request.PasswordRequest;
import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.enums.Role;
import com.technokratos.agona.exception.AccountNotFoundException;
import com.technokratos.agona.exception.PasswordException;
import com.technokratos.agona.mapper.AccountMapper;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private AccountMapper accountMapper;
    @Mock private PasswordEncoder passwordEncoder;

    private AccountService service;

    @BeforeEach
    void setUp() {
        service = new AccountService(accountRepository, accountMapper, passwordEncoder);
    }

    @Test
    void findByIdReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setAccountId(id);
        account.setEmail("test@x.ru");
        AccountResponse response = new AccountResponse();
        response.setAccountId(id);
        response.setEmail("test@x.ru");
        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
        when(accountMapper.toResponse(account)).thenReturn(response);

        AccountResponse result = service.findById(id);

        assertThat(result.getAccountId()).isEqualTo(id);
        assertThat(result.getEmail()).isEqualTo("test@x.ru");
    }

    @Test
    void findByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(accountRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updatePasswordRehashesNewPasswordAndUpdatesTimestamp() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setAccountId(id);
        account.setEmail("t@x.ru");
        account.setPassword("OLD_HASH");
        account.setRole(Role.CLIENT);
        PasswordRequest req = new PasswordRequest();
        req.setCurrentPassword("current");
        req.setNewPassword("Newpass1@");
        AccountResponse expected = new AccountResponse();
        expected.setAccountId(id);

        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
        when(passwordEncoder.matches("current", "OLD_HASH")).thenReturn(true);
        when(passwordEncoder.encode("Newpass1@")).thenReturn("NEW_HASH");
        when(accountRepository.save(account)).thenReturn(account);
        when(accountMapper.toResponse(account)).thenReturn(expected);

        AccountResponse result = service.updatePassword(id, req);

        assertThat(result).isSameAs(expected);
        assertThat(account.getPassword()).isEqualTo("NEW_HASH");
        assertThat(account.getUpdatedAt()).isNotNull();
        verify(accountRepository).save(account);
    }

    @Test
    void updatePasswordRejectsWrongCurrentPassword() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setAccountId(id);
        account.setPassword("OLD_HASH");
        PasswordRequest req = new PasswordRequest();
        req.setCurrentPassword("wrong");
        req.setNewPassword("Newpass1@");
        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
        when(passwordEncoder.matches("wrong", "OLD_HASH")).thenReturn(false);

        assertThatThrownBy(() -> service.updatePassword(id, req))
                .isInstanceOf(PasswordException.class);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void updatePasswordThrowsWhenAccountMissing() {
        UUID id = UUID.randomUUID();
        when(accountRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updatePassword(id, new PasswordRequest()))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void updateEmailChangesEmail() {
        UUID id = UUID.randomUUID();
        Account account = new Account();
        account.setAccountId(id);
        account.setEmail("old@x.ru");
        EmailRequest req = new EmailRequest();
        req.setEmail("new@x.ru");
        AccountResponse expected = new AccountResponse();
        expected.setAccountId(id);
        expected.setEmail("new@x.ru");

        when(accountRepository.findByEmail("new@x.ru")).thenReturn(Optional.empty());
        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);
        when(accountMapper.toResponse(account)).thenReturn(expected);

        AccountResponse result = service.updateEmail(id, req);

        assertThat(result.getEmail()).isEqualTo("new@x.ru");
        assertThat(account.getEmail()).isEqualTo("new@x.ru");
        assertThat(account.getUpdatedAt()).isNotNull();
    }

    @Test
    void updateEmailRejectsDuplicate() {
        UUID id = UUID.randomUUID();
        EmailRequest req = new EmailRequest();
        req.setEmail("taken@x.ru");
        when(accountRepository.findByEmail("taken@x.ru")).thenReturn(Optional.of(new Account()));

        assertThatThrownBy(() -> service.updateEmail(id, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void updateEmailThrowsWhenAccountMissing() {
        UUID id = UUID.randomUUID();
        EmailRequest req = new EmailRequest();
        req.setEmail("new@x.ru");
        when(accountRepository.findByEmail("new@x.ru")).thenReturn(Optional.empty());
        when(accountRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateEmail(id, req))
                .isInstanceOf(AccountNotFoundException.class);
    }
}
