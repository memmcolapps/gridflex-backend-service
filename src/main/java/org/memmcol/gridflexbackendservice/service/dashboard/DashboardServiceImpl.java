package org.memmcol.gridflexbackendservice.service.dashboard;

import jakarta.servlet.http.HttpServletRequest;
import org.memmcol.gridflexbackendservice.components.GenericHandler;
import org.memmcol.gridflexbackendservice.config.ResponseProperties;
import org.memmcol.gridflexbackendservice.mapper.DashboardMapper;
import org.memmcol.gridflexbackendservice.model.band.Band;
import org.memmcol.gridflexbackendservice.model.hes.DashboardSummaryResponse;
import org.memmcol.gridflexbackendservice.model.hes.Event;
import org.memmcol.gridflexbackendservice.model.hes.MeterConnEvent;
import org.memmcol.gridflexbackendservice.model.hes.MeterLastCommunication;
import org.memmcol.gridflexbackendservice.model.meter.Meter;
import org.memmcol.gridflexbackendservice.model.user.UserModel;
import org.memmcol.gridflexbackendservice.model.vend.Transaction;
import org.memmcol.gridflexbackendservice.util.ResponseMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.memmcol.gridflexbackendservice.components.HandleValidUser.handleUserValidation;

@Service
public class DashboardServiceImpl implements  DashboardService{
    private static final Logger log = LoggerFactory.getLogger(DashboardServiceImpl.class);

    @Autowired
    private DashboardMapper dashboardMapper;

    @Autowired
    private GenericHandler genericHandler;

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Autowired
    private ResponseProperties status;

