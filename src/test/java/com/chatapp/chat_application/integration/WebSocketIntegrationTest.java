package com.chatapp.chat_application.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WebSocketIntegrationTest {

    @LocalServerPort
    private int port;

    private WebSocketStompClient buildStompClient() {
        List<Transport> transports = new ArrayList<>();
        transports.add(new WebSocketTransport(new StandardWebSocketClient()));
        SockJsClient sockJsClient = new SockJsClient(transports);
        WebSocketStompClient client = new WebSocketStompClient(sockJsClient);
        client.setMessageConverter(new MappingJackson2MessageConverter());
        return client;
    }

    private String getWsUrl() {
        return "ws://localhost:" + port + "/ws";
    }

    @Test
    void testWebSocketConnection() throws InterruptedException, TimeoutException {
        CompletableFuture<StompSession> sessionFuture = new CompletableFuture<>();
        WebSocketStompClient stompClient = buildStompClient();

        stompClient.connectAsync(
                Objects.requireNonNull(getWsUrl()),
                new WebSocketHttpHeaders(),
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(@NonNull StompSession session, @NonNull StompHeaders connectedHeaders) {
                        sessionFuture.complete(session);
                    }

                    @Override
                    public void handleTransportError(@NonNull StompSession session, @NonNull Throwable exception) {
                        sessionFuture.completeExceptionally(exception);
                    }
                }
        );

        try {
            StompSession session = sessionFuture.get(5, TimeUnit.SECONDS);
            assertNotNull(session);
            assertTrue(session.isConnected());
            session.disconnect();
        } catch (ExecutionException e) {
            fail("WebSocket connection failed: " + e.getMessage());
        }
    }

    @Test
    void testMessageSubscription() throws InterruptedException, TimeoutException {
        CompletableFuture<String> messageFuture = new CompletableFuture<>();
        WebSocketStompClient stompClient = buildStompClient();

        StompSession session;
        try {
            session = stompClient.connectAsync(
                    Objects.requireNonNull(getWsUrl()),
                    new WebSocketHttpHeaders(),
                    new StompSessionHandlerAdapter() {
                        @Override
                        public void handleTransportError(@NonNull StompSession s, @NonNull Throwable exception) {
                            messageFuture.completeExceptionally(exception);
                        }
                    }
            ).get(5, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            fail("Could not connect to WebSocket: " + e.getMessage());
            return;
        }

        session.subscribe("/topic/messages", new StompFrameHandler() {
            @Override
            @NonNull
            public Type getPayloadType(@NonNull StompHeaders headers) {
                return String.class;
            }

            @Override
            public void handleFrame(@NonNull StompHeaders headers, @Nullable Object payload) {
                if (payload != null) {
                    messageFuture.complete((String) payload);
                }
            }
        });

        session.send("/app/send", "Test Message");

        try {
            String receivedMessage = messageFuture.get(5, TimeUnit.SECONDS);
            assertNotNull(receivedMessage);
        } catch (ExecutionException e) {
            fail("Did not receive message: " + e.getMessage());
        } finally {
            session.disconnect();
        }
    }
}