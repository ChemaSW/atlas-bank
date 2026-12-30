package com.atlas.bank.atlas_bank.account.service;

import com.atlas.bank.atlas_bank.account.model.Account;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

    //todo En un proyecto real auditar seria persistir un registro en una tabla de auditoria eun una BD,
    //  pero para fines de este proyecto solo se hara un log de la accion

@Slf4j
@Component
@Primary // Principal para que Spring use esta implementacion en lugar de la original, es decir, el IAccountService
public class AuditableAccountService implements IAccountService{

        //Dependencias deben apuntar a abstracciones y no a implementaciones concretas, por eso se usa IAccountService y no AccountService
    private final IAccountService delegate; //Delegar la llamada al servicio original, es decir, al IAccountService

    public AuditableAccountService(@Qualifier("accountService") IAccountService delegate) { // AuditableAccountService necesita un IAccountService, pero como hay dos implementaciones, se usa @Qualifier para especificar cual se quiere inyectar
        this.delegate = delegate;
    }

    //Separa el manejo de logs con lo que tiene que ver el manejo real con la BD
    @Override
    public Account create(Account account) {
        log.info("Creando cuenta - numero: {}, titular: {}",
                account.getAccountNumber(), account.getOwnerName());

        Account created = delegate.create(account);

        if (created != null) {
            log.info("Cuenta creada exitosamente - ID: {}", created.getId());
        }

        return created;
    }

    @Override
    public List<Account> findAll() {
        return delegate.findAll();
    }

    @Override
    public Account findById(Long id) {
        return delegate.findById(id);
    }

}
