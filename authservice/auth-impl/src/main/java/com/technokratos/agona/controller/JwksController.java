package com.technokratos.agona.controller;


import com.technokratos.agona.api.JwksApi;
import com.technokratos.agona.security.service.JwtService;
import org.springframework.web.bind.annotation.RestController;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class JwksController implements  JwksApi {

    private final JwtService jwtService;

    public JwksController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    public Map<String, Object> jwks() {
        RSAPublicKey pub = jwtService.getPublicKey();

        Map<String, Object> jwk = new HashMap<>();
        jwk.put("kty", "RSA");
        jwk.put("use", "sig");
        jwk.put("alg", "RS256");
        jwk.put("kid", jwtService.getKeyId());
        jwk.put("n", Base64.getUrlEncoder().withoutPadding()
                .encodeToString(pub.getModulus().toByteArray()));
        jwk.put("e", Base64.getUrlEncoder().withoutPadding()
                .encodeToString(pub.getPublicExponent().toByteArray()));
        return Map.of("keys", List.of(jwk));
    }
}
