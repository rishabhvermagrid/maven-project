package com.rishabh.Model;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="Transactions")
public class Transaction_Model {
    @Id
    @Column(name = "Transaction_Id", nullable = false,length = 50)
    private String transactionId;
    @ManyToOne
    //@JoinColumn, accountno will specifies as foreign key ,relationship
    @JoinColumn(name="account_no", nullable = false)
    private Account myAccount;
    @Enumerated(EnumType.STRING)
    @Column(name="Transaction_type", nullable = false,length = 20 )
    private TransactionType type;
    @Column(name="date_time", nullable = false,length = 20 )
    private LocalDateTime time;
    @Column(name="amount", nullable = false )
    private double amount;
    @Column(name="decription" , nullable = false,length = 30)
    private String description;

    public Transaction_Model(){}
    // Constructor for loading from file
    public Transaction_Model(String transactionId,
                             Account myAccount,
                             TransactionType type,
                             LocalDateTime time,
                             double amount,
                             String description) {

        this.transactionId = transactionId;
        this.myAccount = myAccount;
        this.type = type;
        this.time = time;
        this.amount = amount;
        this.description = description;
    }

        // getters
        public String getTransactionId () {
            return transactionId;
        }
        public String getAccountNumber () {
            return myAccount.getAccountNumber();
        }
        public TransactionType getType () {
            return type;
        }
        public LocalDateTime getTime () {
            return time;
        }
        public double getAmount () {
            return amount;
        }
        public String getDescription () {
            return description;
        }

        @Override
        public String toString () {
            return "Transaction{" +
                    "transactionId='" + transactionId + '\'' +
                    ", Account='" + myAccount.getAccountNumber() + '\'' +
                    ", type=" + type +
                    ", time=" + time +
                    ", amount=" + amount +
                    ", description='" + description + '\'' +
                    '}';
        }
}
















