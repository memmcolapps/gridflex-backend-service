package org.memmcol.gridflexbackendservice.model.meterModel;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Data
public class MeterModel implements Serializable {

    private UUID id;
    private UUID orgId;
    private UUID meterId;

    private String manufacturer;
    private String meterModel;
    private String meterClass;
    private String serialNo;

    private String protocol;
    private String authentication;
    private String password;

    private BigDecimal ctRationNumerator;
    private BigDecimal ctRationDenominator;
    private BigDecimal vtRationNumerator;
    private BigDecimal vtRationDenominator;

    private BigDecimal multiplier;
    private BigDecimal rating;
    private BigDecimal initialReading;
    private String dial;
    private UUID createdBy;
    private String meterStage;
    private String description;
    private UUID approveBy;

    private BigDecimal longitude;
    private BigDecimal latitude;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