    @Transactional(readOnly = true)
    @Override
    public Map<String, Object> dataManagementDashboard(String band, String year, String meterClass) {
        UUID orgId = null;
    try {
        UserModel um = handleUserValidation();
        orgId = um.getOrgId();
        UUID nodeId = um.getNodeInfo().getNodeId();
        String nodeType = um.getNodeInfo().getType();

        List<Meter> meters = dashboardMapper.getMeters(um.getOrgId());

        List<Meter> filteredMeters = meters.stream()
                .filter(m -> band == null || band.isEmpty() || (m.getTariffInfo() != null &&
                        m.getTariffInfo().getBand() != null &&
                        band.equalsIgnoreCase(m.getTariffInfo().getBand().getName())))
                .filter(m -> {
                    if (year == null || year.isEmpty() || m.getCreatedAt() == null)
                        return true;

                    LocalDateTime instant = m.getCreatedAt();
                    ZonedDateTime zoned = instant.atZone(ZoneId.systemDefault());
                    int meterYear = zoned.getYear();
                    return String.valueOf(meterYear).equals(year);
                })
                .filter(m -> meterClass == null || meterClass.isEmpty() || m.getMeterClass().equalsIgnoreCase(meterClass))
                .collect(Collectors.toList());

//
//        int total = filteredMeters.size();
//        if (total == 0) {
//            total = 1;
//        }

        // -----------------------------------------
        // NODE FILTER HELPER
        // -----------------------------------------
        Predicate<Meter> belongsToNode = m ->
                Objects.equals(m.getNodeId(), nodeId) ||
                        Objects.equals(m.getRegion(), nodeId) ||
                        Objects.equals(m.getServiceCenter(), nodeId) ||
                        Objects.equals(m.getFeeder(), nodeId) ||
                        Objects.equals(m.getDss(), nodeId) ||
                        Objects.equals(m.getRoot(), nodeId);


        long total = filteredMeters.stream()
                .filter(belongsToNode).count();

        // -----------------------------------------
        // COUNTS
        // -----------------------------------------

//        long inventory = filteredMeters.stream()
//                .filter(m -> m.getNodeId() == null)
//                .count();

        long inventory = filteredMeters.stream()
                .filter(m -> m.getNodeId() == null && belongsToNode.test(m))
                .count();

        long allocated = filteredMeters.stream()
                .filter(m ->
                        m.getNodeId() != null &&
                                "Unassigned".equalsIgnoreCase(m.getMeterStage()) &&
                                belongsToNode.test(m)
                )
                .count();

        long assigned = filteredMeters.stream()
                .filter(m ->
                        m.getNodeId() != null &&
                                m.getDss() != null &&
                                (
                                        "Assigned".equalsIgnoreCase(m.getMeterStage()) ||
                                                "Pending-detached".equalsIgnoreCase(m.getMeterStage()) ||
                                                "Pending-migrated".equalsIgnoreCase(m.getMeterStage()) ||
                                                "Assign-edited".equalsIgnoreCase(m.getMeterStage())
                                ) &&
                                belongsToNode.test(m)
                )
                .count();

        long deactivated = filteredMeters.stream()
                .filter(m ->
                        "Deactivated".equalsIgnoreCase(m.getStatus()) &&
                                belongsToNode.test(m)
                )
                .count();

////        resolveNodeHierarchy(meters.get());
//
//        // Calculate summary stats
//        long inventory = filteredMeters.stream()
//                .filter(m -> m.getNodeId() == null)
//                .count();
//
//        long allocated = filteredMeters.stream()
//                .filter(m -> m.getNodeId() != null && m.getMeterStage().equalsIgnoreCase("Unassigned") && (m.getNodeId().equals(nodeId)
//                        || (m.getRegion() == nodeId || m.getServiceCenter() == nodeId
//                        || m.getFeeder() == nodeId || m.getDss() == nodeId) || m.getRoot() == nodeId))
//                .count();
//
//
//        long assigned = filteredMeters.stream()
//                .filter(m ->
//                        (m.getNodeId() != null &&
//                                m.getDss() != null &&
//                                (
//                                        m.getMeterStage().equalsIgnoreCase("Assigned") ||
//                                        m.getMeterStage().equalsIgnoreCase("Pending-detached") ||
//                                        m.getMeterStage().equalsIgnoreCase("Pending-migrated") ||
//                                        m.getMeterStage().equalsIgnoreCase("Assign-edited")
//                                )
//                        )
//                                &&
//                                (
//                                        nodeId.equals(m.getNodeId()) ||
//                                        nodeId.equals(m.getRegion()) ||
//                                        nodeId.equals(m.getServiceCenter()) ||
//                                        nodeId.equals(m.getFeeder()) ||
//                                        nodeId.equals(m.getDss()) ||
//                                        nodeId.equals(m.getRoot())
//                                )
//                )
//                .count();
//
//        long deactivated = filteredMeters.stream()
//                .filter(m -> "Deactivated".equalsIgnoreCase(m.getStatus()) && (m.getNodeId().equals(nodeId)
//                        || m.getRegion() == nodeId || m.getServiceCenter() == nodeId
//                        || m.getFeeder() == nodeId || m.getDss() == nodeId) || m.getRoot() == nodeId)
//                .count();

        long totalInventoryAllocated = inventory + allocated;

        // Calculate percentages
        double inventoryPercent = ((double) inventory / totalInventoryAllocated) * 100.0;
        double allocatedPercent = ((double) allocated / totalInventoryAllocated) * 100.0; ;
//        double assignedPercent = (assigned * 100.0) / total;
//        double deactivatedPercent = (deactivated * 100.0) / total;

        // Manufacturer list & count summary
        Map<String, Long> manufacturerCounts = filteredMeters.stream()
                .filter(m -> m.getMeterModel() != null)
                .collect(Collectors.groupingBy(
                        m -> m.getMeterModel().getManufacturer(),
                        Collectors.counting()
                ));

        List<Map<String, Object>> manufacturersSummary = manufacturerCounts.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", entry.getKey());
                    map.put("totalMeters", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());

        Map<Integer, Long> metersByYear = meters.stream()
                .filter(m -> m.getCustomerId() != null && m.getUpdatedAt() != null)
                .collect(Collectors.groupingBy(
                        m -> m.getUpdatedAt().getYear(),
                        Collectors.counting()
                ));

        // Group meters installed by year and month (handling java.util.Date safely)
        Map<Integer, Map<String, Long>> metersInstalledByYearAndMonth = meters.stream()
                .filter(m -> m.getCustomerId() != null && m.getUpdatedAt() != null)
                .collect(Collectors.groupingBy(
                        m -> {
                            LocalDateTime instant = m.getUpdatedAt();
                            ZonedDateTime zoned = instant.atZone(ZoneId.systemDefault());
                            return zoned.getYear();
                        },
                        Collectors.groupingBy(
                                m -> {
                                    LocalDateTime instant = m.getUpdatedAt();
                                    ZonedDateTime zoned = instant.atZone(ZoneId.systemDefault());
                                    return zoned.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH); // e.g. "October"
                                },
                                Collectors.counting()
                        )
                ));

        List<Map<String, Object>> installedOverMonths = new ArrayList<>();

        Integer targetYear;
        try {
            targetYear = (year == null || year.trim().isEmpty()) ? LocalDateTime.now().getYear() : Integer.parseInt(year.trim());
        }catch (NumberFormatException e) {
            targetYear = LocalDateTime.now().getYear();
        }

        int currentMonth = LocalDateTime.now().getMonthValue();
        Map<String, Long> monthData = metersInstalledByYearAndMonth.getOrDefault(targetYear, Collections.emptyMap());

        for (int i = 1 ; i <= currentMonth; i++) {

            Month monthEnum = Month.of(i);
            String monthName = monthEnum.getDisplayName(TextStyle.FULL, Locale.ENGLISH);

            Long count = monthData.getOrDefault(monthName, 0L);
            Map<String, Object> data = new HashMap<>();
            data.put("year", targetYear);
            data.put("month", monthName);
            data.put("count", count);
            installedOverMonths.add(data);
        }

        List<Map<String, Object>> installedOverYears = metersByYear.entrySet()
                .stream()
                .map(entry -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("year", entry.getKey());
                    data.put("count", entry.getValue());
                    return data;
                })
                .sorted(Comparator.comparingInt(e -> (Integer) e.get("year")))
                .collect(Collectors.toList());

