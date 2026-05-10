package com.chsim.isekai.game.domain;

import java.util.LinkedHashMap;
import java.util.Map;

public class GameException extends RuntimeException {

    private final GameErrorCode code;
    private final Map<String, Object> details;

    public GameException(GameErrorCode code, String message) {
        this(code, message, Map.of());
    }

    public GameException(GameErrorCode code, String message, Map<String, Object> details) {
        super(message);
        this.code = code;
        this.details = new LinkedHashMap<>(details);
    }

    public GameErrorCode getCode() {
        return code;
    }

    public Map<String, Object> getDetails() {
        return Map.copyOf(details);
    }
}
