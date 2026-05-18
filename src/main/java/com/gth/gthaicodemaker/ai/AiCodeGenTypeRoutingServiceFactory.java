package com.gth.gthaicodemaker.ai;

import com.gth.gthaicodemaker.ai.guardrail.PromptSafetyInputGuardrail;
import com.gth.gthaicodemaker.ai.guardrail.RetryOutputGuardrail;
import com.gth.gthaicodemaker.utils.SpringContextUtil;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

/**
 * AI代码生成类型路由服务工厂
 *
 */
@Slf4j
@Configuration
@DependsOn("springContextUtil")
public class AiCodeGenTypeRoutingServiceFactory {

    /**
     * 创建AI代码生成类型路由服务实例
     */
    public AiCodeGenTypeRoutingService createAiCodeGenTypeRoutingService() {
        ChatModel chatModel = SpringContextUtil.getBean("routingChatModelPrototype", ChatModel.class);
        return AiServices.builder(AiCodeGenTypeRoutingService.class)
                .chatModel(chatModel)
                .inputGuardrails(new PromptSafetyInputGuardrail())  // 添加输入护轨
//                .outputGuardrails(new RetryOutputGuardrail())
                .build();
    }

    /**
     * 默认提供一个 Bean
     */
    @Bean
    public AiCodeGenTypeRoutingService aiCodeGenTypeRoutingService() {
        return createAiCodeGenTypeRoutingService();
    }
}