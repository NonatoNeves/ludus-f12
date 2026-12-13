// Autoria: Raimundo Nonato Neves Junior
package lab.ludus.f12

import java.io.ByteArrayOutputStream
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry

/** Monta o pacote Open XML usado por export. Os rótulos são constantes internas de Report. */
fun Report.xlsx():ByteArray {
    val bytes=ByteArrayOutputStream()
    val ns="http://schemas.openxmlformats.org/"
    val rel=ns+"officeDocument/2006/relationships"
    val main=ns+"spreadsheetml/2006/main"
    val mime="application/vnd.openxmlformats-officedocument.spreadsheetml."
    ZipOutputStream(bytes).use { z ->
        /** Grava cada parte do documento em UTF-8 e fecha sua entrada antes da próxima. */
        fun part(path:String,xml:String) {
            z.putNextEntry(ZipEntry(path))
            z.write(xml.toByteArray())
            z.closeEntry()
        }
        // O manifesto liga a pasta de trabalho à planilha financeira e aos estilos numéricos.
        part("[Content_Types].xml","""<Types xmlns="${ns}package/2006/content-types">
        <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
        <Default Extension="xml" ContentType="application/xml"/>
        <Override PartName="/xl/workbook.xml" ContentType="${mime}sheet.main+xml"/>
        <Override PartName="/xl/styles.xml" ContentType="${mime}styles+xml"/>
        <Override PartName="/xl/worksheets/sheet1.xml" ContentType="${mime}worksheet+xml"/></Types>""")
        part("_rels/.rels","""<Relationships xmlns="${ns}package/2006/relationships"><Relationship Id="rId1" Type="$rel/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
        part("xl/workbook.xml","""<workbook xmlns="$main" xmlns:r="$rel"><sheets><sheet name="$name" sheetId="1" r:id="rId1"/></sheets><calcPr calcId="191029" fullCalcOnLoad="1"/></workbook>""")
        part("xl/_rels/workbook.xml.rels","""<Relationships xmlns="${ns}package/2006/relationships"><Relationship Id="rId1" Type="$rel/worksheet" Target="worksheets/sheet1.xml"/><Relationship Id="rId2" Type="$rel/styles" Target="styles.xml"/></Relationships>""")
        // Estilos para texto, cabeçalho, valores em reais e totais destacados.
        part("xl/styles.xml","""<styleSheet xmlns="$main">
        <fonts count="2"><font><sz val="11"/><name val="Calibri"/></font><font><b/><color rgb="FFFFFFFF"/><sz val="11"/><name val="Calibri"/></font></fonts>
        <fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FF165C61"/><bgColor indexed="64"/></patternFill></fill></fills>
        <borders count="1"><border/></borders><cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
        <cellXfs count="4"><xf xfId="0"/><xf xfId="0" fontId="1" fillId="2" applyFill="1" applyFont="1"/><xf xfId="0" numFmtId="4" applyNumberFormat="1"/><xf xfId="0" numFmtId="4" fontId="1" fillId="2" applyNumberFormat="1" applyFill="1" applyFont="1"/></cellXfs>
        <cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles></styleSheet>""")
        val xml=StringBuilder()
        /** Insere legendas inline sem obrigar o aplicativo a manter um dicionário de textos. */
        fun text(ref:String,value:String,style:Int=1) {
            xml.append("""<c r="$ref" s="$style" t="inlineStr"><is><t>$value</t></is></c>""")
        }
        /** Inclui valor em cache para visualizadores e fórmula para recálculo no Excel. */
        fun number(ref:String,value:String,style:Int=2,formula:String="") {
            xml.append("""<c r="$ref" s="$style">""")
            if(formula.isNotEmpty()) xml.append("<f>$formula</f>")
            xml.append("<v>$value</v></c>")
        }
        xml.append("""<worksheet xmlns="$main"><sheetViews><sheetView workbookViewId="0"><pane ySplit="7" topLeftCell="A8" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews><cols><col min="1" max="5" width="23" customWidth="1"/></cols><sheetData><row r="1">""")
        text("A1","LUDUS F12 • 0.4.1"); text("B1",name); text("C1",if(loan) "END • R$" else "Anual • R$")
        xml.append("</row>")
        // Os parâmetros documentam a simulação. Os lançamentos em centavos são preservados para auditoria.
        parameters.forEachIndexed { j,p ->
            val r=j+2
            xml.append("""<row r="$r">""")
            text("A$r",p.first,0); number("B$r",p.second.toPlainString(),if(j==0 || (!loan && j==1)) 2 else 0)
            xml.append("</row>")
        }
        xml.append("""<row r="7">""")
        headers.forEachIndexed { c,h -> text("${'A'+c}7",h) }
        xml.append("</row>")
        rows.forEachIndexed { j,row ->
            val r=8+j
            xml.append("""<row r="$r">""")
            // Juros e amortizações conciliados geram prestação e saldo. Na depreciação, a despesa gera o acumulado.
            val formulas=if(loan) listOf("","ROUND(C$r+D$r,2)","","","ROUND(B2-SUM(D8:D$r),2)")
                else listOf("","","ROUND(SUM(B8:B$r),2)","ROUND(B2-C$r,2)")
            row.forEachIndexed { c,v -> number("${'A'+c}$r",v.toPlainString(),if(c==0) 0 else 2,formulas[c]) }
            xml.append("</row>")
        }
        // Somam-se apenas colunas de movimento. Saldos e acumulados reproduzem a última linha.
        val end=7+rows.size
        xml.append("""<row r="${end+1}">""")
        text("A${end+1}","TOTAL / SALDO")
        totals.forEachIndexed { j,v ->
            val col='B'+j
            val formula=if(j<(if(loan) 3 else 1)) "ROUND(SUM(${col}8:$col$end),2)" else "$col$end"
            number("$col${end+1}",v.toPlainString(),3,formula)
        }
        xml.append("""</row></sheetData><pageSetup orientation="landscape" fitToWidth="1" fitToHeight="0"/></worksheet>""")
        part("xl/worksheets/sheet1.xml",xml.toString())
    }
    return bytes.toByteArray()
}
