package simulation;

import model.CustomerType;
import model.QueueTicket;
import model.TransactionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Bộ sinh dữ liệu khách hàng đến ngân hàng theo seed và khung giờ cao điểm.
 */
public class CustomerGenerator {
    private final int openMinute;
    private final int closeMinute;
    private final double priorityRatio;

    public CustomerGenerator(int openMinute, int closeMinute, double priorityRatio) {
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
        this.priorityRatio = priorityRatio;
    }

    public List<QueueTicket> generateDay(int totalCustomers, long seed) {
        // TODO: Sinh danh sách QueueTicket ngẫu nhiên theo seed và sắp xếp theo arrivalMinute
        return new ArrayList<>();
    }

    private int randomArrivalMinute(Random random) {
        // TODO: Sinh phút đến (có thể tăng mật độ ở khung giờ cao điểm)
        return openMinute + random.nextInt(Math.max(1, closeMinute - openMinute));
    }

    private CustomerType randomCustomerType(Random random) {
        // TODO: Sinh loại khách hàng theo priorityRatio
        return CustomerType.PERSONAL;
    }

    private TransactionType randomTransactionType(Random random) {
        TransactionType[] values = TransactionType.values();
        return values[random.nextInt(values.length)];
    }
}
