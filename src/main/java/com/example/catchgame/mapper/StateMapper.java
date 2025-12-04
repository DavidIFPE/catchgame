package com.example.catchgame.mapper;

import com.example.catchgame.dto.GameStateSnapshot;
import com.example.catchgame.dto.StateUpdateMessage;

public final class StateMapper {
    private StateMapper(){}

    public static StateUpdateMessage toMessage(GameStateSnapshot s) {
        return new StateUpdateMessage(
                "STATE_UPDATE",
                s.status(),
                s.turn(),
                new StateUpdateMessage.Scores(s.scoreH(), s.scoreV()),
                s.board(),
                s.version(),
                s.winner()
        );
    }
}
