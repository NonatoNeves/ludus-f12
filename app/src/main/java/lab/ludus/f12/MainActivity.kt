// Autoria: Raimundo Nonato Neves Junior

package lab.ludus.f12

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.graphics.Color.parseColor
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import java.text.*
import java.util.Locale

class MainActivity: Activity() {
    private val yellow=mapOf("n" to "NPV","i" to "IRR","PV" to "CF₀","PMT" to "CFj","FV" to "Nj",
        "FIN" to "FLUXOS","RCL" to "HIST","END" to "AMORT","CPT" to "INT")
    private val blue=mapOf("1" to "ln","2" to "exp","3" to "x²","4" to "Δ%","5" to "%T","AC" to "M CLR")
    /** Combina a tecla principal com a legenda de f ou g. onCreate e refresh usam o texto colorido. */
    private fun caption(k:String):CharSequence {
        val main=if(k=="END" && e.begin) "BEGIN" else k
        val sub=yellow[k] ?: blue[k] ?: return main
        val s=android.text.SpannableString("$main\n$sub")
        val color=when {
            k in e.keys -> "#61400B"
            k in yellow -> "#FFD17D"
            else -> "#A6E3FF"
        }
        s.setSpan(android.text.style.ForegroundColorSpan(parseColor(color)),main.length+1,s.length,33)
        s.setSpan(android.text.style.RelativeSizeSpan(0.68f),main.length+1,s.length,33)
        return s
    }
    /** Lista as operações salvas por note e envia a recall o resultado numérico selecionado. */
    private fun historyDialog() {
        val items=e.history.map { it.replace('.',',') }.ifEmpty { listOf("Sem operações") }
        android.app.AlertDialog.Builder(this).setTitle("Histórico • mais recentes")
            .setItems(items.toTypedArray()) { _,j ->
                val n=e.history.getOrNull(j)?.substringAfter("→ ","")?.substringBefore(" ")?.toDoubleOrNull()
                if(n!=null && n.isFinite()) recall(n,"Histórico") else msg("Registro sem resultado recuperável")
            }.setPositiveButton("Fechar",null)
            .setNeutralButton("Limpar histórico") { _,_ -> e.history.clear() }.show()
    }
    /** Mostra os grupos usados por npv e irr. Encaminha cada seleção a editFlow. */
    private fun flowsDialog() {
        val items=e.flows.mapIndexed { j,v -> "CF$j     ${fmt(v)}"+if(j>0) "     × ${e.counts[j]}" else "" }
        android.app.AlertDialog.Builder(this).setTitle("Fluxos • toque para editar")
            .setItems((items+"＋ Adicionar CF${items.size}").toTypedArray()) { _,j -> editFlow(j) }
            .setPositiveButton("Fechar",null)
            .setNeutralButton("Zerar fluxos") { _,_ ->
                android.app.AlertDialog.Builder(this).setMessage("Apagar todos os fluxos?")
                    .setNegativeButton("Cancelar",null).setPositiveButton("Apagar") { _,_ ->
                        e.flows.clear(); e.counts.clear(); e.note("Fluxos apagados")
                    }.show()
            }.show()
    }
    /** Coleta valor e repetições para Engine.edit e reabre flowsDialog depois da edição. */
    private fun editFlow(j:Int) {
        val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),0,dp(20),0) }
        /** Adiciona a editFlow um campo identificado para o valor ou a quantidade de períodos. */
        fun field(label:String,value:String,type:Int):EditText {
            panel.addView(TextView(this).apply { text=label })
            return EditText(this).apply {
                inputType=type
                setText(value)
                setSelectAllOnFocus(true)
                panel.addView(this)
            }
        }
        val amount=field("Valor com sinal, sem separador de milhar",e.flows.getOrNull(j)?.let {
            java.math.BigDecimal.valueOf(it).stripTrailingZeros().toPlainString().replace('.',',')
        } ?: "",8194 or 4096)
        amount.keyListener=android.text.method.DigitsKeyListener.getInstance("0123456789-.,")
        val times=if(j==0) null else field("Repetições (Nj)",(e.counts.getOrNull(j) ?: 1).toString(),2)
        val builder=android.app.AlertDialog.Builder(this).setTitle("CF$j").setView(ScrollView(this).apply { addView(panel) })
            .setNegativeButton("Voltar") { _,_ -> flowsDialog() }.setPositiveButton("Salvar",null)
        if(j in 1..e.flows.lastIndex) builder.setNeutralButton("Excluir") { _,_ ->
            e.flows.removeAt(j); e.counts.removeAt(j); e.note("CF$j excluído"); flowsDialog()
        }
        val dialog=builder.show()
        dialog.getButton(-1).setOnClickListener {
            val value=amount.text.toString().replace(',','.').toDoubleOrNull()
            val n=if(times==null) 1 else times.text.toString().toIntOrNull() ?: 0
            if(value==null || !value.isFinite()) amount.error="Valor inválido"
            else try {
                e.edit(j,value,n); dialog.dismiss(); flowsDialog()
            } catch(ex:IllegalArgumentException) { amount.error=ex.message }
        }
    }
    private val prefs by lazy { getPreferences(MODE_PRIVATE) }
    private lateinit var redraw:()->Unit
    /** Envia a seleção de results ou historyDialog para Engine.recover e atualiza o visor por redraw. */
    private fun recall(v:Double,label:String) {
        e.recover(v,label)
        redraw()
    }
    /** Mostra avisos breves de form, dates e onActivityResult sem interromper a calculadora. */
    private fun msg(t:String) { Toast.makeText(this,t,Toast.LENGTH_LONG).show() }
    /** Abre pelo título os módulos financeiros, estatísticos, manual e preferências usados em onCreate. */
    private fun menu() {
        val items=arrayOf("SAC × PRICE","Depreciação","Datas","Estatística • Σ","Fluxos de caixa","Histórico","Som e vibração","Manual de operação")
        android.app.AlertDialog.Builder(this).setTitle("Ludus F12 • 0.4.1").setItems(items) { _,i ->
            when(i) {
                0 -> loans()
                1 -> dep()
                2 -> dates()
                3 -> statistics()
                4 -> flowsDialog()
                5 -> historyDialog()
                6 -> android.app.AlertDialog.Builder(this).setTitle("Resposta das teclas")
                    .setMultiChoiceItems(arrayOf("Som","Vibração"),BooleanArray(2){ prefs.getBoolean("opt$it",false) }) { _,j,b ->
                        prefs.edit().putBoolean("opt$j",b).apply()
                    }.setPositiveButton("OK",null).show()
                else -> assets.open("manual.txt").bufferedReader().use {
                    android.app.AlertDialog.Builder(this).setTitle("Manual • Ludus F12").setMessage(it.readText()).setPositiveButton("Fechar",null).show()
                }
            }
        }.show()
    }
    /** Cria os campos compartilhados por loans, dep, dates e statistics. Chama a ação escolhida e trata entradas inválidas. */
    private fun form(title:String,fields:List<Pair<String,String>>,actions:List<String>,run:(Int,List<String>)->Unit) {
        val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(6),dp(20),dp(10)) }
        val controls=fields.map { (label,value) ->
            panel.addView(TextView(this).apply { text=label })
            EditText(this).apply {
                setSingleLine(); setText(value); setSelectAllOnFocus(true)
                panel.addView(this)
            }
        }
        // Nas janelas financeiras apenas os campos rolam. Os três comandos permanecem visíveis.
        val fixed=actions.size==3 && (title.startsWith("Financiamento") || title=="Depreciação")
        val layout=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        val bar=LinearLayout(this)
        val scroll=ScrollView(this).apply { addView(panel) }
        if(fixed) {
            layout.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
            layout.addView(bar)
        }
        // Dialog com altura definida impede que o Android reduza a área rolável a zero.
        val dialog=if(fixed) android.app.Dialog(this).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            layout.addView(TextView(this@MainActivity).apply {
                text=title; textSize=17f; setTextColor(parseColor("#FFD187"))
                setPadding(dp(15),dp(8),dp(15),dp(8))
            },0)
            layout.setBackgroundColor(parseColor("#111920"))
            bar.addView(Button(this@MainActivity).apply {
                text="Fechar"; setPadding(0,0,0,0); isAllCaps=false
                setOnClickListener { dismiss() }
            },LinearLayout.LayoutParams(0,dp(48),1f))
            setContentView(layout)
            window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        } else android.app.AlertDialog.Builder(this).setTitle(title)
            .setView(scroll).setNegativeButton("Fechar",null).create()
        actions.forEachIndexed { j,name ->
            val button=Button(this).apply {
                    isSoundEffectsEnabled=false
                text=name; isAllCaps=false
                setOnClickListener {
                    try { run(j,controls.map { it.text.toString().trim() }) }
                    catch(ex:java.time.DateTimeException) { msg("Use datas válidas em DD/MM/AAAA") }
                    catch(ex:NumberFormatException) { msg("Confira os números. Não use separador de milhar.") }
                    catch(ex:IllegalArgumentException) { msg(ex.message ?: "Dados inválidos") }
                }
            }
            if(fixed) {
                button.setPadding(0,0,0,0)
                button.setAutoSizeTextTypeUniformWithConfiguration(8,14,1,2)
                bar.addView(button,j,LinearLayout.LayoutParams(0,dp(48),1f))
            } else panel.addView(button)
        }
        dialog.show()
        if(fixed) dialog.window?.setLayout(-1,-1)
    }
    /** Converte ponto ou vírgula decimal em número finito para os formulários de form. */
    private fun String.number()=replace(',','.').toDouble().also { require(it.isFinite()) { "Valor inválido" } }
    /** Exibe os indicadores de loans, statistics ou dates e chama recall ao selecionar um valor. */
    private fun results(name:String,values:Map<String,Double>) {
        val list=values.entries.toList()
        android.app.AlertDialog.Builder(this).setTitle(name)
            .setItems(list.map { it.key+"    "+fmt(it.value) }.toTypedArray()) { _,j -> recall(list[j].value,list[j].key); msg("Resultado enviado a X") }
            .setPositiveButton("Fechar",null).show()
    }
    /** Apresenta o relatório com cabeçalho fora da rolagem vertical e uma barra de exportação permanente. */
    private fun table(report:Report) {
        val body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        val content=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        val data=report.rows.map { report.display(it) }
        val total=listOf("Total")+report.totals.map { it.br() }
        val widths=report.headers.indices.map { c -> maxOf(report.headers[c].length,total[c].length,data.maxOf { it[c].length })+2 }
        /** Usa as mesmas larguras no cabeçalho, no corpo e no fechamento para manter os valores alinhados. */
        fun line(values:List<String>)=values.mapIndexed { j,v -> v.padStart(widths[j]) }.joinToString("")
        /** Monta textos monoespaçados sem quebra. A rolagem lateral inclui toda a grade. */
        fun block(value:String,accent:Boolean)=TextView(this).apply {
            text=value
            typeface=Typeface.MONOSPACE
            textSize=13f
            setHorizontallyScrolling(true)
            setTextColor(parseColor(if(accent) "#FFD187" else "#E7F3F2"))
            setPadding(dp(4),dp(5),dp(8),dp(5))
            if(accent) setBackgroundColor(parseColor("#203D50"))
        }
        content.addView(block(line(report.headers),true))
        content.addView(ScrollView(this).apply {
            addView(block(data.joinToString("\n") { line(it) },false))
        },LinearLayout.LayoutParams(-1,0,1f))
        content.addView(block(line(total),true))
        body.addView(HorizontalScrollView(this).apply { addView(content,FrameLayout.LayoutParams(-2,-1)) },LinearLayout.LayoutParams(-1,0,1f))
        val bar=LinearLayout(this)
        body.addView(bar)
        val dialog=android.app.Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        body.setBackgroundColor(parseColor("#111920"))
        // Resumo compacto para reservar área útil em celulares deitados.
        body.addView(TextView(this).apply {
            text=report.name+"   •   "+report.summary
            setPadding(dp(10),dp(6),dp(10),dp(6))
            setTextColor(parseColor("#FFCF83"))
            textSize=16f
        },0)
        listOf("CSV","Excel","PDF","Fechar").forEachIndexed { j,s ->
            bar.addView(Button(this).apply {
                text=s; isAllCaps=false; setPadding(0,0,0,0)
                setOnClickListener { if(j==3) dialog.dismiss() else export(report,j) }
            },LinearLayout.LayoutParams(0,dp(48),1f))
        }
        dialog.setContentView(body)
        dialog.show()
        dialog.window?.setLayout(-1,-1)
    }
    private var generating=false
    /** Gera um arquivo privado por vez fora da interface, depois pede ao Android o destino final. */
    private fun export(report:Report,format:Int) {
        if(generating) { msg("Gerando relatório…"); return }
        generating=true
        val ext=listOf("csv","xlsx","pdf")[format]
        val mime=listOf("text/csv","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet","application/pdf")[format]
        val temp=java.io.File(cacheDir,"relatorio.$ext")
        val progress=android.app.AlertDialog.Builder(this).setMessage("Gerando $ext…").setCancelable(false).show()
        Thread {
            val status=runCatching {
                temp.outputStream().buffered().use { out ->
                    // As três saídas partem da mesma simulação, sem reler campos que o usuário possa ter editado.
                    when(format) {
                        0 -> out.write(report.csv().toByteArray())
                        1 -> out.write(report.xlsx())
                        else -> report.pdf(out)
                    }
                }
            }
            runOnUiThread {
                generating=false
                if(!isDestroyed && !isFinishing) {
                    progress.dismiss()
                    if(status.isFailure) msg("Erro ao criar $ext")
                    else {
                        val intent=android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT)
                            .addCategory(android.content.Intent.CATEGORY_OPENABLE).setType(mime)
                            .putExtra(android.content.Intent.EXTRA_TITLE,"F12_${report.name}.$ext")
                        try { startActivityForResult(intent,44+format) }
                        catch(ex:android.content.ActivityNotFoundException) { msg("Seletor de arquivos indisponível") }
                    }
                }
            }
        }.start()
    }
    /** Resolve o código de export em extensão, copia os bytes para o documento escolhido e remove o temporário. */
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:android.content.Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode !in 44..46) return
        val ext=listOf("csv","xlsx","pdf")[requestCode-44]
        val temp=java.io.File(cacheDir,"relatorio.$ext")
        if(resultCode==RESULT_OK) data?.data?.let { uri ->
            runCatching {
                requireNotNull(contentResolver.openOutputStream(uri,"wt")).use { out -> temp.inputStream().use { it.copyTo(out) } }
            }.onSuccess { msg("Arquivo $ext salvo") }.onFailure { msg("Erro ao salvar $ext") }
        }
        temp.delete()
    }
    /** Converte valores monetários diretamente do texto de form para Report, evitando o arredondamento binário. */
    private fun String.decimal():java.math.BigDecimal {
        require(matches(Regex("[0-9]{1,15}([.,][0-9]{1,10})?"))) { "Use números positivos sem separador de milhares" }
        return replace(',','.').toBigDecimal()
    }
    /** Preenche o formulário com PV, i e n. Usa o módulo do capital pelo sentido dos fluxos da RPN. */
    private fun loans() {
        /** Converte os registradores de Engine em texto decimal editável sem notação exponencial. */
        fun initial(j:Int,scale:Int)=java.math.BigDecimal.valueOf(e.fin[j]).setScale(scale,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.',',')
        val empty=e.fin.all { it==0.0 }
        val p=if(empty) "10000" else initial(2,2).removePrefix("-")
        val i=if(empty) "1" else initial(1,10)
        val n=if(empty) "12" else initial(0,10)
        form("Financiamento • END • FV 0",listOf("Capital" to p,"Taxa por período (%)" to i,"Parcelas" to n),listOf("Comparar","SAC","PRICE")) { j,v ->
            /** Centraliza a leitura das condições para comparação e tabela do sistema solicitado. */
            fun calc(sac:Boolean)=Report.finance(v[0].decimal(),v[1].decimal(),v[2].toInt(),sac)
            if(j==0) {
                // Os totais são somas das linhas conciliadas. A conversão para Double ocorre só na interface RPN.
                val a=calc(true).totals
                val b=calc(false).totals
                results("Comparativo • toque para X",linkedMapOf("Juros SAC" to a[1].toDouble(),"Juros PRICE" to b[1].toDouble(),
                    "Total SAC" to a[0].toDouble(),"Total PRICE" to b[0].toDouble(),"Diferença de juros" to (b[1]-a[1]).toDouble()))
            } else table(calc(j==1))
        }
    }
    /** Encaminha custo, residual e vida útil a Report.asset e envia o resultado para table. */
    private fun dep()=form("Depreciação",listOf("Custo" to "10000","Valor residual" to "1000","Vida útil em anos" to "5","Fator DB (%)" to "200"),listOf("SL","SOYD","DB")) { j,v ->
        table(Report.asset(v[0].decimal(),v[1].decimal(),v[2].toInt(),j,if(j==2) v[3].decimal() else java.math.BigDecimal.ZERO))
    }
    /** Interpreta datas de form e usa Analysis.days ou LocalDate para diferenças e deslocamentos. */
    private fun dates() {
        val f=Analysis.dateFormat
        val today=java.time.LocalDate.now().format(f)
        form("Datas • DD/MM/AAAA",listOf("Data inicial" to today,"Data final" to today,"Dias a somar ou subtrair" to "30"),listOf("Diferença","Somar dias","Subtrair dias","Dia da semana")) { j,v ->
            val a=java.time.LocalDate.parse(v[0],f)
            // Isola o prazo com logaritmos. A taxa zero permite divisão direta entre saldo e prestação.
            if(j==0) {
                val d=Analysis.days(a,java.time.LocalDate.parse(v[1],f))
                results("Intervalo • toque para X",linkedMapOf("Dias corridos" to d[0],"Dias 30E/360" to d[1],"Anos ACT/ACT" to d[2]))
            } else {
                val b=when(j) { 1->a.plusDays(v[2].toLong()); 2->a.minusDays(v[2].toLong()); else->a }
                msg(b.format(f)+" • "+b.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL,locale))
            }
        }
    }
    /** Mantém os pares X e Y nas preferências e passa a série a Analysis.stats ao pedir resultados. */
    private fun statistics() {
        val points=prefs.getString("pairs","").orEmpty().split(';').filter { it.isNotEmpty() }.map {
            it.substringBefore(':').toDouble() to it.substringAfter(':').toDouble()
        }.toMutableList()
        form("Estatística",listOf("X" to "","Y ou peso" to "1","Alvo para previsão" to "0"),listOf("Σ+  Adicionar","Σ−  Retirar último","Resultados","Ver pares")) { j,v ->
            when(j) {
                0 -> points.add(v[0].number() to v[1].number())
                1 -> if(points.isNotEmpty()) points.removeAt(points.lastIndex)
                2 -> results("Estatística • toque para X",Analysis.stats(points,v[2].number()))
                3 -> android.app.AlertDialog.Builder(this).setTitle("Pares X e Y • "+points.size)
                    .setItems(points.map { fmt(it.first)+"     "+fmt(it.second) }.toTypedArray(),null).setPositiveButton("Fechar",null).show()
            }
            if(j<2) {
                prefs.edit().putString("pairs",points.joinToString(";") { it.first.toString()+":"+it.second }).apply()
                msg("Pares armazenados • "+points.size)
            }
        }
    }
    private val locale=Locale("pt","BR")
    private val formats=Array(10) { DecimalFormat("#,##0"+if(it==0) "" else "."+"0".repeat(it),DecimalFormatSymbols(locale)) }
    private val sci=DecimalFormat("0.########E0",DecimalFormatSymbols(locale))
    /** Aplica a precisão escolhida no motor a refresh e results sem alterar o número armazenado. */
    private fun fmt(v:Double)=when {
        v==0.0 -> formats[e.decimals].format(0)
        kotlin.math.abs(v) !in 1e-9..1e12 -> sci.format(v)
        else -> formats[e.decimals].format(v)
    }
    private lateinit var e:Engine
    /** Converte dimensões lógicas em pixels para box e os controles criados em onCreate. */
    private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
    /** Cria fundos arredondados usando dp para as teclas e o painel de onCreate. */
    private fun box(color:String)=GradientDrawable().apply {
        setColor(parseColor("#"+color)); cornerRadius=dp(9).toFloat()
    }
    private lateinit var input:(String)->Unit
    /** Persiste o texto de Engine.save que onCreate usa na próxima abertura. */
    override fun onPause() {
        getPreferences(MODE_PRIVATE).edit().putString("session",e.save()).apply()
        super.onPause()
    }
    /** Traduz teclas físicas para o mesmo fluxo input usado pelos botões em onCreate. */
    override fun onKeyDown(keyCode:Int,event:KeyEvent):Boolean {
        if(event.isCtrlPressed || event.isAltPressed) return super.onKeyDown(keyCode,event)
        val k=when(keyCode) {
            KeyEvent.KEYCODE_ENTER,KeyEvent.KEYCODE_NUMPAD_ENTER -> "ENTER"
            KeyEvent.KEYCODE_DEL -> "⌫"
            KeyEvent.KEYCODE_FORWARD_DEL -> "CLX"
            KeyEvent.KEYCODE_ESCAPE -> "AC"
            else -> when(val c=event.unicodeChar.toChar().lowercaseChar()) {
                in '0'..'9','+','%','f','g','n','i' -> c.toString()
                '.',',' -> ","
                '-' -> "−"
                '*' -> "×"
                '/' -> "÷"
                's' -> "STO"
                'r' -> "RCL"
                'c' -> "CPT"
                'p' -> "PV"
                'm' -> "PMT"
                'v' -> "FV"
                'h' -> "CHS"
                else -> return super.onKeyDown(keyCode,event)
            }
        }
        input(k)
        return true
    }
    /** Preserva o motor durante a rotação para recuperação em onCreate. */
    override fun onSaveInstanceState(outState:Bundle) {
        outState.putSerializable("engine",e)
        super.onSaveInstanceState(outState)
    }
    /** Restaura a sessão, monta painel e teclado e conecta input a Engine.press e refresh. */
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        e=state?.getSerializable("engine") as? Engine ?: Engine()
        if(state==null) {
            val saved=getPreferences(MODE_PRIVATE).getString("session",null)
            if(saved!=null) e=runCatching { Engine().apply { restore(saved) } }.getOrDefault(Engine())
        }
        val wide=resources.configuration.orientation==2
        val root=LinearLayout(this).apply {
            orientation=if(wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            setBackgroundColor(parseColor("#111920"))
            setOnApplyWindowInsetsListener { view,w ->
                val pad=dp(8)
                view.setPadding(pad+w.systemWindowInsetLeft,pad+w.systemWindowInsetTop,
                    pad+w.systemWindowInsetRight,pad+w.systemWindowInsetBottom)
                w
            }
        }
        /** Divide a tela em painel e teclado conforme a orientação detectada em onCreate. */
        fun section(weight:Float)=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL
            root.addView(this,LinearLayout.LayoutParams(if(wide) 0 else -1,if(wide) -1 else 0,weight))
        }
        val panel=section(if(wide) 40f else 34f)
        val keyboard=section(if(wide) 60f else 66f)
        /** Monta uma linha de texto adaptável do painel preenchido por refresh. */
        fun label(size:Int,weight:Float,color:String="DCE7EA",bg:String?=null)=TextView(this).apply {
            typeface=Typeface.MONOSPACE
            gravity=Gravity.CENTER_VERTICAL or Gravity.END
            setTextColor(parseColor("#"+color))
            maxLines=1
            setHorizontallyScrolling(false)
            setAutoSizeTextTypeUniformWithConfiguration(3,size,1,2)
            setPadding(dp(7),0,dp(7),0)
            if(bg!=null) background=box(bg)
            panel.addView(this,LinearLayout.LayoutParams(-1,0,weight).apply { setMargins(4,2,4,2) })
        }
        val title=label(16,1f,"F3C476")
        title.gravity=Gravity.CENTER
        val mem=label(13,1f)
        val cash=label(13,1f)
        val upper=label(14,1.1f,"A6E0D8")
        val display=label(38,2.3f,"152D2D","D2E8DB")
        val hint=label(13,1f,"F3C476")
        hint.gravity=Gravity.CENTER
        val buttons=mutableMapOf<String,Button>()
        /** Lê pilha, memórias e prefixo do motor para atualizar as áreas criadas por label e caption. */
        fun refresh() {
            title.text= "☰  F12   •   0.4.1   •   RPN   "+(if(e.begin) "BEGIN" else "END")+"   "+e.mode
            mem.text="n  ${fmt(e.fin[0])}    i  ${fmt(e.fin[1])}%"
            cash.text=(2..4).joinToString("  ") { "${e.keys[it]} ${fmt(e.fin[it])}" }
            upper.text="T ${fmt(e.stack[3])}   Z ${fmt(e.stack[2])}   Y ${fmt(e.stack[1])}"
            display.text="X  "+e.entry.replace('.',',').ifEmpty { fmt(e.stack[0]) }
            hint.text=e.info.ifEmpty { "CPT calcula   •   RCL consulta" }
            buttons["END"]?.text=caption("END")
            for(k in listOf("CPT","RCL","STO","f","g")) buttons[k]?.background=box(if(e.mode==k) "167C70" else "31576A")
        }
        redraw={ refresh() }
        title.setOnClickListener { menu() }
        // Unifica toque e teclado físico, aplica preferências e encaminha atalhos de diálogo antes de Engine.press.
        input={ key ->
            if(prefs.getBoolean("opt0",false)) root.playSoundEffect(SoundEffectConstants.CLICK)
            if(prefs.getBoolean("opt1",false)) root.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            if(e.mode=="f" && key in listOf("FIN","RCL")) {
                e.mode=""; e.info=""
                if(key=="FIN") flowsDialog() else historyDialog()
            } else e.press(key)
            refresh()
        }
        // Preserva a matriz de teclas da versão anterior e associa cada botão a caption e input.
        val rows=listOf("n i PV PMT FV","CPT RCL END FIN AC","X↔Y R↓ yˣ √x 1/x",
            "7 8 9 ÷ ⌫","4 5 6 × CLX","1 2 3 − %","0 , CHS + ENTER")
        for(line in rows) {
            val row=LinearLayout(this)
            keyboard.addView(row,LinearLayout.LayoutParams(-1,0,1f))
            for(k in line.split(" ")) {
                val gold=k in e.keys
                val b=Button(this).apply {
                    isSoundEffectsEnabled=false
                    isAllCaps=false
                    text=caption(k)
                    typeface=Typeface.DEFAULT_BOLD
                    maxLines=2
                    includeFontPadding=false
                    setHorizontallyScrolling(false)
                    setPadding(dp(3),0,dp(3),0)
                    setAutoSizeTextTypeUniformWithConfiguration(6,if(k.length==1) 23 else 16,1,2)
                    setTextColor(parseColor(if(gold) "#241B10" else "#F7FAFB"))
                    background=box(when {
                        gold -> "EDBE71"
                        k=="ENTER" -> "14786E"
                        k=="AC" -> "974737"
                        k in listOf("+","−","×","÷") -> "405970"
                        k.first().isDigit() || k=="," -> "33424F"
                        else -> "23313E"
                    })
                    setOnClickListener {
                        input(k)
                        alpha=0.55f
                        animate().alpha(1f).setDuration(140).start()
                    }
                }
                buttons[k]=b
                row.addView(b,LinearLayout.LayoutParams(0,-1,1f).apply {
                    val gap=dp(3); setMargins(gap,gap,gap,gap)
                })
            }
        }
        val bar=LinearLayout(this)
        panel.removeView(hint)
        panel.addView(bar,LinearLayout.LayoutParams(-1,0,1.25f))
        for(key in listOf("f","g","STO")) {
            val button=Button(this).apply {
                    isSoundEffectsEnabled=false
                isAllCaps=false
                text=key
                setPadding(0,0,0,0)
                setHorizontallyScrolling(false)
                setTextColor(parseColor(if(key=="f") "#FFD078" else "#B6E8FF"))
                setAutoSizeTextTypeUniformWithConfiguration(9,16,1,2)
                setOnClickListener { input(key) }
            }
            buttons[key]=button
            bar.addView(button,LinearLayout.LayoutParams(0,-1,1f).apply { setMargins(3,2,3,2) })
        }
        panel.addView(hint,LinearLayout.LayoutParams(-1,0,0.85f))
        refresh()
        setContentView(root)
    }
}
