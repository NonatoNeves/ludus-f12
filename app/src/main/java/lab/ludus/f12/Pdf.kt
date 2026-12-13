// Autoria: Raimundo Nonato Neves Junior
package lab.ludus.f12

import android.graphics.*
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

/** Exporta o mesmo Report da tela para páginas A4 com colunas alinhadas e cabeçalho repetido. */
fun Report.pdf(output:OutputStream) {
    val doc=PdfDocument()
    val ink=Paint(Paint.ANTI_ALIAS_FLAG)
    val pages=rows.chunked(32)
    try {
        pages.forEachIndexed { index,group ->
            val page=doc.startPage(PdfDocument.PageInfo.Builder(595,842,index+1).create())
            val c=page.canvas
            /** Dimensiona o texto de cada célula para que valores extensos não invadam a coluna vizinha. */
            fun label(s:String,x:Int,y:Int,size:Int,width:Int,right:Boolean=false,color:String="#17354A") {
                ink.textSize=size.toFloat()
                ink.color=Color.parseColor(color)
                ink.textAlign=if(right) Paint.Align.RIGHT else Paint.Align.LEFT
                if(ink.measureText(s)>width) ink.textSize*=width/ink.measureText(s)
                c.drawText(s,x.toFloat(),y.toFloat(),ink)
            }
            /** Pinta faixas do cabeçalho e das linhas alternadas antes de inserir os números. */
            fun band(y:Int,h:Int,color:String) {
                ink.color=Color.parseColor(color)
                c.drawRect(26f,y.toFloat(),569f,(y+h).toFloat(),ink)
            }
            /** Distribui os valores de display no espaço disponível, reservando a primeira coluna ao período. */
            fun cells(values:List<String>,y:Int,color:String) {
                val w=474/(values.size-1)
                label(values.first(),32,y,10,54,false,color)
                values.drop(1).forEachIndexed { j,s -> label(s,88+w*(j+1),y,10,w-5,true,color) }
            }
            // Repete as condições em todas as páginas para permitir leitura independente de cada folha.
            band(22,45,"#152D40")
            label("LUDUS F12    /    $name",38,51,18,360,false,"#FFCF86")
            label(if(loan) "Financiamento END" else "Depreciação anual",555,49,11,150,true,"#FFFFFF")
            label(parameters.joinToString("     ") { it.first+"  "+it.second.toPlainString().replace('.',',') },30,88,11,530)
            label("R$   •   $summary",30,110,12,530)
            band(123,22,"#146563")
            cells(headers,138,"#FFFFFF")
            group.forEachIndexed { j,row ->
                if(j%2==0) band(145+19*j,19,"#EDF4F6")
                cells(display(row),159+19*j,"#163347")
            }
            // O total corresponde ao relatório completo e só aparece na última página.
            if(index==pages.lastIndex) {
                val y=149+19*group.size
                band(y,22,"#146563")
                cells(listOf("TOTAL")+totals.map { it.br() },y+15,"#FFFFFF")
            }
            label("Ludus Creative Lab   •   Raimundo Nonato Neves Junior   •   0.4.1",30,813,9,450)
            label("${index+1} / ${pages.size}",560,813,10,65,true)
            doc.finishPage(page)
        }
        doc.writeTo(output)
    } finally { doc.close() }
}
