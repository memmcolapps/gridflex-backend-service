package org.memmcol.gridflexbackendservice.service.meterModel;


import jakarta.servlet.http.HttpServletRequest;
import org.memmcol.gridflexbackendservice.components.GenericHandler;
import org.memmcol.gridflexbackendservice.config.ResponseProperties;
import org.memmcol.gridflexbackendservice.exception.GlobalExceptionHandler;
import org.memmcol.gridflexbackendservice.mapper.MeterModelMapper;
import org.memmcol.gridflexbackendservice.model.audit.AuditLog;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModel;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModelRequest;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModelValidator;
import org.memmcol.gridflexbackendservice.model.user.UserModel;
import org.memmcol.gridflexbackendservice.service.audit.SafeAuditService;
import org.memmcol.gridflexbackendservice.util.ResponseMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.memmcol.gridflexbackendservice.components.GenericHandler.capitalizeFirstLetter;
import static org.memmcol.gridflexbackendservice.components.HandleValidUser.handleUserValidation;

@Service
public class MeterModelServiceImpl implements MeterModelService {

    private static final Logger log = LoggerFactory.getLogger(MeterModelServiceImpl.class);

    private final MeterModelMapper mapper;

    @Autowired
    private ResponseProperties status;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private SafeAuditService safeAuditService;

    @Autowired
    private GenericHandler genericHandler;

    private String modelMeter = "Meter Model";

    public MeterModelServiceImpl(MeterModelMapper mapper) {
        this.mapper = mapper;
    }


    @Override
    @Transactional
    public Map<String, Object> create(MeterModelRequest request) {
        UUID orgId = null;

        try {
            String desc = capitalizeFirstLetter(request.getManufacturer()) + "newly created";

            UserModel um = handleUserValidation();
            orgId = um.getOrgId();

            Map<String, String> metadata = genericHandler.extractRequestMetadata(httpServletRequest);

            MeterModelValidator.validate(request);
            normalize(request);
            validateRequiredFields(request);

            if (mapper.existsByManufacturerAndSerial(
                    orgId,
                    request.getManufacturer(),
                    request.getSerialNo(),
                    null
            )) {
                throw new GlobalExceptionHandler.ResourceAlreadyExistsException(
                        "A meter with this manufacturer and serial number already exists."
                );
            }

            LocalDateTime now = LocalDateTime.now();

            MeterModel model = toModel(request);
            model.setOrgId(orgId);
            model.setCreatedAt(now);
            model.setUpdatedAt(now);

            try {
                mapper.insert(model);
            } catch (DuplicateKeyException ex) {
                throw new GlobalExceptionHandler.ResourceAlreadyExistsException(
                        "A meter with this manufacturer and serial number already exists."
                );
            }

            UUID id = model.getId();

            MeterModel meterModel = mapper.findById(id, um.getOrgId());

            AuditLog auditLog = buildAuditLog(um, desc, modelMeter, meterModel, metadata);
            safeAuditService.saveAudit(auditLog);

//            return MeterModelResponse.from(model);
            return ResponseMap.response(status.getSuccessCode(), modelMeter + " " + status.getRegDesc(), "");

        } catch (Exception exception) {
            log.error("Error occurred while creating meter model [ACTION]: {}",exception.getMessage(),exception);

            genericHandler.logIncidentReport("Creating meter model service failed", orgId);
            genericHandler.logAndSaveException(exception,"creating meter model");
            throw exception;
        }
    }



