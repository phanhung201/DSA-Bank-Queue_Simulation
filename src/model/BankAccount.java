package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mô hình tài khoản ngân hàng (tinh gọn từ project OOP C# cũ).
 */
public class BankAccount {
    private long accountId;
    private String customerName;
    private CustomerType customerType;
    private long balance;
    private int serviceCount;
    private boolean active;
    private List<TransactionInvoice> invoices;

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
