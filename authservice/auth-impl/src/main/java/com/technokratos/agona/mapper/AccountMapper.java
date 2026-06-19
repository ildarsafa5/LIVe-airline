package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.model.Account;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountResponse toResponse(Account account);

    List<AccountResponse> toResponseList(List<Account> accounts);
}
