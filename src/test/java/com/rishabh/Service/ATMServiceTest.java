package com.rishabh.Service;

import com.rishabh.DAO.AccountDAO;
import com.rishabh.DAO.TransactionDAO;
import com.rishabh.Model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
class ATMServiceTest {

    private AccountDAO accountDao;
    private TransactionDAO transactionDao;
    private ATMService atmService;

    @BeforeEach
    void setup() {
        accountDao = mock(AccountDAO.class);
        transactionDao = mock(TransactionDAO.class);
        atmService = new ATMService(accountDao, transactionDao);
    }

    @Test
    void testDepositSuccess() {

        Account account = new Account();
        account.setAccountNumber("123");
        account.setBalance(1000);

        when(accountDao.findById("123")).thenReturn(account);

        atmService.deposit("123", 500);

        // verify balance updated
        assert(account.getBalance() == 1500);

        // verify DB update called
        verify(accountDao).update(account);

        // verify transaction saved
        verify(transactionDao).save(any());
    }
}