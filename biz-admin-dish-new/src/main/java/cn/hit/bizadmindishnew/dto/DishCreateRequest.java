package cn.hit.bizadmindishnew.dto;

import lombok.Data;

@Data
public class DishCreateRequest {
	private String title;
	private Integer dailyPrice;
	private Integer inventory;
}
