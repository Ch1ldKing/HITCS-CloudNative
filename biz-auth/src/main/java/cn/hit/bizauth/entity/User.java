package cn.hit.bizauth.entity;

import lombok.Data;

import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private Integer permissionLevel;
    private Date createdAt;
    private Date updatedAt;


}