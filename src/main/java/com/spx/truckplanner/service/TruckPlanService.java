package com.spx.truckplanner.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.spx.truckplanner.model.HubData;
import com.spx.truckplanner.model.RoutePlan;
import com.spx.truckplanner.model.TruckPlanResult;

@Service
public class TruckPlanService {

    private static final Map<String, VehicleConfig> VEHICLE_CONFIG = Map.of(
            "1T9", new VehicleConfig(1800, 302362, 3736),
            "5T", new VehicleConfig(4000, 387195, 6792)
    );
    private static final double PENALTY_RATE = 0.5;
    private static final int MAX_HUBS_PER_ROUTE = 3;
    private static final Map<String, SocPoint> SOC_DATA = Map.of(
            "SOC_A", new SocPoint(21.073911, 105.977851),
            "SOC_B", new SocPoint(21.033185, 105.921531)
    );

    public TruckPlanResult planFromExcel(InputStream inputStream) throws IOException {
        List<HubData> hubs = readHubData(inputStream);
        TruckPlanResult result = new TruckPlanResult();
        result.setTotalHubs(hubs.size());
        result.setTotalFirstMiles(hubs.stream().mapToInt(HubData::getFirstMiles).sum());
        result.setTotalLastMiles(hubs.stream().mapToInt(HubData::getLastMiles).sum());
        result.setSocCounts(groupCountBy(hubs, HubData::getSoc));
        result.setProvinceCounts(groupCountBy(hubs, HubData::getProvince));
        result.setProvinceVolumes(calculateProvinceVolumes(hubs));

        List<RoutePlan> allRoutes = new ArrayList<>();
        int rem1T9 = 50;
        int rem5T = 30;

        for (String province : result.getProvinceVolumes().keySet()) {
            List<HubData> provinceHubs = hubs.stream()
                    .filter(h -> Objects.equals(h.getProvince(), province))
                    .sorted(Comparator.comparingInt(HubData::getRemainingVolume).reversed())
                    .collect(Collectors.toList());

            int routeIdx = 1;
            while (!provinceHubs.isEmpty() && (rem1T9 > 0 || rem5T > 0)) {
                Optional<BestRoute> best = findBestCombination(provinceHubs, provinceHubs.get(0).getSoc(), rem1T9, rem5T);
                if (best.isEmpty()) {
                    break;
                }
                BestRoute chosen = best.get();

                if (chosen.vehicle.equals("1T9")) {
                    rem1T9--;
                } else {
                    rem5T--;
                }

                RoutePlan routePlan = new RoutePlan();
                routePlan.setRouteName(province.substring(0, Math.min(3, province.length())).toUpperCase() + "_R" + routeIdx);
                routePlan.setRoutePath(buildRoutePath(chosen));
                routePlan.setProvince(province);
                routePlan.setSoc(chosen.socId);
                routePlan.setVehicle(chosen.vehicle);
                routePlan.setFirstMiles(chosen.totalFm);
                routePlan.setLastMiles(chosen.totalLm);
                routePlan.setDistance(chosen.distance);
                routePlan.setBaseCost(chosen.baseCost);
                routePlan.setPenalty(chosen.penalty);
                routePlan.setTotalCost(chosen.totalCost);
                allRoutes.add(routePlan);

                for (Integer index : chosen.hubIndices.stream().sorted((a, b) -> Integer.compare(b, a)).collect(Collectors.toList())) {
                    HubData hub = provinceHubs.get(index);
                    int fmTake = chosen.hubAllocations.get(hub.getHubId()).getFmTake();
                    int lmTake = chosen.hubAllocations.get(hub.getHubId()).getLmTake();
                    hub.setFmRem(Math.max(0, hub.getFmRem() - fmTake));
                    hub.setLmRem(Math.max(0, hub.getLmRem() - lmTake));
                    if (hub.getFmRem() == 0 && hub.getLmRem() == 0) {
                        provinceHubs.remove((int) index);
                    }
                }
                routeIdx++;
            }
        }

        result.setRoutes(allRoutes);
        result.setUsed1T9(50 - rem1T9);
        result.setUsed5T(30 - rem5T);
        result.setTotalDistance(allRoutes.stream().mapToDouble(RoutePlan::getDistance).sum());
        result.setTotalBaseCost(allRoutes.stream().mapToDouble(RoutePlan::getBaseCost).sum());
        result.setTotalPenalty(allRoutes.stream().mapToDouble(RoutePlan::getPenalty).sum());
        result.setTotalCost(allRoutes.stream().mapToDouble(RoutePlan::getTotalCost).sum());
        return result;
    }

