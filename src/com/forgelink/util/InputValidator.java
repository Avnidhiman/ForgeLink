package com.forgelink.util;

import com.forgelink.exception.InvalidInputException;
import java.util.Scanner;

/**
 * Validates all console inputs using Wrapper Classes and String checks, throwing InvalidInputException.
 * Syllabus: Unit 1B - Wrapper Classes (Integer, Double, Boolean, Character), String Manipulation;
 *           Unit 2A - Input Validation, throw/throws, try-catch-finally, Multi-catch.
 */
public class InputValidator {
    private Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                return validateNonEmpty(raw, "Input text");
            } catch (InvalidInputException e) {
                System.out.println("  [Validation Error] " + e.getMessage());
            }
        }
    }

    public String validateNonEmpty(String text, String fieldName) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(fieldName, "Value cannot be blank.");
        }
        return text.trim();
    }

    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                return parseIntInRange(raw, min, max);
            } catch (NumberFormatException | InvalidInputException e) {
                // Multi-catch block (Unit 2A)
                System.out.println("  [Validation Error] Enter a whole number between " + min + " and " + max + ". (" + e.getMessage() + ")");
            }
        }
    }

    public int parseIntInRange(String raw, int min, int max) throws InvalidInputException {
        String trimmed = validateNonEmpty(raw, "Number");
        Integer parsed = Integer.valueOf(Integer.parseInt(trimmed));
        int value = parsed.intValue();
        if (value < min || value > max) {
            throw new InvalidInputException("Range", "Value " + value + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                return parsePositiveDouble(raw);
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("  [Validation Error] Enter a valid positive decimal number. (" + e.getMessage() + ")");
            }
        }
    }

    public double parsePositiveDouble(String raw) throws InvalidInputException {
        String trimmed = validateNonEmpty(raw, "Decimal Value");
        Double parsed = Double.valueOf(Double.parseDouble(trimmed));
        double value = parsed.doubleValue();
        if (value <= 0.0) {
            throw new InvalidInputException("Number", "Value must be greater than 0.");
        }
        return value;
    }

    public double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                String trimmed = validateNonEmpty(raw, "Decimal Value");
                double val = Double.parseDouble(trimmed);
                if (val < 0.0) {
                    throw new InvalidInputException("Number", "Value cannot be negative.");
                }
                return val;
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("  [Validation Error] Enter 0 or a positive number. (" + e.getMessage() + ")");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " (yes/no): ");
            String raw = scanner.nextLine().trim().toLowerCase();
            if ("yes".equals(raw) || "y".equals(raw) || "true".equals(raw)) {
                return Boolean.TRUE.booleanValue();
            }
            if ("no".equals(raw) || "n".equals(raw) || "false".equals(raw)) {
                return Boolean.FALSE.booleanValue();
            }
            System.out.println("  [Validation Error] Please type 'yes' or 'no'.");
        }
    }

    public String readDateString(String prompt) {
        while (true) {
            System.out.print(prompt + " [YYYY-MM-DD]: ");
            String raw = scanner.nextLine();
            try {
                return validateDateFormat(raw);
            } catch (InvalidInputException e) {
                System.out.println("  [Validation Error] " + e.getMessage());
            }
        }
    }

    public String validateDateFormat(String raw) throws InvalidInputException {
        String s = validateNonEmpty(raw, "Date");
        if (s.length() != 10 || s.charAt(4) != '-' || s.charAt(7) != '-') {
            throw new InvalidInputException("Date", "Must follow YYYY-MM-DD format (example: 2026-11-25).");
        }
        for (int i = 0; i < s.length(); i++) {
            if (i == 4 || i == 7) {
                continue;
            }
            if (!Character.isDigit(s.charAt(i))) {
                throw new InvalidInputException("Date", "Year, month, and day must contain digits only.");
            }
        }
        int month = Integer.parseInt(s.substring(5, 7));
        int day = Integer.parseInt(s.substring(8, 10));
        if (month < 1 || month > 12 || day < 1 || day > 31) {
            throw new InvalidInputException("Date", "Invalid month or day value.");
        }
        return s;
    }

    public String readAlphanumericCode(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine();
            try {
                String code = validateNonEmpty(raw, "Code").toUpperCase();
                for (int i = 0; i < code.length(); i++) {
                    char ch = code.charAt(i);
                    if (!Character.isLetterOrDigit(ch) && ch != '-') {
                        throw new InvalidInputException("Code", "Only letters, digits, and '-' are allowed.");
                    }
                }
                return code;
            } catch (InvalidInputException e) {
                System.out.println("  [Validation Error] " + e.getMessage());
            }
        }
    }
}
