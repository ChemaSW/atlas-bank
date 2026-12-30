package com.atlas.bank.atlas_bank.transaction.service.transfer;

import com.atlas.bank.atlas_bank.account.exception.AccountNotFoundException;
import com.atlas.bank.atlas_bank.account.model.Account;
import com.atlas.bank.atlas_bank.transaction.exception.AccountNotActiveException;
import com.atlas.bank.atlas_bank.transaction.exception.InsufficientFundsException;
import com.atlas.bank.atlas_bank.transaction.model.Transaction;
import com.atlas.bank.atlas_bank.account.repository.AccountRepository;
import com.atlas.bank.atlas_bank.transaction.repository.TransactionRepository;
import com.atlas.bank.atlas_bank.transaction.service.event.TransactionExecutedEvent;
import com.atlas.bank.atlas_bank.transaction.service.factory.TransactionFactory;
import com.atlas.bank.atlas_bank.transaction.service.fee.FeeCalculator;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService extends TransactionProcessor<TransferContext> implements ITransferService {

    private final AccountRepository accountRepository;
    private final List<FeeCalculator> feeCalculators; //Podemos recorrer todas las implementaciones de esta Interfaz
                                    //Programar contra una interfaz significa depender del "qué puede hacer" un objeto, no de "qué clase exacta es".
    private final ApplicationEventPublisher eventPublisher; //lo ocpamos en el contexto al realizar una transaccion


    public TransferService(TransactionRepository transactionRepository,
                           AccountRepository accountRepository,
                           List<FeeCalculator> feeCalculators,
                           ApplicationEventPublisher eventPublisher //interfaz de sprint
    ) {
        super(transactionRepository);
        this.accountRepository = accountRepository;
        this.feeCalculators = feeCalculators;
        this.eventPublisher = eventPublisher;
    }

    //-- God-Services --
    @Override
    @Transactional
    public Transaction execute(Long fromId, Long toId, BigDecimal amount){ //cuenta origen a cuenta destino, monto, metodo de transferir dinero
            //buscar cuentas
        Account from = accountRepository.findById(fromId)
                .orElseThrow(() -> new AccountNotFoundException(fromId));

        Account to = accountRepository.findById(toId)
                .orElseThrow(() -> new AccountNotFoundException(toId));

            //procesar transaccion
        Transaction transaction = process(new TransferContext(from, to, amount));

            //publicar evento con los datos de la transaccion, para que otros servicios puedan reaccionar a este evento
        eventPublisher.publishEvent( new TransactionExecutedEvent( //crea una nueva transaccion de acuerdo a un evento
                transaction.getId(),
                transaction.getType(),
                transaction.getSourceAccountId(),
                transaction.getTargetAccountId(),
                transaction.getAmount(),
                transaction.getFee()
        ));

        return transaction;
    }

    @Override
    protected void validate(TransferContext ctx) {
        // validar que la cuenta este activa por mefio de string
        if(!"ACTIVE".equals(ctx.from().getStatus())){
            throw new AccountNotActiveException(ctx.from().getId(), ctx.from().getStatus());
        }
        if(!"ACTIVE".equals(ctx.to().getStatus())){
            throw new AccountNotActiveException(ctx.to().getId(), ctx.to().getStatus());
        }

        // validar los fondos
        if(ctx.from().getBalance().compareTo(ctx.amount()) < 0){ //si la cuentade origen comparado con el monto que quiero transferir me da un numero negativo
            throw new InsufficientFundsException(ctx.from().getId(), ctx.from().getBalance(), ctx.amount());
        }
    }

    @Override
    protected BigDecimal calculateFee(TransferContext ctx) {
        // calcular comisiones // este metodo respeta un principio SOLID, el de O (Abierto/Cerrado)
        return feeCalculators.stream()
                .filter( fc -> fc.supports(ctx.from().getType())) //support es una validación boleana, en este caso determinara a que tipo de cuenta pertenece
                .findFirst()//toma la primera que diga si
                .orElseThrow( () -> new RuntimeException("No hay calculador para el tipo "+ ctx.from().getType())) //Error de sistema, no es un error del usuario, se puede considerar como un bug
                .calculate(ctx.amount());//realiza el calculo correspondiente de acuerdo a la cuenta que se filtro
    }

    @Override
    protected void execute(TransferContext ctx, BigDecimal fee) {
        // actualizacion de saldos
        ctx.from().setBalance(ctx.from().getBalance().subtract(ctx.amount()).subtract(fee));
        ctx.to().setBalance(ctx.to().getBalance().add(ctx.amount()));
        accountRepository.save(ctx.from());
        accountRepository.save(ctx.to());
    }

    @Override
    protected Transaction save(TransferContext context, BigDecimal fee) {
        // crear transaccion
            //Refactorizamos la creacion de la transaccion a una clase Factory, para no tener que repetir el mismo codigo en varios lugares
        Transaction transaction = TransactionFactory.createTransfer(context, fee);
        return transactionRepository.save(transaction);
    }
}
