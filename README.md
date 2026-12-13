# Ludus F12

**Calculadora financeira para Android · Versão 0.4.1 · Ludus Creative Lab**

Quanto vou pagar por mês? Quanto desse dinheiro vai para os juros? Quanto ainda vou dever depois de um ano? A Ludus F12 ajuda a responder a essas perguntas mostrando como uma dívida diminui a cada pagamento.

![Tela da Ludus F12 com a prestação mensal de R$ 1.807,62 e os valores usados no cálculo](docs/imagens/calculadora.webp)

*Tela da versão 0.4.0 durante um teste no BlueStacks, programa que permite usar aplicativos Android no computador.*

## Por que criei a calculadora

Quando olhamos apenas o valor da prestação, fica difícil entender o custo de um financiamento. Criei a Ludus F12 para que estudantes e outras pessoas interessadas em matemática financeira possam mudar os números, comparar resultados e acompanhar o cálculo desde a primeira parcela até a última.

O projeto também é uma forma de estudar programação para Android a partir de um problema do dia a dia. Um dos desafios foi fazer os valores em centavos da tabela somarem exatamente o total mostrado na calculadora.

## Experimente um financiamento

Imagine que você vai financiar **R$ 50.000,00 em 36 meses**, com juros de **1,5% ao mês**. Para fazer a simulação, abra o menu **☰ F12**, escolha **SAC × PRICE** e siga estes passos.

1. Em **Capital**, digite `50000`. Esse é o valor emprestado.
2. Em **Taxa por período (%)**, digite `1,5`. Neste exemplo, cada período é um mês.
3. Em **Parcelas**, digite `36` e toque em **Comparar**.

## Como entender o resultado

![Comparação dos juros e dos totais pagos nos sistemas SAC e PRICE](docs/imagens/comparacao.webp)

*Comparação feita na versão 0.4.0. A versão 0.4.1 mantém esses totais e ajusta a distribuição dos centavos nas parcelas.*

| Sistema | Primeira parcela | Juros ao longo dos 36 meses | Total pago |
|---|---:|---:|---:|
| SAC | R$ 2.138,89 | R$ 13.875,00 | R$ 63.875,00 |
| PRICE | R$ 1.807,62 | R$ 15.074,31 | R$ 65.074,31 |

No **SAC**, a parte da prestação que reduz a dívida é praticamente igual todos os meses. Essa parte se chama **amortização**. À medida que a dívida diminui, os juros caem e as prestações ficam menores.

Na **PRICE**, a prestação se mantém estável, com possíveis ajustes de centavos. No primeiro mês, dos R$ 1.807,62 pagos, R$ 750,00 cobrem os juros e R$ 1.057,62 reduzem a dívida. O saldo passa a ser R$ 48.942,38.

Neste exemplo, a primeira parcela do SAC é R$ 331,27 maior. Ao fim dos três anos, quem escolhe o SAC paga **R$ 1.199,31 a menos em juros**.

A simulação considera pagamentos no fim de cada mês e quitação na última parcela. Tarifas, seguros e impostos podem alterar o custo de um contrato real.

## Outras maneiras de usar a Ludus F12

- **Investimentos** — comparar o dinheiro aplicado hoje com os valores que você espera receber no futuro.
- **Depreciação** — acompanhar a redução do valor de um equipamento ao longo dos anos.
- **Estatística e datas** — calcular médias, comparar conjuntos de números e contar os dias entre duas datas.
- **Relatórios** — salvar tabelas em CSV, Excel ou PDF para conferir, compartilhar ou imprimir.

O teclado usa a **notação polonesa reversa (RPN)**. Para somar 12 e 3, por exemplo, pressione `12`, `ENTER`, `3` e `+`. O resultado aparece na linha X. Consulte o [manual de operação](MANUAL.md) para conhecer as demais teclas.

## Como conferi os cálculos

Na versão 0.4.0, testei o financiamento de R$ 50.000,00 no BlueStacks e exportei as 36 parcelas de cada sistema. Ao somar as linhas, encontrei uma diferença de R$ 0,04 no SAC e de R$ 0,01 na PRICE. Ela aparecia porque cada valor era arredondado separadamente.

