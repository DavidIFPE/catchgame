package com.example.catchgame.util;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;


public final class Json {
    private static final Jsonb JSONB = JsonbBuilder.create(
            new JsonbConfig()
                    .withFormatting(false)       // pretty print: true se quiser saída indentada
                    .withNullValues(false)       // não incluir campos nulos na serialização
    );

    private Json() {}

    public static String toJson(Object o) {
        try {
            return JSONB.toJson(o);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T fromJson(String s, Class<T> type) {
        try {
            return JSONB.fromJson(s, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}


