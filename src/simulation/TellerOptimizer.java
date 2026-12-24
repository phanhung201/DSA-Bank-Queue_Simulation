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
        if (engine == null) {
            throw new IllegalArgumentException("BankSimulationEngine khong duoc null");
        }
        this.engine = engine;
    }

    public SimulationStats findMinimumTellers(List<QueueTicket> tickets, double maxAvgWaitMinutes, int closingMinute) {
        validateTickets(tickets);
        if (maxAvgWaitMinutes <= 0) {
            throw new IllegalArgumentException("Nguong thoi gian cho trung binh phai lon hon 0");
        }

        // Tìm tuyến tính từ k = 1 đến số lượng khách để đảm bảo luôn tìm đúng k nhỏ nhất.
        // Vì QueueTicket được ưu tiên theo priorityLevel (COMPANY=1, VIP=2 -> Heap, PERSONAL=99 -> CircularQueue),
        // rồi tới arrivalMinute -> ticketId, thời gian chờ trung bình có thể không giảm đơn điệu với mọi bộ dữ liệu.
        int maxK = tickets.size();
        SimulationStats lastStats = null;
        for (int k = 1; k <= maxK; k++) {
            SimulationStats stats = runSimulation(tickets, k, closingMinute);
            lastStats = stats;
            if (stats.getAvgWaitTime() < maxAvgWaitMinutes) {
                return stats;
            }
        }
        return lastStats;
    }

    public List<SimulationStats> compareTellerCounts(List<QueueTicket> tickets, int minK, int maxK, int closingMinute) {
        validateTickets(tickets);
        if (minK <= 0) {
            throw new IllegalArgumentException("So quay toi thieu (minK) phai lon hon 0");
        }
        if (maxK < minK) {
            throw new IllegalArgumentException("So quay toi da (maxK) phai lon hon hoac bang minK");
        }

        List<SimulationStats> results = new ArrayList<>();
        for (int k = minK; k <= maxK; k++) {
            results.add(runSimulation(tickets, k, closingMinute));
        }
        return results;
    }

    private SimulationStats runSimulation(List<QueueTicket> tickets, int numTellers, int closingMinute) {
        SimulationStats stats = engine.run(tickets, numTellers, closingMinute);
        if (stats == null) {
            throw new IllegalStateException("Ket qua mo phong tu BankSimulationEngine tra ve null");
        }
        return stats;
    }

    private void validateTickets(List<QueueTicket> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            throw new IllegalArgumentException("Danh sach khach hang khong duoc rong");
        }
        for (int i = 0; i < tickets.size(); i++) {
            QueueTicket ticket = tickets.get(i);
            if (ticket == null) {
                throw new IllegalArgumentException("Ve khach hang tai vi tri " + i + " bi null");
            }
            if (ticket.getCustomerType() == null) {
                throw new IllegalArgumentException("Ve #" + ticket.getTicketId() + " thieu customerType");
            }
            if (ticket.getArrivalMinute() < 0) {
                throw new IllegalArgumentException("Ve #" + ticket.getTicketId() + " co arrivalMinute am: " + ticket.getArrivalMinute());
            }
            if (ticket.getServiceDuration() <= 0) {
                throw new IllegalArgumentException("Ve #" + ticket.getTicketId() + " co serviceDuration khong hop le: " + ticket.getServiceDuration());
            }
        }
    }
}
