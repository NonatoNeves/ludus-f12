// Autoria: Raimundo Nonato Neves Junior

package lab.ludus.f12

import kotlin.math.*
import java.time.*
import java.time.format.*
import java.time.temporal.ChronoUnit

object Analysis {
    /** Referência sem conciliação para EngineTest. A interface usa Report.finance para obter valores monetários. */
    fun schedule(p:Double,i:Double,n:Int,sac:Boolean):List<List<Double>> {
        require(p>0 && i>=0 && n in 1..1200) { "Capital positivo, juros ≥ 0 e 1 a 1200 prestações" }
        val r=i/100
        // PRICE usa uma prestação constante. expm1 reduz a perda de precisão em taxas pequenas e a taxa zero usa divisão simples.
        val fixed=if(r==0.0) p/n else p*r/(-expm1(-n*ln1p(r)))
        var b=p
        return (1..n).map {
            // A parcela de juros incide sobre o saldo anterior. schedule subtrai apenas a amortização e quita o restante na última linha.
            val j=b*r
            val a=when { it==n -> b; sac -> p/n; else -> (fixed-j).coerceIn(0.0,b) }
            b-=a
            require((j+a).isFinite()) { "Valor fora do limite" }
            listOf(it.toDouble(),j+a,j,a,b)
        }
    }
    /** Referência em precisão binária para EngineTest. Report.asset gera a tabela exibida por dep. */
    fun depreciation(p:Double,s:Double,n:Int,method:Int,factor:Double):List<List<Double>> {
        require(p>0 && s in 0.0..p && n in 1..500 && (method!=2 || factor>0)) { "Verifique custo, residual, vida útil (1–500) e fator" }
        var b=p
        return (1..n).map {
            // SL distribui a base uniformemente. SOYD usa pesos decrescentes. DB aplica o percentual ao saldo inicial de cada ano.
            val a=when(method) {
                0 -> (p-s)/n
                1 -> (p-s)*((n-it+1.0)/(n*(n+1.0)/2))
                else -> b*(factor/100/n)
            }
            // O último ano reconcilia o valor líquido com o residual informado em dep.
            val amount=if(it==n) b-s else min(a,b-s)
            b=if(it==n) s else b-amount
            listOf(it.toDouble(),amount,p-b,b)
        }
    }
    val dateFormat=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
    /** Calcula dias reais, dias 30E/360 e fração ACT/ACT entre as datas recebidas de dates. */
    fun days(a:LocalDate,b:LocalDate):List<Double> {
        val d=ChronoUnit.DAYS.between(a,b)
        // Em 30E/360 o dia 31 vira 30 nas duas pontas. O total civil calculado acima permanece independente.
        val commercial=(b.year-a.year)*360L+(b.monthValue-a.monthValue)*30L+min(b.dayOfMonth,30)-min(a.dayOfMonth,30)
        var x=minOf(a,b)
        val end=maxOf(a,b)
        var years=0.0
        // ACT/ACT divide cada trecho pelo tamanho do próprio ano para considerar os anos bissextos em days.
        while(x<end) {
            val next=minOf(end,x.withDayOfYear(1).plusYears(1))
            years+=ChronoUnit.DAYS.between(x,next).toDouble()/x.lengthOfYear()
            x=next
        }
        return listOf(d.toDouble(),commercial.toDouble(),if(d<0) -years else years)
    }
    /** Recebe pares de statistics e monta as métricas para results. Omite estimativas sem denominador válido. */
    fun stats(data:List<Pair<Double,Double>>,target:Double):Map<String,Double> {
        require(data.isNotEmpty()) { "Adicione um par X e Y" }
        val n=data.size
        val x=data.map { it.first }.average()
        val y=data.map { it.second }.average()
        // As somas centradas em X e Y alimentam os desvios, a covariância e a regressão em stats.
        val xx=data.sumOf { (it.first-x).pow(2) }
        val yy=data.sumOf { (it.second-y).pow(2) }
        val xy=data.sumOf { (it.first-x)*(it.second-y) }
        val m=linkedMapOf("n" to n.toDouble(),"Média X" to x,"Média Y" to y,"σ X" to sqrt(xx/n))
        if(n>1) m["s X"]=sqrt(xx/(n-1))
        // Na média ponderada Y representa peso. A soma dos pesos precisa ser positiva e nenhum peso pode ser negativo.
        if(data.all {it.second>=0} && y>0) m["Média X • peso Y"]=data.sumOf { it.first*it.second }/(n*y)
        // A reta de mínimos quadrados relaciona Y a X. Sua inversa só existe se a inclinação for diferente de zero.
        if(xx>0) {
            m["Inclinação"]=xy/xx
            m["Intercepto"]=y-x*(xy/xx)
            m["ŷ para X informado"]=y+(target-x)*(xy/xx)
            if(xy!=0.0) m["x̂ para Y informado"]=x+(target-y)*(xx/xy)
            if(yy>0) m["Correlação r"]=xy/sqrt(xx)/sqrt(yy)
        }
        return m.filterValues { it.isFinite() }
    }
}
