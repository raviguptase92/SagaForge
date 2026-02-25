package io.sagaforge.core.broker;

import java.util.Map;

/**
 * Broker abstraction for sending commands/events and subscribing to responses.
 * Kafka is the primary implementation; interface allows future broker backends.
 */
public interface Broker {

    /**
     * Send a message to a channel (topic/queue). Headers should include correlation ID when present.
     */
    void send(String channel, byte[] payload, Map<String, String> headers);

    /**
     * Subscribe to a channel. Handler is invoked for each message; correlation ID can be read from headers.
     */
    void subscribe(String channel, MessageHandler handler);

    /**
     * Handler for incoming messages. Headers typically include correlation-id, saga-id, etc.
     */
    @FunctionalInterface
    interface MessageHandler {
        void handle(byte[] payload, Map<String, String> headers);
    }
}
