package com.atlas.bank.atlas_bank.transaction.service.listener;

import com.atlas.bank.atlas_bank.transaction.service.event.TransactionExecutedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j //Manejar logs
public class NotificationListener { //Suscriptor de este evento, es decir, va a escuchar cuando se publique un evento de este tipo

    @EventListener //En un proyecto real llamaria a un servicio  que enviaria un emial, un sms o lo que consideren una notificación
    public void onTransactionExecuted(TransactionExecutedEvent event){ //No conoce del Servicio, solo conoce del evento, es decir, de los datos que se publicaron en el evento
        log.info("Enviando comprobante de {} por ${} - transacción #{}",
                event.type(), event.amount(), event.transactionId());
    }

}
