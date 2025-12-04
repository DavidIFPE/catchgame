package com.example.catchgame.io;

import com.example.catchgame.dto.EventMessage;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class EventMessageEncoder implements Encoder.Text<EventMessage> {

    @Override
    public void init(final EndpointConfig config) {
    }

    @Override
    public void destroy() {
    }

    @Override
    public String encode(final EventMessage message) throws EncodeException {
        return JsonbBuilder.create().toJson(message);
    }
}