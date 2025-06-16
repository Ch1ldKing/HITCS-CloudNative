package cn.hit.mcp.client;


import cn.hit.mcp.client.entity.Dish;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "biz-admin-dish-new")
public interface BizAdminDishClient {

    
    @GetMapping("/admin/dish/{id}")
    Dish getDish(@PathVariable long id);
    
    @GetMapping("/admin/dish/all")
    List<Dish> getAllDishes();

}
