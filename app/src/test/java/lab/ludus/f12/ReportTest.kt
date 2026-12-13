// Autoria: Raimundo Nonato Neves Junior
package lab.ludus.f12

import java.math.BigDecimal
import org.junit.Test
import org.junit.Assert.*
import java.util.zip.ZipInputStream

/** Compara os lançamentos reais da V0.4.0 aos produzidos por Report e testa os formatos portáteis. */
class ReportTest {
    /** Usa as condições das capturas do BlueStacks nas duas simulações financeiras. */
    private fun sample(sac:Boolean)=Report.finance("50000".toBigDecimal(),"1.5".toBigDecimal(),36,sac)

    /** Confere todas as identidades monetárias e a última quitação sem tolerância de centavos. */
    private fun checkRows(report:Report) {
        var balance=report.parameters.first().second.money()
        for((k,row) in report.rows.withIndex()) {
            val (period,payment,interest,principal,remaining)=row
            assertEquals((k+1).toBigDecimal(),period)
            assertEquals(payment,interest+principal)
            assertTrue(interest.signum()>=0 && principal.signum()>=0)
            balance-=principal
            assertEquals(balance,remaining)
        }
        assertEquals("0.00".toBigDecimal(),balance)
        assertEquals(report.totals[0],report.totals[1]+report.totals[2])
    }
    /** Lê o CSV enviado pelo usuário. A diferença acumulada antiga deve sumir sem mudar os saldos. */
    private fun compare(sac:Boolean,oldSum:String,newSum:String) {
        val report=sample(sac)
        val file="/F12_${report.name}_15.csv"
        val before=requireNotNull(javaClass.getResourceAsStream(file)).bufferedReader().use { stream ->
            stream.readLines().drop(1).map { line -> line.split(';').map { it.replace(',','.').toBigDecimal() } }
        }
        assertEquals(36,before.size)
        assertEquals(oldSum.toBigDecimal(),before.sumOf { it[1] })
        assertEquals(newSum.toBigDecimal(),report.totals[0])
        assertEquals("50000.00".toBigDecimal(),report.totals[2])
        // O centavo distribuído não pode deslocar o saldo nem mudar o número da parcela.
        report.rows.forEachIndexed { j,row ->
            assertEquals(before[j][0],row[0])
            assertEquals(before[j][4],row[4])
            for(c in 1..3) assertTrue((before[j][c]-row[c]).abs()<="0.02".toBigDecimal())
        }
        checkRows(report)
    }
    /** Reproduz a sobra de R$ 0,04 no SAC antigo e verifica o total conciliado por finance. */
    @Test fun sacCsv()=compare(true,"63875.04","63875.00")
    /** Confere a redução de um centavo no conjunto das parcelas PRICE. */
    @Test fun priceCsv()=compare(false,"65074.32","65074.31")
    /** Valida divisão não exata do capital, taxa nula, prazo unitário e outros prazos em checkRows. */
    @Test fun matrix() {
        for(sac in listOf(true,false)) for(n in listOf(1,3,12,37,360,1200))
            for(rate in listOf("0","0.0001","1.2","2.5")) checkRows(Report.finance("12345.67".toBigDecimal(),rate.toBigDecimal(),n,sac))
    }
    /** Impede perda silenciosa de frações de centavo na entrada de finance. */
    @Test(expected=IllegalArgumentException::class) fun excessDecimals() {
        Report.finance("2.115".toBigDecimal(),BigDecimal.ZERO,12,false)
    }
    /** Garante cabeçalho, método, parâmetros e valores monetários da primeira linha CSV. */
    @Test fun csvParameters() {
        val rows=sample(true).csv().trimEnd().lines()
        assertEquals(37,rows.size)
        assertTrue(rows[0].startsWith("\uFEFFN;Parcela;Juros;Amort.;Saldo;Método"))
        assertEquals("1;2138,89;750,00;1388,89;48611,11;SAC;50000,00;1,5;36",rows[1])
    }
    /** Inspeciona o XML de Workbook para confirmar fórmula de totalização e cabeçalho congelado. */
    @Test fun workbook() {
        val zip=ZipInputStream(sample(false).xlsx().inputStream())
        zip.use {
            while(true) {
                val entry=it.nextEntry ?: break
                if(entry.name=="xl/worksheets/sheet1.xml") {
                    val s=String(it.readBytes())
                    assertTrue(s.contains("SUM(B8:B43)"))
                    assertTrue(s.contains("65074.31"))
                    assertTrue(s.contains("frozen"))
                    return
                }
            }
        }
        fail("Planilha ausente")
    }
    /** Confere o residual e o total de despesas dos três métodos de asset com centavos no custo. */
    @Test fun depreciation() {
        for(type in 0..2) {
            val r=Report.asset("10000.03".toBigDecimal(),1000.toBigDecimal(),7,type,200.toBigDecimal())
            assertEquals("9000.03".toBigDecimal(),r.totals[0])
            assertEquals("1000.00".toBigDecimal(),r.totals[2])
        }
    }
}
