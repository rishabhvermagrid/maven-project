package com.rishabh.DAO;

import com.rishabh.Model.Account;
import com.rishabh.Util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class AccountDAO {
    public Account findById(String accountNumber) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Account.class, accountNumber);
        }
    }
    //hQL
    public Account getAccountByAccountNumber(String accountNumber){
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            String getHQL = " FROM Account WHERE accountNumber = :accountNumber";

            return  session.createQuery(getHQL,Account.class).setParameter("accountNumber", accountNumber)
                    .uniqueResult();   // or getSingleResult()
        }
    }
    public void save(Account account) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.save(account);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
    public void update(Account account) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.update(account);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}