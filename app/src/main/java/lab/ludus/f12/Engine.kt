// Autoria: Raimundo Nonato Neves Junior

package lab.ludus.f12

import kotlin.math.*

class Engine : java.io.Serializable {
    val stack = DoubleArray(4)
    val fin = DoubleArray(5)
    val keys = listOf("n","i","PV","PMT","FV")
    var entry = ""
    var lift = false
    val memory=DoubleArray(10)
    var decimals=2
    var ready=false
    /** Serializa pilha, memórias, fluxos e histórico para onPause. A ordem deve acompanhar restore. */
    fun save()=listOf(stack.joinToString(),fin.joinToString(),memory.joinToString(),
        decimals,begin,lift,ready,entry,flows.joinToString(","),counts.joinToString(","),history.joinToString("~")).joinToString("|")
    /** Reconstrói a sessão em onCreate a partir de save e aceita a estrutura anterior de oito campos. */
    fun restore(data:String) {
        val parts=data.split('|')
        require(parts.size==8 || parts.size==11)
        listOf(stack,fin,memory).forEachIndexed { j,arr ->
            parts[j].split(", ").forEachIndexed { i,num -> arr[i]=valid(num.toDouble()) }
        }
        decimals=parts[3].toInt().coerceIn(0,9)
        begin=parts[4].toBoolean()
        lift=parts[5].toBoolean()
        ready=parts[6].toBoolean()
        entry=parts[7]
        if(parts.size==11) {
            flows.addAll(parts[8].split(",").filter { it.isNotEmpty() }.map { it.toDouble() })
            counts.addAll(parts[9].split(",").filter { it.isNotEmpty() }.map { it.toInt() })
            history.addAll(parts[10].split("~").filter { it.isNotEmpty() })
        }
        info="Sessão restaurada"
    }
    var mode = ""
    var begin = false
    var info = "Digite um valor ou use CPT para calcular"
    private val x get() = stack[0]
    /** Desloca X para Y, Y para Z e Z para T antes da entrada de um valor em execute ou result. */
    private fun push() { for(j in 3 downTo 1) stack[j] = stack[j-1] }
    /** Impede que operações de execute, solve e analysis gravem valores infinitos ou indefinidos. */
    private fun valid(v:Double):Double {
        require(v.isFinite()) { "Operação inválida ou fora do limite" }
        return v
    }
    val flows=mutableListOf<Double>()
    val counts=mutableListOf<Int>()
    val history=mutableListOf<String>()
    /** Limita o histórico a cem itens e remove os separadores reservados por save. historyDialog lê esses registros. */
    fun note(s:String) {
        history.add(0,s.replace('|',' ').replace('~',' '))
        if(history.size>100) history.removeAt(history.lastIndex)
    }
    /** Insere ou altera um grupo em flows e counts. Recebe dados de editFlow ou analysis e os valida para npv. */
    fun edit(index:Int,value:Double,count:Int) {
        require(index in 0..flows.size && index<200) { "Limite de 200 grupos" }
        require(count in 1..10000 && (index!=0 || count==1)) { "Nj deve ser inteiro de 1 a 10.000" }
        valid(value)
        if(index==flows.size) {flows.add(value); counts.add(count)}
        else {flows[index]=value; counts[index]=count}
        info="CF$index • $value × $count"
        note(info)
    }
    // Soma geométrica dos pagamentos repetidos de cada grupo.
    /** Desconta os fluxos à taxa decimal informada. analysis exibe o VPL e irr procura a taxa que o zera. */
    private fun npv(rate:Double):Double {
        require(flows.size>=2) { "Informe CF0 e CFj" }
        require(rate > -1) { "Taxa deve superar −100%" }
        var total=flows[0]
        var offset=0
        val l=ln1p(rate)
        for(j in 1..flows.lastIndex) {
            val n=counts[j]
            if(flows[j]!=0.0) {
                // O fator agrega Nj pagamentos iguais. O desconto pelo deslocamento os traz à data de CF0 para npv.
                val factor=if(rate==0.0) n.toDouble() else -expm1(-n*l)/rate
                total+=flows[j]*exp(-offset*l)*factor
            }
            offset+=n
        }
        return total
    }
    /** Usa npv para localizar a TIR em porcentagem. analysis transfere o resultado ao registrador i. */
    private fun irr():Double {
        // Descarta zeros e exige uma única troca de sinal antes de iniciar a busca de irr.
        val signs=flows.filter { it!=0.0 }.map { it.sign }
        require(signs.zipWithNext().count { it.first!=it.second }==1) { "TIR exige uma troca de sinal" }
        if(npv(0.0)==0.0) return 0.0
        var low=-0.99999999
        var high=1e6
        val s=signs.first()
        require(npv(low)*s<0 && npv(high)*s>0) { "TIR fora da faixa" }
        // A bisseção mantém o intervalo que contém a raiz e encerra cedo quando o saldo zera.
        repeat(120) {
            val mid=(low+high)/2
            val v=npv(mid)*s
            if(v==0.0) return mid*100
            if(v<0) low=mid else high=mid
        }
        return (low+high)*50
    }
    /** Valida e envia o resultado de analysis ou recover para X, preservando a pilha com push. */
    private fun result(v:Double,label:String) {
        valid(v)
        if(lift || entry!="") push()
        stack[0]=v; entry=""; ready=true; lift=true; info=label
    }
    /** Cancela o prefixo ativo e chama result e note para recuperar valores enviados por recall. */
    fun recover(value:Double,label:String) {
        mode=""
        result(value,label)
        note("$label → $value")
    }
    /** Interpreta as teclas financeiras precedidas por f em execute e distribui os cálculos a edit, npv, irr e result. */
    private fun analysis(k:String) {
        when(k) {
            // CF0 fica no índice inicial. CFj acrescenta grupos e Nj altera a frequência do último grupo em edit.
            "PV" -> { edit(0,x,1); entry=""; lift=true }
            "PMT" -> {
                require(flows.isNotEmpty()) { "Primeiro use f PV para CF0" }
                edit(flows.size,x,1); entry=""; lift=true
            }
            "FV" -> {
                require(flows.size>=2 && x==floor(x)) { "Informe CFj e Nj inteiro" }
                edit(flows.lastIndex,flows.last(),x.toInt()); entry=""; lift=true
            }
            // Converte i de percentual para decimal antes de chamar npv. O caminho inverso usa irr para gravar i.
            "n" -> result(npv(fin[1]/100),"VPL • NPV")
            "i" -> { result(irr(),"TIR % por período"); fin[1]=x }
            // Juros simples usam PV com sinal oposto e taxa percentual multiplicada por n, sem capitalização.
            "CPT" -> {
                require(fin[0]>=0) { "Prazo inválido" }
                result(-fin[2]*fin[1]/100*fin[0],"Juros simples • n períodos")
            }
            // AMORT simula as primeiras X prestações usando os registradores de solve sem alterar o contrato.
            "END" -> {
                val (n,i,p,a)=fin
                require(x in 1.0..100000.0 && x==floor(x) && x<=n && i> -100 && a!=0.0) { "Informe n, i, PV, PMT e 1 a n parcelas em X" }
                val periods=x.toInt()
                var balance=p
                var interest=0.0
                repeat(periods) {
                    // Em BEGIN o primeiro pagamento é imediato. As parcelas restantes calculam juros sobre o saldo anterior.
                    val charge=if(begin && it==0) 0.0 else balance*(i/100)
                    interest+=charge
                    balance+=charge+a
                }
                // A queda do saldo corresponde à amortização. refresh exibe juros em X, principal em Y e saldo em Z.
                val principal=valid(p-balance)
                valid(interest)
                stack[0]=interest; stack[1]=principal; stack[2]=balance
                entry=""; lift=true; ready=true
                info="X juros • Y amortização • Z saldo"
            }
            else -> info="Função cancelada"
        }
    }
    /** Guarda os operandos antes de execute e registra a operação em note para consulta pelo histórico. */
    fun press(k:String) {
        val prefix=mode
        val old=x
        val previousY=stack[1]
        execute(k)
        if(mode=="" && (k.toIntOrNull()==null || prefix!="") && k!="," && !(prefix=="f" && k in listOf("PV","PMT","FV"))) {
            val args=if(k in listOf("+","−","×","÷","yˣ","%")) "$previousY   $old" else "$old"
            note("$args   $prefix $k → $x  $info")
        }
    }
    /** Interpreta entrada, prefixos e pilha RPN. Encaminha operações financeiras para solve ou analysis e devolve mensagens a refresh. */
    private fun execute(k:String) {

        try {
            info = ""
            if(k in listOf("CPT","RCL","STO","f","g") && !(mode=="f" && k=="CPT")) {
                mode = if(mode==k) "" else k
                info = when(mode) {
                    "f" -> "f • Legendas amarelas ou 0–9 decimais"
                    "g" -> "g   •   1 ln   2 exp   3 x²   4 Δ%   5 %T   AC limpa M0–9"
                    "STO","RCL" -> "$mode   •   0–9 ou tecla financeira"
                    "CPT" -> "CPT   •   Selecione n, i, PV, PMT ou FV"
                    else -> ""
                }
                return
            }
            var action = mode
            mode = ""
            val digit=k.toIntOrNull()
            if(action=="g" && k=="AC") {
                memory.fill(0.0); info="M0 a M9 apagadas"; return
            }
            if(digit!=null && action!="") {
                // O prefixo decide se o dígito configura casas, acessa memória ou executa uma função secundária.
                when(action) {
                    "f" -> { decimals=digit; info="Casas decimais • $digit" }
                    "STO" -> { memory[digit]=x; lift=true; entry=""; info="X salvo em M$digit" }
                    "RCL" -> {
                        if(lift || entry!="") push()
                        stack[0]=memory[digit]; entry=""; lift=true; ready=true
                        info="M$digit recuperada"
                    }
                    "g" -> {
                        val y=stack[1]
                        // As funções de g usam X para logaritmo, exponencial e quadrado. Variação e participação usam Y como base.
                        stack[0]=valid(when(digit) {
                            1 -> ln(x)
                            2 -> exp(x)
                            3 -> x*x
                            4 -> (x-y)/y*100
                            5 -> x/y*100
                            else -> throw IllegalArgumentException("Use g com 1 a 5")
                        })
                        entry=""; lift=true; ready=true
                        info=listOf("","ln","exp","x²","Variação %","% do total")[digit]
                    }
                    else -> info="CPT requer uma tecla financeira"
                }
                return
            }
            if(action=="f" && k!="AC") { analysis(k); return }
            if(action in listOf("f","g") && k!="AC") { info="Função cancelada"; return }
            // Para os cinco registros, execute decide entre armazenar X, consultar fin ou resolver a incógnita com solve.
            if(k in keys) {
                if(action=="") action=if(entry!="" || ready) "STO" else "CPT"
                val j = keys.indexOf(k)
                if(action=="STO") {
                    fin[j]=x
                    info="$k armazenado"
                } else {
                    val value = if(action=="CPT") solve(j) else fin[j]
                    if(lift || entry!="") push()
                    stack[0]=value
                    fin[j]=value
                    info=if(action=="CPT") "$k calculado" else "$k recuperado"
                }
                ready=action=="RCL"
                lift=true
                entry=""
                return
            }
            if(k=="END" || k=="BEGIN") {
                begin=!begin
                info=if(begin) "Pagamentos no início" else "Pagamentos no fim"
                return
            }
            if(k=="FIN") { fin.fill(0.0); info="Memórias financeiras zeradas"; return }
            if(k in "0 1 2 3 4 5 6 7 8 9 ,".split(" ")) {
                if(entry=="" && lift) push()
                lift=false
                if(k==",") {
                    if(entry=="") entry="0"
                    if('.' !in entry) entry+="."
                } else if(entry.count { it.isDigit() }<15) {
                    entry=when(entry) { "0"->k; "-0"->"-$k"; else->entry+k }
                } else info="Limite de 15 dígitos"
                stack[0]=entry.toDouble()
                return
            }
            if(k=="CHS" && entry!="") {
                entry=if(entry.startsWith("-")) entry.drop(1) else "-$entry"
                stack[0]=-x
                return
            }
            if(k=="⌫") {
                ready=false
                entry=entry.dropLast(1).removeSuffix("-")
                stack[0]=entry.toDoubleOrNull() ?: 0.0
                lift=false
                return
            }
            val y=stack[1]
            when(k) {
                "AC" -> { stack.fill(0.0); fin.fill(0.0); begin=false; info="Tudo zerado" }
                "CLX" -> stack[0]=0.0
                "ENTER" -> push()
                "X↔Y" -> { stack[1]=x; stack[0]=y }
                "R↓" -> { val a=x; for(j in 0..2) stack[j]=stack[j+1]; stack[3]=a }
                "CHS" -> stack[0]=-x
                "√x" -> stack[0]=valid(sqrt(x))
                "1/x" -> stack[0]=valid(1/x)
                "%" -> stack[0]=valid(y*(x/100))
                else -> {
                    // As operações binárias usam Y como primeiro operando e X como segundo. Só reduzem a pilha após valid.
                    stack[0]=valid(when(k) {
                        "+"->y+x; "−"->y-x; "×"->y*x; "÷"->y/x
                        "yˣ"->y.pow(x); else->error("Tecla desconhecida")
                    })
                    stack[1]=stack[2]; stack[2]=stack[3]
                }
            }
            entry=""
            ready=k !in listOf("AC","CLX")
            lift=k !in listOf("ENTER","AC","CLX")
        } catch(e:IllegalArgumentException) { info=e.message ?: "Erro" }
    }

