package com.technokratos.agona.repository;

import com.technokratos.agona.model.Account;
import com.technokratos.agona.rowmapper.AccountRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbcTemplate;
    private final AccountRowMapper accountRowMapper;

    public AccountRepository(JdbcTemplate jdbcTemplate, AccountRowMapper accountRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.accountRowMapper = accountRowMapper;
    }

    public Optional<Account> findByEmail(String email) {
        String sql = "select * " +
                "from accounts " +
                "where email = ?";
        return jdbcTemplate.query(sql,accountRowMapper,new Object[]{email}).stream().findFirst();
    }

    public Optional<Account> findById(UUID account_id) {
        String sql = "select * " +
                "from accounts " +
                "where account_id = ?";
        return jdbcTemplate.query(sql,accountRowMapper,new Object[]{account_id}).stream().findFirst();
    }

    public Account save(Account account) {
        if (account.getAccountId() == null) {
            KeyHolder  keyHolder = new GeneratedKeyHolder();
            String sql = "insert into accounts " +
                    "(email,password,role,created_at) " +
                    "values (?,?,?,?)";
            jdbcTemplate.update(con -> {
                        PreparedStatement ps = con.prepareStatement(sql,new String[]{"account_id"});
                        ps.setString(1, account.getEmail());
                        ps.setString(2, account.getPassword());
                        ps.setString(3,account.getRole().name());
                        ps.setTimestamp(4, Timestamp.from(account.getCreatedAt()));
                        return ps;
                    },keyHolder);
            Map<String,Object> keys = keyHolder.getKeys();
            if (keys != null && keys.containsKey("account_id")) {
                account.setAccountId((UUID)keys.get("account_id"));
            }
            return account;
        } else {
            String sql = "update accounts " +
                    "set email=?,password=?,role=?,updated_at=? " +
                    "where account_id=?";
            jdbcTemplate.update(sql,
                    account.getEmail(),
                    account.getPassword(),
                    account.getRole().name(),
                    Timestamp.from(account.getUpdatedAt()),
                    account.getAccountId());
            return account;
        }
    }
}
