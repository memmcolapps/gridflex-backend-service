//package org.memmcol.gridflexbackendservice.model.meter;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import com.fasterxml.jackson.annotation.JsonInclude;
//import com.fasterxml.jackson.annotation.JsonProperty;
//import jakarta.persistence.Id;
//import lombok.Data;
//
//import java.io.Serializable;
//import java.time.LocalDateTime;
//import java.util.Date;
//import java.util.UUID;
//
//@Data
//@JsonInclude(JsonInclude.Include.NON_NULL)
//public class SmartMeterInfo implements Serializable {
//    @Id
//    private UUID id;
//    private UUID meterId;
//    private UUID orgId;
//    private UUID createdBy;
//    private UUID approveBy;
//    private String meterModel;
//    private String protocol;
//    private String authentication;
////    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
//    private String password;
//    private String description;
//    private String meterStage;
//
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
//    private LocalDateTime createdAt;
//
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
//    private LocalDateTime updatedAt;
//
//    public SmartMeterInfo() {
//        this.createdAt = LocalDateTime.now();
//        this.updatedAt = LocalDateTime.now();
//    }
//
//    public UUID getId() {
//        return id;
//    }
//
//    public void setId(UUID id) {
//        this.id = id;
//    }
//
//    public UUID getMeterId() {
//        return meterId;
//    }
//
//    public void setMeterId(UUID meterId) {
//        this.meterId = meterId;
//    }
//
//    public UUID getOrgId() {
//        return orgId;
//    }
//
//    public void setOrgId(UUID orgId) {
//        this.orgId = orgId;
//    }
//
//    public UUID getCreatedBy() {
//        return createdBy;
//    }
//
//    public void setCreatedBy(UUID createdBy) {
//        this.createdBy = createdBy;
//    }
//
//    public UUID getApproveBy() {
//        return approveBy;
//    }
//
//    public void setApproveBy(UUID approveBy) {
//        this.approveBy = approveBy;
//    }
//
//    public String getMeterModel() {
//        return meterModel;
//    }
//
//    public void setMeterModel(String meterModel) {
//        this.meterModel = meterModel;
//    }
//
//    public String getProtocol() {
//        return protocol;
//    }
//
//    public void setProtocol(String protocol) {
//        this.protocol = protocol;
//    }
//
//    public String getAuthentication() {
//        return authentication;
//    }
//
//    public void setAuthentication(String authentication) {
//        this.authentication = authentication;
//    }
//
//    public String getPassword() {
//        return password;
//    }
//
//    public void setPassword(String password) {
//        this.password = password;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
//    }
//
//    public String getMeterStage() {
//        return meterStage;
//    }
//
//    public void setMeterStage(String meterStage) {
//        this.meterStage = meterStage;
//    }
//
//    public LocalDateTime getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(LocalDateTime createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    public LocalDateTime getUpdatedAt() {
//        return updatedAt;
//    }
//
//    public void setUpdatedAt(LocalDateTime updatedAt) {
//        this.updatedAt = updatedAt;
//    }
//}
