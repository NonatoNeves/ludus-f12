// Autoria: Raimundo Nonato Neves Junior

package lab.ludus.f12

import org.junit.Test
import org.junit.Assert.*

class EngineTest {
    /** Simula uma sequência de teclas com Engine.press para os testes de integração. */
    private fun run(seq:String)=Engine().apply {
        for(key in seq.split(" ")) if(key.first().isDigit() && key!="1/x") key.forEach { press(it.toString()) } else press(key)
    }
    /** Compara o X produzido por run com o valor esperado dentro da tolerância numérica. */
    private fun check(seq:String,v:Double) {
        val e=run(seq)
        assertEquals(e.info,v,e.stack[0],1e-7)
    }
    /** Verifica prestação em END em Engine.press por meio de run. */
    @Test fun payment()=check("12 n 1 i 10000 PV CPT PMT",-888.4878867834161)
    /** Verifica pagamento em BEGIN em Engine.press por meio de run. */
    @Test fun advance()=check("END 12 n 1 i 10000 PV CPT PMT",-888.4878867834161/1.01)
    /** Verifica prestação sem juros em Engine.press por meio de run. */
    @Test fun zero()=check("12 n 1200 PV CPT PMT",-100.0)
    /** Verifica valor presente em Engine.press por meio de run. */
    @Test fun present()=check("2 n 10 i 121 FV CPT PV",-100.0)
    /** Verifica valor futuro em Engine.press por meio de run. */
    @Test fun future()=check("2 n 10 i 100 CHS PV CPT FV",121.0)
    /** Verifica taxa positiva em Engine.press por meio de run. */
    @Test fun rate()=check("2 n 100 CHS PV 121 FV CPT i",10.0)
    /** Verifica taxa negativa em Engine.press por meio de run. */
    @Test fun negative()=check("2 n 100 CHS PV 81 FV CPT i",-10.0)
    /** Verifica número de períodos em Engine.press por meio de run. */
    @Test fun term()=check("10 i 100 CHS PV 121 FV CPT n",2.0)
    /** Verifica ordem de operandos na pilha em Engine.press por meio de run. */
    @Test fun arithmetic()=check("12 ENTER 3 − 2 × 3 ÷",6.0)
    /** Verifica percentual sobre a base Y em Engine.press por meio de run. */
    @Test fun percent()=check("200 ENTER 12,5 % +",225.0)
    /** Verifica potência, raiz e inverso em Engine.press por meio de run. */
    @Test fun power()=check("2 ENTER 6 yˣ √x 1/x",0.125)
    /** Verifica deslocamento da pilha em Engine.press por meio de run. */
    @Test fun drop()=assertArrayEquals(doubleArrayOf(7.0,2.0,1.0,1.0),run("1 ENTER 2 ENTER 3 ENTER 4 +").stack,0.0)
    /** Verifica divisão por zero em Engine.press por meio de run. */
    @Test fun error()=assertTrue(run("5 ENTER 0 ÷").info.contains("inválida"))
    /** Verifica leitura do registrador financeiro em Engine.press por meio de run. */
    @Test fun recall()=check("25 PV 8 RCL PV +",33.0)
    /** Verifica prestação sem CPT em Engine.press por meio de run. */
    @Test fun direct()=check("10000 PV 12 n 1 i PMT",-888.4878867834161)
    /** Verifica taxa sem CPT em Engine.press por meio de run. */
    @Test fun directRate()=check("2 n 100 CHS PV 121 FV i",10.0)
    /** Verifica preservação da memória após AC em Engine.press por meio de run. */
    @Test fun memoryAcrossAC()=check("53 STO 9 AC RCL 9",53.0)
    /** Verifica limpeza de memórias em Engine.press por meio de run. */
    @Test fun clearMemory()=check("53 STO 0 g AC RCL 0",0.0)
    /** Verifica variação percentual em Engine.press por meio de run. */
    @Test fun delta()=check("80 ENTER 100 g 4",25.0)
    /** Verifica participação percentual em Engine.press por meio de run. */
    @Test fun share()=check("80 ENTER 20 g 5",25.0)
    /** Verifica logaritmo e exponencial em Engine.press por meio de run. */
    @Test fun logarithm()=check("7 g 1 g 2",7.0)
    /** Verifica quadrado de X em Engine.press por meio de run. */
    @Test fun square()=check("7 g 3",49.0)
    /** Verifica precisão interna após arredondamento em Engine.press por meio de run. */
    @Test fun exact()=check("1 ENTER 3 ÷ f 0 3 ×",1.0)
    /** Verifica retomada de uma digitação em Engine.press por meio de run. */
    @Test fun restore() {
        val a=run("END 24 n 22 STO 7 f 9 5,2")
        val b=Engine().apply { restore(a.save()) }
        assertEquals(a.save(),b.save())
        assertEquals(9,b.decimals)
        b.press("3")
        assertEquals(5.23,b.stack[0],1e-8)
    }
    /** Verifica restauração do resultado em Engine.restore e save. */
    @Test fun restoreResult() {
        val a=run("10000 PV 12 n 1 i PMT")
        val b=Engine().apply { restore(a.save()) }
        assertEquals(a.save(),b.save())
    }
    private val flow="1000 CHS f PV 600 f PMT 2 f FV "
    /** Verifica VPL com repetições em Engine.restore e save. */
    @Test fun npv()=check(flow+"10 i f n",41.3223140495868)
    /** Verifica TIR positiva em Engine.press por meio de run. */
    @Test fun irr()=check(flow+"f i",13.06623862918)
    /** Verifica TIR negativa em Engine.press por meio de run. */
    @Test fun negativeIrr()=check("100 CHS f PV 90 f PMT f i",-10.0)
    /** Verifica TIR nula em Engine.press por meio de run. */
    @Test fun zeroIrr()=check("100 CHS f PV 100 f PMT f i",0.0)
    /** Verifica VPL sem desconto em Engine.press por meio de run. */
    @Test fun zeroDiscount()=check(flow+"f n",200.0)
    /** Verifica rejeição de múltiplas mudanças de sinal em Engine.press por meio de run. */
    @Test fun multiple()=assertTrue(run("100 CHS f PV 230 f PMT 132 CHS f PMT f i").info.contains("sinal"))
    /** Verifica bloqueio de Nj inválido em Engine.press por meio de run. */
    @Test fun badCount()=assertEquals(1,run("1 f PV 5 f PMT 0 f FV").counts.last())
    /** Verifica primeira parcela em Engine.press por meio de run. */
    @Test fun amort() {
        val a=run("10000 PV 12 n 1 i PMT 1 f END")
        assertEquals(100.0,a.stack[0],1e-7)
        assertEquals(788.4878867834,a.stack[1],1e-7)
        assertEquals(9211.5121132166,a.stack[2],1e-7)
    }
    /** Verifica quitação do saldo em Engine.press por meio de run. */
    @Test fun totalAmort()=assertEquals(0.0,run("10000 PV 12 n 1 i PMT 12 f END").stack[2],1e-7)
    /** Verifica primeira parcela antecipada em Engine.press por meio de run. */
    @Test fun beginning()=check("END 10000 PV 12 n 1 i PMT 1 f END",0.0)
    /** Verifica juros simples em Engine.press por meio de run. */
    @Test fun simple()=check("1000 CHS PV 3 n 2 i f CPT",60.0)
    /** Verifica edição e restauração de fluxos em Engine.restore e save. */
    @Test fun edited() {
        val a=run(flow.trim())
        a.edit(1,550.0,2)
        val b=Engine().apply { restore(a.save()) }
        assertEquals(a.history,b.history)
        b.press("f"); b.press("n")
        assertEquals(100.0,b.stack[0],1e-7)
    }
    /** Verifica migração da sessão anterior em Engine.restore e save. */
    @Test fun upgrade() {
        val a=Engine()
        a.restore(run("24 n 55 STO 7").save().split('|').take(8).joinToString("|"))
        assertEquals(55.0,a.memory[7],0.0)
    }
    /** Verifica juros totais SAC em Analysis.schedule. */
    @Test fun sacTotal()=assertEquals(650.0,Analysis.schedule(10000.0,1.0,12,true).sumOf { it[2] },1e-7)
    /** Verifica juros totais PRICE em Analysis.schedule. */
    @Test fun priceTotal()=assertEquals(661.854641401,Analysis.schedule(10000.0,1.0,12,false).sumOf { it[2] },1e-7)
    /** Verifica financiamento sem juros em Analysis.schedule. */
    @Test fun freeLoan()=assertEquals(100.0,Analysis.schedule(1200.0,0.0,12,false).first()[1],1e-8)
    /** Verifica residual dos três métodos em Analysis.depreciation. */
    @Test fun residual() {
        for(m in 0..2) assertEquals(1000.0,Analysis.depreciation(10000.0,1000.0,5,m,200.0).last()[3],0.0)
    }
    /** Verifica primeira despesa SOYD em Analysis.depreciation. */
    @Test fun soyd()=assertEquals(3000.0,Analysis.depreciation(10000.0,1000.0,5,1,0.0).first()[1],1e-7)
    /** Verifica primeira despesa DB em Analysis.depreciation. */
    @Test fun db()=assertEquals(4000.0,Analysis.depreciation(10000.0,1000.0,5,2,200.0).first()[1],1e-7)
    /** Verifica contagem de ano bissexto em Analysis.days. */
    @Test fun leapYear() {
        val a=java.time.LocalDate.of(2024,1,1)
        assertEquals(listOf(366.0,360.0,1.0),Analysis.days(a,a.plusYears(1)))
    }
    /** Verifica regressão, desvio e média ponderada em Analysis.stats. */
    @Test fun regression() {
        val m=Analysis.stats(listOf(1.0 to 3.0,2.0 to 5.0,3.0 to 7.0),4.0)
        assertEquals(9.0,m.getValue("ŷ para X informado"),1e-7)
        assertEquals(1.0,m.getValue("s X"),1e-7)
        assertEquals(34.0/15,m.getValue("Média X • peso Y"),1e-7)
    }
    /** Verifica recuperação preservando Y em Engine.recover. */
    @Test fun recovery() {
        val a=run("15")
        a.recover(20.0,"Teste")
        assertEquals(15.0,a.stack[1],0.0)
        assertEquals(20.0,a.stack[0],0.0)
    }
}
