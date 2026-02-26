package com.rishabh.DAO;

import com.rishabh.Model.TransactionType;
import com.rishabh.Model.Transaction_Model;
import com.rishabh.Util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class TransactionDAO {

    public void save(Transaction_Model transaction) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        session.save(transaction);

        tx.commit();
        session.close();
    }
    public List<Transaction_Model> getLastFiveTransactions(String accountNumber) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        List<Transaction_Model> list = session.createQuery(
                        "FROM Transaction_Model t WHERE t.myAccount.accountNumber = :acc " +
                                "ORDER BY t.time DESC",
                        Transaction_Model.class
                )
                .setParameter("acc", accountNumber)
                .setMaxResults(5)
                .getResultList();

        session.close();
        return list;
    }
    public double getTodayWithdrawnAmount(String accountNumber) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        Double total = session.createQuery(
                        "SELECT SUM(t.amount) FROM Transaction_Model t " +
                                "WHERE t.myAccount.accountNumber = :acc " +
                                "AND t.type = :type " +
                                "AND DATE(t.time) = CURRENT_DATE",
                        Double.class
                )
                .setParameter("acc", accountNumber)
                .setParameter("type", TransactionType.WITHDRAW)
                .uniqueResult();

        session.close();

        return total != null ? total : 0.0;
    }

}
