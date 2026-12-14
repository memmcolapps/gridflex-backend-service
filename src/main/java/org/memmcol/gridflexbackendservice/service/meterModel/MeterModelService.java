package org.memmcol.gridflexbackendservice.service.meterModel;


import org.memmcol.gridflexbackendservice.model.meterModel.MeterModelRequest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface MeterModelService {

    Map<String, Object> create(MeterModelRequest request);

    Map<String, Object> update(UUID id, MeterModelRequest request);

    Map<String, Object> getById(UUID id);

    Map<String, Object> getAll();
}

