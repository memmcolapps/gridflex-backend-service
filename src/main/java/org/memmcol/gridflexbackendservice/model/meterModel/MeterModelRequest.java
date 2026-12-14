package org.memmcol.gridflexbackendservice.model.meterModel;


import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MeterModelRequest {

    @NotBlank(message = "Manufacturer is required.")
    @Size(max = 150)
    private String manufacturer;

    @NotBlank(message = "Meter model is required.")
    @Size(max = 150)
    private String meterModel;

    @NotBlank(message = "Meter class is required.")
    @Size(max = 100)
    private String meterClass;

    @NotBlank(message = "Serial number is required.")
    @Size(max = 150)
    private String serialNo;

    @Size(max = 100)
    private String protocol;

    @Size(max = 100)
    private String authentication;

    private String password;

    @Digits(integer = 14, fraction = 3)
    private BigDecimal ctRationNumerator;

    @Positive(message = "CT ratio denominator must be greater than zero.")
    @Digits(integer = 14, fraction = 3)
    private BigDecimal ctRationDenominator;

    @Digits(integer = 14, fraction = 3)
    private BigDecimal vtRationNumerator;

    @Positive(message = "VT ratio denominator must be greater than zero.")
    @Digits(integer = 14, fraction = 3)
    private BigDecimal vtRationDenominator;

    @Digits(integer = 14, fraction = 3)
    private BigDecimal multiplier;

    @Digits(integer = 14, fraction = 3)
    private BigDecimal rating;

    @Digits(integer = 14, fraction = 3)
    private BigDecimal initialReading;

    @Size(max = 100)
    private String dial;

    @DecimalMin(value = "-180.0", message = "Longitude must be at least -180.")
    @DecimalMax(value = "180.0", message = "Longitude must not exceed 180.")
    @Digits(integer = 3, fraction = 4)
    private BigDecimal longitude;

    @DecimalMin(value = "-90.0", message = "Latitude must be at least -90.")
    @DecimalMax(value = "90.0", message = "Latitude must not exceed 90.")
    @Digits(integer = 2, fraction = 4)
    private BigDecimal latitude;
}
