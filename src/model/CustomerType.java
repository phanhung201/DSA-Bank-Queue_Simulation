package model;

/**
 * Phân loại khách hàng giao dịch tại quầy.
 */
public enum CustomerType {
    PERSONAL(99, false),
    VIP(2, true),
    COMPANY(1, true);

    private final int defaultPriorityLevel; // Mức độ ưu tiên mặc định (số càng nhỏ ưu tiên càng cao)
    private final boolean priority;         // Cờ đánh dấu có thuộc nhóm khách hàng ưu tiên hay không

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
