package org.memmcol.gridflexbackendservice.model.meterModel;


/**
 * Business rules for a meter model payload.
 *
 * <p>manufacturer, meterModel, meterClass and serialNo are always required (enforced by bean
 * validation on {@link MeterModelRequest}). protocol, authentication and password are optional,
 * but they travel as a group: when all three are supplied, the meter configuration fields
 * (CT/VT ratios, multiplier, rating, initial reading, dial, longitude and latitude) must also
 * all be supplied. The configuration fields are optional on their own, but they are likewise
 * all-or-nothing.</p>
 */
public final class MeterModelValidator {

    private MeterModelValidator() {
    }


    public static void validate(MeterModelRequest request) {

        String meterClass = normalizeRequiredText(request.getMeterClass());

        if (meterClass == null || meterClass.isBlank()) {
            throw new IllegalArgumentException("Meter class is required.");
        }

        boolean anyCredentialPresent =
                hasText(request.getProtocol())
                        || hasText(request.getAuthentication())
                        || hasText(request.getPassword());

        boolean allCredentialsPresent =
                hasText(request.getProtocol())
                        && hasText(request.getAuthentication())
                        && hasText(request.getPassword());

        if (anyCredentialPresent && !allCredentialsPresent) {
            throw new IllegalArgumentException(
                    "Protocol, authentication and password must all be supplied together."
            );
        }

        boolean anyConfigurationFieldPresent =
                request.getCtRationNumerator() != null
                        || request.getCtRationDenominator() != null
                        || request.getVtRationNumerator() != null
                        || request.getVtRationDenominator() != null
                        || request.getMultiplier() != null
                        || request.getRating() != null
                        || request.getInitialReading() != null
                        || hasText(request.getDial())
                        || request.getLongitude() != null
                        || request.getLatitude() != null;

        // Single-Phase and Three-Phase must not have MD configuration.
        if (meterClass.equalsIgnoreCase("Single Phase")
                || meterClass.equalsIgnoreCase("Three Phase")) {

            if (anyConfigurationFieldPresent) {
                throw new IllegalArgumentException(
                        "CT/VT configuration fields are only applicable to MD meters."
                );
            }

            return;
        }

        // MD requires all configuration fields.
        if (meterClass.equalsIgnoreCase("MD")) {

            boolean allConfigurationFieldsPresent =
                    request.getCtRationNumerator() != null
                            && request.getCtRationDenominator() != null
                            && request.getVtRationNumerator() != null
                            && request.getVtRationDenominator() != null
                            && request.getMultiplier() != null
                            && request.getRating() != null
                            && request.getInitialReading() != null
                            && hasText(request.getDial())
                            && request.getLongitude() != null
                            && request.getLatitude() != null;

            if (!allConfigurationFieldsPresent) {
                throw new IllegalArgumentException(
                        "MD meters require CT/VT ratios, multiplier, rating, " +
                                "initial reading, dial, longitude and latitude."
                );
            }

            return;
        }

        throw new IllegalArgumentException("Unsupported meter class.");
    }

    public static String normalizeRequiredText(String value) {
        return value == null ? null : value.trim();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

}
