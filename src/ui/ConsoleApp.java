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
                    System.out.println("Đã thoát chương trình.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== MÔ PHỎNG HÀNG ĐỢI GIAO DỊCH NGÂN HÀNG ===");
        System.out.println("1. Sinh dữ liệu ngày làm việc ngẫu nhiên");
        System.out.println("2. Đọc dữ liệu khách hàng từ file CSV");
        System.out.println("3. Chạy mô phỏng với số quầy k tùy chọn");
        System.out.println("4. Tìm số quầy ít nhất (chờ TB < 10 phút)");
        System.out.println("5. Chạy benchmark đo thực nghiệm CTDL");
        System.out.println("0. Thoát");
        System.out.print("Lựa chọn: ");
    }

    private void handleGenerateData() {
        int totalCustomers = readPositiveInt("Nhập số lượng khách hàng trong ngày: ");
        long defaultSeed = System.currentTimeMillis();
        long seed = readLongWithDefault("Nhập seed (Enter để dùng ngẫu nhiên): ", defaultSeed);

        double priorityRatio;
        while (true) {
            priorityRatio = readDoubleWithDefault(
                    "Nhập tỉ lệ khách ưu tiên [0.0 - 1.0] (Enter để dùng 0.25): ",
                    DEFAULT_PRIORITY_RATIO);
            if (priorityRatio >= 0.0 && priorityRatio <= 1.0) {
                break;
            }
            System.out.println("Tỉ lệ ưu tiên phải nằm trong khoảng [0.0, 1.0].");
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
            System.out.printf("Đã sinh %d khách hàng (seed=%d, tỉ lệ ưu tiên=%.2f).%n",
                    currentTickets.size(), seed, priorityRatio);
            if (currentTickets.isEmpty()) {
                System.out.println("Lưu ý: Danh sách khách hàng đang rỗng (kiểm tra CustomerGenerator.generateDay).");
                return;
            }
            printTicketBreakdownAndWarnings(currentTickets);
        } catch (UnsupportedOperationException | IllegalArgumentException e) {
            System.out.println("Không thể sinh dữ liệu: " + e.getMessage());
            return;
        }

        System.out.print("Bạn có muốn lưu dữ liệu ra file CSV không? (y/n): ");
        String saveChoice = scanner.nextLine().trim().toLowerCase();
        if (saveChoice.equals("y") || saveChoice.equals("yes")) {
            System.out.print("Nhập đường dẫn file CSV muốn lưu (vd: data/generated_day.csv): ");
            String filePath = scanner.nextLine().trim();
            try {
                CsvDataLoader.saveToCsv(currentTickets, filePath);
                System.out.println("Đã lưu dữ liệu thành công vào file: " + filePath);
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("Lỗi khi lưu file CSV: " + e.getMessage());
            }
        }
    }

    private void handleLoadCsv() {
        System.out.print("Nhập đường dẫn file CSV (vd: data/sample_normal_day.csv): ");
        String filePath = scanner.nextLine().trim();
        if (filePath.isEmpty()) {
            System.out.println("Đường dẫn file CSV không được để trống.");
            return;
        }

        try {
            List<QueueTicket> loaded = CsvDataLoader.loadFromCsv(filePath);
            this.currentTickets = loaded;
            System.out.printf("Đã đọc thành công %d khách hàng từ file: %s%n",
                    loaded.size(), filePath);
            if (loaded.isEmpty()) {
                System.out.println("Cảnh báo: File CSV không có bản ghi khách hàng nào.");
            } else {
                printTicketBreakdownAndWarnings(loaded);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Không thể đọc file CSV: " + e.getMessage());
        }
    }

    private void handleRunSimulation() {
        if (!hasLoadedTickets()) {
            return;
        }

        int numTellers = readPositiveInt("Nhập số quầy giao dịch k: ");
        try {
            SimulationStats stats = engine.run(currentTickets, numTellers, DEFAULT_CLOSING_MINUTE);
            System.out.println("\n--- KẾT QUẢ MÔ PHỎNG VỚI " + numTellers + " QUẦY ---");
            stats.printSummary();
            stats.printHourlyQueueTable();
        } catch (UnsupportedOperationException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Không thể chạy mô phỏng: " + e.getMessage());
        }
    }

    private void handleFindMinTellers() {
        if (!hasLoadedTickets()) {
            return;
        }

        try {
            SimulationStats optimal = optimizer.findMinimumTellers(
                    currentTickets, DEFAULT_MAX_AVG_WAIT, DEFAULT_CLOSING_MINUTE);
            System.out.printf("%nSố quầy tối thiểu để chờ TB < %.1f phút: %d quầy (chờ TB: %.2f phút)%n",
                    DEFAULT_MAX_AVG_WAIT, optimal.getNumTellers(), optimal.getAvgWaitTime());
            optimal.printSummary();

            int minK = 1;
            int maxK = Math.max(minK, Math.min(currentTickets.size(), Math.max(optimal.getNumTellers() + 2, 5)));
            List<SimulationStats> comparison = optimizer.compareTellerCounts(
                    currentTickets, minK, maxK, DEFAULT_CLOSING_MINUTE);

            System.out.println("\n=== BẢNG SO SÁNH CÁC MỨC SỐ QUẦY ===");
            System.out.printf("%-6s | %-8s | %-10s | %-11s | %-11s | %-9s | %-12s | %-10s | %-8s%n",
                    "Quầy", "Tổng KH", "Chờ TB", "Ưu tiên TB", "Thường TB", "Chờ Max", "Hiệu suất TB", "Kết thúc", "Ghi chú");
            System.out.println("-------------------------------------------------------------------------------------------------------------");
            for (SimulationStats s : comparison) {
                String note = (s.getNumTellers() == optimal.getNumTellers()) ? "Tối ưu" : "";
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
            System.out.println("Không thể tìm số quầy tối ưu: " + e.getMessage());
        }
    }

    private void handleRunBenchmark() {
        System.out.println("\n=== BENCHMARK ĐO THỰC NGHIỆM CTDL ===");
        try {
            DsBenchmark.runAll();
        } catch (RuntimeException e) {
            System.out.println("Không thể chạy benchmark: " + e.getMessage());
        }
    }

    private boolean hasLoadedTickets() {
        if (currentTickets == null || currentTickets.isEmpty()) {
            System.out.println("Chưa có dữ liệu khách hàng. Vui lòng sinh dữ liệu (1) hoặc đọc từ file CSV (2) trước.");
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
                System.out.println("Giá trị phải lớn hơn 0.");
            } catch (NumberFormatException e) {
                System.out.println("Giá trị không hợp lệ. Vui lòng nhập số nguyên dương.");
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
                System.out.println("Giá trị không hợp lệ. Vui lòng nhập số nguyên.");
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
                System.out.println("Giá trị không hợp lệ. Vui lòng nhập số thực (vd: 0.25).");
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
        System.out.printf("Phân loại khách: PERSONAL=%d (hàng đợi thường), ưu tiên=%d [VIP(mức %d)=%d, COMPANY(mức %d)=%d]%n",
                personalCount,
                priorityTotal,
                CustomerType.VIP.getDefaultPriorityLevel(), vipCount,
                CustomerType.COMPANY.getDefaultPriorityLevel(), companyCount);

        if (priorityMismatchCount > 0) {
            System.out.printf("Cảnh báo: Có %d vé có priorityLevel khác với mức mặc định của customerType.%n",
                    priorityMismatchCount);
        }
        if (durationOutOfRangeCount > 0) {
            System.out.printf("Cảnh báo: Có %d vé có serviceDuration nằm ngoài khoảng [minMinutes, maxMinutes] của TransactionType.%n",
                    durationOutOfRangeCount);
        }
        if (invalidTimeCount > 0) {
            System.out.printf("Cảnh báo: Có %d vé có arrivalMinute < 0 hoặc serviceDuration <= 0.%n",
                    invalidTimeCount);
        }
        if (accountTypeMismatchCount > 0) {
            System.out.printf("Cảnh báo: Có %d vé có customerType khác với loại của BankAccount liên kết.%n",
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
