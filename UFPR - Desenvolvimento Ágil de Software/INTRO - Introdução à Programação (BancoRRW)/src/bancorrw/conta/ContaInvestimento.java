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
public class ContaInvestimento extends Conta{

    private double taxaRemuneracaoInvestimento;
    private double montanteMinimo;
    private double depositoMinimo;

    public ContaInvestimento(double taxaRemuneracaoInvestimento, double montanteMinimo, double depositoMinimo,
            double saldo, long id, Cliente cliente) throws Exception {
        super(id, cliente, saldo);
        if (saldo < montanteMinimo) {
            throw new Exception("Saldo não pode ser menor que montante mínimo.");
        }
        this.taxaRemuneracaoInvestimento = taxaRemuneracaoInvestimento;
        this.montanteMinimo = montanteMinimo;
        this.depositoMinimo = depositoMinimo;
        // última linha: registra a conta na lista de investimentos do cliente
        if (cliente != null) {
            cliente.addContaInvestimento(this);
        }
    }

    public double getTaxaRemuneracaoInvestimento() {
        return taxaRemuneracaoInvestimento;
    }

    public void setTaxaRemuneracaoInvestimento(double taxaRemuneracaoInvestimento) {
        this.taxaRemuneracaoInvestimento = taxaRemuneracaoInvestimento;
    }

    public double getMontanteMinimo() {
        return montanteMinimo;
    }

    public void setMontanteMinimo(double montanteMinimo) {
        this.montanteMinimo = montanteMinimo;
    }

    public double getDepositoMinimo() {
        return depositoMinimo;
    }

    public void setDepositoMinimo(double depositoMinimo) {
        this.depositoMinimo = depositoMinimo;
    }

    /**
     * Rende o saldo pela taxa de remuneração. Usa o depósito da classe base
     * para não esbarrar na regra de depósito mínimo.
     */
    @Override
    public void aplicaJuros() throws Exception {
        double rendimento = getSaldo() * taxaRemuneracaoInvestimento;
        if (rendimento > 0) {
            super.deposita(rendimento);
        }
    }

    /**
     * O saldo após o saque não pode ficar abaixo do montante mínimo.
     */
    @Override
    public void saca(double valor) throws Exception {
        if (valor > 0 && getSaldo() - valor < montanteMinimo) {
            throw new Exception("Saldo insuficiente para saque. Valor Saque=" + valor
                    + " Saldo=" + getSaldo()
                    + " Montante Minimo=" + montanteMinimo);
        }
        super.saca(valor);
    }

    /**
     * Cada depósito precisa ser de pelo menos o depósito mínimo.
     */
    @Override
    public void deposita(double valor) throws Exception {
        if (valor > 0 && valor < depositoMinimo) {
            throw new Exception("Valor do depóstio não atingiu o mínimo. Valor Depósito=" + valor
                    + " Depóstio Mínimo=" + depositoMinimo);
        }
        super.deposita(valor);
    }
}
