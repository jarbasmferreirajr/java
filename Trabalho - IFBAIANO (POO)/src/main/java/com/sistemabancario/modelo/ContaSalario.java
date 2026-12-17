package com.sistemabancario.modelo;

import com.sistemabancario.excecoes.SaldoInsuficienteException;

public class ContaSalario extends Conta {

    public ContaSalario(String numero, String titular, double saldoInicial) {
        super(numero, titular, saldoInicial);
    }

    @Override
    public void sacar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0)
            throw new SaldoInsuficienteException("Valor inválido.");

        if (valor > getSaldo()) {
            throw new SaldoInsuficienteException("Saque NEGADO. Conta Salário permite saque apenas até o saldo.");
        }
        subtrairSaldo(valor);
        registrarTransacao("Saque", valor);
    }

    @Override
    public void depositar(double valor) {
        if (valor <= 0)
            throw new IllegalArgumentException("Valor inválido.");

        adicionarSaldo(valor);
        registrarTransacao("Depósito", valor);
    }

    @Override
    public void exibirSaldo() {
        System.out.printf("Saldo: R$ %.2f (Sem cheque especial)%n", getSaldo());
    }
}