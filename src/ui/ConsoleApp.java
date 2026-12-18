package ui;

import benchmark.DsBenchmark;
import model.QueueTicket;
import simulation.BankSimulationEngine;
import simulation.CustomerGenerator;
import simulation.TellerOptimizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Giao diện Console chính của chương trình Mô phỏng hàng đợi giao dịch ngân hàng.
 */
public class ConsoleApp {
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
        // TODO: Nhập số khách, seed, tỉ lệ ưu tiên; tùy chọn lưu ra CSV
        System.out.println("[TODO] Sinh dữ liệu ngẫu nhiên.");
    }

    private void handleLoadCsv() {
        // TODO: Nhập đường dẫn file CSV và gọi CsvDataLoader.loadFromCsv(...)
        System.out.println("[TODO] Đọc dữ liệu từ CSV.");
    }

    private void handleRunSimulation() {
        // TODO: Nhập số quầy k, gọi engine.run(...) và in thống kê + bảng theo giờ
        System.out.println("[TODO] Chạy mô phỏng với k quầy.");
    }

    private void handleFindMinTellers() {
        // TODO: Gọi optimizer.findMinimumTellers(...) và compareTellerCounts(...)
        System.out.println("[TODO] Tìm số quầy tối ưu.");
    }

    private void handleRunBenchmark() {
        DsBenchmark.runAll();
    }
}
