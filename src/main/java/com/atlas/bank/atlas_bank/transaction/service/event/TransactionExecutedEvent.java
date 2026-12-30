package com.atlas.bank.atlas_bank.transaction.service.event;

import java.math.BigDecimal;

    //Utilizamos un Record pq es Inmutable y tiene los getters y setters que ocupamos para un evento, ademas de que es mas facil de crear y leer
    // todo. Evento es un objeto que describe algo y que no deberia ser modificable que por supuesto tiene que llevar toda la info que listener va a necesitar
public record TransactionExecutedEvent(
        Long transactionId,
        String type,
        Long sourceAccountId,
        Long targetAccountId,
        BigDecimal amount,
        BigDecimal fee
) {

}
