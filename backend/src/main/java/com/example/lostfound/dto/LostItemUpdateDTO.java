package com.example.lostfound.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物招领信息修改请求
 */
@Data
public class LostItemUpdateDTO {
    private Integer type;
    private String title;
    private String description;
    private String category;
    private String location;
    private LocalDateTime eventTime;
    private String contactName;
    private String contactInfo;
    private String imageUrl;
}
