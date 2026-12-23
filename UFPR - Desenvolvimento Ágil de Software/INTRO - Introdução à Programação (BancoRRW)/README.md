# BancoRRW: sistema bancário com JDBC e MySQL

Trabalho Final da disciplina Introdução à Programação (Prof. Rafael Romualdo Wandresen), da Especialização em Desenvolvimento Ágil de Software da UFPR. O trabalho é o backend de um sistema bancário simplificado: cadastro de clientes, contas correntes e contas investimento, com as regras de cada tipo de conta e a gravação dos dados num banco MySQL por JDBC.

O professor forneceu o diagrama de classes, o projeto NetBeans com os testes em JUnit e o script do banco. A tarefa era escrever as classes do sistema de forma que os testes passassem sem alterar nenhum deles. São 42 testes, e a nota máxima pedia 40 verdes ao mesmo tempo. A implementação deixa os 42 verdes.

## Estrutura

```text
INTRO - Introdução à Programação (BancoRRW)/
├── src/bancorrw/
│   ├── cliente/        # Pessoa (abstrata) e Cliente
│   ├── conta/          # Conta (abstrata), ContaCorrente e ContaInvestimento
│   └── dao/            # interfaces DAO, implementações SQL, DaoFactory e ConnectionFactory
│       └── DataBase.properties.example
├── test/
│   ├── TesteBancoRrw.java   # os 42 testes do trabalho
│   └── TestaAmbiente.java   # confere o JUnit e a conexão com o MySQL
├── Script_DDL.sql           # cria o banco bancorrw com as 4 tabelas
├── UMLTrabalhoFinal.puml    # diagrama de classes (PlantUML)
├── build.xml e nbproject/   # projeto NetBeans (Ant)
└── INTRO_Trabalho_Final_BancoRRW+Relatorio-JARBAS.pdf
```

## O que é de cada um

| Parte | Origem |
|---|---|
| Testes (`TesteBancoRrw`, `TestaAmbiente`), diagrama de classes, `Script_DDL.sql` e projeto NetBeans | Fornecidos pelo professor, sem alteração |
| Interfaces `Dao`, `ClienteDao`, `ContaCorrenteDao`, `ContaInvestimentoDao` e o enum `DaoType` | Fornecidos pelo professor, sem alteração |
| Comandos SQL dentro das classes `*DaoSql` | Já vinham escritos no esqueleto do professor |
| `Pessoa`, `Cliente`, `Conta`, `ContaCorrente`, `ContaInvestimento`, `ConnectionFactory`, `DaoFactory` e os métodos das classes `*DaoSql` | Implementados no trabalho |

O `@author rafae` no cabeçalho das classes vem do esqueleto do professor. A única mudança no projeto NetBeans é o caminho do conector do MySQL no `nbproject/project.properties`: o original apontava para uma pasta da máquina do professor, e agora aponta para `lib/` dentro do projeto.

## Regras de negócio

| Classe | Regra |
|---|---|
| `Conta` | Depósito e saque só aceitam valores maiores que zero. O saldo é privado e só muda por essas operações. |
| `ContaCorrente` | Saque permitido enquanto o saldo não passar do limite negativo. Juros só com saldo negativo: R$ -100 com 5% vira R$ -105. |
| `ContaInvestimento` | O saldo nunca fica abaixo do montante mínimo, e cada depósito precisa ser de pelo menos o depósito mínimo. Rendimento sobre o saldo: R$ 2.000 com 2% vira R$ 2.040. |
| `Cliente` | Só troca de conta corrente se a atual estiver zerada. O saldo total soma a conta corrente e todas as contas investimento. |

A persistência usa o padrão DAO, com `PreparedStatement`, try-with-resources e transação na inclusão das contas, que ocupam mais de uma tabela. O relatório em PDF explica as decisões de implementação, o mapeamento das classes para as tabelas e cada um dos 42 testes.

## Como executar

Precisa do JDK 17 ou mais novo, do MySQL 8 e do NetBeans, que já traz o JUnit 4 e o Hamcrest.

### Passo 1: criar o banco

O comando `source` do MySQL não aceita caminho com espaços ou acentos, então copie o script para uma pasta simples antes. No PowerShell, nesta pasta:

```powershell
New-Item -ItemType Directory -Force C:\Temp | Out-Null
Copy-Item .\Script_DDL.sql C:\Temp\
```

No MySQL Command Line Client, logado como `root`:

```sql
source C:/Temp/Script_DDL.sql
```

É criado o banco `bancorrw` com as tabelas `clientes`, `contas`, `contas_corrente` e `contas_investimento`.

### Passo 2: configurar a conexão

Copie o arquivo de exemplo e coloque a senha do seu MySQL no `db.pwd`:

```powershell
Copy-Item .\src\bancorrw\dao\DataBase.properties.example .\src\bancorrw\dao\DataBase.properties
```

O `DataBase.properties` está no `.gitignore` do repositório, para a senha real nunca ser publicada. O `TestaAmbiente` do professor usa `root` como usuário e senha direto no código; se a sua senha for outra, só ele falha, e o `TesteBancoRrw` continua valendo.

### Passo 3: o conector do MySQL

Baixe o [mysql-connector-j-8.3.0.jar](https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar) e coloque numa pasta `lib` dentro deste projeto, que é onde o `project.properties` procura. A pasta `lib/` também está no `.gitignore`. Para usar outra versão, aponte o JAR em **Properties > Libraries** no NetBeans.

### Passo 4: rodar os testes

Abra esta pasta como projeto no NetBeans. Em **Test Packages**, clique com o botão direito em `TesteBancoRrw.java` e escolha **Test File** (Ctrl+F6). A janela **Test Results** mostra os 42 testes.

O **Test Project** (Alt+F6) não serve aqui: ele só executa as classes cujo nome termina em `Test`, e as do professor se chamam `TesteBancoRrw` e `TestaAmbiente`.

## Resultado

Na entrega, os 42 testes do `TesteBancoRrw` passaram no NetBeans com o MySQL, como mostra a Figura 1 do relatório. Em 23/12/2026, com este projeto do repositório aberto no NetBeans 32 e o JDK 27, passaram de novo os 42, em 4,5 s. Nessa execução, o `TestaAmbiente` passou só no teste do JUnit: os dois testes de conexão deram `Access denied`, porque a senha do MySQL não era `root`, como explica o passo 2. No mesmo dia, o projeto também foi compilado com o JDK 21 e testado fora do NetBeans, com o JUnit 4.13.2, num MariaDB 10.11 com o conector MariaDB Connector/J 2.7.6: passaram os 42 testes do `TesteBancoRrw` e os 3 do `TestaAmbiente`. No MariaDB, o script precisa de dois ajustes, porque ele usa recursos do MySQL 8: trocar `utf8mb4_0900_ai_ci` por `utf8mb4_general_ci` e apagar o trecho `/*!80016 DEFAULT ENCRYPTION='N' */` da primeira linha.

## Sobre o código

O enunciado, os testes, o diagrama, o script do banco e o esqueleto do projeto são do Prof. Rafael Romualdo Wandresen. As classes do sistema e o relatório são do trabalho entregue, e os arquivos estão como foram entregues, com a única mudança do caminho do conector descrita acima.
