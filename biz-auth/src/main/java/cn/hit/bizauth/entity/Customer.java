package cn.hit.bizauth.entity;
import lombok.Data;

import java.util.Date;

@Data
public class Customer {
    private Long id;
    private Long userId;
    private Date createdAt;
    private Date updatedAt;
}
