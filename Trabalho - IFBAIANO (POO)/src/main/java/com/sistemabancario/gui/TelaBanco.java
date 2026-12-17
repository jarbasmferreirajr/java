package com.sistemabancario.gui;

import com.sistemabancario.modelo.*;
import com.sistemabancario.excecoes.SaldoInsuficienteException;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TelaBanco extends JFrame {

    private List<Conta> contas = new ArrayList<>();

    private JTextField campoNome;
    private JTextField campoSaldo;
    private JTextField campoLimite;
    private JComboBox<String> comboTipoConta;

    private JComboBox<Conta> comboContaOrigem;
    private JComboBox<Conta> comboContaDestino;
    private JTextField campoValor;

    private JTextArea areaLog;

    public TelaBanco() {
        setTitle("Mini Sistema Bancário - IFBAIANO");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- CONFIGURAÇÃO DO ÍCONE PERSONALIZADO DO BANCO ---
        try {
            String caminhoImagem = "src/main/resources/logo-my-bank.jpg";
            java.io.File arquivo = new java.io.File(caminhoImagem);

            if (arquivo.exists()) {
                java.awt.Image imagem = javax.imageio.ImageIO.read(arquivo);
                setIconImage(imagem);
            } else {
                System.out.println("Aviso: Imagem não encontrada no caminho: " + arquivo.getAbsolutePath());
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar a imagem: " + e.getMessage());
        }

        // Painel Superior
        JPanel painelCadastro = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        painelCadastro.setBorder(BorderFactory.createTitledBorder("Cadastrar Nova Conta"));

        painelCadastro.add(new JLabel("Tipo:"));
        comboTipoConta = new JComboBox<>(new String[] { "Conta Corrente", "Conta Poupança", "Conta Salário" });
        painelCadastro.add(comboTipoConta);

        painelCadastro.add(new JLabel("Titular:"));
        campoNome = new JTextField(10);
        painelCadastro.add(campoNome);

        painelCadastro.add(new JLabel("Saldo Inicial:"));
        campoSaldo = new JTextField(7);
        painelCadastro.add(campoSaldo);

        painelCadastro.add(new JLabel("Limite (C. Corrente):"));
        campoLimite = new JTextField(5);
        painelCadastro.add(campoLimite);

        JButton btnCriar = new JButton("Criar Conta");
        painelCadastro.add(btnCriar);

        add(painelCadastro, BorderLayout.NORTH);

        // PAINEL CENTRAL: OPERAÇÕES e LOGO
        JPanel painelOperacoes = new JPanel(new BorderLayout(10, 10));
        painelOperacoes.setBorder(BorderFactory.createTitledBorder("Operações"));

        // Linha 1: Seleção de Contas e Valor
        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        linha1.add(new JLabel("Conta Origem:"));
        comboContaOrigem = new JComboBox<>();
        comboContaOrigem.setPreferredSize(new Dimension(180, 25));
        linha1.add(comboContaOrigem);

        linha1.add(new JLabel("Conta Destino:"));
        comboContaDestino = new JComboBox<>();
        comboContaDestino.setPreferredSize(new Dimension(180, 25));
        linha1.add(comboContaDestino);

        linha1.add(new JLabel("Valor: R$"));
        campoValor = new JTextField(8);
        linha1.add(campoValor);

        painelOperacoes.add(linha1, BorderLayout.NORTH);

        // --- LOGO NO CENTRO ---
        try {
            java.io.File arquivoLogo = new java.io.File("src/main/resources/logo-my-bank.jpg");
            if (arquivoLogo.exists()) {
                java.awt.Image imgOriginal = javax.imageio.ImageIO.read(arquivoLogo);
                java.awt.Image imgRedimensionada = imgOriginal.getScaledInstance(150, 150, java.awt.Image.SCALE_SMOOTH);
                JLabel labelLogo = new JLabel(new ImageIcon(imgRedimensionada));
                labelLogo.setHorizontalAlignment(SwingConstants.CENTER);
                labelLogo.setPreferredSize(new Dimension(150, 150)); // Trava o tamanho para não achatar
                painelOperacoes.add(labelLogo, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar o logo no centro da tela.");
        }

        // Linha 2: Botões de Ação
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnDepositar = new JButton("Depositar");
        JButton btnSacar = new JButton("Sacar");
        JButton btnTransferir = new JButton("Transferir");
        JButton btnRendimento = new JButton("Render Poupança");
        JButton btnSaldo = new JButton("Exibir Saldo");
        JButton btnExtrato = new JButton("Exibir Extrato");

        linha2.add(btnDepositar);
        linha2.add(btnSacar);
        linha2.add(btnTransferir);
        linha2.add(btnRendimento);
        linha2.add(btnSaldo);
        linha2.add(btnExtrato);

        painelOperacoes.add(linha2, BorderLayout.SOUTH);
        add(painelOperacoes, BorderLayout.CENTER);

        // Painel Inferior (Histórico)
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 14));
        areaLog.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(areaLog);
        // --- Fixa a altura do histórico em 180 pixels ---
        scrollPane.setPreferredSize(new Dimension(900, 180));
        scrollPane.setBorder(BorderFactory.createTitledBorder("Histórico do Sistema"));
        add(scrollPane, BorderLayout.SOUTH);

        // ==========================================
        // AÇÕES DOS BOTÕES
        // ==========================================

        btnCriar.addActionListener(e -> {
            try {
                String tipo = (String) comboTipoConta.getSelectedItem();
                String nome = campoNome.getText().trim();
                if (nome.isEmpty())
                    throw new IllegalArgumentException("O nome não pode estar vazio.");

                double saldo = Double.parseDouble(campoSaldo.getText().replace(",", "."));
                String prefixo = tipo.equals("Conta Corrente") ? "CC-"
                        : tipo.equals("Conta Poupança") ? "CP-" : "CS-";
                String numero = prefixo + (contas.size() + 1);
                Conta novaConta = null;

                if (tipo.equals("Conta Corrente")) {
                    double limite = campoLimite.getText().isEmpty() ? 0.0
                            : Double.parseDouble(campoLimite.getText().replace(",", "."));
                    novaConta = new ContaCorrente(numero, nome, saldo, limite);
                } else if (tipo.equals("Conta Poupança")) {
                    novaConta = new ContaPoupanca(numero, nome, saldo);
                } else if (tipo.equals("Conta Salário")) {
                    novaConta = new ContaSalario(numero, nome, saldo);
                }

                if (novaConta != null) {
                    contas.add(novaConta);
                    log(">> " + tipo + " criada! Nº: " + numero + " | Titular: " + nome);
                    atualizarCombos();
                    campoNome.setText("");
                    campoSaldo.setText("");
                    campoLimite.setText("");
                }
            } catch (NumberFormatException ex) {
                mostrarErro("Preencha os valores numéricos corretamente.");
            } catch (IllegalArgumentException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        btnDepositar.addActionListener(e -> {
            Conta conta = (Conta) comboContaOrigem.getSelectedItem();
            if (conta == null)
                return;
            try {
                double valor = Double.parseDouble(campoValor.getText().replace(",", "."));
                conta.depositar(valor);
                log(">> Depósito de R$ " + valor + " na conta " + conta.getNumero());
            } catch (Exception ex) {
                mostrarErro("Valor inválido.");
            }
        });

        btnSacar.addActionListener(e -> {
            Conta conta = (Conta) comboContaOrigem.getSelectedItem();
            if (conta == null)
                return;
            try {
                double valor = Double.parseDouble(campoValor.getText().replace(",", "."));
                conta.sacar(valor);
                log(">> Saque de R$ " + valor + " na conta " + conta.getNumero());
            } catch (NumberFormatException ex) {
                mostrarErro("Valor inválido.");
            } catch (SaldoInsuficienteException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        btnTransferir.addActionListener(e -> {
            Conta origem = (Conta) comboContaOrigem.getSelectedItem();
            Conta destino = (Conta) comboContaDestino.getSelectedItem();
            if (origem == null || destino == null)
                return;

            try {
                double valor = Double.parseDouble(campoValor.getText().replace(",", "."));
                origem.transferir(valor, destino);
                log(">> Transferência de R$ " + valor + " de " + origem.getNumero() + " para " + destino.getNumero());
            } catch (NumberFormatException ex) {
                mostrarErro("Valor inválido.");
            } catch (IllegalArgumentException ex) {
                mostrarErro(ex.getMessage());
            } catch (SaldoInsuficienteException ex) {
                mostrarErro(ex.getMessage());
            }
        });

        btnRendimento.addActionListener(e -> {
            Conta conta = (Conta) comboContaOrigem.getSelectedItem();
            if (conta instanceof ContaPoupanca) {
                try {
                    double valor = Double.parseDouble(campoValor.getText().replace(",", "."));
                    double rendimento = ((ContaPoupanca) conta).aplicarRendimento(valor);
                    log(String.format(">> Rendimento de R$ %.2f (%.1f%% sobre R$ %.2f) aplicado na conta %s",
                            rendimento, ContaPoupanca.getTaxaRendimento() * 100, valor, conta.getNumero()));
                } catch (NumberFormatException ex) {
                    mostrarErro("Valor inválido.");
                } catch (SaldoInsuficienteException ex) {
                    mostrarErro(ex.getMessage());
                }
            } else {
                mostrarErro("Apenas Contas Poupança rendem juros.");
            }
        });

        btnSaldo.addActionListener(e -> {
            Conta conta = (Conta) comboContaOrigem.getSelectedItem();
            if (conta != null) {
                log("----- SALDO ATUAL -----");
                log("Conta: " + conta.getNumero() + " | Titular: " + conta.getTitular());
                log("Saldo: R$ " + conta.getSaldoFormatado());
                log("-----------------------");
            }
        });

        btnExtrato.addActionListener(e -> {
            Conta conta = (Conta) comboContaOrigem.getSelectedItem();
            if (conta != null) {
                List<String> extrato = conta.getHistorico();

                if (extrato.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nenhuma transação realizada nesta conta.", "Extrato Vazio",
                            JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                StringBuilder sb = new StringBuilder();
                sb.append("EXTRATO - Conta: ").append(conta.getNumero()).append("\n");
                sb.append("Titular: ").append(conta.getTitular()).append("\n");

                sb.append("Saldo Inicial: R$ ").append(conta.getSaldoInicialFormatado()).append("\n");
                sb.append("----------------------------------------\n");

                for (String transacao : extrato) {
                    sb.append(transacao).append("\n");
                }

                sb.append("----------------------------------------\n");
                sb.append("SALDO ATUAL: R$ ").append(conta.getSaldoFormatado()).append("\n");

                JTextArea areaExtrato = new JTextArea(sb.toString());
                areaExtrato.setEditable(false);
                areaExtrato.setFont(new Font("Monospaced", Font.PLAIN, 12));
                areaExtrato.setLineWrap(true); // Quebra a linha automaticamente
                areaExtrato.setWrapStyleWord(true); // Não corta as palavras no meio
                JScrollPane scroll = new JScrollPane(areaExtrato);
                scroll.setPreferredSize(new Dimension(400, 300));

                JOptionPane.showMessageDialog(this, scroll, "Extrato Bancário", JOptionPane.PLAIN_MESSAGE);
                log(">> Extrato visualizado para a conta " + conta.getNumero());
            }
        });
    }

    private void atualizarCombos() {
        comboContaOrigem.removeAllItems();
        comboContaDestino.removeAllItems();
        for (Conta c : contas) {
            comboContaOrigem.addItem(c);
            comboContaDestino.addItem(c);
        }
    }

    private void log(String mensagem) {
        areaLog.append(mensagem + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Aviso", JOptionPane.WARNING_MESSAGE);
        log("ERRO: " + mensagem);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaBanco().setVisible(true);
        });
    }
}