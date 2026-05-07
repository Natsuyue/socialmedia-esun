package com.example.demo.service;

import com.example.demo.model.LoginResponseDTO;
import com.example.demo.model.User;
import com.example.demo.model.UserLoginDTO;
import com.example.demo.model.UserRegisterDTO;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtils jwtUtils;

    // 註冊邏輯
    public String registerUser(UserRegisterDTO dto) {
        // 1. 產生隨機的 Salt (鹽值)
        String salt = UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        // 2. 將明碼密碼加上 Salt 進行 Hash 雜湊
        String hashedPassword = hashPassword(dto.getPassword(), salt);

        // 3. 呼叫 Repository (執行我們寫好的 Stored Procedure)
        Long newUserId = userRepository.registerUserSP(
                dto.getPhoneNumber(),
                dto.getUserName(),
                hashedPassword,
                salt
        );

        // 4. 判斷註冊結果 (-1 是我們在 SP 裡定好代表「手機號碼重複」的值)
        if (newUserId == -1) {
            return "註冊失敗：此手機號碼已被使用！";
        }
        return "註冊成功！歡迎加入，您的使用者 ID 為：" + newUserId;
    }

    // SHA-256 雜湊工具方法
    private String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // 先加入鹽值
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            // 進行雜湊
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));

            // 將 byte 陣列轉為 16 進位字串
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("密碼加密發生錯誤", e);
        }
    }

    // 使用者登入
    public LoginResponseDTO loginUser(UserLoginDTO dto) {
        User user = userRepository.findByPhoneNumber(dto.getPhoneNumber());

        if (user != null) {
            String dbSalt = user.getPasswordSalt();
            String inputHash = hashPassword(dto.getPassword(), dbSalt);

            if (inputHash.equals(user.getPasswordHash())) {
                // 密碼正確，產生 Token 並連同使用者名稱一起包起來
                String token = jwtUtils.generateToken(user.getUserId());
                return new LoginResponseDTO(token, user.getUserName());
            }
        }
        return null; // 登入失敗
    }
}