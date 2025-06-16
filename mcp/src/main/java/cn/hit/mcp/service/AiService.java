package cn.hit.mcp.service;

import cn.hit.mcp.client.BizAdminDishClient;
import cn.hit.mcp.client.BizAdminOrderClient;
import cn.hit.mcp.client.BizCustomerOrderClient;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Service
public class AiService {

    @Resource
    private BizAdminDishClient bizAdminDishClient;

    @Resource
    private BizAdminOrderClient bizAdminOrderClient;

    @Tool(description = "查询餐厅所有的菜品及其价格与库存，可生成库存报表，价格报表")
    public String dishSearch() {
            return bizAdminDishClient.getAllDishes().toString();
    }

    @Tool(description = "查询餐厅的全部订单，可生产营业额报表，营业占比报表")
    public String orderSearch() { return bizAdminOrderClient.getAllOrders().toString(); }


}