Na versão 0.4.1, a calculadora acompanha os totais acumulados para distribuir esses centavos. No exemplo da PRICE, 35 parcelas ficaram em R$ 1.807,62 e a 23ª ficou em R$ 1.807,61. A soma passou a coincidir com o total de R$ 65.074,31.

Os [54 testes automatizados](app/src/test/java/lab/ludus/f12) passaram no computador. Eles incluem a comparação com os [arquivos originais do teste](app/src/test/resources), a soma de juros e amortizações e a conferência do saldo final. A interface e a geração de PDF da versão 0.4.1 ainda precisam ser verificadas em um dispositivo Android.

## Como o aplicativo foi construído

O código foi escrito em **Kotlin**. O **Android Studio** permite abrir e executar o projeto. O **Gradle** organiza a compilação e o **JUnit** executa os testes. Para quem deseja estudar o código, estes são os principais arquivos.

| Arquivo | O que faz |
|---|---|
| [MainActivity.kt](app/src/main/java/lab/ludus/f12/MainActivity.kt) | Usa Android Views para mostrar o teclado, os menus e as tabelas. Recebe os comandos de quem usa o aplicativo. |
| [Engine.kt](app/src/main/java/lab/ludus/f12/Engine.kt) | Interpreta as teclas, guarda os números e faz os cálculos financeiros. |
| [Analysis.kt](app/src/main/java/lab/ludus/f12/Analysis.kt) | Calcula datas e estatísticas e fornece referências para os testes. |
| [Report.kt](app/src/main/java/lab/ludus/f12/Report.kt) | Monta as tabelas, usa BigDecimal para calcular os valores em centavos e prepara o CSV. |
| [Workbook.kt](app/src/main/java/lab/ludus/f12/Workbook.kt) | Cria planilhas do Excel com fórmulas e totais. |
| [Pdf.kt](app/src/main/java/lab/ludus/f12/Pdf.kt) | Organiza os dados em páginas para impressão. |

Ao tocar em **Comparar**, a tela envia os dados ao módulo de relatórios. A tabela e os arquivos exportados usam os mesmos valores. Essa divisão permite testar as contas separadamente da aparência da tela.

## Evolução do projeto

| Versão | O que mudou |
|---|---|
| 0.1.0 | Primeira calculadora com teclado RPN, juros e prestações. |
| 0.2.0 | Memórias, ajuste das casas decimais e suporte ao teclado físico. |
| 0.3.0 | Análise de investimentos, juros simples e histórico de operações. |
| 0.4.0 | Comparação SAC e PRICE, depreciação, estatística, datas e exportação CSV. |
| 0.4.1 | Ajustes de centavos, leitura dos valores da tela principal e exportação para Excel e PDF. |

## Como executar o projeto

Abra no Android Studio a pasta que contém `settings.gradle.kts`. Use JDK 17 e Android SDK 35. Aguarde a sincronização do Gradle, escolha o módulo `app` e clique em **Run**. O aplicativo requer Android 8.0 ou superior.

Para rodar os testes e gerar o APK de desenvolvimento pelo PowerShell no Windows, execute na pasta do projeto

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

No Linux ou macOS, use `./gradlew testDebugUnitTest assembleDebug`. O APK fica em `app/build/outputs/apk/debug/`.

## Sobre o autor e o Ludus Creative Lab

Sou **[Raimundo Nonato Neves Junior](https://github.com/NonatoNeves)**. Trabalho com audiovisual na Casa Amarela Eusélio Oliveira, da Universidade Federal do Ceará. Minha formação inclui Ciências, Artes Visuais e Ciências Contábeis. Também tenho experiência no ensino de informática e lógica de programação.

O **Ludus Creative Lab** é o nome que uso para reunir meus projetos de jogos e aplicativos. Na Ludus F12, combinei minha experiência com ensino e contabilidade para tornar os cálculos financeiros mais fáceis de acompanhar.

## Autoria e direitos autorais

© 2026 Raimundo Nonato Neves Junior · Ludus Creative Lab.

O repositório está disponível para consulta e estudo. O projeto não inclui uma licença de código aberto. Para solicitar autorização de uso ou redistribuição do material de minha autoria, entre em contato pelo [meu perfil no GitHub](https://github.com/NonatoNeves). As bibliotecas e ferramentas de terceiros mantêm suas próprias licenças.
