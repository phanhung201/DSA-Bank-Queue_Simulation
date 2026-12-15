package model;

/**
 * Hóa đơn ghi nhận giao dịch đã thực hiện (port từ Transaction_Invoice cũ).
 */
public class TransactionInvoice {
    private static long nextId = 1;

    private final long invoiceId;
    private final long accountId;
    private final TransactionType type;
    private final long amount;
    private final String details;
    private final int processedMinute;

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
