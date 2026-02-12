package com.cryptomarket.exchange.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class WebSocketConnectionManager {

    private static final Logger log = LoggerFactory.getLogger(WebSocketConnectionManager.class);
    private static final int MAX_RECONNECT_DELAY_SECONDS = 60;
    private static final int BASE_RECONNECT_DELAY_SECONDS = 1;

    private final String name;
    private final URI uri;
    private final WebSocket.Listener listener;
    private final HttpClient httpClient;
    private final ScheduledExecutorService scheduler;

    private volatile WebSocket webSocket;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger reconnectAttempts = new AtomicInteger(0);

    public WebSocketConnectionManager(String name, URI uri, WebSocket.Listener listener) {
        this.name = name;
        this.uri = uri;
        this.listener = listener;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = Thread.ofVirtual().unstarted(r);
            t.setName("ws-reconnect-" + name);
            return t;
        });
    }

    public void connect() {
        if (running.compareAndSet(false, true)) {
            doConnect();
        }
    }

    public void disconnect() {
        running.set(false);
        scheduler.shutdownNow();
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "shutdown")
                    .exceptionally(e -> {
                        log.debug("[{}] Error during close: {}", name, e.getMessage());
                        return null;
                    });
        }
    }

    public boolean isConnected() {
        return webSocket != null && !webSocket.isInputClosed() && !webSocket.isOutputClosed();
    }

    public CompletableFuture<WebSocket> sendText(String text) {
        if (webSocket == null || webSocket.isOutputClosed()) {
            return CompletableFuture.failedFuture(
                    new IllegalStateException("WebSocket not connected: " + name));
        }
        return webSocket.sendText(text, true);
    }

    public void scheduleReconnect() {
        if (!running.get()) return;

        int attempt = reconnectAttempts.incrementAndGet();
        long delay = Math.min(
                BASE_RECONNECT_DELAY_SECONDS * (1L << Math.min(attempt - 1, 6)),
                MAX_RECONNECT_DELAY_SECONDS
        );
        log.info("[{}] Scheduling reconnect in {}s (attempt {})", name, delay, attempt);
        scheduler.schedule(this::doConnect, delay, TimeUnit.SECONDS);
    }

    private void doConnect() {
        if (!running.get()) return;

        log.info("[{}] Connecting to {}", name, uri);
        httpClient.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .buildAsync(uri, listener)
                .whenComplete((ws, error) -> {
                    if (error != null) {
                        log.error("[{}] Connection failed: {}", name, error.getMessage());
                        scheduleReconnect();
                    } else {
                        log.info("[{}] Connected successfully", name);
                        this.webSocket = ws;
                        reconnectAttempts.set(0);
                    }
                });
    }
}
