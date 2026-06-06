package QLTV.Util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public class DataValidator {

    public static boolean isEmpty(String data) {
        return data == null || data.trim().isEmpty();
    }

    public static boolean isInteger(String data) {
        if (isEmpty(data)) {
            return false;
        }
        try {
            Integer.parseInt(data.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidPassword(String password) {
        if (isEmpty(password)) {
            return false;
        }

        password = password.trim();
        return password.matches("^[a-zA-Z0-9]{6,}$");
    }

    public static boolean isValidCode(String code) {
        if (isEmpty(code)) {
            return false;
        }
        String regex = "^[a-zA-Z0-9]+$";
        return Pattern.matches(regex, code.trim());
    }

    public static boolean isValidName(String name) {
        if (isEmpty(name)) {
            return false;
        }
        String regex = "^[\\p{L}\\s]+$";
        return Pattern.matches(regex, name.trim());
    }

    public static boolean isEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        String regex
                = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@"
                + "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

        return Pattern.matches(regex, email.trim());
    }

    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) {
            return false;
        }
        String regex = "^0\\d{9,10}$";
        return Pattern.matches(regex, phone.trim());
    }

    public static boolean isValidAge(String ageStr) {
        int age = Integer.parseInt(ageStr.trim());
        return age >= 10 && age <= 60;
    }

    public static boolean isValidGender(String gender) {
        if (isEmpty(gender)) {
            return false;
        }
        String normalized = gender.trim().toLowerCase();
        return normalized.equalsIgnoreCase("nam") || normalized.equalsIgnoreCase("nữ");
    }

    public static boolean isValidPublicationYear(String yearStr) {
        if (!isInteger(yearStr)) {
            return false;
        }
        int year = Integer.parseInt(yearStr.trim());
        return year >= 1900 && year <= LocalDate.now().getYear();
    }


    public static boolean isValidReturnDate(
            LocalDate borrowDate,
            LocalDate returnDate) {

        if (borrowDate == null
                || returnDate == null) {
            return false;
        }

        return returnDate.isAfter(borrowDate)
                || returnDate.isEqual(borrowDate);
    }

    public static boolean isValidImportQuantity(int qty) {
        return qty > 0;
    }
}