        // Flatten into a list of objects with year, month, and count
//        List<Map<String, Object>> installedOverMonths = new ArrayList<>();
//        metersInstalledByYearAndMonth.forEach((yr, monthMap) -> {
//            monthMap.forEach((month, count) -> {
//                Map<String, Object> data = new HashMap<>();
//                data.put("year", yr);
//                data.put("month", month);
//                data.put("count", count);
//                installedOverMonths.add(data);
//            });
//        });

        // Optionally sort results by year then by month order
        installedOverMonths.sort(Comparator
                .comparing((Map<String, Object> e) -> (Integer) e.get("year"))
                .thenComparing(e -> Month.valueOf(e.get("month").toString().toUpperCase())));

        Map<String, Object> resp = new HashMap<>();
        resp.put("inventory", String.format("%.2f", inventoryPercent));
        resp.put("allocated", String.format("%.2f", allocatedPercent));
//        resp.put("assigned", String.format("%.2f", assignedPercent));
//        resp.put("deactivated", String.format("%.2f", deactivatedPercent));

        Map<String, Object> card = new HashMap<>();
        card.put("totalMeter", total);
        card.put("inventory", inventory);
        card.put("allocated", allocated);
        card.put("assigned", assigned);
        card.put("deactivated", deactivated);

        // Build response
        Map<String, Object> response = new HashMap<>();
        response.put("cardData", card);
        response.put("percentData", resp);
        response.put("manufacturers", manufacturersSummary);
        response.put("installedOverMonths", installedOverMonths);
        response.put("installedOverYear", installedOverYears);

        return ResponseMap.response(status.getSuccessCode(), status.getDesc(), response);

    } catch (Exception exception) {
        log.error("Error occurred while [ACTION]: {}", exception.getMessage().trim(), exception);
        genericHandler.logIncidentReport("fetching data management dashboard failed",orgId);
        genericHandler.logAndSaveException(exception, "fetch data management dashboard");
        throw exception;
    }

}

