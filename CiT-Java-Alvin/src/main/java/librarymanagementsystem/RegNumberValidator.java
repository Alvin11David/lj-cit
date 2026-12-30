package librarymanagementsystem;

public class RegNumberValidator {

    public boolean isValid(String regNumber) {
        return regNumber != null && regNumber.matches("\\d{7}");
    }
}
