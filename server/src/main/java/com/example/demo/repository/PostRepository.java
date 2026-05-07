package com.example.demo.repository;

import com.example.demo.model.Post;
import com.example.demo.model.PostDetailDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    @Query(value = "EXEC sp_CreatePost :userId, :content, :imageUrl", nativeQuery = true)
    Long createPostSP(
            @Param("userId") Long userId,
            @Param("content") String content,
            @Param("imageUrl") String imageUrl
    );

    // 取得所有發文
    @Query(value = "EXEC sp_GetAllPosts", nativeQuery = true)
    List<PostDetailDTO> getAllPostsSP();

    // 編輯發文
    @Query(value = "EXEC sp_UpdatePost :postId, :userId, :content", nativeQuery = true)
    Integer updatePostSP(
            @Param("postId") Long postId,
            @Param("userId") Long userId,
            @Param("content") String content
    );

    // 刪除發文
    @Query(value = "EXEC sp_DeletePost :postId, :userId", nativeQuery = true)
    Integer deletePostSP(@Param("postId") Long postId, @Param("userId") Long userId);
}