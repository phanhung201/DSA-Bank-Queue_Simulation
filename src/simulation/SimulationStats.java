package simulation;

/**
 * Lưu trữ và hiển thị kết quả thống kê sau một lượt mô phỏng.
 */
public class SimulationStats {
    private final int numTellers;
    private final int totalServed;
    private final int priorityServed;
    private final int normalServed;
    private final double avgWaitTime;
    private final double avgPriorityWaitTime;
    private final double avgNormalWaitTime;
    private final int maxWaitTime;
    private final double[] avgQueueLengthByHour;
    private final int[] maxQueueLengthByHour;
    private final double[] tellerUtilization;
    private final int actualEndMinute;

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
