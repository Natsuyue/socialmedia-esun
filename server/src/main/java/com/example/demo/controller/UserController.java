package com.example.demo.controller;

import com.example.demo.model.LoginResponseDTO;
import com.example.demo.model.UserLoginDTO;
import com.example.demo.model.UserRegisterDTO;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserRegisterDTO requestDto) {
        // 呼叫 Service 處理註冊
        String result = userService.registerUser(requestDto);

        // 根據回傳結果決定 HTTP 狀態碼 (400 Bad Request 或 200 OK)
        if (result.contains("失敗")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginDTO loginDto) {
        LoginResponseDTO response = userService.loginUser(loginDto);

        if (response == null) {
            return ResponseEntity.status(401).body("登入失敗：手機號碼或密碼錯誤");
        }

        // 現在會回傳 JSON 物件：{ "token": "...", "userName": "..." }
        return ResponseEntity.ok(response);
    }
}