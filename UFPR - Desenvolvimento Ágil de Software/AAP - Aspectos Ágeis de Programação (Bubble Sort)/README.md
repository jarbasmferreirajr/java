# Bubble Sort em código limpo

Trabalho Final da disciplina Aspectos Ágeis de Programação (Prof. Ms. Daniel Francisco Wandarti), da Especialização em Desenvolvimento Ágil de Software da UFPR. O enunciado pedia uma versão em código limpo de um Bubble Sort em Java, com pelo menos três alterações e a explicação de cada uma. O ponto de partida foi o código fornecido com o enunciado: a versão otimizada do [Bubble Sort do GeeksforGeeks](https://www.geeksforgeeks.org/bubble-sort/), que encerra a ordenação assim que uma passada pelo array termina sem nenhuma troca.

Foram feitas oito alterações, e o algoritmo continua o mesmo: os laços percorrem as mesmas posições, as comparações e as trocas acontecem na mesma ordem e a parada antecipada foi mantida. O que mudou foi a forma do código.

## As alterações

| Nº | Alteração | O que mudou | Referência |
|---|---|---|---|
| 1 | Nomes que revelam a intenção | `arr`, `i` e `n - i` passam a dizer o que guardam: `numbers`, `sortedCount` e `unsortedLength` | Código Limpo, cap. 2 |
| 2 | Um só idioma nos identificadores | `trocado` vira `swapped`; tudo em inglês, como a API do Java | Código Limpo, cap. 2 |
| 3 | Sem parâmetros redundantes | Saem `n` e `size`: o array já tem `length` | Código Limpo, cap. 3 |
| 4 | Métodos pequenos, com uma responsabilidade | `bubbleSort` se divide em `sort`, `bubbleLargestToEnd` e `swap` | Código Limpo, cap. 3 e 4 |
| 5 | Condições diretas e `if` sempre com chaves | `trocado == false` vira `!swapped`, entre chaves | Google Java Style 4.1.1 |
| 6 | Variáveis no menor escopo possível | Cada variável é declarada onde é usada, uma por declaração | Código Limpo, cap. 5; Google 4.8.2 |
| 7 | Sem comentários redundantes nem código sem uso | Saem o import não usado, os comentários que repetem o código e o `printArray` | Código Limpo, cap. 4 |
| 8 | Formatação no padrão da linguagem | Chaves no estilo K&R e arrays declarados como `int[]` | Código Limpo, cap. 5; Google 4.1.2 e 4.8.3.2 |

Com isso, o maior método da classe caiu de 23 para 10 linhas, e o aninhamento de blocos, de 3 para 2 níveis. O relatório em PDF mostra o trecho de antes e de depois de cada alteração e traz o código completo das duas versões.

## Como executar

Com o JDK 11 ou mais novo, nesta pasta:

```powershell
java BubbleSort.java
```

```text
Array ordenado: [11, 12, 22, 25, 34, 64, 90]
```

## Como o comportamento foi conferido

Na entrega, as duas versões ordenaram os mesmos 10.007 arrays: 7 casos de borda (array vazio, um elemento, dois elementos invertidos, já ordenado, em ordem decrescente, todos iguais e os valores extremos de `int`) e 10.000 arrays aleatórios com até 50 elementos, incluindo negativos e repetidos. Cada resultado foi comparado com o da outra versão e com o `Arrays.sort` da biblioteca padrão, sem nenhuma divergência. A versão refatorada compila sem nenhum aviso com `javac -Xlint:all`, o que foi conferido de novo com o JDK 21 em dezembro de 2026.

## Sobre o código

O código original é o exemplo do GeeksforGeeks fornecido com o enunciado, e o crédito está no comentário da classe. A refatoração e o relatório são do trabalho entregue. O arquivo foi entregue com o nome da disciplina e passou a se chamar `BubbleSort.java`, porque em Java o nome do arquivo precisa ser o da classe pública; o conteúdo está como foi entregue.
