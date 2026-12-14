package org.memmcol.gridflexbackendservice.mapper;

import org.apache.ibatis.annotations.*;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModel;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MeterModelMapper {

    String COLUMNS = """
            id, org_id, manufacturer, meter_model, meter_class, serial_no,
            protocol, authentication, password,
            ct_ration_numerator, ct_ration_denominator,
            vt_ration_numerator, vt_ration_denominator,
            multiplier, rating, initial_reading, dial,
            longitude, latitude, created_at, updated_at
            """;

    @Select("""
            SELECT COUNT(*) > 0
            FROM meter_models
            WHERE org_id = #{orgId}
              AND LOWER(BTRIM(manufacturer)) = LOWER(BTRIM(#{manufacturer}))
              AND LOWER(BTRIM(serial_no)) = LOWER(BTRIM(#{serialNo}))
              AND (CAST(#{excludeId} AS UUID) IS NULL OR id <> CAST(#{excludeId} AS UUID))
            """)
    boolean existsByManufacturerAndSerial(
            @Param("orgId") UUID orgId,
            @Param("manufacturer") String manufacturer,
            @Param("serialNo") String serialNo,
            @Param("excludeId") UUID excludeId
    );

    @Select("""
            SELECT 
            """ + COLUMNS + """
            FROM meter_models
            WHERE org_id = #{orgId}
              AND id = #{id}
            """)
    @Results(id = "meterModelResult", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "orgId", column = "org_id"),
            @Result(property = "manufacturer", column = "manufacturer"),
            @Result(property = "meterModel", column = "meter_model"),
            @Result(property = "meterClass", column = "meter_class"),
            @Result(property = "serialNo", column = "serial_no"),
            @Result(property = "protocol", column = "protocol"),
            @Result(property = "authentication", column = "authentication"),
            @Result(property = "password", column = "password"),
            @Result(property = "ctRationNumerator", column = "ct_ration_numerator"),
            @Result(property = "ctRationDenominator", column = "ct_ration_denominator"),
            @Result(property = "vtRationNumerator", column = "vt_ration_numerator"),
            @Result(property = "vtRationDenominator", column = "vt_ration_denominator"),
            @Result(property = "multiplier", column = "multiplier"),
            @Result(property = "rating", column = "rating"),
            @Result(property = "initialReading", column = "initial_reading"),
            @Result(property = "dial", column = "dial"),
            @Result(property = "longitude", column = "longitude"),
            @Result(property = "latitude", column = "latitude"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "updatedAt", column = "updated_at")
    })
    MeterModel findById(
            @Param("id") UUID id,
            @Param("orgId") UUID orgId
    );

    @Select("""
            SELECT 
            """ + COLUMNS + """
            FROM meter_models
            WHERE org_id = #{orgId}
              AND LOWER(BTRIM(manufacturer)) = LOWER(BTRIM(#{manufacturer}))
              AND LOWER(BTRIM(serial_no)) = LOWER(BTRIM(#{serialNo}))
            LIMIT 1
            """)
    @ResultMap("meterModelResult")
    MeterModel findByManufacturerAndSerial(
            @Param("orgId") UUID orgId,
            @Param("manufacturer") String manufacturer,
            @Param("serialNo") String serialNo
    );

    @Select("""
            SELECT 
            """ + COLUMNS + """
            FROM meter_models
            WHERE org_id = #{orgId}
            ORDER BY created_at DESC
            """)
    @ResultMap("meterModelResult")
    List<MeterModel> findAllByOrgId(@Param("orgId") UUID orgId);

    @Insert("""
            INSERT INTO meter_models (
                org_id, manufacturer, meter_model, meter_class, serial_no,
                protocol, authentication, password,
                ct_ration_numerator, ct_ration_denominator,
                vt_ration_numerator, vt_ration_denominator,
                multiplier, rating, initial_reading, dial,
                longitude, latitude, created_at, updated_at
            ) VALUES (
                #{orgId}, #{manufacturer}, #{meterModel},
                #{meterClass}, #{serialNo}, #{protocol}, #{authentication},
                #{password}, #{ctRationNumerator}, #{ctRationDenominator},
                #{vtRationNumerator}, #{vtRationDenominator},
                #{multiplier}, #{rating}, #{initialReading}, #{dial},
                #{longitude}, #{latitude}, #{createdAt}, #{updatedAt}
            )
            """)
    int insert(MeterModel model);

    @Update("""
            <script>
            UPDATE meter_models
            <set>
                <if test="manufacturer != null">manufacturer = #{manufacturer},</if>
                <if test="meterModel != null">meter_model = #{meterModel},</if>
                <if test="meterClass != null">meter_class = #{meterClass},</if>
                <if test="serialNo != null">serial_no = #{serialNo},</if>
                <if test="protocol != null">protocol = #{protocol},</if>
                <if test="authentication != null">authentication = #{authentication},</if>
                <if test="password != null">password = #{password},</if>
                <if test="ctRationNumerator != null">
                    ct_ration_numerator = #{ctRationNumerator},
                </if>
                <if test="ctRationDenominator != null">
                    ct_ration_denominator = #{ctRationDenominator},
                </if>
                <if test="vtRationNumerator != null">
                    vt_ration_numerator = #{vtRationNumerator},
                </if>
                <if test="vtRationDenominator != null">
                    vt_ration_denominator = #{vtRationDenominator},
                </if>
                <if test="multiplier != null">multiplier = #{multiplier},</if>
                <if test="rating != null">rating = #{rating},</if>
                <if test="initialReading != null">
                    initial_reading = #{initialReading},
                </if>
                <if test="dial != null">dial = #{dial},</if>
                <if test="longitude != null">longitude = #{longitude},</if>
                <if test="latitude != null">latitude = #{latitude},</if>
                updated_at = #{updatedAt}
            </set>
            WHERE id = #{id}
              AND org_id = #{orgId}
            </script>
            """)
    int update(MeterModel model);
}
