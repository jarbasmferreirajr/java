package com.sistemabancario.modelo;

import com.sistemabancario.excecoes.SaldoInsuficienteException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Conta {
    private String numero;
    private String titular;
    private double saldo;
    private double saldoInicial; // Guarda o valor original
    private List<String> historico; // Estrutura de dados do extrato

    public Conta(String numero, String titular, double saldoInicial) {
        this.numero = numero;
        this.titular = titular;
        this.saldoInicial = (saldoInicial < 0) ? 0.0 : saldoInicial;
        this.saldo = this.saldoInicial;

        this.historico = new ArrayList<>();
    }

    public String getNumero() {
        return numero;
    }

    public String getTitular() {
        return titular;
    }

    protected double getSaldo() {
        return saldo;
    }

    protected void setSaldo(double valor) {
        this.saldo = valor;
    }

    protected void adicionarSaldo(double v) {
        this.saldo += v;
    }

    protected void subtrairSaldo(double v) {
        this.saldo -= v;
    }

    public String getSaldoFormatado() {
        return String.format("%.2f", saldo);
    }

    // NOVO: Método para formatar o saldo inicial para o extrato
    public String getSaldoInicialFormatado() {
        return String.format("%.2f", saldoInicial);

    }

    // Registra no extrato com data e hora
    protected void registrarTransacao(String tipo, double valor) {
        LocalDateTime agora = LocalDateTime.now();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String registro = String.format("[%s] %s: R$ %.2f", agora.format(formato), tipo, valor);
        historico.add(registro);
    }

    public List<String> getHistorico() {
        return historico;
    }

    public abstract void sacar(double valor) throws SaldoInsuficienteException;

    public abstract void depositar(double valor);

    public abstract void exibirSaldo();

    public void transferir(double valor, Conta destino) throws SaldoInsuficienteException {
        if (destino == null || destino == this) {
            throw new IllegalArgumentException("Conta destino inválida. Escolha uma conta diferente da origem.");
        }
        if (destino instanceof ContaSalario) {
            throw new IllegalArgumentException(String.format(
                    "TRANSFERÊNCIA RECUSADA: Conta Salário (%s) não pode receber transferências.",
                    destino.getNumero()));
        }

        this.sacar(valor);
        destino.depositar(valor);

        // sacar() e depositar() já registram "Saque" e "Depósito" no extrato;
        // esses registros são trocados pelos da transferência, para não duplicar
        this.substituirUltimaTransacao("Transferência Enviada p/ " + destino.getNumero(), valor);
        destino.substituirUltimaTransacao("Transferência Recebida de " + this.getNumero(), valor);
    }

    private void substituirUltimaTransacao(String tipo, double valor) {
        if (!historico.isEmpty()) {
            historico.remove(historico.size() - 1);
        }
        registrarTransacao(tipo, valor);
    }

    @Override
    public String toString() {
        return numero + " - " + titular + " (R$ " + getSaldoFormatado() + ")";
    }
}