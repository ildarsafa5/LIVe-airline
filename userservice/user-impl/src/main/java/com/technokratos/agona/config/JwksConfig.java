package com.technokratos.agona.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Configuration
public class JwksConfig {
    
    private final RestTemplate restTemplate;
    
    public JwksConfig(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Bean
    public RSAPublicKey rsaPublicKey(
            @Value("${jwks.url}") String jwksUrl) throws Exception {

        Map<String, Object> jwks = restTemplate.getForObject(jwksUrl, Map.class);

        List<Map<String, String>> keys = (List<Map<String, String>>) jwks.get("keys");
        Map<String, String> jwk = keys.get(0);

        byte[] nBytes = Base64.getUrlDecoder().decode(jwk.get("n"));
        byte[] eBytes = Base64.getUrlDecoder().decode(jwk.get("e"));

        RSAPublicKeySpec spec = new RSAPublicKeySpec(
                new BigInteger(1, nBytes),
                new BigInteger(1, eBytes)
        );
        return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
    }
}