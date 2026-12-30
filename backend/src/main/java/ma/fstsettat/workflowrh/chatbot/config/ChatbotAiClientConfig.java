package ma.fstsettat.workflowrh.chatbot.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** FN24 - Active la configuration du client IA (app.ai.*). */
@Configuration
@EnableConfigurationProperties(ChatbotAiClientProperties.class)
public class ChatbotAiClientConfig {
}