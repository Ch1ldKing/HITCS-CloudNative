package cn.hit.bizadmindishnew.dto;

import lombok.Data;

@Data
public class DishCreateRequest {
	private String title;
	private Long dailyPrice;
	private Integer inventory;
}
