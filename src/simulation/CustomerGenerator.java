package simulation;

import model.CustomerType;
import model.QueueTicket;
import model.TransactionType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Bộ sinh dữ liệu khách hàng đến ngân hàng theo seed và khung giờ cao điểm.
 */
public class CustomerGenerator {
    private final int openMinute;     // Thời điểm mở cửa ngân hàng (phút, mặc định 0 tương ứng 08:00)
    private final int closeMinute;    // Thời điểm đóng cửa nhận khách (phút, vd 480 tương ứng 16:00)
    private final double priorityRatio; // Tỉ lệ khách hàng ưu tiên trong tổng số khách (vd 0.25 = 25%)

    public CustomerGenerator(int openMinute, int closeMinute, double priorityRatio) {
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
        this.priorityRatio = priorityRatio;
    }

    public List<QueueTicket> generateDay(int totalCustomers, long seed) {
        Random random = new Random(seed);
        List<QueueTicket> tickets = new ArrayList<>(Math.max(0, totalCustomers));

        for (int i = 1; i <= totalCustomers; i++) {
            CustomerType customerType = randomCustomerType(random);
            TransactionType transactionType = randomTransactionType(random);
            int arrivalMinute = randomArrivalMinute(random);
            int serviceDuration = transactionType.randomDuration(random);
            String customerName = (customerType == CustomerType.COMPANY ? "Cong Ty " : "Khach Hang ") + i;

            tickets.add(new QueueTicket(
                    i,
                    customerName,
                    null,
                    customerType,
                    customerType.getDefaultPriorityLevel(),
                    transactionType,
                    arrivalMinute,
                    serviceDuration
            ));
        }

        tickets.sort(Comparator.comparingInt(QueueTicket::getArrivalMinute)
                .thenComparingInt(QueueTicket::getTicketId));
        return tickets;
    }

    private int randomArrivalMinute(Random random) {
        int span = Math.max(1, closeMinute - openMinute);
        // 60% xác suất rơi vào khung giờ cao điểm (09:00-11:00 hoặc 13:30-15:30) nếu đủ khoảng thời gian
        if (span >= 180 && random.nextDouble() < 0.6) {
            int morningStart = openMinute + 60;
            int morningEnd = Math.min(closeMinute, openMinute + 180);
            int afternoonStart = openMinute + 330;
            int afternoonEnd = Math.min(closeMinute, openMinute + 450);

            if (afternoonStart < afternoonEnd && random.nextBoolean()) {
                return afternoonStart + random.nextInt(afternoonEnd - afternoonStart);
            }
            if (morningStart < morningEnd) {
                return morningStart + random.nextInt(morningEnd - morningStart);
            }
        }
        return openMinute + random.nextInt(span);
    }

    private CustomerType randomCustomerType(Random random) {
        if (random.nextDouble() < priorityRatio) {
            // Trong nhóm ưu tiên: 60% VIP, 40% COMPANY
            return random.nextDouble() < 0.6 ? CustomerType.VIP : CustomerType.COMPANY;
        }
        return CustomerType.PERSONAL;
    }

    private TransactionType randomTransactionType(Random random) {
        TransactionType[] values = TransactionType.values();
        return values[random.nextInt(values.length)];
    }
}
