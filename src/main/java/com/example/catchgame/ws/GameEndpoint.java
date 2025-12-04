package com.example.catchgame.ws;


import com.example.catchgame.domain.GameSession;
import com.example.catchgame.domain.Role;
import com.example.catchgame.dto.*;
import com.example.catchgame.io.EventMessageEncoder;
import com.example.catchgame.io.JoinMessageDecoder;
import com.example.catchgame.io.PlaceBlockMessageDecoder;
import com.example.catchgame.io.StateUpdateMessageEncoder;
import com.example.catchgame.mapper.StateMapper;
import com.example.catchgame.service.GameService;
import com.example.catchgame.util.Broadcaster;
import com.example.catchgame.util.Json;
import com.example.catchgame.util.SessionRegistry;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@ServerEndpoint(
        value = "/ws",
        encoders = { EventMessageEncoder.class, StateUpdateMessageEncoder.class },
        decoders = { JoinMessageDecoder.class, PlaceBlockMessageDecoder.class }
)
public class GameEndpoint {

    static Session j1;
    static Session j2;

    private static final GameService gameService = new GameService(new GameSession());

    @OnOpen
    public void onOpen(Session session) throws EncodeException, IOException {
        if(j1 == null) {
            j1 = session;
            j1.getBasicRemote().sendObject(new EventMessage("EVENT", "Conectado. Escolha seu papel: H ou V."));
        } else if(j2 == null) {
            j2 = session;
            j2.getBasicRemote().sendObject(new EventMessage("EVENT", "Conectado. Escolha seu papel: H ou V."));
        } else {
            session.close();
        }
    }

    @OnMessage
    public void onMessage(Session session, String msg) throws EncodeException, IOException {
        String tipo = tipoMensagem(msg);

        try {
            if(tipo.equals("entrar")) {
                handleJoin(session, Json.fromJson(msg, JoinMessage.class));
            } else if(tipo.equals("reiniciar")) {
                handleReset(session);
            } else if (tipo.equals("jogar")) {
                handlePlace(session, Json.fromJson(msg, PlaceBlockMessage.class));
            } else {
                j1.getBasicRemote().sendObject(new ErrorMessage("ERROR", "Tipo de mensagem inválido: " + tipo));
                j2.getBasicRemote().sendObject(new ErrorMessage("ERROR", "Tipo de mensagem inválido: " + tipo));
            }
        } catch (Exception ex) {
            j1.getBasicRemote().sendObject(new ErrorMessage("ERROR", "Tipo de mensagem não esperada: " + tipo));
            j2.getBasicRemote().sendObject(new ErrorMessage("ERROR", "Tipo de mensagem não esperada: " + tipo));
        }
    }

    // --- Handlers ---

    private void handleJoin(Session session, JoinMessage msg) throws EncodeException, IOException {
        Role role = Role.valueOf(msg.desiredRole());
        String display = msg.displayName() == null ? role.toString() : msg.displayName();

        GameStateSnapshot s = gameService.join(role, session.getId(), display);

        switch (s.status()) {
            case WAITING:
                if(j1 != null) {
                    j1.getBasicRemote().sendObject(new EventMessage("EVENT", "Aguardando o próximo jogador para iniciar o jogo..."));
                }
                if(j2 != null) {
                    j2.getBasicRemote().sendObject(new EventMessage("EVENT", "Aguardando o próximo jogador para iniciar o jogo..."));
                }
                break;
            case RUNNING:
                j1.getBasicRemote().sendObject(new EventMessage("EVENT", "Partida iniciada. Vez de " + s.turn()));
                j2.getBasicRemote().sendObject(new EventMessage("EVENT", "Partida iniciada. Vez de " + s.turn()));
                break;
            default:
                break;
        }

        StateUpdateMessage snap = new StateUpdateMessage(
                "STATE_UPDATE",
                s.status(),
                s.turn(),
                new StateUpdateMessage.Scores(s.scoreH(), s.scoreV()),
                s.board(),
                s.version(),
                s.winner()
        );

        if(j1 != null) {
            j1.getBasicRemote().sendObject(snap);
        }
        if(j2 != null) {
            j2.getBasicRemote().sendObject(snap);
        }
    }

    private void handleReset(Session session) throws EncodeException, IOException {
        GameStateSnapshot s = gameService.reset();
        j1.getBasicRemote().sendObject(new EventMessage("EVENT", "Jogo reiniciado."));
        j2.getBasicRemote().sendObject(new EventMessage("EVENT", "Jogo reiniciado."));

        j1.getBasicRemote().sendObject(StateMapper.toMessage(s));
        j2.getBasicRemote().sendObject(StateMapper.toMessage(s));
    }

    private void handlePlace(Session session, PlaceBlockMessage msg) throws Exception {
        Role role = Role.valueOf(msg.role());
        int r = msg.jogada().row();
        int c = msg.jogada().col();

        GameStateSnapshot s = gameService.placeBlock(role, r, c);

        if (s.status().name().equals("RUNNING")) {
            j1.getBasicRemote().sendObject(new EventMessage("EVENT", "Vez de " + s.turn()));
            j2.getBasicRemote().sendObject(new EventMessage("EVENT", "Vez de " + s.turn()));
        } else if (s.status().name().equals("FINISHED")) {
            if (s.winner() != null) {
                j1.getBasicRemote().sendObject(new EventMessage("EVENT", "Fim de jogo. Vencedor: " + s.winner()));
                j2.getBasicRemote().sendObject(new EventMessage("EVENT", "Fim de jogo. Vencedor: " + s.winner()));

            } else {
                j1.getBasicRemote().sendObject(new EventMessage("EVENT",
                        "Fim de jogo. Empate. (H: " + s.scoreH() + " | V: " + s.scoreV() + ")"));
                j2.getBasicRemote().sendObject(new EventMessage("EVENT",
                        "Fim de jogo. Empate. (H: " + s.scoreH() + " | V: " + s.scoreV() + ")"));

            }
        }

        j1.getBasicRemote().sendObject(StateMapper.toMessage(s));
        j2.getBasicRemote().sendObject(StateMapper.toMessage(s));
    }

    // --- util simples para extrair "type" sem parse completo ---
    private String tipoMensagem(String json) {
        int idx = json.indexOf("\"type\"");
        if (idx < 0) return "";
        int colon = json.indexOf(':', idx);
        if (colon < 0) return "";
        int firstQuote = json.indexOf('"', colon + 1);
        int secondQuote = json.indexOf('"', firstQuote + 1);
        if (firstQuote < 0 || secondQuote < 0) return "";
        return json.substring(firstQuote + 1, secondQuote);
    }
}
