package lab;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CsvErrors {
    @ExceptionHandler(value = ShipmentCsvController.InvalidDay.class,
            produces = MediaType.APPLICATION_PROBLEM_JSON_VALUE)
    public ProblemDetail invalidDay() {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "day must be a valid ISO date");
    }
}