    // Desconta para o início em taxas positivas e capitaliza até o fim em negativas.
    /** Calcula o registrador financeiro escolhido em execute usando os outros quatro e a modalidade BEGIN ou END. */
    private fun solve(j:Int):Double {
        val (n,i,p,a,f)=fin
        val r=i/100
        if(j!=0) require(n>0) { "Informe n positivo" }
        if(j!=1) require(r > -1) { "Taxa deve superar −100%" }
        /** Calcula os pesos de PV, PMT e FV usados em balance e na solução direta de solve. */
        fun factors(t:Double):DoubleArray {
            // Escala fluxos para evitar potências muito grandes. Os pesos de factors preservam a equação financeira.
            val h=n*ln1p(t)
            val u=if(t>=0) 1.0 else exp(h)
            val v=if(t>=0) exp(-h) else 1.0
            // Soma as parcelas descontadas com limite n quando a taxa é zero. BEGIN antecipa cada pagamento um período.
            val ann=when {
                t==0.0 -> n
                t>0 -> -expm1(-h)/t
                else -> expm1(h)/t
            }
            return doubleArrayOf(u,ann*(if(begin) 1+t else 1.0),v)
        }
        // O registrador i é a raiz da equação de balance. Taxas indeterminadas ou sem intervalo válido geram aviso.
        if(j==1) {
            require((p!=0.0 || a!=0.0) && !(n==1.0 && (if(begin) p+a==0.0 else p==0.0))) { "Taxa indeterminada" }
            /** Soma os três valores ponderados por factors. O sinal indica qual metade do intervalo manter em solve. */
            fun balance(t:Double):Double {
                val (u,b,v)=factors(t)
                return valid(p*u+a*b+f*v)
            }
            if(balance(0.0)==0.0) return 0.0
            var lo=-0.999999999
            var hi=1e6
            val s=balance(lo).sign
            require(s*balance(hi)<0) { "Sem raiz isolada. Confira os sinais" }
            // A bisseção mantém o intervalo que contém a raiz e encerra cedo quando o saldo zera.
            repeat(120) {
                val mid=(lo+hi)/2
                val z=balance(mid)
                if(z==0.0) return mid*100
                if(s*z>0) lo=mid else hi=mid
            }
            return (lo+hi)*50
        }
        // Isola o prazo com logaritmos. A taxa zero permite divisão direta entre saldo e prestação.
        if(j==0) {
            val payment=a*(if(begin) 1+r else 1.0)
            val periods=if(r==0.0) -(p+f)/a else ln1p(-(p+f)*r/(p*r+payment))/ln1p(r)
            require(periods>0 && periods.isFinite()) { "Sem prazo positivo. Confira os dados" }
            return periods
        }
        // Com prazo e taxa conhecidos, solve isola PV, PMT ou FV dividindo pela ponderação correspondente.
        val (u,b,v)=factors(r)
        return valid(when(j) {
            2 -> -(a*b+f*v)/u
            3 -> -(p*u+f*v)/b
            else -> -(p*u+a*b)/v
        })
    }
}
