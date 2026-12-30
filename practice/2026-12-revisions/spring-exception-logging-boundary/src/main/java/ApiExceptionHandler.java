import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    record ErrorResponse(String code) {}

    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<ErrorResponse> handle(RuntimeException e) {
        log.error("予期しないエラー", e);
        return ResponseEntity.internalServerError()
                .body(new ErrorResponse("SYSTEM_ERROR"));
    }
}
