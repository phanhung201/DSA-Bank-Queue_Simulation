package model;

/**
 * Phân loại khách hàng giao dịch tại quầy.
 */
public enum CustomerType {
    PERSONAL(99, false),
    VIP(2, true),
    COMPANY(1, true);

    private final int defaultPriorityLevel;
    private final boolean priority;

    CustomerType(int defaultPriorityLevel, boolean priority) {
        this.defaultPriorityLevel = defaultPriorityLevel;
        this.priority = priority;
    }

    public int getDefaultPriorityLevel() {
        return defaultPriorityLevel;
    }

    public boolean isPriority() {
        return priority;
    }
}
