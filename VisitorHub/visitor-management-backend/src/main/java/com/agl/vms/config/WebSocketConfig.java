package com.agl.vms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${client.baseUrl}")
    private String clientBaseUrl;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Enabling message broker for /topic and /queue
        registry.enableSimpleBroker("/topic", "/queue"); // Enable topic and queue destinations
        registry.setApplicationDestinationPrefixes("/app"); // Prefix for messages sent from clients
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Registering WebSocket endpoints and setting allowed origins
        registry.addEndpoint("/gs-guide-websocket", "/ws").setAllowedOrigins(clientBaseUrl).withSockJS(); // WebSocket endpoint
    }
}
