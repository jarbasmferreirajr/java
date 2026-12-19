# 🏦 Mini Sistema Bancário - Java POO

Trabalho da disciplina de Programação Orientada a Objetos (POO) do IFBAIANO.

Este projeto consiste em um mini sistema bancário desenvolvido em Java, aplicando os pilares da Programação Orientada a Objetos (POO). O sistema evoluiu para uma aplicação desktop completa com Interface Gráfica (GUI), incluindo tratamento robusto de exceções, estruturas de dados dinâmicas para emissão de extratos e foco em uma boa experiência do usuário (UX).

## 🚀 Funcionalidades

O sistema permite o gerenciamento de três tipos específicos de contas, com regras de negócio próprias:

- **Conta Corrente:** Possui limite de cheque especial configurável. O sistema controla o valor utilizado e o limite disponível, permitindo saques mesmo com saldo zerado (respeitando o limite).
- **Conta Poupança:** Permite a aplicação de rendimento (juros) sobre um valor informado, com base em uma taxa fixa predefinida (0,5%). O valor aplicado deve ser positivo e não pode ser maior que o saldo da conta.
- **Conta Salário:** Possui regras restritivas. Não permite saldo negativo (saque apenas até o limite do saldo) e não pode ser utilizada como conta de destino para transferências.
- **Operações Comuns:** Saque, Depósito, Transferência (exceto para Conta Salário) e Consulta de Saldo.
- **Extrato Bancário Completo:** Histórico detalhado via `ArrayList` que exibe o Saldo Inicial, todas as transações realizadas (com data, hora, tipo e valor) e o Saldo Atual ao final.
- **Interface Gráfica (GUI):** Tela interativa construída com Java Swing, com design limpo, log de sistema em tempo real e ícones personalizados.

## 🧠 Conceitos de POO e Estruturas Aplicadas

O projeto foi desenhado para aplicar as melhores práticas de orientação a objetos:

- **Herança e Classe Abstrata:** A classe `Conta` é abstrata e dita o "contrato" básico (métodos `sacar`, `depositar`, `exibirSaldo`). As classes `ContaCorrente`, `ContaPoupanca` e `ContaSalario` herdam desta base e implementam suas regras específicas.
- **Encapsulamento:** Atributos sensíveis, como o `saldo`, `saldoInicial` e o `historico`, são declarados como `private`. A modificação ocorre apenas por métodos controlados (`getSaldo`, `adicionarSaldo`), garantindo a integridade dos dados.
- **Polimorfismo:** A classe base `Conta` atua como tipo de referência para a lista de contas e para operações de transferência, permitindo que o sistema lide com diferentes tipos de conta de forma genérica.
- **Tratamento de Exceções:** Criação de uma exceção customizada (`SaldoInsuficienteException`) para lidar com tentativas de saques sem saldo/limite. O sistema captura erros de digitação (valores não numéricos) e violações de regras de negócio sem quebrar a aplicação.
- **Coleções (Collections API):** Uso de `List` e `ArrayList` para armazenar o histórico de transações (extrato) de cada conta e para gerenciar dinamicamente as contas criadas na interface gráfica.

## 📁 Estrutura de Pastas

O projeto está organizado em pacotes (packages) para manter o código limpo e separado por responsabilidades:

```text
src/main/
│
├── java/com/sistemabancario/
│   ├── excecoes/
│   │   └── SaldoInsuficienteException.java   # Exceção customizada de negócio
│   │
│   ├── modelo/
│   │   ├── Conta.java                        # Classe abstrata base
│   │   ├── ContaCorrente.java
│   │   ├── ContaPoupanca.java
│   │   └── ContaSalario.java
│   │
│   ├── gui/
│   │   └── TelaBanco.java                    # Interface gráfica (Java Swing)
│   │
│   └── Main.java                             # Versão console (opcional/testes)
│
└── resources/
    └── logo-my-bank.jpg                      # Logo utilizado na interface
```

## 🛠️ Tecnologias Utilizadas

- Java (JDK 16+)
- Java Swing (Interface Gráfica e UX)
- VS Code (IDE utilizada para o desenvolvimento)
- SonarQube (Análise estática de código para boas práticas)

## ⚙️ Como Executar

1. Certifique-se de ter o Java (JDK 16 ou superior) instalado e configurado na sua máquina.
2. Clone o repositório ou baixe os arquivos fonte.
3. Abra o projeto em sua IDE de preferência (VS Code, IntelliJ, Eclipse). **Importante:** abra a pasta raiz do projeto para que o caminho da imagem (`src/main/resources/...`) seja reconhecido.
4. Para abrir a interface gráfica, localize o arquivo `TelaBanco.java` (dentro de `src/main/java/com/sistemabancario/gui/`) e execute o método `main` presente nele.
5. Para testar a versão via terminal, localize o arquivo `Main.java` e execute o método `main`.

Também é possível compilar e executar pelo terminal. No PowerShell, na pasta raiz do projeto:

````powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
java -cp out com.sistemabancario.gui.TelaBanco
````

Para a versão de console, troque a última linha por `java -cp out com.sistemabancario.Main`.

## 🖼️ Créditos

O logo (`logo-my-bank.jpg`) é uma imagem gratuita do [Magnific (antigo Freepik)](https://www.magnific.com/br/fotos-vetores-gratis/logo-banco/2#uuid=47d8f51d-bfae-4e73-ac98-0ae967b4f246).
