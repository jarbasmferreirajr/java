/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bancorrw.cliente;

import bancorrw.conta.ContaCorrente;
import bancorrw.conta.ContaInvestimento;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author rafae
 */
public class Cliente extends Pessoa{

    private List<ContaInvestimento> contasInvestimento;
    private ContaCorrente contaCorrente;
    private String cartaoCredito;

    public Cliente(long id, String nome, String cpf, LocalDate dataNascimento, String cartaoCredito) {
        super(id, nome, cpf, dataNascimento);
        this.cartaoCredito = cartaoCredito;
        this.contasInvestimento = new ArrayList<>();
    }

    public ContaCorrente getContaCorrente() {
        return contaCorrente;
    }

    /**
     * Troca a conta corrente do cliente. Só é permitido se a conta atual
     * (caso exista) estiver com saldo zerado.
     */
    public void setContaCorrente(ContaCorrente contaCorrente) throws Exception {
        if (this.contaCorrente != null
                && this.contaCorrente != contaCorrente
                && this.contaCorrente.getSaldo() != 0) {
            throw new Exception("Não pode modificar a conta corrente, pois saldo da original não está zerado. "
                    + "Para fazer isso primeiro zere o saldo da conta do cliente. Saldo="
                    + this.contaCorrente.getSaldo());
        }
        this.contaCorrente = contaCorrente;
    }

    public List<ContaInvestimento> getContasInvestimento() {
        return Collections.unmodifiableList(contasInvestimento);
    }

    public void addContaInvestimento(ContaInvestimento contaInvestimento) {
        contasInvestimento.add(contaInvestimento);
    }

    /**
     * Soma do saldo da conta corrente (se houver) com o saldo de todas as
     * contas investimento do cliente.
     */
    public double getSaldoTotalCliente() {
        double total = 0.0;
        if (contaCorrente != null) {
            total += contaCorrente.getSaldo();
        }
        for (ContaInvestimento conta : contasInvestimento) {
            total += conta.getSaldo();
        }
        return total;
    }

    public String getCartaoCredito() {
        return cartaoCredito;
    }

    public void setCartaoCredito(String cartaoCredito) {
        this.cartaoCredito = cartaoCredito;
    }
}
