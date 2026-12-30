import java.sql.SQLException;
import java.util.List;

public class InquiryService {
    private final InquiryRepository repository;

    public InquiryService(InquiryRepository repository) {
        this.repository = repository;
    }

    public List<Inquiry> list(String status) throws SQLException {
        return repository.findByStatus(status);
    }
}
