LUDUS F12 • 0.4.1
Autoria: Raimundo Nonato Neves Junior

Toque em ☰ F12 para abrir as ferramentas. Feche os formulários para voltar ao visor. Nas listas de resultados, toque no número para transferi-lo a X. O histórico recupera operações que contêm um resultado após a seta. Os dados ficam no aparelho.

FINANCIAMENTOS
Digite capital positivo, taxa percentual por período e quantidade de pagamentos ao fim do período. Use vírgula ou ponto decimal sem separador de milhar. A tela recupera PV em módulo, i e n. Com os registros zerados há um exemplo de 10.000 a 1% em 12 parcelas. Confira os campos. A simulação usa END e FV zero, mesmo que a calculadora esteja em BEGIN. Ela não altera os registros financeiros. Compare as modalidades ou abra a tabela e deslize na horizontal e vertical. Salvar CSV permite escolher o destino. A exportação usa ponto e vírgula e decimais com vírgula.

SAC mantém constante a amortização. PRICE mantém constante a prestação. Para 10.000 a 1% por 12 meses, os juros calculados são 650,00 e 661,85, respectivamente. O modelo não inclui tarifas. Os relatórios usam BigDecimal e arredondamento comercial dos acumulados. Os centavos são distribuídos ao longo das linhas. A prestação PRICE é constante antes do arredondamento. A soma das parcelas e a amortização fecham com os totais.

EXPORTAÇÃO
Role para baixo para ver outras parcelas e para o lado se houver colunas fora da tela. O cabeçalho e o rodapé ficam visíveis. Toque em CSV, Excel ou PDF, escolha a pasta e salve. Para novo teste, use um nome diferente.
CSV mantém as colunas originais e acrescenta método e parâmetros ao lado. Excel contém os lançamentos conciliados, fórmulas de prestação, saldo e totais. Na depreciação, calcula acumulado e valor líquido. É um relatório da simulação. Para alterar a taxa ou prazo, gere outra tabela no aplicativo. PDF apresenta parâmetros, valores em reais, páginas numeradas e totais.

DEPRECIAÇÃO
Informe custo, residual e vida útil em anos. SL distribui o valor depreciável igualmente. SOYD usa a soma dos dígitos dos anos. DB multiplica a taxa linear pelo fator informado em porcentagem (200 equivale ao dobro). A última linha ajusta o saldo ao residual. Cada tabela admite exportação CSV, Excel e PDF.

DATAS
Use DD/MM/AAAA. Calcule dias corridos, dias comerciais 30E/360 ou anos ACT/ACT. Em 30E/360 os dias 31 passam a 30. Em ACT/ACT cada parte do intervalo é dividida por 365 ou 366 conforme o ano. Somar, subtrair e consultar o dia da semana usam a data inicial.

ESTATÍSTICA
Σ+ acrescenta um par. Σ− retira o último. Para uma série simples, deixe Y igual a 1. Na média ponderada, Y é o peso. Na correlação e regressão, Y é a segunda variável. O alvo serve como X para prever Y ou como Y para inverter a mesma reta. Métricas sem solução são omitidas. Os pares continuam salvos após AC.

SOM E VIBRAÇÃO
Ative cada opção no menu. O resultado depende das preferências do Android e do suporte do aparelho.


## Operação

- 12 ENTER 3 − resulta em 9. ENTER duplica X e a próxima digitação substitui X. R↓ gira a pilha. X↔Y troca os dois primeiros níveis. CHS muda o sinal. CLX limpa X. ⌫ corrige a entrada ou limpa X depois de uma operação.
- 200 ENTER 12,5 % + resulta em 225. A porcentagem preserva a base em Y.
- Digite um valor e pressione n (períodos), i (taxa percentual por período), PV (valor presente), PMT (pagamento periódico) ou FV (valor futuro). RCL seguido da tecla consulta a memória. CPT seguido da tecla resolve a incógnita.
- AC preserva M0–9 e a preferência de casas, limpa a pilha e os registros financeiros e volta ao modo END. FIN limpa só as cinco memórias. Toque em END para mudar para BEGIN (pagamento antecipado) e novamente para voltar.
- AC 12 n 1 i 10000 PV CPT PMT → −888,48788678 aproximadamente. FV permanece zero. O sinal negativo indica saída de caixa. Use unidades coerentes para taxa e prazo.
- AC 24 n 1 i 1000 CHS PV CPT FV → 1.269,73464853 aproximadamente.

## Limites

O teclado RPN usa Double, até 15 dígitos de entrada, arredondamento no visor e prazo fracionário. A taxa usa bisseção para fluxos convencionais com raiz isolada. Fluxos com múltiplas taxas podem gerar erro ou resultado ambíguo. Não inclui tarifas, impostos ou ajuste da última prestação. A sessão acompanha a rotação, com histórico persistente. Interface Android Views. Os 54 testes JUnit foram executados na JVM. O APK de teste foi montado separadamente com AAPT2, D8 e apksig. A execução no aparelho e o build pelo Gradle ainda precisam de validação.

