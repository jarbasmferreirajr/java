package com.sistemabancario;

import com.sistemabancario.modelo.*;
import com.sistemabancario.excecoes.SaldoInsuficienteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    // Lista para guardar todas as contas criadas
    private static List<Conta> contas = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== MINI SISTEMA BANCÁRIO =====");
            System.out.println("1 - Criar Conta Corrente");
            System.out.println("2 - Criar Conta Poupança");
            System.out.println("3 - Criar Conta Salário");
            System.out.println("4 - Depositar");
            System.out.println("5 - Sacar");
            System.out.println("6 - Transferir");
            System.out.println("7 - Aplicar Rendimento (Poupança)");
            System.out.println("8 - Ver Todas as Contas");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {
                    case 1 -> criarContaCorrente();
                    case 2 -> criarContaPoupanca();
                    case 3 -> criarContaSalario();
                    case 4 -> realizarDeposito();
                    case 5 -> realizarSaque();
                    case 6 -> realizarTransferencia();
                    case 7 -> aplicarRendimento();
                    case 8 -> listarContas();
                    case 0 -> System.out.println("Saindo do sistema...");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: Digite apenas números.");
            }
        }
        scanner.close();
    }

    // --- MÉTODOS AUXILIARES PARA O MENU ---

    private static void criarContaCorrente() {
        System.out.print("Nome do titular: ");
        String nome = scanner.nextLine();
        System.out.print("Saldo inicial: ");
        double saldo = Double.parseDouble(scanner.nextLine());
        System.out.print("Limite de cheque especial: ");
        double limite = Double.parseDouble(scanner.nextLine());

        String numero = "CC-" + (contas.size() + 1);
        contas.add(new ContaCorrente(numero, nome, saldo, limite));
        System.out.println("Conta Corrente criada com sucesso! Número: " + numero);
    }

    private static void criarContaPoupanca() {
        System.out.print("Nome do titular: ");
        String nome = scanner.nextLine();
        System.out.print("Saldo inicial: ");
        double saldo = Double.parseDouble(scanner.nextLine());

        String numero = "CP-" + (contas.size() + 1);
        contas.add(new ContaPoupanca(numero, nome, saldo));
        System.out.println("Conta Poupança criada com sucesso! Número: " + numero);
    }

    private static void criarContaSalario() {
        System.out.print("Nome do titular: ");
        String nome = scanner.nextLine();
        System.out.print("Saldo inicial: ");
        double saldo = Double.parseDouble(scanner.nextLine());

        String numero = "CS-" + (contas.size() + 1);
        contas.add(new ContaSalario(numero, nome, saldo));
        System.out.println("Conta Salário criada com sucesso! Número: " + numero);
    }

    private static void realizarDeposito() {
        Conta conta = buscarConta();
        if (conta != null) {
            System.out.print("Valor do depósito: ");
            double valor = Double.parseDouble(scanner.nextLine());
            try {
                conta.depositar(valor);
            } catch (IllegalArgumentException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
    }

    private static void realizarSaque() {
        Conta conta = buscarConta();
        if (conta != null) {
            System.out.print("Valor do saque: ");
            double valor = Double.parseDouble(scanner.nextLine());
            try {
                conta.sacar(valor);
            } catch (SaldoInsuficienteException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
    }

    private static void realizarTransferencia() {
        System.out.println("--- Conta de Origem ---");
        Conta origem = buscarConta();

        System.out.println("--- Conta de Destino ---");
        Conta destino = buscarConta();

        if (origem != null && destino != null) {
            System.out.print("Valor da transferência: ");
            double valor = Double.parseDouble(scanner.nextLine());
            try {
                origem.transferir(valor, destino);
            } catch (IllegalArgumentException e) {
                System.out.println("ERRO: " + e.getMessage());
            } catch (SaldoInsuficienteException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
    }

    private static void aplicarRendimento() {
        Conta conta = buscarConta();
        if (conta instanceof ContaPoupanca poupanca) {
            System.out.print("Valor aplicado (quanto do saldo vai render): ");
            double valor = Double.parseDouble(scanner.nextLine());
            try {
                double rendimento = poupanca.aplicarRendimento(valor);
                System.out.printf("Rendimento de R$ %.2f aplicado.%n", rendimento);
            } catch (SaldoInsuficienteException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        } else if (conta != null) {
            System.out.println("Erro: Apenas contas do tipo Poupança possuem rendimento.");
        }
    }

    private static void listarContas() {
        System.out.println("\n--- LISTA DE CONTAS ---");
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
        } else {
            for (Conta c : contas) {
                c.exibirSaldo();
                System.out.println("-----------------------");
            }
        }
    }

    // Método para encontrar uma conta pelo número digitado
    private static Conta buscarConta() {
        System.out.print("Digite o número da conta (ex: CC-1): ");
        String numero = scanner.nextLine();
        for (Conta c : contas) {
            if (c.getNumero().equalsIgnoreCase(numero)) {
                return c;
            }
        }
        System.out.println("Conta não encontrada!");
        return null;
    }
}