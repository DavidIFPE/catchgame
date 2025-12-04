package com.example.catchgame.io;

import com.example.catchgame.dto.ErrorMessage;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class ErrorMessageEncoder implements Encoder.Text<ErrorMessage> {

    @Override
    public void init(final EndpointConfig config) {
    }

    @Override
    public void destroy() {
    }

    @Override
    public String encode(final ErrorMessage message) throws EncodeException {
        return JsonbBuilder.create().toJson(message);
    }
}