    public byte[] createExcel(TruckPlanResult result) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            XSSFSheet detailSheet = workbook.createSheet("Truck_Plan_Detail");
            org.apache.poi.ss.usermodel.Row headerRow = detailSheet.createRow(0);
            String[] headers = {"Tuyến", "Lộ trình", "Tỉnh", "SOC", "Loại xe", "First Mile", "Last Mile", "Quãng đường (km)", "Base Cost (VND)", "Penalty (VND)", "Chi phí thực tế (VND)"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            int rowIndex = 1;
            for (RoutePlan route : result.getRoutes()) {
                org.apache.poi.ss.usermodel.Row row = detailSheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(route.getRouteName());
                row.createCell(1).setCellValue(route.getRoutePath());
                row.createCell(2).setCellValue(route.getProvince());
                row.createCell(3).setCellValue(route.getSoc());
                row.createCell(4).setCellValue(route.getVehicle());
                row.createCell(5).setCellValue(route.getFirstMiles());
                row.createCell(6).setCellValue(route.getLastMiles());
                row.createCell(7).setCellValue(route.getDistance());
                row.createCell(8).setCellValue(route.getBaseCost());
                row.createCell(9).setCellValue(route.getPenalty());
                row.createCell(10).setCellValue(route.getTotalCost());
            }

            XSSFSheet summarySheet = workbook.createSheet("Total_KPI_Summary");
            summarySheet.createRow(0).createCell(0).setCellValue("Chỉ tiêu KPI hệ thống quản trị");
            summarySheet.getRow(0).createCell(1).setCellValue("Kết quả tối ưu hóa từ Thuật toán");
            String[][] summary = {
                    {"Tổng số chuyến xe được thiết lập", String.valueOf(result.getRoutes().size())},
                    {"Số lượng xe tải 5T đã huy động", String.valueOf(result.getUsed5T())},
                    {"Số lượng xe tải 1T9 đã huy động", String.valueOf(result.getUsed1T9())},
                    {"Tổng quãng đường Linehaul vận hành (km)", String.format("%.2f", result.getTotalDistance())},
                    {"Tổng chi phí vận hành sau giảm trừ Penalty", String.format("%.0f VND", result.getTotalCost())}
            };
            for (int i = 0; i < summary.length; i++) {
                org.apache.poi.ss.usermodel.Row row = summarySheet.createRow(i + 1);
                row.createCell(0).setCellValue(summary[i][0]);
                row.createCell(1).setCellValue(summary[i][1]);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private List<HubData> readHubData(InputStream inputStream) throws IOException {
        List<HubData> hubs = new ArrayList<>();
        try (XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                Cell cell = row.getCell(0);
                if (cell == null) {
                    continue;
                }
                String value = cell.toString().trim();
                if (containsPrefix(value) && !value.toLowerCase().contains("split")) {
                    String hubId = value.replace(" ", "");
                    int firstMiles = getIntCellValue(row.getCell(1));
                    int lastMiles = getIntCellValue(row.getCell(2));
                    String province = Optional.ofNullable(row.getCell(3)).map(Cell::toString).map(String::trim).orElse("");
                    String latlon = Optional.ofNullable(row.getCell(4)).map(Cell::toString).map(String::trim).orElse("");
                    double[] coords = parseLatLon(latlon);
                    hubs.add(new HubData(hubId, province, getSoc(province), firstMiles, lastMiles, coords[0], coords[1]));
                }
            }
        }
        return hubs;
    }

    private int getIntCellValue(Cell cell) {
        if (cell == null) {
            return 0;
        }
        try {
            return (int) Double.parseDouble(cell.toString().replaceAll(",", ""));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private boolean containsPrefix(String input) {
        String upper = input.toUpperCase();
        return upper.contains("BNH") || upper.contains("HDG") || upper.contains("HPG") || upper.contains("HYN");
    }

    private String getSoc(String province) {
        String normalized = province.trim();
        if (normalized.equalsIgnoreCase("Hải Phòng") || normalized.equalsIgnoreCase("Hưng Yên")
                || normalized.equalsIgnoreCase("Hai Phong") || normalized.equalsIgnoreCase("Hung Yen")) {
            return "SOC_A";
        }
        return "SOC_B";
    }

    private double[] parseLatLon(String latlon) {
        if (latlon == null || !latlon.contains(",")) {
            return new double[]{0.0, 0.0};
        }
        String[] parts = latlon.split(",");
        try {
            return new double[]{Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim())};
        } catch (Exception ex) {
            return new double[]{0.0, 0.0};
        }
    }

    private Map<String, Integer> groupCountBy(List<HubData> hubs, java.util.function.Function<HubData, String> mapper) {
        Map<String, Integer> result = new LinkedHashMap<>();
        hubs.stream().map(mapper).forEach(key -> result.merge(key, 1, Integer::sum));
        return result;
    }

    private Map<String, Long> calculateProvinceVolumes(List<HubData> hubs) {
        Map<String, Long> volume = new HashMap<>();
        for (HubData hub : hubs) {
            volume.merge(hub.getProvince(), (long) hub.getFirstMiles() + hub.getLastMiles(), Long::sum);
        }
        return volume.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }

    private Optional<BestRoute> findBestCombination(List<HubData> availableHubs, String socId, int rem1T9, int rem5T) {
        BestRoute bestResult = null;
        double bestScore = Double.MAX_VALUE;
        int n = availableHubs.size();

        for (int k = 1; k <= Math.min(MAX_HUBS_PER_ROUTE, n); k++) {
            List<int[]> combos = combinations(n, k);
            for (int[] combo : combos) {
                List<HubData> selected = new ArrayList<>();
                for (int index : combo) {
                    selected.add(availableHubs.get(index));
                }
                for (String vType : VEHICLE_CONFIG.keySet()) {
                    if ((vType.equals("1T9") && rem1T9 <= 0) || (vType.equals("5T") && rem5T <= 0)) {
                        continue;
                    }
                    List<List<HubData>> orders = permutations(selected);
                    for (List<HubData> order : orders) {
                        RouteAllocation allocation = allocateRouteVolumes(order, VEHICLE_CONFIG.get(vType).capacity);
                        if (allocation.totalFm == 0 && allocation.totalLm == 0) {
                            continue;
                        }
                        CostMetrics costMetrics = calculateRouteCost(allocation, vType, socId, order);
                        double avgUtil = (allocation.totalFm + allocation.totalLm) / (2.0 * VEHICLE_CONFIG.get(vType).capacity);
                        double score = costMetrics.totalCost / (allocation.totalFm + allocation.totalLm) / (avgUtil + 0.1);
                        if (vType.equals("1T9") && rem5T < 5) {
                            score *= 0.7;
                        }
                        if (score < bestScore) {
                            bestScore = score;
                            bestResult = new BestRoute();
                            bestResult.vehicle = vType;
                            bestResult.socId = socId;
                            bestResult.hubIndices = toIndices(combo);
                            bestResult.hubOrder = order.stream().map(HubData::getHubId).collect(Collectors.toList());
                            bestResult.distance = costMetrics.distance;
                            bestResult.baseCost = costMetrics.baseCost;
                            bestResult.penalty = costMetrics.penalty;
                            bestResult.totalCost = costMetrics.totalCost;
                            bestResult.totalFm = allocation.totalFm;
                            bestResult.totalLm = allocation.totalLm;
                            bestResult.hubAllocations = allocation.allocations;
                        }
                    }
                }
            }
        }
        return Optional.ofNullable(bestResult);
    }

    private String buildRoutePath(BestRoute route) {
        StringBuilder builder = new StringBuilder(route.socId);
        for (String hubId : route.hubOrder) {
            builder.append(" -> ").append(hubId);
        }
        builder.append(" -> ").append(route.socId);
        return builder.toString();
    }

    private RouteAllocation allocateRouteVolumes(List<HubData> orderedHubs, int capacity) {
        int fmLeft = capacity;
        int lmLeft = capacity;
        Map<String, Allocation> allocations = new HashMap<>();
        int totalFm = 0;
        int totalLm = 0;
        for (HubData hub : orderedHubs) {
            int fmTake = Math.min(hub.getFmRem(), fmLeft);
            int lmTake = Math.min(hub.getLmRem(), lmLeft);
            fmLeft -= fmTake;
            lmLeft -= lmTake;
            allocations.put(hub.getHubId(), new Allocation(fmTake, lmTake));
            totalFm += fmTake;
            totalLm += lmTake;
            if (fmLeft == 0 && lmLeft == 0) {
                break;
            }
        }
        return new RouteAllocation(totalFm, totalLm, allocations);
    }

    private CostMetrics calculateRouteCost(RouteAllocation allocation, String vehicleType, String socId, List<HubData> hubs) {
        VehicleConfig config = VEHICLE_CONFIG.get(vehicleType);
        double distance = 0.0;
        SocPoint soc = SOC_DATA.get(socId);
        distance += haversine(soc.lat, soc.lon, hubs.get(0).getLat(), hubs.get(0).getLon());
        for (int i = 0; i < hubs.size() - 1; i++) {
            distance += haversine(hubs.get(i).getLat(), hubs.get(i).getLon(), hubs.get(i + 1).getLat(), hubs.get(i + 1).getLon());
        }
        distance += haversine(hubs.get(hubs.size() - 1).getLat(), hubs.get(hubs.size() - 1).getLon(), soc.lat, soc.lon);

        int totalFm = allocation.totalFm;
        int totalLm = allocation.totalLm;
        double penalty = 0.0;
        if (totalLm == 0) {
            penalty += haversine(soc.lat, soc.lon, hubs.get(0).getLat(), hubs.get(0).getLon()) * config.varCost * PENALTY_RATE;
        }
        if (totalFm == 0) {
            penalty += haversine(hubs.get(hubs.size() - 1).getLat(), hubs.get(hubs.size() - 1).getLon(), soc.lat, soc.lon) * config.varCost * PENALTY_RATE;
        }
        double baseCost = config.fixedCost + distance * config.varCost;
        return new CostMetrics(distance, baseCost, penalty, baseCost - penalty);
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private List<int[]> combinations(int n, int k) {
        List<int[]> result = new ArrayList<>();
        generateCombinations(0, k, new int[k], 0, n, result);
        return result;
    }

    private void generateCombinations(int start, int k, int[] current, int index, int n, List<int[]> result) {
        if (index == k) {
            result.add(current.clone());
            return;
        }
        for (int i = start; i <= n - (k - index); i++) {
            current[index] = i;
            generateCombinations(i + 1, k, current, index + 1, n, result);
        }
    }

    private List<List<HubData>> permutations(List<HubData> source) {
        List<List<HubData>> result = new ArrayList<>();
        permute(new ArrayList<>(source), 0, result);
        return result;
    }

    private void permute(List<HubData> list, int index, List<List<HubData>> result) {
        if (index == list.size()) {
            result.add(new ArrayList<>(list));
            return;
        }
        for (int i = index; i < list.size(); i++) {
            java.util.Collections.swap(list, index, i);
            permute(list, index + 1, result);
            java.util.Collections.swap(list, index, i);
        }
    }

    private List<Integer> toIndices(int[] combo) {
        List<Integer> list = new ArrayList<>();
        for (int value : combo) {
            list.add(value);
        }
        return list;
    }

    private static class VehicleConfig {
        int capacity;
        int fixedCost;
        int varCost;

        VehicleConfig(int capacity, int fixedCost, int varCost) {
            this.capacity = capacity;
            this.fixedCost = fixedCost;
            this.varCost = varCost;
        }
    }

    private static class SocPoint {
        double lat;
        double lon;

        SocPoint(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }
    }

    private static class Allocation {
        int fmTake;
        int lmTake;

        Allocation(int fmTake, int lmTake) {
            this.fmTake = fmTake;
            this.lmTake = lmTake;
        }

        public int getFmTake() {
            return fmTake;
        }

        public int getLmTake() {
            return lmTake;
        }
    }

    private static class RouteAllocation {
        int totalFm;
        int totalLm;
        Map<String, Allocation> allocations;

        RouteAllocation(int totalFm, int totalLm, Map<String, Allocation> allocations) {
            this.totalFm = totalFm;
            this.totalLm = totalLm;
            this.allocations = allocations;
        }
    }

    private static class CostMetrics {
        double distance;
        double baseCost;
        double penalty;
        double totalCost;

        CostMetrics(double distance, double baseCost, double penalty, double totalCost) {
            this.distance = distance;
            this.baseCost = baseCost;
            this.penalty = penalty;
            this.totalCost = totalCost;
        }
    }

    private static class BestRoute {
        String vehicle;
        String socId;
        List<Integer> hubIndices;
        List<String> hubOrder;
        double distance;
        double baseCost;
        double penalty;
        double totalCost;
        int totalFm;
        int totalLm;
        Map<String, Allocation> hubAllocations;
    }
}
