package com.technokratos.agona.client;


import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.exceptions.NotFoundException;
import com.technokratos.agona.exceptions.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Value("${user-service.url}")
    private String userServiceUrl;

    public ClientResponse getClientProfile(String bearerToken, UUID accountId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ClientResponse> response = restTemplate.exchange(
                    "%s/api/client/%s".formatted(userServiceUrl, accountId),
                    HttpMethod.GET,
                    entity,
                    ClientResponse.class
            );
            return response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("User profile not found");
        } catch (Exception e) {
            throw new ServiceException("User service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }
}