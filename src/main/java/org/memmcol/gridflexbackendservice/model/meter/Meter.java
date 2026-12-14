package org.memmcol.gridflexbackendservice.model.meter;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Id;
import lombok.Data;
import org.memmcol.gridflexbackendservice.model.customer.Customer;
import org.memmcol.gridflexbackendservice.model.debit_credit_adjustment.DebitCreditAdjust;
import org.memmcol.gridflexbackendservice.model.debit_credit_adjustment.DebitCreditAdjustVersion;
import org.memmcol.gridflexbackendservice.model.debt_setting.LiabilityCause;
import org.memmcol.gridflexbackendservice.model.debt_setting.PercentageRange;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModel;
import org.memmcol.gridflexbackendservice.model.node.NodeSummary;
import org.memmcol.gridflexbackendservice.model.node.RegionBhubServiceCenter;
import org.memmcol.gridflexbackendservice.model.node.SubStationTransformerFeederLine;
import org.memmcol.gridflexbackendservice.model.tariff.Tariff;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
public class Meter implements Serializable {
    static final long serialVersionUID = 1L;

    @Id
    private UUID id;
    private UUID orgId;
    private UUID nodeId;
    private UUID meterId;
    private String assetId;
    private String dssAssetId;
    private String feederAssetId;
    private String meterNumber;
    private String accountNumber;
    private String simNumber;
    private String cin;
    private UUID tariff;
    private String type;
    private String fixedEnergy;
    private UUID root;
    private UUID region;
    private UUID serviceCenter;
    private UUID substation;
    private UUID dss;
    private UUID feeder;
    private String meterCategory;
    private String meterClass;
    //    private String meterModel;
    private String meterType;
    private UUID meterModelId;
    private UUID meterManufacturer;
    private String meterManufacturerName;
    /** Model name supplied by clients; meterModelId is the persisted reference. */
    private String model;
    private String meterStage;
    private String status;
    private String image;
    //    private String approveState;
    private Boolean smartStatus;
    private String customerId;
    private String oldSgc;
    private String newSgc;
    private String oldKrn;
    private String newKrn;
    private Long oldTariffIndex;
    private Long newTariffIndex;
    private String tariffType;
    private String dualOldSgc;
    private String dualNewSgc;
    private String dualOldKrn;
    private String dualNewKrn;
    private Long dualOldTariffIndex;
    private Long dualNewTariffIndex;
    private UUID createdBy;
    private UUID approveBy;
    private String description;
    private String reason;
    private BigDecimal outstandingBalance;
    private Customer customer;
    private MeterAssignLocation meterAssignLocation;
//    private MeterModel mdMeterInfo;
    private MeterModel mdMeterVersionInfo;
    private PaymentMode paymentMode;
    private MeterModel meterModel;
//    private MeterModel smartMeterInfo;
    private MeterModel smartMeterVersionInfo;
    private RegionBhubServiceCenter regionInfo;
    private RegionBhubServiceCenter nodeInfo;
    private SubStationTransformerFeederLine feederInfo;
    private SubStationTransformerFeederLine dssInfo;
    private Tariff tariffInfo;
    private FlatNode flatNode;
    private NodeSummary nodeSummary;
    private List<DebitCreditAdjust> debitCreditAdjustInfo;
    private DebitCreditAdjustVersion debitCreditAdjustVersionInfo;
    private Meter oldMeterInfo;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public Meter() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOrgId() {
        return orgId;
    }

    public void setOrgId(UUID orgId) {
        this.orgId = orgId;
    }

    public UUID getNodeId() {
        return nodeId;
    }

    public void setNodeId(UUID nodeId) {
        this.nodeId = nodeId;
    }

    public UUID getMeterId() {
        return meterId;
    }

