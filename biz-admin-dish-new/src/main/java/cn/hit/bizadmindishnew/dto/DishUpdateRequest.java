package cn.hit.bizadmindishnew.dto;

import lombok.Data;

@Data
public class DishUpdateRequest {
	private Long id;
	private String title;
	private Integer dailyPrice;
	private Integer inventory;
}
