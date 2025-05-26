package cn.hit.consumer.client.model;

import lombok.Data;

@Data
public class DishCreateRequest {
	private String title;
	private Long dailyPrice;
	private Integer inventory;
}
