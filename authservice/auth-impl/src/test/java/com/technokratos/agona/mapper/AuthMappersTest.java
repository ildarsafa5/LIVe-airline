package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.CabbieRegisterRequest;
import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.enums.Role;
import com.technokratos.agona.model.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuthMappersTest {

    private final AccountMapper accountMapper = new AccountMapperImpl();
    private final RegisterMapper registerMapper = new RegisterMapperImpl();

    @Test
    void accountMapper_toResponseAndList() {
        Account a = new Account();
        a.setAccountId(UUID.randomUUID());
        a.setEmail("u@x.ru");
        a.setRole(Role.CLIENT);

        AccountResponse resp = accountMapper.toResponse(a);
        assertThat(resp.getAccountId()).isEqualTo(a.getAccountId());
        assertThat(resp.getEmail()).isEqualTo("u@x.ru");
        assertThat(resp.getRole()).isEqualTo(Role.CLIENT);

        List<AccountResponse> list = accountMapper.toResponseList(List.of(a));
        assertThat(list).hasSize(1);

        assertThat(accountMapper.toResponse(null)).isNull();
        assertThat(accountMapper.toResponseList(null)).isNull();
    }

    @Test
    void registerMapper_toClientRequest() {
        ClientRegisterRequest req = new ClientRegisterRequest();
        req.setFirstName("Иван");
        req.setLastName("Иванов");
        req.setMiddleName("Иванович");
        req.setDateOfBirth(LocalDate.of(1990, 1, 1));

        ClientRequest mapped = registerMapper.toClientRequest(req);
        assertThat(mapped.getFirstName()).isEqualTo("Иван");
        assertThat(mapped.getLastName()).isEqualTo("Иванов");
        assertThat(mapped.getMiddleName()).isEqualTo("Иванович");
        assertThat(mapped.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1));
    }

    @Test
    void registerMapper_toCabbieRequest() {
        CabbieRegisterRequest req = new CabbieRegisterRequest();
        req.setFirstName("Пётр");
        req.setLastName("Петров");
        req.setPhone("+79991234567");
        req.setCity("Казань");
        req.setPrice(new BigDecimal("500.00"));

        CabbieRequest mapped = registerMapper.toCabbieRequest(req);
        assertThat(mapped.getFirstName()).isEqualTo("Пётр");
        assertThat(mapped.getLastName()).isEqualTo("Петров");
        assertThat(mapped.getPhone()).isEqualTo("+79991234567");
        assertThat(mapped.getCity()).isEqualTo("Казань");
        assertThat(mapped.getPrice()).isEqualByComparingTo("500.00");
    }

    @Test
    void registerMapper_nulls() {
        assertThat(registerMapper.toClientRequest(null)).isNull();
        assertThat(registerMapper.toCabbieRequest(null)).isNull();
    }
}
