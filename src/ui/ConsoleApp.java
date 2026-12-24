package ui;

import benchmark.DsBenchmark;
import model.CustomerType;
import model.QueueTicket;
import model.TransactionType;
import simulation.BankSimulationEngine;
import simulation.CsvDataLoader;
import simulation.CustomerGenerator;
import simulation.SimulationStats;
import simulation.TellerOptimizer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Giao diện Console chính của chương trình Mô phỏng hàng đợi giao dịch ngân hàng.
 */
public class ConsoleApp {
    private static final int DEFAULT_OPEN_MINUTE = 0;         // Giờ mở cửa mặc định (08:00)
    private static final int DEFAULT_CLOSING_MINUTE = 480;    // Giờ đóng cửa mặc định (16:00)
    private static final double DEFAULT_PRIORITY_RATIO = 0.25; // Tỉ lệ khách ưu tiên mặc định
    private static final double DEFAULT_MAX_AVG_WAIT = 10.0;  // Ngưỡng chờ trung bình mặc định (phút)

    private final Scanner scanner;              // Đối tượng đọc dữ liệu nhập từ bàn phím của người dùng
    private List<QueueTicket> currentTickets;   // Danh sách vé khách hàng hiện đang nạp trong phiên làm việc
    private final CustomerGenerator generator;  // Bộ sinh dữ liệu khách hàng ngẫu nhiên theo ngày
    private final BankSimulationEngine engine;  // Bộ máy chạy mô phỏng hàng đợi ngân hàng
    private final TellerOptimizer optimizer;    // Bộ tìm số quầy giao dịch tối ưu và so sánh các mức số quầy

    public ConsoleApp() {
        this.scanner = new Scanner(System.in);
        this.currentTickets = new ArrayList<>();
        this.generator = new CustomerGenerator(0, 480, 0.25);
        this.engine = new BankSimulationEngine();
        this.optimizer = new TellerOptimizer(this.engine);
    }

    public static void main(String[] args) {
        new ConsoleApp().start();
    }

    public void start() {
        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":
                    handleGenerateData();
                    break;
                case "2":
                    handleLoadCsv();
                    break;
                case "3":
                    handleRunSimulation();
                    break;
                case "4":
                    handleFindMinTellers();
                    break;
                case "5":
                    handleRunBenchmark();
                    break;
                case "0":
                    System.out.println("Da thoat chuong trinh.");
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== MO PHONG HANG DOI GIAO DICH NGAN HANG ===");
        System.out.println("1. Sinh du lieu ngay lam viec ngau nhien");
        System.out.println("2. Doc du lieu khach hang tu file CSV");
        System.out.println("3. Chay mo phong voi so quay k tuy chon");
        System.out.println("4. Tim so quay it nhat (cho TB < 10 phut)");
        System.out.println("5. Chay benchmark do thuc nghiem CTDL");
        System.out.println("0. Thoat");
        System.out.print("Lua chon: ");
    }

    private void handleGenerateData() {
        int totalCustomers = readPositiveInt("Nhap so luong khach hang trong ngay: ");
        long defaultSeed = System.currentTimeMillis();
        long seed = readLongWithDefault("Nhap seed (Enter de dung ngau nhien): ", defaultSeed);

        double priorityRatio;
        while (true) {
            priorityRatio = readDoubleWithDefault(
                    "Nhap ti le khach uu tien [0.0 - 1.0] (Enter de dung 0.25): ",
                    DEFAULT_PRIORITY_RATIO);
            if (priorityRatio >= 0.0 && priorityRatio <= 1.0) {
                break;
            }
            System.out.println("Ti le uu tien phai nam trong khoang [0.0, 1.0].");
        }

        CustomerGenerator activeGenerator = (Double.compare(priorityRatio, DEFAULT_PRIORITY_RATIO) == 0)
                ? this.generator
                : new CustomerGenerator(DEFAULT_OPEN_MINUTE, DEFAULT_CLOSING_MINUTE, priorityRatio);

        try {
            List<QueueTicket> generated = activeGenerator.generateDay(totalCustomers, seed);
            if (generated == null) {
                generated = new ArrayList<>();
            }
            this.currentTickets = generated;
            System.out.printf("Da sinh %d khach hang (seed=%d, ti le uu tien=%.2f).%n",
                    currentTickets.size(), seed, priorityRatio);
            if (currentTickets.isEmpty()) {
                System.out.println("Luu y: Danh sach khach hang dang rong (kiem tra CustomerGenerator.generateDay).");
                return;
            }
            printTicketBreakdownAndWarnings(currentTickets);
        } catch (UnsupportedOperationException | IllegalArgumentException e) {
            System.out.println("Khong the sinh du lieu: " + e.getMessage());
            return;
        }

        System.out.print("Ban co muon luu du lieu ra file CSV khong? (y/n): ");
        String saveChoice = scanner.nextLine().trim().toLowerCase();
        if (saveChoice.equals("y") || saveChoice.equals("yes")) {
            System.out.print("Nhap duong dan file CSV muon luu (vd: data/generated_day.csv): ");
            String filePath = scanner.nextLine().trim();
            try {
                CsvDataLoader.saveToCsv(currentTickets, filePath);
                System.out.println("Da luu du lieu thanh cong vao file: " + filePath);
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("Loi khi luu file CSV: " + e.getMessage());
            }
        }
    }

