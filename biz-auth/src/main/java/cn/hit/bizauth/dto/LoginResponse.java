package cn.hit.bizauth.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long userId;
    int permissionLevel;
}
