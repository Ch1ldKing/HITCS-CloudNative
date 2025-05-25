package cn.hit.mcp.service;

//import cn.hit.mcp.client.BizCustomerOrderClient;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Service
public class AiService {

//    @Resource
//    private BizCustomerOrderClient bizCustomerOrderClient;

    @Tool(description = "根据用户的id查询其吃过的菜品，返回用户的菜单列表，可根据此推荐菜单")
    public String dishSearch() {
//            return bizCustomerOrderClient.getAllDishes().toString();
        return "<UNK>";
    }


}
