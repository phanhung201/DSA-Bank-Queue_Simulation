package model;

/**
 * Vé xếp hàng giao dịch của khách hàng (đưa vào CircularQueue hoặc BinaryHeapPriorityQueue).
 */
public class QueueTicket implements Comparable<QueueTicket> {
    private final int ticketId;
    private final String customerName;
    private final BankAccount account;
    private final CustomerType customerType;
    private final int priorityLevel;
    private final TransactionType transactionType;
    private final int arrivalMinute;
    private final int serviceDuration;
    private int startServiceMinute = -1;
    private int finishMinute = -1;

    public QueueTicket(int ticketId, String customerName, BankAccount account,
                       CustomerType customerType, int priorityLevel,
                       TransactionType transactionType, int arrivalMinute, int serviceDuration) {
        this.ticketId = ticketId;
        this.customerName = customerName;
        this.account = account;
        this.customerType = customerType;
        this.priorityLevel = priorityLevel;
        this.transactionType = transactionType;
        this.arrivalMinute = arrivalMinute;
        this.serviceDuration = serviceDuration;
    }

    public int getTicketId() {
        return ticketId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BankAccount getAccount() {
        return account;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public int getPriorityLevel() {
        return priorityLevel;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public int getArrivalMinute() {
        return arrivalMinute;
    }

    public int getServiceDuration() {
        return serviceDuration;
    }

    public int getStartServiceMinute() {
        return startServiceMinute;
    }

    public int getFinishMinute() {
        return finishMinute;
    }

    public void setStartServiceMinute(int minute) {
        this.startServiceMinute = minute;
        this.finishMinute = minute + this.serviceDuration;
    }

    public boolean isPriority() {
        return customerType.isPriority();
    }

    public int getWaitTime() {
        if (startServiceMinute < 0) {
            return 0;
        }
        return startServiceMinute - arrivalMinute;
    }

    public QueueTicket copy() {
        return new QueueTicket(ticketId, customerName, account, customerType,
                priorityLevel, transactionType, arrivalMinute, serviceDuration);
    }

    @Override
    public int compareTo(QueueTicket other) {
        // TODO: So sánh lần lượt: priorityLevel -> arrivalMinute -> ticketId
        int cmp = Integer.compare(this.priorityLevel, other.priorityLevel);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(this.arrivalMinute, other.arrivalMinute);
        if (cmp != 0) {
            return cmp;
        }
        return Integer.compare(this.ticketId, other.ticketId);
    }
}
