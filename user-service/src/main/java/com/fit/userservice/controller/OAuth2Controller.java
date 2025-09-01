package com.fit.userservice.controller;

import com.fit.userservice.dto.request.ApiResponse;
import com.fit.userservice.dto.request.GoogleOAuth2Request;
import com.fit.userservice.service.OAuth2Service;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user-service/api/oauth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OAuth2Controller {
    
    OAuth2Service oAuth2Service;
    
    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    @NonFinal
    String googleClientId;
    
    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    @NonFinal
    String googleClientSecret;
    
    /**
     * API cho frontend - trả về URL để redirect đến Google
     */
    @GetMapping("/google/login")
    public ApiResponse<Map<String, String>> getGoogleLoginUrl() {
        String redirectUri = "http://localhost:8001/user-service/api/oauth/google/callback";
        String googleAuthUrl = "https://accounts.google.com/o/oauth2/v2/auth?" +
                "client_id=" + googleClientId + "&" +
                "redirect_uri=" + redirectUri + "&" +
                "scope=openid%20profile%20email&" +
                "response_type=code&" +
                "access_type=offline&" +
                "prompt=consent";
        
        Map<String, String> result = new HashMap<>();
        result.put("authUrl", googleAuthUrl);
        result.put("message", "Redirect user to this URL for Google login");
        
        return ApiResponse.<Map<String, String>>builder()
                .result(result)
                .build();
    }
    
    /**
     * Callback endpoint - Google sẽ redirect về đây với authorization code
     */
    @GetMapping("/google/callback")
    public RedirectView googleCallback(@RequestParam String code, @RequestParam(required = false) String error) {
        if (error != null) {
            log.error("Google OAuth error: {}", error);
            return new RedirectView("http://localhost:3000/login?error=" + error);
        }
        
        try {
            // Exchange authorization code for access token và login
            Map<String, Object> authResult = oAuth2Service.processGoogleCallback(code);
            
            // Redirect về frontend với token
            String token = (String) authResult.get("token");
            return new RedirectView("http://localhost:3000/login/success?token=" + token);
            
        } catch (Exception e) {
            log.error("Error processing Google callback", e);
            return new RedirectView("http://localhost:3000/login?error=auth_failed");
        }
    }
    
    // /**
    //  * Alternative callback endpoint for /auth path (nếu Google Console config /auth)
    //  */
    // @GetMapping("/auth/google/callback")
    // public RedirectView googleCallbackAuth(@RequestParam String code, @RequestParam(required = false) String error) {
    //     return googleCallback(code, error);
    // }
    
    /**
     * API alternative - nếu frontend đã có access token từ Google JS SDK
     */
    @PostMapping("/google")
    public ApiResponse<Map<String, Object>> googleLogin(@RequestBody GoogleOAuth2Request request) {
        log.info("Processing Google OAuth2 login with access token");
        
        Map<String, Object> response = oAuth2Service.processGoogleLogin(request.getAccessToken());
        
        return ApiResponse.<Map<String, Object>>builder()
                .result(response)
                .build();
    }
    
    /**
     * API để exchange authorization code thành JWT token (cho mobile app)
     */
    @PostMapping("/google/exchange")
    public ApiResponse<Map<String, Object>> exchangeGoogleCode(@RequestParam String code) {
        log.info("Exchanging Google authorization code for JWT token");
        
        Map<String, Object> response = oAuth2Service.processGoogleCallback(code);
        
        return ApiResponse.<Map<String, Object>>builder()
                .result(response)
                .build();
    }
}
