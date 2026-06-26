package pt.ipp.isep.dei.domain.utils;

/**
 * Validates Portuguese NIFs (Número de Identificação Fiscal) according to the
 * official check-digit algorithm defined by the AT (Autoridade Tributária).
 */
public final class NifValidator {

    private NifValidator() {
    }

    /**
     * Returns {@code true} if the given string is a valid Portuguese NIF.
     * <p>Rules enforced:</p>
     * <ul>
     *   <li>Exactly 9 digits (no spaces, dashes, or letters).</li>
     *   <li>First digit must be 1, 2, 3, 5, 6, 7, 8 or 9.</li>
     *   <li>Check-digit (last digit) must satisfy the AT modulo-11 algorithm.</li>
     * </ul>
     */
    public static boolean isValid(String nif) {
        if (nif == null) return false;
        String n = nif.trim();
        if (!n.matches("\\d{9}")) return false;

        int first = n.charAt(0) - '0';
        if (first == 0 || first == 4) return false;

        int sum = 0;
        for (int i = 0; i < 8; i++) {
            sum += (n.charAt(i) - '0') * (9 - i);
        }
        int remainder = sum % 11;
        int expectedCheck = (remainder < 2) ? 0 : (11 - remainder);
        return (n.charAt(8) - '0') == expectedCheck;
    }

    /**
     * Validates and throws {@link IllegalArgumentException} with a clear message if invalid.
     */
    public static void validate(String nif) {
        if (!isValid(nif)) {
            throw new IllegalArgumentException(
                    "Invalid NIF: \"" + nif + "\". The NIF must have 9 digits and satisfy the check-digit algorithm.");
        }
    }
}