    private void handleLoadCsv() {
        System.out.print("Nhap duong dan file CSV (vd: data/mixed_100.csv): ");
        String filePath = scanner.nextLine().trim();
        if (filePath.isEmpty()) {
            System.out.println("Duong dan file CSV khong duoc de trong.");
            return;
        }

        try {
            List<QueueTicket> loaded = CsvDataLoader.loadFromCsv(filePath);
            this.currentTickets = loaded;
            System.out.printf("Da doc thanh cong %d khach hang tu file: %s%n",
                    loaded.size(), filePath);
            if (loaded.isEmpty()) {
                System.out.println("Canh bao: File CSV khong co ban ghi khach hang nao.");
            } else {
                printTicketBreakdownAndWarnings(loaded);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Khong the doc file CSV: " + e.getMessage());
        }
    }

    private void handleRunSimulation() {
        if (!hasLoadedTickets()) {
            return;
        }

        int numTellers = readPositiveInt("Nhap so quay giao dich k: ");
        try {
            SimulationStats stats = engine.run(currentTickets, numTellers, DEFAULT_CLOSING_MINUTE);
            System.out.println("\n--- KET QUA MO PHONG VOI " + numTellers + " QUAY ---");
            stats.printSummary();
            stats.printHourlyQueueTable();
        } catch (UnsupportedOperationException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Khong the chay mo phong: " + e.getMessage());
        }
    }

    private void handleFindMinTellers() {
        if (!hasLoadedTickets()) {
            return;
        }

        try {
            SimulationStats optimal = optimizer.findMinimumTellers(
                    currentTickets, DEFAULT_MAX_AVG_WAIT, DEFAULT_CLOSING_MINUTE);
            System.out.printf("%nSo quay toi thieu de cho TB < %.1f phut: %d quay (cho TB: %.2f phut)%n",
                    DEFAULT_MAX_AVG_WAIT, optimal.getNumTellers(), optimal.getAvgWaitTime());
            optimal.printSummary();

            int minK = 1;
            int maxK = Math.max(minK, Math.min(currentTickets.size(), Math.max(optimal.getNumTellers() + 2, 5)));
            List<SimulationStats> comparison = optimizer.compareTellerCounts(
                    currentTickets, minK, maxK, DEFAULT_CLOSING_MINUTE);

            System.out.println("\n=== BANG SO SANH CAC MUC SO QUAY ===");
            System.out.printf("%-6s | %-8s | %-10s | %-11s | %-11s | %-9s | %-12s | %-10s | %-8s%n",
                    "Quay", "Tong KH", "Cho TB", "Uu tien TB", "Thuong TB", "Cho Max", "Hieu suat TB", "Ket thuc", "Ghi chu");
            System.out.println("-------------------------------------------------------------------------------------------------------------");
            for (SimulationStats s : comparison) {
                String note = (s.getNumTellers() == optimal.getNumTellers()) ? "Toi uu" : "";
                System.out.printf("%-6d | %-8d | %-10.2f | %-11.2f | %-11.2f | %-9d | %-11.2f%% | %-10d | %-8s%n",
                        s.getNumTellers(),
                        s.getTotalServed(),
                        s.getAvgWaitTime(),
                        s.getAvgPriorityWaitTime(),
                        s.getAvgNormalWaitTime(),
                        s.getMaxWaitTime(),
                        calculateAverageUtilization(s.getTellerUtilization()),
                        s.getActualEndMinute(),
                        note);
            }
        } catch (UnsupportedOperationException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Khong the tim so quay toi uu: " + e.getMessage());
        }
    }

    private void handleRunBenchmark() {
        System.out.println("\n=== BENCHMARK DO THUC NGHIEM CTDL ===");
        try {
            DsBenchmark.runAll();
        } catch (RuntimeException e) {
            System.out.println("Khong the chay benchmark: " + e.getMessage());
        }
    }

    private boolean hasLoadedTickets() {
        if (currentTickets == null || currentTickets.isEmpty()) {
            System.out.println("Chua co du lieu khach hang. Vui long sinh du lieu (1) hoac doc tu file CSV (2) truoc.");
            return false;
        }
        return true;
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("Gia tri phai lon hon 0.");
            } catch (NumberFormatException e) {
                System.out.println("Gia tri khong hop le. Vui long nhap so nguyen duong.");
            }
        }
    }

    private long readLongWithDefault(String prompt, long defaultValue) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Gia tri khong hop le. Vui long nhap so nguyen.");
            }
        }
    }

    private double readDoubleWithDefault(String prompt, double defaultValue) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Gia tri khong hop le. Vui long nhap so thuc (vd: 0.25).");
            }
        }
    }

    private void printTicketBreakdownAndWarnings(List<QueueTicket> tickets) {
        int personalCount = 0;
        int vipCount = 0;
        int companyCount = 0;
        int priorityMismatchCount = 0;
        int durationOutOfRangeCount = 0;
        int invalidTimeCount = 0;
        int accountTypeMismatchCount = 0;

        for (QueueTicket ticket : tickets) {
            if (ticket == null) {
                continue;
            }
            CustomerType type = ticket.getCustomerType();
            if (type == CustomerType.PERSONAL) {
                personalCount++;
            } else if (type == CustomerType.VIP) {
                vipCount++;
            } else if (type == CustomerType.COMPANY) {
                companyCount++;
            }

            if (type != null && ticket.getPriorityLevel() != type.getDefaultPriorityLevel()) {
                priorityMismatchCount++;
            }
            if (ticket.getAccount() != null && type != null && ticket.getAccount().getCustomerType() != type) {
                accountTypeMismatchCount++;
            }
            if (ticket.getArrivalMinute() < 0 || ticket.getServiceDuration() <= 0) {
                invalidTimeCount++;
            } else {
                TransactionType txType = ticket.getTransactionType();
                if (txType != null
                        && (ticket.getServiceDuration() < txType.getMinMinutes()
                        || ticket.getServiceDuration() > txType.getMaxMinutes())) {
                    durationOutOfRangeCount++;
                }
            }
        }

        int priorityTotal = vipCount + companyCount;
        System.out.printf("Phan loai khach: PERSONAL=%d (hang doi thuong), uu tien=%d [VIP(muc %d)=%d, COMPANY(muc %d)=%d]%n",
                personalCount,
                priorityTotal,
                CustomerType.VIP.getDefaultPriorityLevel(), vipCount,
                CustomerType.COMPANY.getDefaultPriorityLevel(), companyCount);

        if (priorityMismatchCount > 0) {
            System.out.printf("Canh bao: Co %d ve co priorityLevel khac voi muc mac dinh cua customerType.%n",
                    priorityMismatchCount);
        }
        if (durationOutOfRangeCount > 0) {
            System.out.printf("Canh bao: Co %d ve co serviceDuration nam ngoai khoang [minMinutes, maxMinutes] cua TransactionType.%n",
                    durationOutOfRangeCount);
        }
        if (invalidTimeCount > 0) {
            System.out.printf("Canh bao: Co %d ve co arrivalMinute < 0 hoac serviceDuration <= 0.%n",
                    invalidTimeCount);
        }
        if (accountTypeMismatchCount > 0) {
            System.out.printf("Canh bao: Co %d ve co customerType khac voi loai cua BankAccount lien ket.%n",
                    accountTypeMismatchCount);
        }
    }

    private double calculateAverageUtilization(double[] utilizations) {
        if (utilizations == null || utilizations.length == 0) {
            return 0.0;
        }
        double sum = 0.0;
        for (double u : utilizations) {
            sum += u;
        }
        return sum / utilizations.length;
    }
}
