package cn.hit.mcp;

import cn.hit.mcp.service.AiService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class McpApplication {

	public static void main(String[] args) {
		SpringApplication.run(McpApplication.class, args);
	}
	@Bean
	public ToolCallbackProvider serverTools(AiService aiService) {
		return MethodToolCallbackProvider.builder().toolObjects(aiService).build();
	}
}
