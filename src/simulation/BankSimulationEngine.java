package simulation;

import data_structure.BinaryHeapPriorityQueue;
import data_structure.CircularQueue;
import model.QueueTicket;
import model.Teller;

import java.util.ArrayList;
import java.util.List;

/**
 * Bộ máy mô phỏng hoạt động hàng đợi ngân hàng trong một ngày làm việc.
 * Sử dụng CircularQueue (khách thường) và BinaryHeapPriorityQueue (khách ưu tiên).
 */
public class BankSimulationEngine {

    public SimulationStats run(List<QueueTicket> incomingTickets, int numTellers, int closingMinute) {
        // TODO:
        // 1. Nhân bản & sắp xếp incomingTickets theo arrivalMinute
        // 2. Khởi tạo CircularQueue<QueueTicket>, BinaryHeapPriorityQueue<QueueTicket> và Teller[]
        // 3. Duyệt từng phút t: đưa khách đến vào đúng hàng đợi -> gán cho quầy rảnh (ưu tiên Heap) -> ghi nhận thống kê
        // 4. Trả về SimulationStats
        throw new UnsupportedOperationException("Not implemented yet");
    }

    private List<QueueTicket> cloneAndSort(List<QueueTicket> tickets) {
        List<QueueTicket> cloned = new ArrayList<>();
        for (QueueTicket t : tickets) {
            cloned.add(t.copy());
        }
        return cloned;
    }
}
