package hotelreservation.util;

import hotelreservation.exception.InvalidBookingException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class ValidationUtils {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+()\\-\\s]{7,20}$");

    private ValidationUtils() {
    }

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isEmpty(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return !isEmpty(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Parses a price string into a non-negative BigDecimal.
     * @throws NumberFormatException if the text is empty, malformed, or negative.
     */
    public static BigDecimal parsePrice(String priceText) throws NumberFormatException {
        if (isEmpty(priceText)) {
            throw new NumberFormatException("Price cannot be empty.");
        }
        BigDecimal price = new BigDecimal(priceText.trim());
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new NumberFormatException("Price cannot be negative.");
        }
        return price;
    }

    public static LocalDate parseDate(String dateText) throws DateTimeParseException {
        return LocalDate.parse(dateText.trim(), DATE_FORMAT);
    }

    /**
     * Applies the InvalidBookingException business rule: neither date may
     * be empty, both must parse as yyyy-MM-dd, and check-out must be
     * strictly after check-in.
     */
    public static void validateBookingDates(String checkInText, String checkOutText)
            throws InvalidBookingException {
        if (isEmpty(checkInText) || isEmpty(checkOutText)) {
            throw new InvalidBookingException("Check-in and check-out dates cannot be empty.");
        }
        LocalDate checkIn;
        LocalDate checkOut;
        try {
            checkIn = parseDate(checkInText);
        } catch (DateTimeParseException e) {
            throw new InvalidBookingException("Check-in date must be in yyyy-MM-dd format.");
        }
        try {
            checkOut = parseDate(checkOutText);
        } catch (DateTimeParseException e) {
            throw new InvalidBookingException("Check-out date must be in yyyy-MM-dd format.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException("Check-out date must be after the check-in date.");
        }
    }
}
