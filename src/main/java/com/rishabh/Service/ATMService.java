package com.rishabh.Service;

import com.rishabh.DAO.AccountDAO;
import com.rishabh.DAO.TransactionDAO;
import com.rishabh.Exception.*;
import com.rishabh.Model.Account;
import com.rishabh.Model.TransactionType;
import com.rishabh.Model.Transaction_Model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ATMService {

    private final AccountDAO accountDao;
    private final TransactionDAO transactionDao;
    private static final double DAILY_LIMIT = 50000;
    public ATMService(AccountDAO accountDao, TransactionDAO transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }
    // ================= CREATE ACCOUNT =================
    public void createAccount(Account account) {

        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }

        Account existing = accountDao.findById(account.getAccountNumber());
        if (existing != null) {
            throw new RuntimeException("Account already exists");
        }

        accountDao.save(account);
    }

    // ================= LOGIN =================
    public Account login(String accountNumber, String pin) {

        Account account = accountDao.findById(accountNumber);

        if (account == null) {
            throw new AccountNotFoundException("Account does not exist");
        }

        if (account.isLocked()) {
            throw new AccountLockedException("Account is locked");
        }

        if (account.getPin().equals(pin)) {
            account.resetFailedAttempts();
            accountDao.update(account);
            return account;
        } else {
            account.incrementFailedAttempts();

            if (account.getFailedLoginAttempts() >= 3) {
                account.lockAccount();
                accountDao.update(account);
                throw new AccountLockedException("Account locked after 3 failed attempts");
            }

            accountDao.update(account);
            throw new InvalidPinException(
                    "Invalid PIN. Attempts left: " + (3 - account.getFailedLoginAttempts())
            );
        }
    }

    // ================= DEPOSIT =================
    public void deposit(String accountNumber, double amount) {

        Account account = accountDao.findById(accountNumber);

        if (account == null) {
            throw new AccountNotFoundException("Account not found");
        }

        if (account.isLocked()) {
            throw new AccountLockedException("Account is locked");
        }

        if (amount <= 0) {
            throw new RuntimeException("Deposit amount must be positive");
        }

        account.setBalance(account.getBalance() + amount);
        accountDao.update(account);

        Transaction_Model txn = new Transaction_Model(
                UUID.randomUUID().toString(),
                account,
                TransactionType.DEPOSIT,
                LocalDateTime.now(),
                amount,
                "Cash Deposit"
        );

        transactionDao.save(txn);
    }

    // ================= WITHDRAW =================
    public void withdraw(String accountNumber, double amount) {

        Account account = accountDao.findById(accountNumber);

        if (account == null) {
            throw new AccountNotFoundException("Account not found");
        }

        if (account.isLocked()) {
            throw new AccountLockedException("Account is locked");
        }
        double todayWithdrawn = transactionDao.getTodayWithdrawnAmount(accountNumber);

        if (todayWithdrawn + amount > DAILY_LIMIT) {
            throw new RuntimeException("Daily withdrawal limit exceeded");
        }
        if (amount <= 0) {
            throw new RuntimeException("Withdraw amount must be positive");
        }

        if (account.getBalance() < amount) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        account.setBalance(account.getBalance() - amount);
        accountDao.update(account);

        Transaction_Model txn = new Transaction_Model(
                UUID.randomUUID().toString(),
                account,
                TransactionType.WITHDRAW,
                LocalDateTime.now(),
                amount,
                "Cash Withdrawn"
        );

        transactionDao.save(txn);
    }

    // ================= TRANSFER =================
    public void transfer(String senderAccNo, String receiverAccNo, double amount) {

        if (senderAccNo.equals(receiverAccNo)) {
            throw new RuntimeException("Cannot transfer to same account");
        }

        Account sender = accountDao.findById(senderAccNo);
        Account receiver = accountDao.findById(receiverAccNo);

        if (sender == null) {
            throw new AccountNotFoundException("Sender account not found");
        }

        if (receiver == null) {
            throw new AccountNotFoundException("Receiver account not found");
        }

        if (sender.isLocked()) {
            throw new AccountLockedException("Sender account is locked");
        }

        if (receiver.isLocked()) {
            throw new AccountLockedException("Receiver account is locked");
        }

        if (amount <= 0) {
            throw new RuntimeException("Transfer amount must be positive");
        }

        if (sender.getBalance() < amount) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        // Update balances
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        accountDao.update(sender);
        accountDao.update(receiver);

        // Save transactions
        Transaction_Model senderTxn = new Transaction_Model(
                UUID.randomUUID().toString(),
                sender,
                TransactionType.TRANSFER_OUT,
                LocalDateTime.now(),
                amount,
                "Transferred to account " + receiverAccNo
        );

        Transaction_Model receiverTxn = new Transaction_Model(
                UUID.randomUUID().toString(),
                receiver,
                TransactionType.TRANSFER_IN,
                LocalDateTime.now(),
                amount,
                "Received from account " + senderAccNo
        );

        transactionDao.save(senderTxn);
        transactionDao.save(receiverTxn);
    }

    // ================= HISTORY =================
    public List<Transaction_Model> getTransactionHistory(String accountNumber) {
        return transactionDao.getLastFiveTransactions(accountNumber);
    }


    // ================= DAILY WITHDRAW TOTAL =================
    public double getTodayWithdrawnAmount(String accountNumber) {
        return transactionDao.getTodayWithdrawnAmount(accountNumber);
    }
}