## Novidades da versão 0.2.0

- AC 10000 PV 12 n 1 i PMT calcula diretamente. Após digitar, recuperar ou fazer aritmética, uma tecla financeira grava X. Logo após gravar ou calcular um registrador financeiro, a próxima tecla financeira calcula. Use CPT para forçar cálculo, STO para gravar X e RCL para consultar.
- f seguido de 0 a 9 configura o arredondamento visual. Padrão de duas casas. Durante a digitação aparece a entrada completa. Valores muito grandes ou pequenos usam notação científica.
- 125 STO 3 grava em M3. RCL 3 recupera. g AC zera apenas as dez memórias numeradas.
- g 1 calcula ln, g 2 calcula exp, g 3 eleva ao quadrado. g 4 calcula a variação percentual de Y para X. g 5 calcula quanto X representa de Y em porcentagem. Ambas preservam Y.
- Ao pausar, salva localmente a pilha, entrada, memórias, modo de pagamento e casas decimais. O histórico registra até 100 operações.
- Teclado físico com Num Lock ativo. Use números, ponto ou vírgula, operadores, Enter, Backspace, Delete (CLX), Esc (AC), H (CHS), N, I, P (PV), M (PMT), V (FV), C (CPT), S (STO), R (RCL), F e G.

## Guia da versão 0.3.0

Pressione e solte f ou g e depois toque na tecla principal. O modo ativo aparece no título. As funções de f aparecem em amarelo ou ocre e as de g em azul.

| Sequência | Operação |
|---|---|
| f FIN | Consultar, adicionar, corrigir, excluir ou zerar fluxos |
| f PV | Definir CF₀ no instante zero, mantendo os outros grupos |
| f PMT | Acrescentar CFj ao final, com uma ocorrência |
| f FV | Definir Nj, total de ocorrências do último grupo |
| f n | Calcular o VPL à taxa i por período |
| f i | Calcular a TIR percentual e atualizar o registrador i |
| f RCL | Consultar ou apagar o histórico local |
| f CPT | Obter juros simples de sinal oposto ao PV, com n e i na mesma unidade |
| f END ou f BEGIN | Analisar as primeiras X parcelas, sem modificar os registradores financeiros |

### Projeto com dois recebimentos

1. Use f FIN e zere fluxos anteriores. AC mantém os fluxos, as memórias numeradas e o histórico.
2. Digite 1000 CHS f PV para registrar o desembolso de 1.000.
3. Digite 600 f PMT e depois 2 f FV para registrar dois recebimentos consecutivos de 600.
4. Digite 10 i e depois f n. O VPL será 41,32.
5. Pressione f i. A TIR será 13,07% por período. Para repetir o VPL a 10%, restaure 10 i.

Cada período tem duração igual. Registre zero para períodos sem movimento. O limite é de 200 grupos incluindo CF₀ e até 10.000 ocorrências por grupo futuro. A TIR exige exatamente uma troca de sinal entre valores não nulos. A busca numérica tem limites e fluxos extremos podem exceder a precisão disponível.

### Empréstimo

AC 10000 PV 12 n 1 i PMT calcula a prestação. Digite 1 f END para ver juros em X (100,00), amortização em Y (788,49) e saldo em Z (9.211,51). Para os totais das primeiras seis prestações, digite 6 f END. A análise sempre começa na primeira parcela. Em BEGIN, a primeira é imediata. O cálculo usa a prestação sem arredondar, sem encargos adicionais.

### Juros simples

AC 1000 CHS PV 3 n 2 i f CPT retorna 60,00 de juros. O prazo e a taxa devem usar a mesma unidade. Não há conversão automática para ano de 360 dias.

## Desenvolvimento e verificação

Abra a pasta F12 com JDK 17 e SDK 35 no Android Studio. Execute gradlew.bat testDebugUnitTest assembleDebug no Windows. A compilação local utiliza outra chave de depuração.

MainActivity encaminha a digitação a Engine e os formulários financeiros a Report. Analysis mantém as referências numéricas anteriores e as rotinas estatísticas e de datas. Workbook e Pdf leem os valores de Report. EngineTest cobre as funções anteriores. ReportTest usa os dois arquivos em app/src/test/resources para verificar a conciliação. Os arquivos CSV de referência não entram no APK.

Roteiro: informe 50000 PV, 36 n, 1,5 i. Abra SAC × PRICE, confira os três campos e toque em Comparar. Os totais devem ser 63.875,00 e 65.074,31. Abra cada tabela e verifique as 36 linhas, o rodapé, os três formatos e a rolagem. Para testar depreciação, use 10.000, residual 1.000, cinco anos e fator DB 200. Confira 9.000 de despesa acumulada.
