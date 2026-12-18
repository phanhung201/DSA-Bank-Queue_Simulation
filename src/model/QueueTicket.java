package model;

/**
 * Vé xếp hàng giao dịch của khách hàng (đưa vào CircularQueue hoặc BinaryHeapPriorityQueue).
 */
public class QueueTicket implements Comparable<QueueTicket> {
    private final int ticketId;                  // Số thứ tự duy nhất của vé xếp hàng
    private final String customerName;           // Tên khách hàng đến giao dịch
    private final BankAccount account;           // Tài khoản ngân hàng liên kết (có thể null khi đọc từ CSV)
    private final CustomerType customerType;     // Loại khách hàng (PERSONAL, VIP, COMPANY)
    private final int priorityLevel;             // Mức độ ưu tiên (số càng nhỏ càng được phục vụ trước)
    private final TransactionType transactionType; // Loại giao dịch khách hàng yêu cầu
    private final int arrivalMinute;             // Thời điểm khách đến ngân hàng (phút, tính từ lúc mở cửa)
    private final int serviceDuration;           // Thời lượng cần để phục vụ xong giao dịch (phút)
    private int startServiceMinute = -1;         // Thời điểm bắt đầu được gọi vào quầy (-1 nếu chưa phục vụ)
    private int finishMinute = -1;               // Thời điểm hoàn tất giao dịch (-1 nếu chưa phục vụ)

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
