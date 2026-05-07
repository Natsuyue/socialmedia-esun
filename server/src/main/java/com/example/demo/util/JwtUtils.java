package com.example.demo.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    // 產生一組安全的隨機密鑰 (這把鑰匙只有伺服器知道，用來防偽)
    private static final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // 設定 Token 的有效期限 (這裡設定為 24 小時)
    private static final long EXPIRATION_TIME = 86400000;

    /**
     * 登入成功時，呼叫這個方法產生 Token (發放手環)
     * @param userId 使用者ID
     * @return JWT 字串
     */
    public String generateToken(Long userId) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId)) // 將使用者的 ID 存進去
                .setIssuedAt(new Date())            // 發放時間
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 到期時間
                .signWith(SECRET_KEY)               // 用我們伺服器的專屬密鑰簽章防偽
                .compact();
    }

    /**
     * 收到前端請求時，呼叫這個方法驗證 Token 並取得使用者 ID (驗證手環)
     * @param token 前端傳來的 JWT
     * @return 使用者ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return Long.parseLong(claims.getSubject());
    }
}