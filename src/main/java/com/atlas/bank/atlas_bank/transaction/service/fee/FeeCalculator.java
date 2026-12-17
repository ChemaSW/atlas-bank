package com.atlas.bank.atlas_bank.transaction.service.fee;

import java.math.BigDecimal;

public interface FeeCalculator {

    boolean supports(String accountType); //indica a que tipo de cuenta pertenece
    BigDecimal calculate(BigDecimal amount); // calcula la comision de cuentas

}
