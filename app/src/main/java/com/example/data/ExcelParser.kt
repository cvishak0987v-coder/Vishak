package com.example.data

import java.io.InputStream
import java.util.zip.ZipInputStream
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

object ExcelParser {
    data class ExcelRow(
        val pin: String,
        val name: String,
        val subject: String,
        val mid1: Int?,
        val mid2: Int?,
        val semester: Int?
    )

    fun parseXlsx(inputStream: InputStream): List<ExcelRow> {
        val sharedStrings = mutableListOf<String>()
        val rows = mutableListOf<Map<Int, String>>()
        
        try {
            val zipInputStream = ZipInputStream(inputStream)
            var entry = zipInputStream.nextEntry
            var sheetXmlBytes: ByteArray? = null
            var stringsXmlBytes: ByteArray? = null
            
            while (entry != null) {
                if (entry.name == "xl/sharedStrings.xml") {
                    stringsXmlBytes = zipInputStream.readBytes()
                } else if (entry.name == "xl/worksheets/sheet1.xml") {
                    sheetXmlBytes = zipInputStream.readBytes()
                }
                zipInputStream.closeEntry()
                entry = zipInputStream.nextEntry
            }
            
            if (stringsXmlBytes != null) {
                parseSharedStrings(stringsXmlBytes.inputStream(), sharedStrings)
            }
            if (sheetXmlBytes != null) {
                parseSheet(sheetXmlBytes.inputStream(), sharedStrings, rows)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        // Map raw cell rows to ExcelRow objects
        // Expected columns: PIN Number | Student Name | Subject | Mid-1 | Mid-2 | Semester
        val parsedRows = mutableListOf<ExcelRow>()
        for (rowMap in rows) {
            val pin = rowMap[0]?.trim() ?: ""
            if (pin.isEmpty() || pin.lowercase() == "pin" || pin.lowercase().contains("number")) continue
            val name = rowMap[1] ?: ""
            val subject = rowMap[2] ?: ""
            val mid1 = rowMap[3]?.toIntOrNull()
            val mid2 = rowMap[4]?.toIntOrNull()
            val semester = rowMap[5]?.toIntOrNull()
            parsedRows.add(ExcelRow(pin, name, subject, mid1, mid2, semester))
        }
        return parsedRows
    }

    private fun parseSharedStrings(inputStream: InputStream, sharedStrings: MutableList<String>) {
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(inputStream, "UTF-8")
        var eventType = parser.eventType
        val currentText = StringBuilder()
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "t") {
                currentText.setLength(0)
            } else if (eventType == XmlPullParser.TEXT) {
                currentText.append(parser.text)
            } else if (eventType == XmlPullParser.END_TAG && parser.name == "t") {
                sharedStrings.add(currentText.toString())
            }
            eventType = parser.next()
        }
    }

    private fun parseSheet(inputStream: InputStream, sharedStrings: List<String>, rows: MutableList<Map<Int, String>>) {
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(inputStream, "UTF-8")
        var eventType = parser.eventType
        
        var currentRowMap = mutableMapOf<Int, String>()
        var colIndex = -1
        var isString = false
        val currentText = StringBuilder()

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    if (parser.name == "row") {
                        currentRowMap = mutableMapOf()
                    } else if (parser.name == "c") {
                        val ref = parser.getAttributeValue(null, "r") ?: ""
                        colIndex = getColIndex(ref)
                        val type = parser.getAttributeValue(null, "t") ?: ""
                        isString = type == "s"
                        currentText.setLength(0)
                    }
                }
                XmlPullParser.TEXT -> {
                    currentText.append(parser.text)
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "c") {
                        val rawVal = currentText.toString().trim()
                        val finalVal = if (isString && rawVal.isNotEmpty()) {
                            val stringIdx = rawVal.toIntOrNull()
                            if (stringIdx != null && stringIdx in sharedStrings.indices) {
                                sharedStrings[stringIdx]
                            } else {
                                rawVal
                            }
                        } else {
                            rawVal
                        }
                        if (colIndex != -1) {
                            currentRowMap[colIndex] = finalVal
                        }
                    } else if (parser.name == "row") {
                        if (currentRowMap.isNotEmpty()) {
                            rows.add(currentRowMap)
                        }
                    }
                }
            }
            eventType = parser.next()
        }
    }

    private fun getColIndex(cellRef: String): Int {
        var colStr = ""
        for (char in cellRef) {
            if (char.isLetter()) {
                colStr += char
            } else {
                break
            }
        }
        var colIndex = 0
        for (char in colStr) {
            colIndex = colIndex * 26 + (char.uppercaseChar() - 'A' + 1)
        }
        return colIndex - 1
    }
}