//    private void resolveNodeHierarchy(Meter request, UUID startNodeId, UUID orgId) {
//
//        UUID currentNodeId = startNodeId;
//        Set<UUID> visited = new HashSet<>();
//
//        while (currentNodeId != null) {
//
//            if (!visited.add(currentNodeId)) {
//                throw new IllegalStateException("Circular hierarchy detected");
//            }
//
//            NodeSummary node = nodeMapper.getNodeByNodeId(currentNodeId, orgId);
//            if (node == null) break;
//
//            String type = node.getType() == null ? "" : node.getType().toLowerCase();
//
//            switch (type) {
////                case "business hub":
////                    System.out.println("bbbhhh:: "+node.getNodeId());
////                    if(bhubId.equals(node.getNodeId())){
////                        request.setNodeId(node.getNodeId());
////                    } else {
////                        throw new GlobalExceptionHandler
////                                .NotFoundException("Feeder does not belong to the bushiness hub meter is allocated");
////                    }
////
////                    break;
//                case "service center":
//                    request.setServiceCenter(node.getNodeId());
//                    break;
//                case "region":
//                    request.setRegion(node.getNodeId());
//                    break;
////                case "substation":
////                    request.setSubstation(node.getNodeId());
////                    break;
//                case "root":
//                    request.setRoot(node.getNodeId());
//                    break;
//            }
//
//            currentNodeId = node.getParentId();
//        }
//    }

    @Transactional(readOnly = true)
    @Override
    public Map<String, Object> vendingDashboard(String band, String year, String meterClass) {
        UUID orgId = null;
        try {
            UserModel um = handleUserValidation();
            orgId = um.getOrgId();
            UUID nodeId = um.getNodeInfo().getNodeId();
            String nodeType = um.getNodeInfo().getType();

            List<Transaction> transactions = dashboardMapper.getVendingTransaction(um.getOrgId());

            // -----------------------------------------
            // NODE FILTER HELPER
            // -----------------------------------------

            Predicate<Transaction> belongsToNode = t -> {
                if (nodeType.equalsIgnoreCase("Root")) {
                    return true;
                }
                return Objects.equals(t.getNodeId(), nodeId) ||
                        Objects.equals(t.getRegion(), nodeId) ||
                        Objects.equals(t.getServiceCenter(), nodeId);
            };

            // === Filter transactions ===
            List<Transaction> filteredTransaction = transactions.stream()
                    .filter(belongsToNode)
                    .filter(t -> band == null || band.isEmpty() || t.getBandName().equalsIgnoreCase(band))
                    .filter(t -> meterClass == null || meterClass.isEmpty() ||
                            t.getMeterClass().equalsIgnoreCase(meterClass))
                    .filter(t -> {
                        if (year == null || year.isEmpty() || t.getCreatedAt() == null)
                            return true;
                            ZonedDateTime zoned = t.getCreatedAt().atZone(ZoneId.systemDefault());
//                        ZonedDateTime zoned = t.getCreatedAt().toInstant().atZone(ZoneId.systemDefault());
                        return String.valueOf(zoned.getYear()).equals(year);
                    })
                    .collect(Collectors.toList());


            int total = filteredTransaction.size();
            if (total == 0) total = 1;

            // === Compute current and previous year ===
            int currentYear = year != null && !year.isEmpty()
                    ? Integer.parseInt(year)
                    : ZonedDateTime.now().getYear();
            int previousYear = currentYear - 1;

            // === BHUB Stats (Current Year) ===
            Map<String, Map<String, Object>> currentYearBhubStats = filteredTransaction.stream()
                    .filter(t -> t.getBhubName() != null)
                    .collect(Collectors.groupingBy(
                            Transaction::getBhubName,
                            Collectors.collectingAndThen(Collectors.toList(), list -> {

                                long transactionCount = list.size();

                                BigDecimal totalAmount = list.stream()
                                        .map(Transaction::getInitialAmount)
                                        .filter(Objects::nonNull)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                Map<String, Object> stats = new HashMap<>();
                                stats.put("transactionCount", transactionCount);
                                stats.put("totalAmount", totalAmount);

                                return stats;
                            })
                    ));


            // === Token counts ===
            long creditToken = filteredTransaction.stream()
                    .filter(m -> m.getTokenType().equalsIgnoreCase("credit-token"))
                    .count();

            long kct = filteredTransaction.stream()
                    .filter(m -> m.getTokenType().equalsIgnoreCase("kct"))
                    .count();

            long clearTamper = filteredTransaction.stream()
                    .filter(m -> m.getTokenType().equalsIgnoreCase("clear-tamper"))
                    .count();

            long clearCredit = filteredTransaction.stream()
                    .filter(m -> m.getTokenType().equalsIgnoreCase("clear-credit"))
                    .count();

            long kctClearTamper = filteredTransaction.stream()
                    .filter(m -> m.getTokenType().equalsIgnoreCase("kct-clear-tamper"))
                    .count();

            long compensation = filteredTransaction.stream()
                    .filter(m -> m.getTokenType().equalsIgnoreCase("compensation"))
                    .count();

            // === Token statuses ===
            long success = filteredTransaction.stream()
                    .filter(m -> m.getStatus().equalsIgnoreCase("Successful"))
                    .count();

            long pending = filteredTransaction.stream()
                    .filter(m -> m.getStatus().equalsIgnoreCase("Pending"))
                    .count();

            long fail = filteredTransaction.stream()
                    .filter(m -> m.getStatus().equalsIgnoreCase("Failed"))
                    .count();

            // === Card Totals (filtered by selected/current year) ===
            long transactionCount = filteredTransaction.size();

            BigDecimal transactionSum = filteredTransaction.stream()
                    .map(Transaction::getInitialAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//
            BigDecimal unitCostSum = filteredTransaction.stream()
                    .map(Transaction::getUnit)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

//
//            BigDecimal vatSum = filteredTransaction.stream()
//                    .map(Transaction::getVatAmount)
//                    .filter(Objects::nonNull)
//                    .reduce(BigDecimal.ZERO, BigDecimal::add);
////
//            BigDecimal totalProfit = filteredTransaction.stream()
//                    .filter(t -> "Successful".equalsIgnoreCase(t.getStatus()))
//                    .map(Transaction::getFinalAmount)
//                    .filter(Objects::nonNull)
//                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // === Compute previous year totals ===
            List<Transaction> previousYearTransactions = transactions.stream()
                    .filter(t -> t.getCreatedAt() != null)
                    .filter(t -> {
                        int yr = t.getCreatedAt().getYear();
                        return yr == previousYear;
                    })
//                    .filter(t -> {
//                        int yr = t.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).getYear();
//                        return yr == previousYear;
//                    })
                    .collect(Collectors.toList());

            long previousTransactionCount = previousYearTransactions.size();

            // === BHUB Stats (Previous Year) ===
            Map<String, Map<String, Object>> previousYearBhubStats = previousYearTransactions.stream()
                    .filter(t -> t.getBhubName() != null)
                    .collect(Collectors.groupingBy(
                            Transaction::getBhubName,
                            Collectors.collectingAndThen(Collectors.toList(), list -> {

                                long transactionBhubCount = list.size();

                                BigDecimal totalAmount = list.stream()
                                        .map(Transaction::getInitialAmount)
                                        .filter(Objects::nonNull)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                Map<String, Object> stats = new HashMap<>();
                                stats.put("transactionCount", transactionCount);
                                stats.put("totalAmount", totalAmount);

                                return stats;
                            })
                    ));


            BigDecimal previousTransactionSum = previousYearTransactions.stream()
                    .map(Transaction::getInitialAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//
            BigDecimal previousUnitCostSum = previousYearTransactions.stream()
                    .map(Transaction::getUnitCost)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//
            BigDecimal previousVatAmountSum = previousYearTransactions.stream()
                    .map(Transaction::getVatAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//
            BigDecimal previousTotalProfit = previousYearTransactions.stream()
                    .filter(t -> "Successful".equalsIgnoreCase(t.getStatus()))
                    .map(Transaction::getFinalAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // === Percentages ===
            double creditTokenPercent = (creditToken * 100.0) / total;
            double kctPercent = (kct * 100.0) / total;
            double clearTamperPercent = (clearTamper * 100.0) / total;
            double clearCreditPercent = (clearCredit * 100.0) / total;
            double kctClearTamperPercent = (kctClearTamper * 100.0) / total;
            double compensationPercent = (compensation * 100.0) / total;

            double successPercent = (success * 100.0) / total;
            double pendingPercent = (pending * 100.0) / total;
            double failPercent = (fail * 100.0) / total;

            // === Group transactions by year and month (for charts) ===
            Map<Integer, Map<String, Map<String, BigDecimal>>> transactionByYearAndMonth =
                    transactions.stream()
                            .filter(t -> t.getCreatedAt() != null)
                            .collect(Collectors.groupingBy(
                                    t -> t.getCreatedAt().getYear(),
                                    Collectors.groupingBy(
                                            t -> t.getCreatedAt()
                                                    .getMonth()
                                                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                                            Collectors.collectingAndThen(
                                                    Collectors.toList(),
                                                    list -> {

                                                        BigDecimal amountSum = list.stream()
                                                                .map(Transaction::getInitialAmount)
                                                                .filter(Objects::nonNull)
                                                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                                                        BigDecimal costUnitSum = list.stream()
                                                                .map(tr -> {
                                                                    BigDecimal unitCost = tr.getUnitCost();
                                                                    BigDecimal unit = tr.getUnit();

                                                                    if (unitCost != null && unit != null) {
                                                                        return unitCost.multiply(unit);
                                                                    }

                                                                    return BigDecimal.ZERO;
                                                                })
                                                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                                                        BigDecimal vatAmountSum = list.stream()
                                                                .map(Transaction::getVatAmount)
                                                                .filter(Objects::nonNull)
                                                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                                                        Map<String, BigDecimal> sums = new HashMap<>();
                                                        sums.put("amountSum", amountSum);
                                                        sums.put("costUnitSum", costUnitSum);
                                                        sums.put("vatAmountSum", vatAmountSum);

                                                        return sums;
                                                    }
                                            )
                                    )
                            ));

//            // === Group transactions by year and month (for charts) ===
//            Map<Integer, Map<String, Map<String, BigDecimal>>> transactionByYearAndMonth = transactions.stream()
//                    .filter(m -> m.getCreatedAt() != null)
//                    .collect(
//                            Collectors.groupingBy(
//                            m -> m.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).getYear(),
//                            Collectors.groupingBy(
//                                    m -> m.getCreatedAt().toInstant().atZone(ZoneId.systemDefault())
//                                            .getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
//                                    Collectors.collectingAndThen(Collectors.toList(), list -> {
//                                        BigDecimal amountSum = list.stream()
//                                                .map(Transaction::getInitialAmount)
//                                                .filter(Objects::nonNull)
//                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
////                                        BigDecimal costUnitSum = list.stream()
////                                                .map(Transaction::getUnitCost)
////                                                .filter(Objects::nonNull)
////                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
////
////                                        BigDecimal unitSum = list.stream()
////                                                .map(Transaction::getUnit)
////                                                .filter(Objects::nonNull)
////                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//                                        BigDecimal costUnitSum = list.stream()
//                                                .map(t -> {
//                                                    BigDecimal uc = t.getUnitCost();
//                                                    BigDecimal u = t.getUnit();
//                                                    if (uc != null && u != null) {
//                                                        return uc.multiply(u);
//                                                    }
//                                                    return BigDecimal.ZERO;
//                                                })
//                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//                                        BigDecimal vatAmountSum = list.stream()
//                                                .map(Transaction::getVatAmount)
//                                                .filter(Objects::nonNull)
//                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//                                        Map<String, BigDecimal> sums = new HashMap<>();
//                                        sums.put("amountSum", amountSum);
//                                        sums.put("costUnitSum", costUnitSum);
////                                        sums.put("costUnitSum", costUnitSum.multiply(unitSum));
//                                        sums.put("vatAmountSum", vatAmountSum);
//                                        return sums;
//                                    })
//                            )
//                    ));


            // === Find Top BHUB for Current Year ===
            Map.Entry<String, Map<String, Object>> topCurrentBhubEntry =
                    currentYearBhubStats.entrySet().stream()
                            .max(Comparator.comparingLong(e ->
                                    (Long) e.getValue().get("transactionCount")))
                            .orElse(null);


            // === Build Final BHUB Response ===
            Map<String, Object> topBhub;

            if (topCurrentBhubEntry != null) {

                String bhubName = topCurrentBhubEntry.getKey();
                Map<String, Object> currentStats = topCurrentBhubEntry.getValue();

                Map<String, Object> previousStats = previousYearBhubStats.getOrDefault(
                        bhubName,
                        Map.of(
                                "transactionCount", 0L,
                                "totalAmount", BigDecimal.ZERO
                        )
                );

                topBhub = new HashMap<>();
                topBhub.put("bhubName", bhubName);
                topBhub.put("transactionCount", currentStats.get("transactionCount"));
                topBhub.put("previousTransactionCount", previousStats.get("transactionCount"));
                topBhub.put("totalAmount", currentStats.get("totalAmount"));
                topBhub.put("previousTotalAmount", previousStats.get("totalAmount"));

            } else {
                topBhub = new HashMap<>();
                topBhub.put("bhubName", "N/A");
                topBhub.put("transactionCount", 0L);
                topBhub.put("previousTransactionCount", 0L);
                topBhub.put("totalAmount", BigDecimal.ZERO);
                topBhub.put("previousTotalAmount", BigDecimal.ZERO);
            }

            List<Map<String, Object>> transactionOverMonths = new ArrayList<>();
            transactionByYearAndMonth.forEach((yr, monthMap) -> {
                monthMap.forEach((mn, sums) -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("year", yr);
                    data.put("month", mn);
                    data.put("transactionSum", sums.get("amountSum"));
                    data.put("unitCostSum", sums.get("costUnitSum"));
                    data.put("vatAmountSum", sums.get("vatAmountSum"));
                    transactionOverMonths.add(data);
                });
            });

            transactionOverMonths.sort(Comparator
                    .comparing((Map<String, Object> e) -> (Integer) e.get("year"))
                    .thenComparing(e -> Month.valueOf(e.get("month").toString().toUpperCase())));

            // === Build response objects ===
            Map<String, Object> percentData = Map.of(
                    "creditToken", String.format("%.2f", creditTokenPercent),
                    "kctToken", String.format("%.2f", kctPercent),
                    "clearTamperToken", String.format("%.2f", clearTamperPercent),
                    "clearCreditToken", String.format("%.2f", clearCreditPercent),
                    "kctClearTamperToken", String.format("%.2f", kctClearTamperPercent),
                    "compensationToken", String.format("%.2f", compensationPercent)
            );

            Map<String, Object> cardData = Map.of(
                    "transactionSum", transactionSum,
                    "previousTransactionSum", previousTransactionSum,
                    "transactionCount", transactionCount,
                    "previousTransactionCount", previousTransactionCount,
                    "unitCostSum", unitCostSum,
                    "previousUnitCostSum", previousUnitCostSum,
                    "topBhub", topBhub
            );

            Map<String, Object> transactionStatus = Map.of(
                    "success", successPercent,
                    "pending", pendingPercent,
                    "failed", failPercent
            );

            Map<String, Object> response = new HashMap<>();
            response.put("cardData", cardData);
            response.put("tokenDistribution", percentData);
            response.put("transactionStatus", transactionStatus);
            response.put("transactionOverMonths", transactionOverMonths);

            return ResponseMap.response(status.getSuccessCode(), status.getDesc(), response);

        } catch (Exception exception) {
            log.error("Error occurred while fetching vending dashboard: {}", exception.getMessage(), exception);
            genericHandler.logIncidentReport("fetching vending dashboard failed",orgId);
            genericHandler.logAndSaveException(exception, "fetch vending dashboard");
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Map<String, Object> billingDashboard() {
        return Map.of();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> hesDashboard() {
        UUID orgId = null;

        try {
            UserModel user = handleUserValidation();
            orgId = user.getOrgId();
            UUID nodeId = user.getNodeInfo().getNodeId();
            String nodeType = user.getNodeInfo().getType();

            boolean isRoot = "Root".equalsIgnoreCase(nodeType);


            // METER SUMMARY
            int total;
            int online;
            if (isRoot) {
                total = dashboardMapper.countAllByOrgId(user.getOrgId());
                online = dashboardMapper.getActiveMeterCountByOrgId(user.getOrgId(), "ONLINE");
            } else {
                total = dashboardMapper.countAllByNodeId(user.getOrgId(), nodeId);
                online = dashboardMapper.getActiveMeterCountByNodeId(user.getOrgId(), nodeId, "ONLINE");
            }
            int offline = Math.max(total - online, 0);

            DashboardSummaryResponse.MeterSummary meterSummary =
                    new DashboardSummaryResponse.MeterSummary(total, online, offline);

            // COMMUNICATION LOGS (last 24 hours)
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime fromTime = now.minusHours(24);

            List<MeterConnEvent> recentEvents;
            if (isRoot) {
                recentEvents = dashboardMapper.findRecentEventsByOrgId(user.getOrgId(), fromTime);
            } else {
                recentEvents = dashboardMapper.findRecentEventsByNodeId(user.getOrgId(), nodeId, fromTime);
            }

            List<DashboardSummaryResponse.CommunicationLogPoint> communicationLogs = new ArrayList<>();
            for (int i = 4; i <= 24; i += 4) {

                LocalDateTime start = now.minusHours(i);
                LocalDateTime end = now.minusHours(i - 4);

                long count = recentEvents.stream()
                        .filter(e -> e.getOnlineTime() != null &&
                                (e.getOnlineTime().isAfter(start) && e.getOnlineTime().isBefore(end)))
                        .count();

                communicationLogs.add(new DashboardSummaryResponse.CommunicationLogPoint(i + " hrs", (int) count));
            }

            // COMMUNICATION REPORT
            List<MeterConnEvent> commReport;
            if (isRoot) {
                commReport = dashboardMapper.getCommReport(user.getOrgId());
            } else {
                commReport = dashboardMapper.getCommReportByNodeId(user.getOrgId(), nodeId);
            }

            List<DashboardSummaryResponse.CommunicationReportRow> communicationReport =
                    commReport.stream()
                            .map(e -> new DashboardSummaryResponse.CommunicationReportRow(
                                    e.getMeterNo(),
                                    e.getMeter() != null && e.getMeter().getSmartMeterInfo() != null 
                                        ? e.getMeter().getSmartMeterInfo().getMeterModel() : null,
                                    e.getConnectionType(),
                                    e.getUpdatedAt()
                            ))
                            .toList();

            // COMMUNICATION SUMMARY
            List<MeterLastCommunication> meterLastCommunications;
            if (isRoot) {
                meterLastCommunications = dashboardMapper.getCommSummary(user.getOrgId());
            } else {
                meterLastCommunications = dashboardMapper.getCommSummaryByNodeId(user.getOrgId(), nodeId);
            }

            List<DashboardSummaryResponse.CommunicationSummaryPoint> communicationSummary = new ArrayList<>();
            communicationSummary.add(createSummaryPoint("24 hrs", "Last 24 Hours", now, 1, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("48 hrs", "Last 2 Days", now, 2, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("1 wk", "Last 7 Days", now, 7, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("2 wk", "Last 14 Days", now, 14, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("1 mon", "Last 30 Days", now, 30, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("2 mon", "Last 60 Days", now, 60, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("6 mon", "Last 180 Days", now, 180, meterLastCommunications));
            communicationSummary.add(createSummaryPoint("12 mon", "Last 1 Year", now, 365, meterLastCommunications));

            // COMMUNICATION EVENTS
            List<Event> eventReport;
            if (isRoot) {
                eventReport = dashboardMapper.getEventsReport(user.getOrgId());
            } else {
                eventReport = dashboardMapper.getEventsReportByNodeId(user.getOrgId(), nodeId);
            }

            List<DashboardSummaryResponse.EventLogs> eventsReport =
                    eventReport.stream()
                            .map(e -> new DashboardSummaryResponse.EventLogs(
                                    e.getMeterNumber(),
                                    e.getMeterModel(),
                                    e.getEventTypeId(),
                                    e.getEventCode(),
                                    e.getEventTime(),
                                    e.getCurrentThreshold(),
                                    e.getEventName(),
                                    e.getCreatedAt(),
                                    e.getEventType(),
                                    e.getEvent(),
                                    e.getCriticalLevel()
                            ))
                            .toList();

            // FINAL RESPONSE
            DashboardSummaryResponse resp = new DashboardSummaryResponse(
                    meterSummary,
                    communicationLogs,
                    eventsReport,
                    communicationReport,
                    communicationSummary
            );

            return ResponseMap.response(status.getSuccessCode(), status.getDesc(), resp);

} catch (Exception exception) {
            genericHandler.logIncidentReport("fetching hes dashboard service failed", orgId);
            genericHandler.logAndSaveException(exception, "fetching hes dashboard");
            throw exception;
        }
    }

    @Transactional
    @Override
    public Map<String, Object> getBands() {
        UUID orgId = null;
        try {
            UserModel user = handleUserValidation();
            orgId = user.getOrgId();

            List<Band> bandName = dashboardMapper.getBands(user.getOrgId());

            return ResponseMap.response(status.getSuccessCode(), status.getDesc(), bandName);
        } catch (Exception exception) {
            genericHandler.logIncidentReport("fetching band dashboard service failed", orgId);
            genericHandler.logAndSaveException(exception, "fetching band hes dashboard");
            throw exception;
        }

    }


    private DashboardSummaryResponse.CommunicationSummaryPoint createSummaryPoint(
            String timeRange, String label, LocalDateTime now, int daysBack, List<MeterLastCommunication> meterLastCommunications) {
        LocalDateTime cutoff = now.minusDays(daysBack);
        long count = meterLastCommunications.stream()
                .filter(m -> m.getLastOnline() != null && m.getLastOnline().isAfter(cutoff))
                .count();
        return new DashboardSummaryResponse.CommunicationSummaryPoint(timeRange, label, count);
    }
}
