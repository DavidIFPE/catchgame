package com.example.catchgame.io;

import com.example.catchgame.dto.ErrorMessage;
import com.example.catchgame.dto.StateUpdateMessage;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class StateUpdateMessageEncoder implements Encoder.Text<StateUpdateMessage> {

    @Override
    public void init(final EndpointConfig config) {
    }

    @Override
    public void destroy() {
    }

    @Override
    public String encode(final StateUpdateMessage message) throws EncodeException {
        return JsonbBuilder.create().toJson(message);
    }
}