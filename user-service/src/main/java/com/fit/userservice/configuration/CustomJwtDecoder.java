package com.fit.userservice.configuration;

import com.fit.userservice.dto.request.IntrospectResquest;
import com.fit.userservice.service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.text.ParseException;
import java.util.Objects;

@Component
public class CustomJwtDecoder implements JwtDecoder {

    @Value("${jwt.signerKey}")
    private String signerKey;
    @Autowired
    private AuthenticationService authenticationService;
     private NimbusJwtDecoder nimbusJwtDecoder=null;

     @Override
     public Jwt decode(String token) throws JwtException{
         System.out.println("CustomJwtDecoder - Decoding token: " + token.substring(0, Math.min(20, token.length())) + "...");
         
         try{
             var response=authenticationService.introspect(
                     IntrospectResquest.builder().token(token).build());
             System.out.println("CustomJwtDecoder - Introspect result: " + response.isValid());
             if(!response.isValid())
                 throw new JwtException("Token invalid");
         } catch(JOSEException | ParseException e){
             System.out.println("CustomJwtDecoder - Error during introspect: " + e.getMessage());
             throw new JwtException(e.getMessage());
         }
         if (Objects.isNull(nimbusJwtDecoder)) {
             // Convert hex string to byte array, same as Nimbus JOSE+JWT library does internally
             byte[] keyBytes = hexStringToByteArray(signerKey);
             SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "HS512");
             nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec)
                     .macAlgorithm(MacAlgorithm.HS512)
                     .build();
             System.out.println("CustomJwtDecoder - Created new NimbusJwtDecoder with key length: " + keyBytes.length + " bytes");
         }

         try {
             Jwt jwt = nimbusJwtDecoder.decode(token);
             System.out.println("CustomJwtDecoder - Successfully decoded JWT with subject: " + jwt.getSubject());
             return jwt;
         } catch (Exception e) {
             System.out.println("CustomJwtDecoder - Error decoding JWT: " + e.getMessage());
             throw new JwtException("Failed to decode JWT: " + e.getMessage());
         }
     }

     private byte[] hexStringToByteArray(String hexString) {
         int len = hexString.length();
         byte[] data = new byte[len / 2];
         for (int i = 0; i < len; i += 2) {
             data[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4)
                                  + Character.digit(hexString.charAt(i+1), 16));
         }
         return data;
     }

}
