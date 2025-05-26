package cn.hit.bizadminordernew.entity;

import lombok.Data;

// -- 顾客表
// CREATE TABLE customers (
//                            id SERIAL PRIMARY KEY,
//                            user_id INTEGER NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
//                            created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
//                            updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
// );

@Data
public class Customer {
	private long id;
	private long userId;
	private String createdAt;
	private String updatedAt;
}
