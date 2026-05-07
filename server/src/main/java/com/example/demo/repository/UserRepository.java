package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 呼叫 Stored Procedure
    @Query(value = "EXEC sp_RegisterUser :phoneNumber, :userName, :passwordHash, :passwordSalt", nativeQuery = true)
    Long registerUserSP(
            @Param("phoneNumber") String phoneNumber,
            @Param("userName") String userName,
            @Param("passwordHash") String passwordHash,
            @Param("passwordSalt") String passwordSalt
    );

    // 之後登入功能會用到：根據手機號碼尋找使用者
    User findByPhoneNumber(String phoneNumber);
}