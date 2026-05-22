package com.technokratos.agona.api;



import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;

public interface JwksApi {

    @GetMapping(value = "/.well-known/jwks.json")
    Map<String,Object> jwks();
}
