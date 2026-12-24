package simulation;

import data_structure.BinaryHeapPriorityQueue;
import data_structure.CircularQueue;
import model.QueueTicket;
import model.Teller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Bộ máy mô phỏng hoạt động hàng đợi ngân hàng trong một ngày làm việc.
 * Sử dụng CircularQueue (khách thường) và BinaryHeapPriorityQueue (khách ưu tiên).
 */
public class BankSimulationEngine {

    public SimulationStats run(List<QueueTicket> incomingTickets, int numTellers, int closingMinute) {
        if (numTellers <= 0) {
            throw new IllegalArgumentException("So quay giao dich phai lon hon 0.");
        }
        if (closingMinute <= 0) {
            throw new IllegalArgumentException("Thoi diem dong cua phai lon hon 0.");
        }

        List<QueueTicket> tickets = (incomingTickets == null) ? new ArrayList<>() : cloneAndSort(incomingTickets);
        CircularQueue<QueueTicket> normalQueue = new CircularQueue<>(16);
        BinaryHeapPriorityQueue<QueueTicket> priorityQueue = new BinaryHeapPriorityQueue<>();

        Teller[] tellers = new Teller[numTellers];
        for (int i = 0; i < numTellers; i++) {
            tellers[i] = new Teller(i + 1);
        }

        int numHours = (closingMinute + 59) / 60;
        long[] queueLengthSumByHour = new long[numHours];
        int[] queueSamplesByHour = new int[numHours];
        int[] maxQueueLengthByHour = new int[numHours];

        int totalServed = 0;
        int priorityServed = 0;
        int normalServed = 0;
        long totalWait = 0;
        long priorityWait = 0;
        long normalWait = 0;
        int maxWaitTime = 0;
        int actualEndMinute = closingMinute;

        int nextTicketIndex = 0;
        int minute = 0;

        // Tiếp tục chạy sau giờ đóng cửa cho đến khi phục vụ hết khách đã đến
        while (nextTicketIndex < tickets.size() || !priorityQueue.isEmpty() || !normalQueue.isEmpty()) {
            // 1. Đưa tất cả khách đến tại phút hiện tại vào đúng hàng đợi
            while (nextTicketIndex < tickets.size()
                    && tickets.get(nextTicketIndex).getArrivalMinute() <= minute) {
                QueueTicket arriving = tickets.get(nextTicketIndex++);
                if (arriving.isPriority()) {
                    priorityQueue.insert(arriving);
                } else {
                    normalQueue.enqueue(arriving);
                }
            }

            // 2. Điều phối các quầy đang rảnh (ưu tiên rút từ Heap trước, rồi mới tới CircularQueue)
            for (Teller teller : tellers) {
                if (teller.isFreeAt(minute)) {
                    QueueTicket nextTicket = null;
                    if (!priorityQueue.isEmpty()) {
                        nextTicket = priorityQueue.extractMin();
                    } else if (!normalQueue.isEmpty()) {
                        nextTicket = normalQueue.dequeue();
                    }

                    if (nextTicket != null) {
                        teller.assign(nextTicket, minute);

                        int wait = nextTicket.getWaitTime();
                        totalServed++;
                        totalWait += wait;
                        if (wait > maxWaitTime) {
                            maxWaitTime = wait;
                        }

                        if (nextTicket.isPriority()) {
                            priorityServed++;
                            priorityWait += wait;
                        } else {
                            normalServed++;
                            normalWait += wait;
                        }

                        if (nextTicket.getFinishMinute() > actualEndMinute) {
                            actualEndMinute = nextTicket.getFinishMinute();
                        }
                    }
                }
            }

            // 3. Ghi nhận độ dài hàng đợi theo từng khung giờ trong thời gian mở cửa
            int hourIndex = minute / 60;
            if (hourIndex < numHours) {
                int currentQueueLength = priorityQueue.size() + normalQueue.size();
                queueLengthSumByHour[hourIndex] += currentQueueLength;
                queueSamplesByHour[hourIndex]++;
                if (currentQueueLength > maxQueueLengthByHour[hourIndex]) {
                    maxQueueLengthByHour[hourIndex] = currentQueueLength;
                }
            }

            minute++;
        }

        double avgWaitTime = (totalServed > 0) ? (double) totalWait / totalServed : 0.0;
        double avgPriorityWaitTime = (priorityServed > 0) ? (double) priorityWait / priorityServed : 0.0;
        double avgNormalWaitTime = (normalServed > 0) ? (double) normalWait / normalServed : 0.0;

        double[] avgQueueLengthByHour = new double[numHours];
        for (int h = 0; h < numHours; h++) {
            avgQueueLengthByHour[h] = (queueSamplesByHour[h] > 0)
                    ? (double) queueLengthSumByHour[h] / queueSamplesByHour[h]
                    : 0.0;
        }

        double[] tellerUtilization = new double[numTellers];
        for (int i = 0; i < numTellers; i++) {
            tellerUtilization[i] = tellers[i].getUtilization(actualEndMinute);
        }

        return new SimulationStats(
                numTellers,
                totalServed,
                priorityServed,
                normalServed,
                avgWaitTime,
                avgPriorityWaitTime,
                avgNormalWaitTime,
                maxWaitTime,
                avgQueueLengthByHour,
                maxQueueLengthByHour,
                tellerUtilization,
                actualEndMinute
        );
    }

    private List<QueueTicket> cloneAndSort(List<QueueTicket> tickets) {
        List<QueueTicket> cloned = new ArrayList<>(tickets.size());
        for (QueueTicket t : tickets) {
            cloned.add(t.copy());
        }
        cloned.sort(Comparator.comparingInt(QueueTicket::getArrivalMinute)
                .thenComparingInt(QueueTicket::getTicketId));
        return cloned;
    }
}
