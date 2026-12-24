package com.ankool.ecom_proj.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JWTtokenService {

    private String secretkey=" ";

    public JWTtokenService() {
        try {
            KeyGenerator keyG=KeyGenerator.getInstance("HmacSHA256");
            SecretKey sk=keyG.generateKey();
            secretkey=Base64.getEncoder().encodeToString(sk.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

    }


    Map<String, Object> claims = new HashMap<>();

    public String generateToken(String Username) {
        return Jwts.builder()
                .claims()
                .add(claims)
                .subject((Username))
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+60*60*30))
                .and()
                .signWith(getKey())
                .compact();

    }

    private Key getKey(){
        byte[] keey= Decoders.BASE64.decode(secretkey);
        return Keys.hmacShaKeyFor(keey);
    }
}
