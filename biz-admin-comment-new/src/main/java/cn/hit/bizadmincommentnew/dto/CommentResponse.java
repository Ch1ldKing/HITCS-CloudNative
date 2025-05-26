package cn.hit.bizadmincommentnew.dto;

import cn.hit.bizadmincommentnew.entity.Dish;
import lombok.Data;

@Data
public class CommentResponse {
	private long id;
	private long orderEntryId;
	private long dishId;
	private Dish dish;
	private int rating;
	private String comment;
	private String createdAt;
	private String updatedAt;
}