    @Override
    @Transactional
    public Map<String, Object> update(UUID id, MeterModelRequest request) {
        UUID orgId = null;

        try {
            UserModel um = handleUserValidation();
            orgId = um.getOrgId();

            MeterModel existing = mapper.findById(id, orgId);

            if (existing == null) {
                throw new GlobalExceptionHandler.NotFoundException(
                        "Meter model was not found."
                );
            }

            MeterModelRequest merged = merge(existing, request);

            normalize(merged);
            validateRequiredFields(merged);
            MeterModelValidator.validate(merged);

            if (mapper.existsByManufacturerAndSerial(
                    orgId,
                    merged.getManufacturer(),
                    merged.getSerialNo(),
                    id
            )) {
                throw new GlobalExceptionHandler.ResourceAlreadyExistsException(
                        "A meter with this manufacturer and serial number already exists."
                );
            }

            copyToModel(merged, existing);
            existing.setUpdatedAt(LocalDateTime.now());

            try {
                int updated = mapper.update(existing);

                if (updated == 0) {
                    throw new GlobalExceptionHandler.NotFoundException(
                            "Meter model was not found."
                    );
                }
            } catch (DuplicateKeyException ex) {
                throw new GlobalExceptionHandler.ResourceAlreadyExistsException(
                        "A meter with this manufacturer and serial number already exists."
                );
            }

//            return MeterModelResponse.from(existing);
            return ResponseMap.response(status.getSuccessCode(), modelMeter + " " + status.getUpdateDesc(), "");

        } catch (Exception exception) {
            log.error("Error occurred while updating meter model [ACTION]: {}",exception.getMessage(),exception);

            genericHandler.logIncidentReport("Updating meter model service failed",orgId);
            genericHandler.logAndSaveException(exception,"updating meter model");
            throw exception;
        }
    }



    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getById(UUID id) {
        UUID orgId = null;

        try {
            UserModel um = handleUserValidation();
            orgId = um.getOrgId();

            MeterModel model = mapper.findById(id, orgId);

            if (model == null) {
                throw new GlobalExceptionHandler.NotFoundException(
                        "Meter model was not found."
                );
            }

//            return MeterModelResponse.from(model);
            return ResponseMap.response(status.getSuccessCode(), modelMeter + " " + status.getDesc(), model);

        } catch (Exception exception) {
            log.error("Error occurred while retrieving meter model by ID [ACTION]: {}",exception.getMessage(),exception);

            genericHandler.logIncidentReport("Retrieving meter model by ID service failed",orgId);
            genericHandler.logAndSaveException(exception,"retrieving meter model by ID");
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAll() {
        UUID orgId = null;

        try {
            UserModel um = handleUserValidation();
            orgId = um.getOrgId();

            List<MeterModel> model = mapper.findAllByOrgId(orgId);

            return ResponseMap.response(status.getSuccessCode(), modelMeter + " " + status.getDesc(), model);

        } catch (Exception exception) {
            log.error("Error occurred while retrieving all meter models [ACTION]: {}",exception.getMessage(),exception);

            genericHandler.logIncidentReport("Retrieving all meter models service failed",orgId);
            genericHandler.logAndSaveException(exception,"retrieving all meter models");
            throw exception;
        }
    }


    private static void validateRequiredFields(MeterModelRequest request) {
        if (isBlank(request.getManufacturer())
                || isBlank(request.getMeterModel())
                || isBlank(request.getMeterClass())
                || isBlank(request.getSerialNo())) {
            throw new IllegalArgumentException(
                    "Manufacturer, meter model, meter class and serial number are required."
            );
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static void normalize(MeterModelRequest request) {
        request.setManufacturer(
                MeterModelValidator.normalizeRequiredText(request.getManufacturer()));
        request.setMeterModel(
                MeterModelValidator.normalizeRequiredText(request.getMeterModel()));
        request.setMeterClass(
                MeterModelValidator.normalizeRequiredText(request.getMeterClass()));
        request.setSerialNo(
                MeterModelValidator.normalizeRequiredText(request.getSerialNo()));

        if (request.getProtocol() != null) {
            request.setProtocol(request.getProtocol().trim());
        }
        if (request.getAuthentication() != null) {
            request.setAuthentication(request.getAuthentication().trim());
        }
        if (request.getDial() != null) {
            request.setDial(request.getDial().trim());
        }
    }

    private static MeterModel toModel(MeterModelRequest request) {
        MeterModel model = new MeterModel();
        copyToModel(request, model);
        return model;
    }

    private static void copyToModel(
            MeterModelRequest request,
            MeterModel model) {

        model.setManufacturer(request.getManufacturer());
        model.setMeterModel(request.getMeterModel());
        model.setMeterClass(request.getMeterClass());
        model.setSerialNo(request.getSerialNo());

        model.setProtocol(request.getProtocol());
        model.setAuthentication(request.getAuthentication());
        model.setPassword(request.getPassword());

        model.setCtRationNumerator(request.getCtRationNumerator());
        model.setCtRationDenominator(request.getCtRationDenominator());
        model.setVtRationNumerator(request.getVtRationNumerator());
        model.setVtRationDenominator(request.getVtRationDenominator());

        model.setMultiplier(request.getMultiplier());
        model.setRating(request.getRating());
        model.setInitialReading(request.getInitialReading());
        model.setDial(request.getDial());

        model.setLongitude(request.getLongitude());
        model.setLatitude(request.getLatitude());
    }

    private static MeterModelRequest merge(
            MeterModel existing,
            MeterModelRequest incoming) {

        MeterModelRequest merged = new MeterModelRequest();

        merged.setManufacturer(valueOr(incoming.getManufacturer(), existing.getManufacturer()));
        merged.setMeterModel(valueOr(incoming.getMeterModel(), existing.getMeterModel()));
        merged.setMeterClass(valueOr(incoming.getMeterClass(), existing.getMeterClass()));
        merged.setSerialNo(valueOr(incoming.getSerialNo(), existing.getSerialNo()));

        merged.setProtocol(valueOr(incoming.getProtocol(), existing.getProtocol()));
        merged.setAuthentication(valueOr(
                incoming.getAuthentication(), existing.getAuthentication()));
        merged.setPassword(valueOr(incoming.getPassword(), existing.getPassword()));

        merged.setCtRationNumerator(valueOr(
                incoming.getCtRationNumerator(), existing.getCtRationNumerator()));
        merged.setCtRationDenominator(valueOr(
                incoming.getCtRationDenominator(), existing.getCtRationDenominator()));
        merged.setVtRationNumerator(valueOr(
                incoming.getVtRationNumerator(), existing.getVtRationNumerator()));
        merged.setVtRationDenominator(valueOr(
                incoming.getVtRationDenominator(), existing.getVtRationDenominator()));

        merged.setMultiplier(valueOr(incoming.getMultiplier(), existing.getMultiplier()));
        merged.setRating(valueOr(incoming.getRating(), existing.getRating()));
        merged.setInitialReading(valueOr(
                incoming.getInitialReading(), existing.getInitialReading()));
        merged.setDial(valueOr(incoming.getDial(), existing.getDial()));

        merged.setLongitude(valueOr(incoming.getLongitude(), existing.getLongitude()));
        merged.setLatitude(valueOr(incoming.getLatitude(), existing.getLatitude()));

        return merged;
    }

    private static <T> T valueOr(T incoming, T existing) {
        return incoming != null ? incoming : existing;
    }

    private AuditLog buildAuditLog(UserModel creator, String description, String type, MeterModel createdEntity, Map<String, String> metadata) {
        AuditLog log = new AuditLog();
        log.setCreator(creator);
        log.setDescription(description);
        log.setType(type);
        log.setModel(createdEntity);
        log.setIpAddress(metadata.get("ipAddress"));
        log.setUserAgent(metadata.get("userAgent"));
        log.setEndpoint(metadata.get("endpoint"));
        log.setHttpMethod(metadata.get("httpMethod"));
        return log;
    }
}

