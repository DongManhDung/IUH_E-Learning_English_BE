package com.fit.communityservice.config;


import com.fit.communityservice.handler.MyWebSocketHandler;
import com.fit.communityservice.service.MessageService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;


@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final MessageService messageService;
    private final MyWebSocketHandler myWebSocketHandler;

    public WebSocketConfig(MessageService messageService, @Lazy MyWebSocketHandler myWebSocketHandler) {
        this.messageService = messageService;
        this.myWebSocketHandler = myWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(myWebSocketHandler, "/socket.io").setAllowedOrigins("*");
    }

    @Bean
    public MyWebSocketHandler myWebSocketHandler(@Lazy MessageService messageService) {
        return new MyWebSocketHandler(messageService);
    }
}
