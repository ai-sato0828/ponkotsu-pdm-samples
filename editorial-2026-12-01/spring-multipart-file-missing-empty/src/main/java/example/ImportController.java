package example;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ImportController {
    @PostMapping(path = "/before/imports", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult before(@RequestParam("file") MultipartFile file) {
        return new ImportResult("ACCEPTED", file.getSize());
    }

    @PostMapping(path = "/imports", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResult> after(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.status(422).body(new ImportResult("EMPTY_FILE", 0));
        }
        return ResponseEntity.ok(new ImportResult("ACCEPTED", file.getSize()));
    }

    public record ImportResult(String code, long size) {}
}
