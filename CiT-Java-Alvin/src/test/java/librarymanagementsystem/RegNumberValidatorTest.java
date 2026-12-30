package librarymanagementsystem;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class RegNumberValidatorTest {
    private final RegNumberValidator validator = new RegNumberValidator();

    @Test
    void acceptsSevenDigits() {
        assertThat(validator.isValid("2024001")).isTrue();
    }

    @Test
    void rejectsTooFewDigits() {
        assertThat(validator.isValid("12345")).isFalse();
    }
}
