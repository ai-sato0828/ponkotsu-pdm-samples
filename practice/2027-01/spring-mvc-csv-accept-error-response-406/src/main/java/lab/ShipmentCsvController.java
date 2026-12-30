package lab;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class ShipmentCsvController {
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    static class InvalidDay extends RuntimeException {
        InvalidDay(DateTimeParseException cause) {
            super("invalid shipment day", cause);
        }
    }

    @GetMapping(value = "/shipments.csv", produces = "text/csv")
    public String export(@RequestParam("day") String day) {
        LocalDate date;
        try {
            date = LocalDate.parse(day);
        } catch (DateTimeParseException error) {
            throw new InvalidDay(error);
        }
        return "day,count\r\n" + date + ",7\r\n";
    }
}
