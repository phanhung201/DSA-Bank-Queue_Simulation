package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mô hình tài khoản ngân hàng (tinh gọn từ project OOP C# cũ).
 */
public class BankAccount {
    private long accountId;                  // Mã định danh duy nhất của tài khoản ngân hàng
    private String customerName;             // Họ tên chủ tài khoản
    private CustomerType customerType;       // Phân loại khách hàng (PERSONAL, VIP, COMPANY)
    private long balance;                    // Số dư hiện tại của tài khoản
    private int serviceCount;                // Số lượng dịch vụ đang sử dụng (Tiết kiệm, Vay, Đầu tư...)
    private boolean active;                  // Trạng thái hoạt động của tài khoản (true = đang mở, false = bị khóa)
    private List<TransactionInvoice> invoices; // Danh sách hóa đơn các giao dịch đã thực hiện

    public BankAccount(long accountId, String customerName, CustomerType customerType,
                       long balance, int serviceCount, boolean active) {
        this.accountId = accountId;
        this.customerName = customerName;
        this.customerType = customerType;
        this.balance = balance;
        this.serviceCount = serviceCount;
        this.active = active;
        this.invoices = new ArrayList<>();
    }

    public long getAccountId() {
        return accountId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public long getBalance() {
        return balance;
    }

    public int getServiceCount() {
        return serviceCount;
    }

    public boolean isActive() {
        return active;
    }

    public List<TransactionInvoice> getInvoices() {
        return Collections.unmodifiableList(invoices);
    }

    public boolean deposit(long amount) {
        if (!active || amount <= 0) {
            return false;
        }
        this.balance += amount;
        return true;
    }

    public boolean withdraw(long amount) {
        if (!active || amount <= 0 || balance < amount) {
            return false;
        }
        this.balance -= amount;
        return true;
    }

    public void addInvoice(TransactionInvoice invoice) {
        if (invoice != null) {
            this.invoices.add(invoice);
        }
    }

    public boolean isPriorityCustomer() {
        return customerType.isPriority() || serviceCount >= 2;
    }
}
