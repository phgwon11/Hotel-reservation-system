package com.hilton.hotel.service;
import com.hilton.hotel.domain.Guest;

import com.hilton.hotel.dto.RegisterRequest;
import com.hilton.hotel.exception.DuplicateResourceException;
import com.hilton.hotel.repository.GuestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private final GuestRepository guestRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${keycloak.admin.server-url}")
    private String serverUrl;

    @Value("${keycloak.admin.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Value("${keycloak.admin.client-secret}")
    private String clientSecret;

    public Guest register(RegisterRequest request){
        if (guestRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("Email already registered" + request.getEmail());
        }
        String adminToken;
        String keycloakId;

        try{
            adminToken = getAdminToken();
        }catch (Exception e){
            log.error(e.getMessage());
            throw  new IllegalStateException("Identity Service Unavailable");
        }
        try {
            keycloakId = createKeycloakUser(adminToken,request);

        }catch (HttpClientErrorException.Conflict e){
            log.error(e.getMessage());
            throw new DuplicateResourceException("An account with this email already exist");
        }
        try {
            assignRealmsRole(adminToken , keycloakId , "GUEST");
        }catch (Exception e){
            log.warn("could not assign role to keycloak - {}",keycloakId);
        }
        Guest guest = guestRepository.save(
                Guest.builder()
                        .keycloakId(keycloakId)
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .email(request.getEmail())
                        .phone(request.getEmail())
                        .build()
        );
        log.info("Successfully Registered User -{}",request.getLastName());
        return guest;
    }

    private void assignRealmsRole(String adminToken, String keycloakId, String roleName) {

        HttpHeaders  headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Map> roleResp = restTemplate.exchange(
                serverUrl+"/admin/realms/" + realm +"/roles/"+ roleName,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
        );

        if (roleResp.getBody() != null){
            restTemplate.postForEntity(
                    serverUrl + "/admin/realms/" + realm + "/user/"+keycloakId+"/role-mappings/realms",
                    new HttpEntity<>(List.of(roleResp.getBody(),headers)),Void.class
            );
        }
    }

    private String getAdminToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String ,String> body = new LinkedMultiValueMap<>();
        body.add("grant_type","client_credentials");
        body.add("client_id",clientId);
        body.add("client_secret",clientSecret);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                serverUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                new HttpEntity<>(body, headers),
                Map.class
        );

        return (String) response.getBody().get("access_token");
    }

    private String createKeycloakUser(String adminToken ,RegisterRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);

        Map<String, Object> user = Map.of(
                "username", request.getEmail(),
                "email", request.getEmail(),
                "firstName", request.getFirstName(),
                "lastName", request.getLastName(),
                "enabled", true, // Fixed key name
                "credentials", List.of(Map.of( // Fixed Map structure inside the List
                        "type", "password",
                        "value", request.getPassword(),
                        "temporary", false
                ))
        );


        ResponseEntity<Void> response = restTemplate.postForEntity(
                serverUrl + "/admin/realms/" + realm + "/users",
                new HttpEntity<>(user,headers),
                Void.class
        );

        String location = response.getHeaders().getFirst(HttpHeaders.LOCATION);
        if (location == null){
            throw new IllegalStateException("keycloak did not return location header");
        }
        return location.substring(location.lastIndexOf("/")+1);

    }
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }



}