package com.sistemabancario.modelo;

import com.sistemabancario.excecoes.SaldoInsuficienteException;

public class ContaPoupanca extends Conta {
    private static final double TAXA_RENDIMENTO = 0.005; // 0,5%

    public ContaPoupanca(String numero, String titular, double saldoInicial) {
        super(numero, titular, saldoInicial);
    }

    @Override
    public void sacar(double valor) throws SaldoInsuficienteException {
        if (valor <= 0)
            throw new SaldoInsuficienteException("Valor inválido.");

        if (valor > getSaldo()) {
            throw new SaldoInsuficienteException("Saldo insuficiente na Poupança.");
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

    // O valor aplicado é a parte do saldo que vai render; o rendimento é creditado na conta
    public double aplicarRendimento(double valorAplicado) throws SaldoInsuficienteException {
        if (valorAplicado <= 0)
            throw new SaldoInsuficienteException("Valor inválido.");
        if (valorAplicado > getSaldo())
            throw new SaldoInsuficienteException("O valor aplicado não pode ser maior que o saldo da Poupança.");

        double rendimento = valorAplicado * TAXA_RENDIMENTO;
        adicionarSaldo(rendimento);
        registrarTransacao("Rendimento", rendimento);
        return rendimento;
    }

    public static double getTaxaRendimento() {
        return TAXA_RENDIMENTO;
    }

    @Override
    public void exibirSaldo() {
        System.out.printf("Saldo: R$ %.2f (Taxa rendimento: %.2f%%)%n", getSaldo(), TAXA_RENDIMENTO * 100);
    }
}