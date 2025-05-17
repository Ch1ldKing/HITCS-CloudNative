package cn.hit.consumer.client;

import java.util.List;

import org.springframework.boot.autoconfigure.amqp.RabbitConnectionDetails.Address;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import cn.hit.consumer.client.model.AddressRequest;
import cn.hit.consumer.client.model.Dish;
import cn.hit.consumer.client.model.OrderRequest;
import cn.hit.consumer.client.model.OrderResponse;

@Component
@FeignClient(value = "biz-customer-order-new")
public interface BizCustomerOrderClient {

    @GetMapping("/biz-customer-order-new/user/addresses/{userId}")
    public List<Address> getUserAddresses(@PathVariable Long userId);

    @PostMapping("/biz-customer-order-new/user/addresses")
    public void addAddress(@RequestBody AddressRequest addressRequest);

    @DeleteMapping("/biz-customer-order-new/user/addresses/{id}")
    public void deleteAddress(@PathVariable Long id);

    @GetMapping("/biz-customer-order-new/user/dishes")
    public List<Dish> getAllDishes();

    // 根据ID获取菜品
    @GetMapping("/biz-customer-order-new/user/dishes/{id}")
    public Dish getDishById(@PathVariable Long id);

    // 用户提交订单
    @PostMapping("/biz-customer-order-new/user/orders")
    public Long submitOrder(
            @RequestBody OrderRequest orderRequest);

    // 用户查看自己的订单列表
    @GetMapping("/biz-customer-order-new/user/orders/byUserId/{userId}")
    public List<OrderResponse> getMyOrders(@PathVariable Long userId);

    // 用户查看某个订单详情
    @GetMapping("/biz-customer-order-new/user/orders/byOrderId/{id}")
    public OrderResponse getOrderDetail(
            @PathVariable Long id);
}
