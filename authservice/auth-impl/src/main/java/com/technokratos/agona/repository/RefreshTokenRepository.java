package com.technokratos.agona.repository;

import com.technokratos.agona.annotation.NoLogging;
import com.technokratos.agona.model.RefreshToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
@NoLogging
public interface RefreshTokenRepository extends CrudRepository<RefreshToken, String> {
}