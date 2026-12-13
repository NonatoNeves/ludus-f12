// Autoria: Raimundo Nonato Neves Junior
package lab.ludus.f12

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode.HALF_UP
import java.util.Locale

/** Arredonda os acumulados do relatório uma única vez antes de calcular suas diferenças. */
internal fun BigDecimal.money()=setScale(2,HALF_UP)

/** Fornece à tela, ao CSV e ao PDF a mesma escrita brasileira, sem alterar os cálculos. */
internal fun BigDecimal.br(group:Boolean=true)=String.format(Locale("pt","BR"),if(group) "%,.2f" else "%.2f",this)

/** Reúne dados imutáveis para que tela, PDF, Excel e CSV usem o mesmo conjunto de parcelas. */
class Report(val name:String,val parameters:List<Pair<String,BigDecimal>>,val headers:List<String>,val rows:List<List<BigDecimal>>) {
    val loan=headers.size==5
    val totals=if(loan) listOf(rows.sumOf { it[1] },rows.sumOf { it[2] },rows.sumOf { it[3] },rows.last()[4])
        else listOf(rows.sumOf { it[1] },rows.last()[2],rows.last()[3])
    val summary=if(loan) "Juros ${totals[1].br()} • Total ${totals[0].br()}" else "Residual ${totals.last().br()}"
    /** Formata apenas para exibição. O número do período não recebe casas decimais. */
    fun display(row:List<BigDecimal>)=row.mapIndexed { j,v -> if(j==0) v.toPlainString() else v.br() }
    /** Preserva as primeiras colunas da V0.4.0 e repete os parâmetros ao lado para facilitar filtros. */
    fun csv():String=buildString {
        append("\uFEFF"+(headers+listOf("Método")+parameters.map { it.first }).joinToString(";")+"\r\n")
        val suffix=";"+name+";"+parameters.joinToString(";") { it.second.toPlainString().replace('.',',') }
        // A vírgula decimal evita que o Excel em português trate dinheiro como texto.
        for(row in rows) append(row.mapIndexed { j,v -> if(j==0) v.toPlainString() else v.br(false) }.joinToString(";")+suffix+"\r\n")
    }
    companion object {
        private val mc=MathContext(36,HALF_UP)
        /** Calcula saldos teóricos em END e distribui centavos nas linhas usadas por loans e schedule. */
        fun finance(p:BigDecimal,i:BigDecimal,n:Int,sac:Boolean):Report {
            require(n in 1..1200 && p.signum()>0 && p<=BigDecimal("999999999999") && i.signum()>=0 && i<=BigDecimal("10000")) { "Informe capital positivo até 12 dígitos, taxa de 0 a 10000% e 1 a 1200 parcelas" }
            require(p.compareTo(p.money())==0 && i.stripTrailingZeros().scale()<=10) { "Use até 2 casas no capital e 10 na taxa" }
            val rate=i.movePointLeft(2)
            val one=BigDecimal.ONE
            val count=n.toBigDecimal()
            // O fator descontado torna a fórmula PRICE estável mesmo em prazos longos.
            val discount=one.divide((one+rate).pow(n,mc),mc)
            val fixed=if(sac || rate.signum()==0) BigDecimal.ZERO else (p*rate).divide(one-discount,mc)
            // A PRICE distribui o total arredondado de pagamentos, evitando oscilações desnecessárias.
            val priceInterest=(fixed*count-p).money().max(BigDecimal.ZERO)
            var balance=p.money()
            var accrued=BigDecimal.ZERO.money()
            val rows=(1..n).map { k ->
                // O saldo PRICE é o valor presente das parcelas restantes. SAC usa a fração não amortizada.
                val left=n-k
                val rawBalance=when {
                    left==0 -> BigDecimal.ZERO
                    sac || rate.signum()==0 -> (p*left.toBigDecimal()).divide(count,mc)
                    else -> (fixed*(one-one.divide((one+rate).pow(left,mc),mc))).divide(rate,mc)
                }
                val next=rawBalance.money()
                // A diferença entre os juros acumulados arredondados reconcilia a soma com o comparativo.
                val m=k.toBigDecimal()
                val interestToDate=when {
                    rate.signum()==0 -> BigDecimal.ZERO
                    sac -> (p*rate*m*(2*n-k+1).toBigDecimal()).divide(2.toBigDecimal()*count,mc)
                    // Subtrair o principal já amortizado do desembolso acumulado preserva a prestação.
                    // Os limites evitam juros negativos em contratos de poucos centavos.
                    else -> ((fixed*m).money()-p.money()+next).max(accrued).min(priceInterest)
                }.money()
                // Fechamento em centavos: a prestação soma as duas colunas e o saldo zera no último período.
                val amort=balance-next
                val interest=interestToDate-accrued
                balance=next
                accrued=interestToDate
                listOf(m,amort+interest,interest,amort,next)
            }
            require(rows.first()[1]<BigDecimal("10000000000000")) { "Prestação excede a precisão de exportação" }
            return Report(if(sac) "SAC" else "PRICE",listOf("Capital" to p.money(),"Taxa (%)" to i,"Parcelas" to count),
                listOf("N","Parcela","Juros","Amort.","Saldo"),rows)
        }
        /** Calcula os três métodos de dep e concilia despesa, depreciação acumulada e residual anual. */
        fun asset(p:BigDecimal,s:BigDecimal,n:Int,method:Int,f:BigDecimal):Report {
            require(p.signum()>0 && p<=BigDecimal("999999999999") && s.signum()>=0 && s<=p && n in 1..500 && (method!=2 || f.signum()>0)) { "Confira custo, residual, anos e fator" }
            require(p.compareTo(p.money())==0 && s.compareTo(s.money())==0) { "Use valores com até duas casas" }
            var previous=p.money()
            val rows=(1..n).map { k ->
                // O último período atinge o residual. Antes dele, a base segue SL, pesos SOYD ou fator DB.
                val remain=(n-k).toBigDecimal()
                val value=when {
                    k==n -> s
                    method==0 -> s+((p-s)*remain).divide(n.toBigDecimal(),mc)
                    method==1 -> s+((p-s)*remain*(remain+BigDecimal.ONE)).divide((n*(n+1)).toBigDecimal(),mc)
                    else -> (p*(BigDecimal.ONE-f.movePointLeft(2).divide(n.toBigDecimal(),mc)).max(BigDecimal.ZERO).pow(k,mc)).max(s)
                }.money()
                val expense=previous-value
                previous=value
                listOf(k.toBigDecimal(),expense,p.money()-value,value)
            }
            val args=listOf("Custo" to p,"Residual" to s,"Anos" to n.toBigDecimal())+if(method==2) listOf("Fator (%)" to f) else emptyList()
            return Report(listOf("SL","SOYD","DB")[method],args,listOf("Ano","Despesa","Acumulada","Valor líquido"),rows)
        }
    }
}
