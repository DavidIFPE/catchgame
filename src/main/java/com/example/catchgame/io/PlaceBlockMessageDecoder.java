package com.example.catchgame.io;

import com.example.catchgame.dto.PlaceBlockMessage;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

public class PlaceBlockMessageDecoder implements Decoder.Text<PlaceBlockMessage> {
    @Override
    public void init(final EndpointConfig config) {
    }

    @Override
    public void destroy() {
    }

    @Override
    public PlaceBlockMessage decode(final String textMessage) throws DecodeException {
        return JsonbBuilder.create().fromJson(textMessage, PlaceBlockMessage.class);
    }

    @Override
    public boolean willDecode(final String s) {
        return true;
    }
}