package com.example.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物招领信息发布请求
 */
@Data
public class LostItemCreateDTO {
    /** 类型：0失物，1招领 */
    @NotNull(message = "类型不能为空")
    private Integer type;

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "描述不能为空")
    private String description;

    private String category;
    private String location;
    private LocalDateTime eventTime;
    private String contactName;
    private String contactInfo;
    private String imageUrl;
}
