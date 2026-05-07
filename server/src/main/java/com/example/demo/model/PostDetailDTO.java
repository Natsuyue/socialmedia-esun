package com.example.demo.model;
import java.util.Date;

public interface PostDetailDTO {
    Long getPost_id();
    Long getUser_id();
    String getUser_name();
    String getContent();
    String getImage_url();
    Date getCreated_at();
}