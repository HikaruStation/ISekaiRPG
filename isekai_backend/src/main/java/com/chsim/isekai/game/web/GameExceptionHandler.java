package com.chsim.isekai.game.web;

import com.chsim.isekai.game.domain.GameErrorCode;
import com.chsim.isekai.game.domain.GameException;
import com.chsim.isekai.game.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GameExceptionHandler {

    @ExceptionHandler(GameException.class)
    public ResponseEntity<ErrorResponse> handleGameException(GameException exception) {
        HttpStatus status = switch (exception.getCode()) {
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            case ITEM_NOT_FOUND, ITEM_NOT_ENOUGH, PARTY_FULL, INVALID_ACTION, BATTLE_NOT_FOUND, BATTLE_NOT_ACTIVE -> HttpStatus.CONFLICT;
            case AI_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return ResponseEntity.status(status).body(toErrorResponse(exception));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException exception) {
        ErrorResponse response = new ErrorResponse(new ErrorResponse.ErrorBody(
                GameErrorCode.INVALID_REQUEST.name(),
                "请求 JSON 无法解析",
                Map.of("reason", exception.getMostSpecificCause().getMessage())
        ));
        return ResponseEntity.badRequest().body(response);
    }

    private static ErrorResponse toErrorResponse(GameException exception) {
        return new ErrorResponse(new ErrorResponse.ErrorBody(
                exception.getCode().name(),
                exception.getMessage(),
                exception.getDetails()
        ));
    }
}
