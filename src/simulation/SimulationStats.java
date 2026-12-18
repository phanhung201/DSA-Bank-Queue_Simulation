package simulation;

/**
 * Lưu trữ và hiển thị kết quả thống kê sau một lượt mô phỏng.
 */
public class SimulationStats {
    private final int numTellers;              // Số lượng quầy giao dịch được sử dụng trong lượt mô phỏng
    private final int totalServed;             // Tổng số khách hàng đã được phục vụ
    private final int priorityServed;          // Số lượng khách hàng ưu tiên đã được phục vụ
    private final int normalServed;            // Số lượng khách hàng thường đã được phục vụ
    private final double avgWaitTime;          // Thời gian chờ trung bình của tất cả khách hàng (phút)
    private final double avgPriorityWaitTime;  // Thời gian chờ trung bình của nhóm khách hàng ưu tiên (phút)
    private final double avgNormalWaitTime;    // Thời gian chờ trung bình của nhóm khách hàng thường (phút)
    private final int maxWaitTime;             // Thời gian chờ lâu nhất của một khách hàng trong ngày (phút)
    private final double[] avgQueueLengthByHour; // Mảng lưu độ dài hàng đợi trung bình theo từng khung giờ
    private final int[] maxQueueLengthByHour;    // Mảng lưu độ dài hàng đợi cực đại theo từng khung giờ
    private final double[] tellerUtilization;  // Mảng lưu hiệu suất (% thời gian bận) của từng quầy giao dịch
    private final int actualEndMinute;         // Thời điểm thực tế (phút) phục vụ xong vị khách cuối cùng

    public SimulationStats(int numTellers, int totalServed, int priorityServed, int normalServed,
                           double avgWaitTime, double avgPriorityWaitTime, double avgNormalWaitTime,
                           int maxWaitTime, double[] avgQueueLengthByHour, int[] maxQueueLengthByHour,
                           double[] tellerUtilization, int actualEndMinute) {
        this.numTellers = numTellers;
        this.totalServed = totalServed;
        this.priorityServed = priorityServed;
        this.normalServed = normalServed;
        this.avgWaitTime = avgWaitTime;
        this.avgPriorityWaitTime = avgPriorityWaitTime;
        this.avgNormalWaitTime = avgNormalWaitTime;
        this.maxWaitTime = maxWaitTime;
        this.avgQueueLengthByHour = avgQueueLengthByHour;
        this.maxQueueLengthByHour = maxQueueLengthByHour;
        this.tellerUtilization = tellerUtilization;
        this.actualEndMinute = actualEndMinute;
    }

    public int getNumTellers() { return numTellers; }
    public int getTotalServed() { return totalServed; }
    public int getPriorityServed() { return priorityServed; }
    public int getNormalServed() { return normalServed; }
    public double getAvgWaitTime() { return avgWaitTime; }
    public double getAvgPriorityWaitTime() { return avgPriorityWaitTime; }
    public double getAvgNormalWaitTime() { return avgNormalWaitTime; }
    public int getMaxWaitTime() { return maxWaitTime; }
    public double[] getAvgQueueLengthByHour() { return avgQueueLengthByHour; }
    public int[] getMaxQueueLengthByHour() { return maxQueueLengthByHour; }
    public double[] getTellerUtilization() { return tellerUtilization; }
    public int getActualEndMinute() { return actualEndMinute; }

    public void printSummary() {
        // TODO: In thống kê tổng quan (số quầy, tổng khách, thời gian chờ TB/max, hiệu suất quầy)
    }

    public void printHourlyQueueTable() {
        // TODO: In bảng độ dài hàng đợi trung bình và cực đại theo từng giờ
    }
}
