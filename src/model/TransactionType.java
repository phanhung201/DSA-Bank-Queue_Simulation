package model;

import java.util.Random;

/**
 * Các loại giao dịch ngân hàng và khoảng thời gian phục vụ tương ứng (tính bằng
 * phút).
 */
public enum TransactionType {
    RECHARGE(2, 4),
    WITHDRAW(3, 5),
    TRANSFER(4, 7),
    PAY_TAX(6, 10),
    SAVINGS(7, 12),
    LOAN(10, 15),
    INVESTMENT(8, 14);

    private final int minMinutes;
    // Thời gian phục vụ tối thiểu cho loại giao dịch này (phút)
    private final int maxMinutes;
    // Thời gian phục vụ tối đa cho loại giao dịch này (phút)

    TransactionType(int minMinutes, int maxMinutes) {
        this.minMinutes = minMinutes;
        this.maxMinutes = maxMinutes;
    }

    public int getMinMinutes() {
        return minMinutes;
    }

    public int getMaxMinutes() {
        return maxMinutes;
    }

    public int randomDuration(Random random) {
        return minMinutes + random.nextInt(maxMinutes - minMinutes + 1);
    }
}
