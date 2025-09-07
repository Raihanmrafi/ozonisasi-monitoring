package com.example.ozonmonitoring.utils

import android.content.Context
import android.net.Uri
import com.example.ozonmonitoring.data.model.MonitoringData
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.IOException

object FileExporter {

    private val headers = listOf("Waktu", "Suhu (°C)", "pH", "DO (mg/L)", "Turbidity (NTU)", "Tegangan (V)")

    /**
     * Menulis data ke file CSV.
     */
    fun writeCsv(context: Context, dataList: List<MonitoringData>, uri: Uri) {
        val csvContent = buildString {
            appendLine(headers.joinToString(","))
            dataList.forEach { data ->
                val timestamp = DateUtils.formatTimestamp(data.timestampRaw as? Long ?: 0L, "yyyy-MM-dd HH:mm:ss")
                val line = listOf(
                    timestamp,
                    data.suhuValue?.toString() ?: "N/A",
                    data.phValue?.toString() ?: "N/A",
                    data.doValue?.toString() ?: "N/A",
                    data.voltValue?.toString() ?: "N/A"
                ).joinToString(",")
                appendLine(line)
            }
        }

        try {
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(csvContent.toByteArray())
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    /**
     * Menulis data ke file Excel (.xlsx).
     */
    fun writeXlsx(context: Context, dataList: List<MonitoringData>, uri: Uri) {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Histori Data")

        // Buat baris header
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            headerRow.createCell(index).setCellValue(header)
        }

        // Isi data
        dataList.forEachIndexed { index, data ->
            val row = sheet.createRow(index + 1)
            val timestamp = DateUtils.formatTimestamp(data.timestampRaw as? Long ?: 0L, "yyyy-MM-dd HH:mm:ss")
            row.createCell(0).setCellValue(timestamp)
            row.createCell(1).setCellValue(data.suhuValue?.toDouble() ?: 0.0)
            row.createCell(2).setCellValue(data.phValue?.toDouble() ?: 0.0)
            row.createCell(3).setCellValue(data.doValue?.toDouble() ?: 0.0)
            row.createCell(5).setCellValue(data.voltValue?.toDouble() ?: 0.0)
        }

        try {
            context.contentResolver.openOutputStream(uri)?.use {
                workbook.write(it)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            workbook.close()
        }
    }

    /**
     * Menulis data ke file PDF dalam bentuk tabel laporan.
     */
    fun writePdf(context: Context, dataList: List<MonitoringData>, uri: Uri) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                val writer = PdfWriter(outputStream)
                val pdf = PdfDocument(writer)
                val document = Document(pdf)

                // Judul Laporan
                document.add(Paragraph("Laporan Histori Kualitas Air").setBold().setFontSize(18f).setTextAlignment(TextAlignment.CENTER))
                document.add(Paragraph("Tanggal Ekspor: ${DateUtils.formatTimestamp(System.currentTimeMillis(), "dd MMMM yyyy")}").setTextAlignment(TextAlignment.CENTER))

                // Tabel
                val table = Table(UnitValue.createPercentArray(floatArrayOf(4f, 2f, 2f, 2f, 2f, 2f))).useAllAvailableWidth()
                table.setMarginTop(20f)

                // Header Tabel
                headers.forEach { header ->
                    table.addHeaderCell(
                        Cell().add(Paragraph(header).setBold())
                            .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                            .setTextAlignment(TextAlignment.CENTER)
                    )
                }

                // Isi Tabel
                dataList.forEach { data ->
                    val timestamp = DateUtils.formatTimestamp(data.timestampRaw as? Long ?: 0L, "yyyy-MM-dd HH:mm:ss")
                    table.addCell(Cell().add(Paragraph(timestamp)))
                    table.addCell(Cell().add(Paragraph(data.suhuValue?.toString() ?: "N/A")).setTextAlignment(TextAlignment.CENTER))
                    table.addCell(Cell().add(Paragraph(data.phValue?.toString() ?: "N/A")).setTextAlignment(TextAlignment.CENTER))
                    table.addCell(Cell().add(Paragraph(data.doValue?.toString() ?: "N/A")).setTextAlignment(TextAlignment.CENTER))
                    table.addCell(Cell().add(Paragraph(data.voltValue?.toString() ?: "N/A")).setTextAlignment(TextAlignment.CENTER))
                }

                document.add(table)
                document.close()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
