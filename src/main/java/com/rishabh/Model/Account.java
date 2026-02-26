package com.rishabh.Model;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name="accounts")
public class Account {
    @Id
    @Column(name = "account_number", length = 20)
    private String accountNumber;

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    @Column(name = "account_holder_name", nullable = false, length = 100)
    private String accountHolderName;

    @Column(nullable = false, length = 4)
    private String pin;

    @Column(nullable = false)
    private double balance;

    @Column(name = "is_locked")
    private boolean isLocked;

    @Column(name = "failed_attempts")
    private int failedLoginAttempts;

    @OneToMany(mappedBy = "myAccount", cascade = CascadeType.ALL)
    private List<Transaction_Model> transactions;

    public List<Transaction_Model> getTransactions() {
        return transactions;
    }

    //@Version prevents two threads from silently overwriting each other's updates.
    @Version
    private int version;
    //Default Constructor

    // Default constructor (Required by Hibernate)
    public Account() {
    }

    // Custom constructor
    public Account(String accountNumber, String accountHolderName,
                   String pin, double balance,
                   boolean isLocked, int failedLoginAttempts) {

        if (balance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits");
        }

        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.pin = pin;
        this.balance = balance;
        this.isLocked = isLocked;
        this.failedLoginAttempts = failedLoginAttempts;
    }



    // Getters and Setters

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public String getPin() {
        return pin;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    // Business Logic Methods

    public void lockAccount() {
        this.isLocked = true;
    }

    public void incrementFailedAttempts() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 3) {
            this.isLocked = true;
        }
    }

    public void resetFailedAttempts() {
        this.failedLoginAttempts = 0;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", accountHolderName='" + accountHolderName + '\'' +
                ", balance=" + balance +
                ", isLocked=" + isLocked +
                ", failedLoginAttempts=" + failedLoginAttempts +
                '}';
    }
}
