package com.fit.userservice.service;

import com.fit.userservice.constant.PredefinedRole;
import com.fit.userservice.constant.UserLevel;
import com.fit.userservice.dto.response.GoogleUserInfo;
import com.fit.userservice.dto.response.TokenResponse;
import com.fit.userservice.entity.Role;
import com.fit.userservice.entity.User;
import com.fit.userservice.exception.AppException;
import com.fit.userservice.exception.ErrorCode;
import com.fit.userservice.mapper.UserMapper;
import com.fit.userservice.repository.RoleRepository;
import com.fit.userservice.repository.UserReponsitory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OAuth2Service {
    
    UserReponsitory userRepository;
    RoleRepository roleRepository;
    AuthenticationService authenticationService;
    PasswordEncoder passwordEncoder;
    UserMapper userMapper;
    RestTemplate restTemplate = new RestTemplate();
    
    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    @NonFinal
    String googleClientId;
    
    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    @NonFinal  
    String googleClientSecret;
    
    /**
     * Xử lý callback từ Google với authorization code
     */
    public Map<String, Object> processGoogleCallback(String authorizationCode) {
        log.info("Starting processGoogleCallback with code: {}", authorizationCode != null ? "***" + authorizationCode.substring(Math.max(0, authorizationCode.length() - 10)) : "null");
        
        try {
            // Validate input
            if (authorizationCode == null || authorizationCode.trim().isEmpty()) {
                log.error("Authorization code is null or empty");
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            
            // 1. Exchange authorization code for access token
            log.info("Step 1: Exchanging code for access token...");
            String accessToken = exchangeCodeForAccessToken(authorizationCode);
            log.info("Step 1: Successfully obtained access token");
            
            // 2. Use access token to get user info và login
            log.info("Step 2: Processing Google login with access token...");
            Map<String, Object> result = processGoogleLogin(accessToken);
            log.info("processGoogleCallback completed successfully");
            
            return result;
            
        } catch (AppException e) {
            log.error("AppException in processGoogleCallback: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error in processGoogleCallback: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }
    
    /**
     * Exchange authorization code for access token
     */
    private String exchangeCodeForAccessToken(String authorizationCode) {
        log.info("Starting exchangeCodeForAccessToken with code: {}", authorizationCode != null ? "***" + authorizationCode.substring(Math.max(0, authorizationCode.length() - 10)) : "null");
        
        String tokenUrl = "https://oauth2.googleapis.com/token";
        String redirectUri = "http://localhost:8001/user-service/api/oauth/google/callback"; // Fixed: Change /auth to /oauth
        
        log.info("Using redirect URI: {}", redirectUri);
        log.info("Using client ID: {}", googleClientId);
        
        // Prepare request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", googleClientId);
        body.add("client_secret", googleClientSecret);
        body.add("code", authorizationCode);
        body.add("grant_type", "authorization_code");
        body.add("redirect_uri", redirectUri);
        
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        
        try {
            log.info("Sending request to Google token endpoint: {}", tokenUrl);
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                tokenUrl, 
                HttpMethod.POST, 
                request, 
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            log.info("Google token response status: {}", response.getStatusCode());
            
            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null) {
                log.error("Google token response body is null");
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            
            log.info("Google token response keys: {}", responseBody.keySet());
            
            // Check for error in response
            if (responseBody.containsKey("error")) {
                String error = (String) responseBody.get("error");
                String errorDescription = (String) responseBody.get("error_description");
                log.error("Google OAuth error: {} - {}", error, errorDescription);
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            
            if (!responseBody.containsKey("access_token")) {
                log.error("Access token not found in Google response");
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            
            String accessToken = (String) responseBody.get("access_token");
            log.info("Successfully obtained access token from Google");
            return accessToken;
            
        } catch (Exception e) {
            log.error("Error exchanging code for access token: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }
    
    /**
     * Xử lý login với access token từ Google
     */
    public Map<String, Object> processGoogleLogin(String accessToken) {
        log.info("Starting processGoogleLogin with access token");
        
        try {
            // Lấy thông tin user từ Google
            log.info("Getting user info from Google...");
            GoogleUserInfo googleUserInfo = getUserInfoFromGoogle(accessToken);
            log.info("Retrieved user info for email: {}", googleUserInfo.getEmail());
            
            // Tìm hoặc tạo user
            log.info("Finding or creating user...");
            User user = findOrCreateUser(googleUserInfo);
            log.info("User processed - ID: {}, Email: {}", user.getId(), user.getEmail());
            
            // Tạo JWT token
            log.info("Generating auth response...");
            Map<String, Object> result = generateAuthResponse(user, false); // Default to false, or track if user was newly created
            log.info("processGoogleLogin completed successfully");
            
            return result;
            
        } catch (Exception e) {
            log.error("Error in processGoogleLogin: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }
    
    private GoogleUserInfo getUserInfoFromGoogle(String accessToken) {
        String url = "https://www.googleapis.com/oauth2/v2/userinfo?access_token=" + accessToken;
        
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                url, 
                HttpMethod.GET, 
                null, 
                new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            
            Map<String, Object> userInfo = response.getBody();
            if (userInfo == null) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
            
            return GoogleUserInfo.builder()
                    .sub((String) userInfo.get("id"))
                    .name((String) userInfo.get("name"))
                    .givenName((String) userInfo.get("given_name"))
                    .familyName((String) userInfo.get("family_name"))
                    .picture((String) userInfo.get("picture"))
                    .email((String) userInfo.get("email"))
                    .emailVerified((Boolean) userInfo.get("verified_email"))
                    .locale((String) userInfo.get("locale"))
                    .build();
                    
        } catch (Exception e) {
            log.error("Error getting user info from Google", e);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }
    
    private User findOrCreateUser(GoogleUserInfo googleUserInfo) {
        // Tìm user theo email
        Optional<User> existingUser = userRepository.findByEmail(googleUserInfo.getEmail());
        
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            // Cập nhật thông tin từ Google nếu cần
            updateUserFromGoogle(user, googleUserInfo);
            return userRepository.save(user);
        } else {
            // Tạo user mới
            return createUserFromGoogle(googleUserInfo);
        }
    }
    
    private User createUserFromGoogle(GoogleUserInfo googleUserInfo) {
        // Tạo username unique từ email
        String username = generateUniqueUsername(googleUserInfo.getEmail());
        
        // Lấy LEARNER role
        Role learnerRole = roleRepository.findByName(PredefinedRole.LEARNER_ROLE)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        
        HashSet<Role> roles = new HashSet<>();
        roles.add(learnerRole);
        
        User newUser = User.builder()
                .username(username)
                .email(googleUserInfo.getEmail())
                .fullname(googleUserInfo.getName())
                // .password(passwordEncoder.encode(UUID.randomUUID().toString())) // Random password
                .dob(LocalDate.of(2000, 1, 1)) // Default DOB
                .userLevel(UserLevel.UNDETERMINED)
                .roles(roles)
                .build();
        
        log.info("Creating new user from Google OAuth: {}", googleUserInfo.getEmail());
        return userRepository.save(newUser);
    }
    
    private void updateUserFromGoogle(User user, GoogleUserInfo googleUserInfo) {
        // Cập nhật thông tin nếu có thay đổi
        if (googleUserInfo.getName() != null && !googleUserInfo.getName().equals(user.getFullname())) {
            user.setFullname(googleUserInfo.getName());
        }
        // Có thể thêm các field khác nếu cần
    }
    
    private String generateUniqueUsername(String email) {
        String baseUsername = email.split("@")[0];
        String username = baseUsername;
        int counter = 1;
        
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }
        
        return username;
    }
    
    private Map<String, Object> generateAuthResponse(User user, boolean isNewUser) {
        // Generate JWT token for the user using AuthenticationService
        TokenResponse tokenResponse = authenticationService.generateTokenForUser(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", tokenResponse.getToken());
        response.put("expiryTime", tokenResponse.getExpiryDate());
        response.put("user", userMapper.toUserResponse(user));
        response.put("isNewUser", isNewUser);
        
        return response;
    }
}