    public void setMeterId(UUID meterId) {
        this.meterId = meterId;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getDssAssetId() {
        return dssAssetId;
    }

    public void setDssAssetId(String dssAssetId) {
        this.dssAssetId = dssAssetId;
    }

    public String getFeederAssetId() {
        return feederAssetId;
    }

    public void setFeederAssetId(String feederAssetId) {
        this.feederAssetId = feederAssetId;
    }

    public String getMeterNumber() {
        return meterNumber;
    }

    public void setMeterNumber(String meterNumber) {
        this.meterNumber = meterNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getSimNumber() {
        return simNumber;
    }

    public void setSimNumber(String simNumber) {
        this.simNumber = simNumber;
    }

    public String getCin() {
        return cin;
    }

    public void setCin(String cin) {
        this.cin = cin;
    }

    public UUID getTariff() {
        return tariff;
    }

    public void setTariff(UUID tariff) {
        this.tariff = tariff;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFixedEnergy() {
        return fixedEnergy;
    }

    public void setFixedEnergy(String fixedEnergy) {
        this.fixedEnergy = fixedEnergy;
    }

    public UUID getRoot() {
        return root;
    }

    public void setRoot(UUID root) {
        this.root = root;
    }

    public UUID getRegion() {
        return region;
    }

    public void setRegion(UUID region) {
        this.region = region;
    }

    public UUID getSubstation() {
        return substation;
    }

    public void setSubstation(UUID substation) {
        this.substation = substation;
    }

    public UUID getServiceCenter() {
        return serviceCenter;
    }

    public void setServiceCenter(UUID serviceCenter) {
        this.serviceCenter = serviceCenter;
    }

    public UUID getDss() {
        return dss;
    }

    public void setDss(UUID dss) {
        this.dss = dss;
    }

    public UUID getFeeder() {
        return feeder;
    }

    public void setFeeder(UUID feeder) {
        this.feeder = feeder;
    }

    public String getMeterCategory() {
        return meterCategory;
    }

    public void setMeterCategory(String meterCategory) {
        this.meterCategory = meterCategory;
    }

    public String getMeterClass() {
        return meterClass;
    }

    public void setMeterClass(String meterClass) {
        this.meterClass = meterClass;
    }

    public String getMeterType() {
        return meterType;
    }

//    public void setMeterType(String meterType) {
//        this.meterType = meterType;
//    }

    public UUID getMeterManufacturer() {
        return meterModelId;
    }

    public void setMeterManufacturer(UUID meterManufacturer) {
        this.meterManufacturer = meterManufacturer;
        this.meterModelId = meterManufacturer;
    }

    public UUID getMeterModelId() {
        return meterModelId;
    }

    public void setMeterModelId(UUID meterModelId) {
        this.meterModelId = meterModelId;
        this.meterManufacturer = meterModelId;
    }

    public String getMeterManufacturerName() {
        return meterManufacturerName;
    }

    public void setMeterManufacturerName(String meterManufacturerName) {
        this.meterManufacturerName = meterManufacturerName;
    }

    public String getMeterStage() {
        return meterStage;
    }

    public void setMeterStage(String meterStage) {
        this.meterStage = meterStage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Boolean getSmartStatus() {
        return meterModel != null
                && meterModel.getProtocol() != null
                && meterModel.getAuthentication() != null
                && meterModel.getPassword() != null;
    }

    public void setSmartStatus(Boolean smartStatus) {
        this.smartStatus = smartStatus;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getOldSgc() {
        return oldSgc;
    }

    public void setOldSgc(String oldSgc) {
        this.oldSgc = oldSgc;
    }

    public String getNewSgc() {
        return newSgc;
    }

    public void setNewSgc(String newSgc) {
        this.newSgc = newSgc;
    }

    public String getOldKrn() {
        return oldKrn;
    }

    public void setOldKrn(String oldKrn) {
        this.oldKrn = oldKrn;
    }

    public String getNewKrn() {
        return newKrn;
    }

    public void setNewKrn(String newKrn) {
        this.newKrn = newKrn;
    }

    public Long getOldTariffIndex() {
        return oldTariffIndex;
    }

    public void setOldTariffIndex(Long oldTariffIndex) {
        this.oldTariffIndex = oldTariffIndex;
    }

    public Long getNewTariffIndex() {
        return newTariffIndex;
    }

    public void setNewTariffIndex(Long newTariffIndex) {
        this.newTariffIndex = newTariffIndex;
    }

    public String getTariffType() {
        return tariffType;
    }

    public void setTariffType(String tariffType) {
        this.tariffType = tariffType;
    }

    public String getDualOldSgc() {
        return dualOldSgc;
    }

    public void setDualOldSgc(String dualOldSgc) {
        this.dualOldSgc = dualOldSgc;
    }

    public String getDualNewSgc() {
        return dualNewSgc;
    }

    public void setDualNewSgc(String dualNewSgc) {
        this.dualNewSgc = dualNewSgc;
    }

    public String getDualOldKrn() {
        return dualOldKrn;
    }

    public void setDualOldKrn(String dualOldKrn) {
        this.dualOldKrn = dualOldKrn;
    }

    public String getDualNewKrn() {
        return dualNewKrn;
    }

    public void setDualNewKrn(String dualNewKrn) {
        this.dualNewKrn = dualNewKrn;
    }

    public Long getDualOldTariffIndex() {
        return dualOldTariffIndex;
    }

    public void setDualOldTariffIndex(Long dualOldTariffIndex) {
        this.dualOldTariffIndex = dualOldTariffIndex;
    }

    public Long getDualNewTariffIndex() {
        return dualNewTariffIndex;
    }

    public void setDualNewTariffIndex(Long dualNewTariffIndex) {
        this.dualNewTariffIndex = dualNewTariffIndex;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    public UUID getApproveBy() {
        return approveBy;
    }

    public void setApproveBy(UUID approveBy) {
        this.approveBy = approveBy;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public MeterAssignLocation getMeterAssignLocation() {
        return meterAssignLocation;
    }

    public void setMeterAssignLocation(MeterAssignLocation meterAssignLocation) {
        this.meterAssignLocation = meterAssignLocation;
    }

    /** Compatibility alias while API and approval workflows move to meterModel. */
    @Deprecated
    public MeterModel getMdMeterInfo() {
        return meterModel != null && !Boolean.TRUE.equals(getSmartStatus()) ? meterModel : null;
    }

    /** Compatibility alias while API and approval workflows move to meterModel. */
    @Deprecated
    public void setMdMeterInfo(MeterModel mdMeterInfo) {
        setMeterModel(mdMeterInfo);
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(PaymentMode paymentMode) {
        this.paymentMode = paymentMode;
    }

    public MeterModel getMeterModel() {
        return meterModel;
    }

    public void setMeterModel(MeterModel meterModel) {
        this.meterModel = meterModel;
        this.meterModelId = meterModel == null ? null : meterModel.getId();
    }

    /** Compatibility alias for existing mapper result maps during the cutover. */
//    @Deprecated
//    public MeterModel getManufacturer() {
//        return meterModel;
//    }
//
//    /** Compatibility alias for existing mapper result maps during the cutover. */
//    @Deprecated
//    public void setManufacturer(MeterModel meterModel) {
//        setMeterModel(meterModel);
//    }

    /** Compatibility alias while API and approval workflows move to meterModel. */
    @Deprecated
    public MeterModel getSmartMeterInfo() {
        return Boolean.TRUE.equals(getSmartStatus()) ? meterModel : null;
    }

    /** Compatibility alias while API and approval workflows move to meterModel. */
    @Deprecated
    public void setSmartMeterInfo(MeterModel smartMeterInfo) {
        setMeterModel(smartMeterInfo);
    }

    public Meter getOldMeterInfo() {
        return oldMeterInfo;
    }

    public void setOldMeterInfo(Meter oldMeterInfo) {
        this.oldMeterInfo = oldMeterInfo;
    }

    public RegionBhubServiceCenter getRegionInfo() {
        return regionInfo;
    }

    public void setRegionInfo(RegionBhubServiceCenter regionInfo) {
        this.regionInfo = regionInfo;
    }

    public RegionBhubServiceCenter getNodeInfo() {
        return nodeInfo;
    }

    public void setNodeInfo(RegionBhubServiceCenter nodeInfo) {
        this.nodeInfo = nodeInfo;
    }

    public SubStationTransformerFeederLine getFeederInfo() {
        return feederInfo;
    }

    public void setFeederInfo(SubStationTransformerFeederLine feederInfo) {
        this.feederInfo = feederInfo;
    }

    public SubStationTransformerFeederLine getDssInfo() {
        return dssInfo;
    }

    public void setDssInfo(SubStationTransformerFeederLine dssInfo) {
        this.dssInfo = dssInfo;
    }

    public Tariff getTariffInfo() {
        return tariffInfo;
    }

    public void setTariffInfo(Tariff tariffInfo) {
        this.tariffInfo = tariffInfo;
    }

    public NodeSummary getNodeSummary() {
        return nodeSummary;
    }

    public void setNodeSummary(NodeSummary nodeSummary) {
        this.nodeSummary = nodeSummary;
    }

        public FlatNode getFlatNode() {
        return flatNode;
    }

    public void setFlatNode(FlatNode flatNode) {
        this.flatNode = flatNode;
    }

    public List<DebitCreditAdjust> getDebitCreditAdjustInfo() {
        return debitCreditAdjustInfo;
    }

    public void setDebitCreditAdjustInfo(List<DebitCreditAdjust> debitCreditAdjustInfo) {
        this.debitCreditAdjustInfo = debitCreditAdjustInfo;
    }

    public DebitCreditAdjustVersion getDebitCreditAdjustVersionInfo() {
        return debitCreditAdjustVersionInfo;
    }

    public void setDebitCreditAdjustVersionInfo(DebitCreditAdjustVersion debitCreditAdjustVersionInfo) {
        this.debitCreditAdjustVersionInfo = debitCreditAdjustVersionInfo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public void setOutstandingBalance(BigDecimal outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
    }

    public MeterModel getMdMeterVersionInfo() {
        return mdMeterVersionInfo;
    }

    public void setMdMeterVersionInfo(MeterModel mdMeterVersionInfo) {
        this.mdMeterVersionInfo = mdMeterVersionInfo;
    }

    public MeterModel getSmartMeterVersionInfo() {
        return smartMeterVersionInfo;
    }

    public void setSmartMeterVersionInfo(MeterModel smartMeterVersionInfo) {
        this.smartMeterVersionInfo = smartMeterVersionInfo;
    }
}
