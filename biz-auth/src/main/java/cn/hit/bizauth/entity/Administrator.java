package cn.hit.bizauth.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Administrator {
    private Long id;
    private Long userId;
    private Long creatorId;
    private Date createdAt;
    private Date updatedAt;
}