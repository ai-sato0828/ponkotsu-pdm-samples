package info.syachiku.samples;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LoanController {
    private final ReturnService service;

    public LoanController(ReturnService service) { this.service = service; }

    @PostMapping("/loans/{id}/return")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void giveBack(@PathVariable("id") long id) {
        switch (service.giveBack(id)) {
            case MISSING -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            case ALREADY_RETURNED -> throw new ResponseStatusException(HttpStatus.CONFLICT);
            case OK -> { }
        }
    }
}
