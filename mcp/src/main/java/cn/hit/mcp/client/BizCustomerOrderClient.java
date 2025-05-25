//package cn.hit.mcp.client;
//
//import cn.hit.mcp.client.entity.Dish;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.stereotype.Component;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//
//@Component
//@FeignClient(value = "biz-customer-order-new")
//public interface BizCustomerOrderClient {
//
//
//    @GetMapping("/user/dishes")
//    public List<Dish> getAllDishes();
//
//    // 根据ID获取菜品
//    @GetMapping("/user/dishes/{id}")
//    public Dish getDishById(@PathVariable Long id);
//
//}
