package com.atlas.bank.atlas_bank.transaction.service.fee;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component          // CUENTA NORMAL - VERIFICACIÓN
@Order(1)
public class CheckingFeeCalculator implements FeeCalculator{

    @Override
    public boolean supports(String accountType) {
        return "CHACKING".equals(accountType);
    }

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        return amount.multiply( new BigDecimal("0.015")); //amount * 0.015
    }

}
