package com.technokratos.agona.rowmapper;

import com.technokratos.agona.enums.Role;
import com.technokratos.agona.model.Account;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class AccountRowMapper implements RowMapper<Account> {

    @Override
    public Account mapRow(ResultSet rs, int rowNum) throws SQLException {
        Account account = new Account();
        account.setEmail(rs.getString("email"));
        account.setPassword(rs.getString("password"));
        account.setRole(Role.valueOf(rs.getString("role")));
        account.setAccountId(UUID.fromString(rs.getString("account_id")));
        account.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        if (rs.getTimestamp("updated_at") != null) account.setUpdatedAt(rs.getTimestamp("updated_at").toInstant());
        return account;
    }
}
