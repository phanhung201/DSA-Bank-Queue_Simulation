package model;

/**
 * Quầy giao dịch ngân hàng.
 */
public class Teller {
    private final int tellerId;        // Mã số định danh của quầy giao dịch
    private int busyUntilMinute;       // Thời điểm (phút) mà quầy sẽ phục vụ xong khách hiện tại và rảnh trở lại
    private int servedCount;           // Tổng số lượt khách quầy đã phục vụ
    private int totalBusyMinutes;      // Tổng số phút quầy đang trong trạng thái bận phục vụ
    private QueueTicket currentTicket; // Vé khách hàng đang được quầy phục vụ hiện tại

    public Teller(int tellerId) {
        this.tellerId = tellerId;
        this.busyUntilMinute = 0;
        this.servedCount = 0;
        this.totalBusyMinutes = 0;
    }

    public int getTellerId() {
        return tellerId;
    }

    public int getBusyUntilMinute() {
        return busyUntilMinute;
    }

    public int getServedCount() {
        return servedCount;
    }

    public int getTotalBusyMinutes() {
        return totalBusyMinutes;
    }

    public QueueTicket getCurrentTicket() {
        return currentTicket;
    }

    public boolean isFreeAt(int currentMinute) {
        return currentMinute >= busyUntilMinute;
    }

    public void assign(QueueTicket ticket, int currentMinute) {
        // TODO: Gán vé cho quầy và cập nhật thời gian bận, số lượt phục vụ
        this.currentTicket = ticket;
        ticket.setStartServiceMinute(currentMinute);
        this.busyUntilMinute = currentMinute + ticket.getServiceDuration();
        this.servedCount++;
        this.totalBusyMinutes += ticket.getServiceDuration();
    }

    public double getUtilization(int totalMinutes) {
        if (totalMinutes <= 0) {
            return 0.0;
        }
        return (totalBusyMinutes * 100.0) / totalMinutes;
    }

    public void reset() {
        this.busyUntilMinute = 0;
        this.servedCount = 0;
        this.totalBusyMinutes = 0;
        this.currentTicket = null;
    }
}
