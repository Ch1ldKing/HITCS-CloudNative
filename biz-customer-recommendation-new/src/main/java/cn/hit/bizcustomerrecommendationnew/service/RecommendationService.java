package cn.hit.bizcustomerrecommendationnew.service;

import cn.hit.bizcustomerrecommendationnew.config.DashScopeConfig;
import cn.hit.bizcustomerrecommendationnew.dto.RecommendationRequest;
import cn.hit.bizcustomerrecommendationnew.entity.Dish;
import cn.hit.bizcustomerrecommendationnew.mapper.RecommendationMapper;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class RecommendationService {


    private final DashScopeConfig dashScopeConfig;

    @Autowired
    private  RecommendationMapper recommendationMapper;

    public RecommendationService(DashScopeConfig dashScopeConfig) {
        this.dashScopeConfig = dashScopeConfig;
    }

    public String chatWithQwen(String userMessage) throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        System.out.println();

        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("你是一个菜品推荐系统助手。请从用户输入中提取：" +
                        "flavor（酸/甜/苦/辣/咸香/酸甜/甜咸/酸辣/甜辣，等等）" +
                        "isVegetarian（true/false）" +
                        "keywords（数组形式）"+
                        "输出格式为JSON对象，如果提取不到就不需要有此字段。" +
                        "只返回一个json，不要有其他内容，json格式要完整。")
                .build();

        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(userMessage)
                .build();

        GenerationParam param = GenerationParam.builder()
                .apiKey(dashScopeConfig.getApiKey())
                .model("qwen-plus")
                .messages(Arrays.asList(systemMsg, userMsg))
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();

        GenerationResult result = gen.call(param);
        return result.getOutput().getChoices().get(0).getMessage().getContent();

    }

    public List<Dish> fetchDishes(RecommendationRequest recommendationRequest) {
        String flavor = recommendationRequest.getFlavor();
        Boolean isVegetarian = recommendationRequest.getIsVegetarian();
        List<String> keywords = recommendationRequest.getKeywords();
        return recommendationMapper.findRecommendedDishes(flavor,isVegetarian,keywords);

    }
}
