package com.example.lostfound.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物招领信息返回
 */
@Data
public class LostItemVO {
    private Long id;
    private Long userId;
    /** 发布者昵称 */
    private String nickname;
    /** 类型：0失物，1招领 */
    private Integer type;
    private String title;
    private String description;
    private String category;
    private String location;
    private LocalDateTime eventTime;
    private String contactName;
    private String contactInfo;
    private String imageUrl;
    /** 状态：0待处理，1已完成 */
    private Integer status;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
