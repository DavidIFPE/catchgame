package com.example.catchgame.io;

import com.example.catchgame.dto.JoinMessage;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

public class JoinMessageDecoder implements Decoder.Text<JoinMessage> {
    @Override
    public void init(final EndpointConfig config) {
    }

    @Override
    public void destroy() {
    }

    @Override
    public JoinMessage decode(final String textMessage) throws DecodeException {
        return JsonbBuilder.create().fromJson(textMessage, JoinMessage.class);
    }

    @Override
    public boolean willDecode(final String s) {
        return true;
    }
}