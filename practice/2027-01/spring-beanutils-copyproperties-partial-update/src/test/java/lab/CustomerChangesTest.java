package lab;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerChangesTest {
    private final Customer current = new Customer("東支店", "内線42", "C-10");
    private final CustomerEdit dto = new CustomerEdit("東営業所", null, "C-99");
    private final CustomerChanges changes = new CustomerChanges();

    private void expect(String name, String contact, String number) {
        assertThat(current.getDisplayName()).isEqualTo(name);
        assertThat(current.getContact()).isEqualTo(contact);
        assertThat(current.getCustomerNumber()).isEqualTo(number);
    }

    @Test
    void commonFieldsAreOverwritten() {
        changes.copyAll(dto, current);
        expect("東営業所", null, "C-99");
    }

    @Test
    void contactOnlyIsProtected() {
        changes.skipContact(dto, current);
        expect("東営業所", "内線42", "C-99");
    }

    @Test
    void changesOnlyDisplayName() {
        changes.rename(dto, current);
        expect("東営業所", "内線42", "C-10");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void invalidNameKeepsAllFields(String name) {
        var invalid = new CustomerEdit(name, "内線77", "C-99");
        assertThatThrownBy(() -> changes.rename(invalid, current))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessage("displayName is required");
        expect("東支店", "内線42", "C-10");
    }

    @Test
    void removalIsAnExplicitAction() {
        changes.removeContact(current);
        expect("東支店", null, "C-10");
    }
}
