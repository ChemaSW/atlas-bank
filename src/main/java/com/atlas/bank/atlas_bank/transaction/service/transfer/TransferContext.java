package com.atlas.bank.atlas_bank.transaction.service.transfer;

import com.atlas.bank.atlas_bank.account.model.Account;

import java.math.BigDecimal;

//Este objeto contiene los datos que nosotros necesitamos para ahcer una transferencia
public record TransferContext(Account from, Account to, BigDecimal amount) {//String description
}
