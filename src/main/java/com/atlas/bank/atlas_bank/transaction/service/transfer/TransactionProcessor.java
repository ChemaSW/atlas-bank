package com.atlas.bank.atlas_bank.transaction.service.transfer;

import com.atlas.bank.atlas_bank.transaction.model.Transaction;
import com.atlas.bank.atlas_bank.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

//No solo maneja un contexto, si no que ademas sera una clase abstracta
@RequiredArgsConstructor
public abstract class TransactionProcessor<C> { // Una transacción es generica, puede ser un retiro, un deposito o una transferencia

    //todo, Template method define el esquelo del algoritmo en una clase base, que es "esta", y deja que las subClases, es decir aquellas que heredan de esta clase
    //todo, completen los pasos validate, calculateFee, execute y save que pueden llegar a validar. Usamos un generico en este caso un Record para definir el contexto
    //todo, es decir que datos va a manejar esa operacion


    //Atributo protegido
    // Realizaremos transacciones, es decir, cada servicio va a heredar este atributo, entonces lo necesitamos
        //sino c/u, si creamos una transacción, despues creamos un depósito, despues un retiro, tenemos que añadir este atributo
        // directamente lo añadimos aca, lo que cambia es el contexto
        // (Los datos, una transacción, va a necesitar los datos que pusimos recien. Un retiro va a necesitar otros datos, un depósito otros datos)
        // Cambia el contexto, pero necesitamos el mismo Repo
    protected final TransactionRepository transactionRepository;

    @Transactional //Es una transacción si algo falla se realiza un Rollback
    public Transaction process(C context){ //realiza el patron template method, es decir, el flujo de la transacción
        validate(context);
        BigDecimal fee = calculateFee(context);
        execute(context, fee);
        return save(context, fee);
    }

    protected abstract void validate(C context);
    protected abstract BigDecimal calculateFee(C context);
    protected abstract void execute(C context, BigDecimal fee);
    protected abstract Transaction save(C context, BigDecimal fee);

}
