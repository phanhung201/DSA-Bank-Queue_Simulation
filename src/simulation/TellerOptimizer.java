package simulation;

import model.QueueTicket;

import java.util.ArrayList;
import java.util.List;

/**
 * Tìm số quầy giao dịch ít nhất sao cho thời gian chờ trung bình dưới ngưỡng cho phép.
 */
public class TellerOptimizer {
    private final BankSimulationEngine engine; // Bộ máy mô phỏng dùng để chạy thử nghiệm với nhiều mức số quầy khác nhau

    public TellerOptimizer(BankSimulationEngine engine) {
        this.engine = engine;
    }

    public SimulationStats findMinimumTellers(List<QueueTicket> tickets, double maxAvgWaitMinutes, int closingMinute) {
        // TODO: Chạy mô phỏng với các số quầy k tăng dần (hoặc Binary Search) đến khi avgWaitTime < maxAvgWaitMinutes
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<SimulationStats> compareTellerCounts(List<QueueTicket> tickets, int minK, int maxK, int closingMinute) {
        // TODO: Chạy mô phỏng từ minK đến maxK để phục vụ bảng so sánh
        return new ArrayList<>();
    }
}
