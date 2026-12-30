package com.atlas.bank.atlas_bank.account.service;

import com.atlas.bank.atlas_bank.account.exception.AccountNotFoundException;
import com.atlas.bank.atlas_bank.account.model.Account;
import com.atlas.bank.atlas_bank.account.repository.AccountRepository;
import com.atlas.bank.atlas_bank.transaction.exception.AccountNotActiveException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService implements IAccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional //decorator para indicar que este metodo es transaccional, es decir, que si algo falla se hace un rollback y no se guarda nada en la BD
    public Account create(Account account){
        return accountRepository.save(account);
    }

    @Override
    @Transactional(readOnly = true) //se pone readOnly = true para que no se haga un commit en la BD, ya que solo se esta leyendo
    public List<Account> findAll(){
        return accountRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Account findById(Long id){
        return accountRepository.findById(id).orElseThrow(
                () -> new AccountNotFoundException(id)
        );
    }

}
