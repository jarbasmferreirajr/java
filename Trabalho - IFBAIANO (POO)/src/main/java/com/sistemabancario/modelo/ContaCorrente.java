package com.sistemabancario.modelo;

import com.sistemabancario.excecoes.SaldoInsuficienteException;

public class ContaCorrente extends Conta {
    private double limiteChequeEspecial;
    private double chequeEspecialUtilizado;

    public ContaCorrente(String numero, String titular, double saldoInicial, double limiteChequeEspecial) {
        super(numero, titular, saldoInicial);
        this.limiteChequeEspecial = limiteChequeEspecial;
        this.chequeEspecialUtilizado = 0.0;
    }

    @Override
    public void sacar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0)
            throw new SaldoInsuficienteException("Valor inválido.");

        double disponivel = getSaldo() + (limiteChequeEspecial - chequeEspecialUtilizado);
        if (valor > disponivel) {
            throw new SaldoInsuficienteException("Saque de R$ " + valor + " NEGADO. Limite excedido.");
        }

        if (valor <= getSaldo()) {
            subtrairSaldo(valor);
        } else {
            double usadoDoLimite = valor - getSaldo();
            setSaldo(0);
            chequeEspecialUtilizado += usadoDoLimite;
        }
        registrarTransacao("Saque", valor);
    }

    @Override
    public void depositar(double valor) {
        if (valor <= 0)
            throw new IllegalArgumentException("Valor inválido.");

        double restante = valor;
        if (chequeEspecialUtilizado > 0) {
            double abater = Math.min(restante, chequeEspecialUtilizado);
            chequeEspecialUtilizado -= abater;
            restante -= abater;
        }
        adicionarSaldo(restante);
        registrarTransacao("Depósito", valor);
    }

    @Override
    public void exibirSaldo() {
        System.out.printf("Saldo: R$ %.2f | Limite Disponível: R$ %.2f%n", getSaldo(),
                (limiteChequeEspecial - chequeEspecialUtilizado));
    }
}