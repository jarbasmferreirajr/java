/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.conta;

import bancorrw.cliente.Cliente;

/**
 *
 * @author rafae
 */
public class ContaCorrente extends Conta{

    private double limite;
    private double taxaJurosLimite;

    public ContaCorrente(double limite, double taxaJurosLimite, long id, Cliente cliente, double saldo) throws Exception {
        super(id, cliente, saldo);
        this.limite = limite;
        this.taxaJurosLimite = taxaJurosLimite;
        // última linha: vincula a conta ao cliente (lança exceção se a conta
        // anterior do cliente não estiver zerada)
        if (cliente != null) {
            cliente.setContaCorrente(this);
        }
    }

    public double getTaxaJurosLimite() {
        return taxaJurosLimite;
    }

    public void setTaxaJurosLimite(double taxaJurosLimite) {
        this.taxaJurosLimite = taxaJurosLimite;
    }

    public double getLimite() {
        return limite;
    }

    public void setLimite(double limite) {
        this.limite = limite;
    }

    /**
     * Juros só incidem quando a conta está usando o limite (saldo negativo).
     */
    @Override
    public void aplicaJuros() throws Exception {
        if (getSaldo() < 0) {
            double juros = -getSaldo() * taxaJurosLimite;
            if (juros > 0) {
                super.saca(juros);
            }
        }
    }

    /**
     * Permite saldo negativo até o valor do limite.
     */
    @Override
    public void saca(double valor) throws Exception {
        if (valor > 0 && getSaldo() - valor < -limite) {
            throw new Exception("Saldo insuficiente na conta."
                    + "\nValor saque=" + valor
                    + "\nSaldo=" + getSaldo()
                    + "\nLimite=" + limite);
        }
        super.saca(valor);
    }
}
