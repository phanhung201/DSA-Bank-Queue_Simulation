package model;

/**
 * Hóa đơn ghi nhận giao dịch đã thực hiện (port từ Transaction_Invoice cũ).
 */
public class TransactionInvoice {
    private static long nextId = 1; // Bộ đếm tĩnh tự động tăng để cấp mã hóa đơn duy nhất

    private final long invoiceId;     // Mã định danh của hóa đơn giao dịch
    private final long accountId;     // Mã tài khoản thực hiện giao dịch
    private final TransactionType type; // Loại giao dịch (nạp, rút, chuyển khoản, nộp thuế...)
    private final long amount;        // Số tiền của giao dịch
    private final String details;     // Mô tả chi tiết giao dịch
    private final int processedMinute; // Thời điểm giao dịch được xử lý (tính theo phút từ lúc mở cửa)

    public TransactionInvoice(long accountId, TransactionType type, long amount,
                              String details, int processedMinute) {
        this.invoiceId = nextId++;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.details = details;
        this.processedMinute = processedMinute;
    }

    public long getInvoiceId() {
        return invoiceId;
    }

    public long getAccountId() {
        return accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }

    public String getDetails() {
        return details;
    }

    public int getProcessedMinute() {
        return processedMinute;
    }

    @Override
    public String toString() {
        return "Invoice#" + invoiceId + " [" + type + ", amount=" + amount + ", minute=" + processedMinute + "]";
    }
}
