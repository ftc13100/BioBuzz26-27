package org.firstinspires.ftc.teamcode.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.FileWriter

class BeaverLogger(path: String = "/sdcard/FIRST/log.csv") {
    private val rows = Channel<Map<String, String>>(Channel.UNLIMITED)
    private val file = File(path)

    init {
        file.parentFile?.mkdirs()
    }

    private val writeJob = CoroutineScope(Dispatchers.IO).async {
        try {
            FileWriter(file).buffered().use { writer ->
                var columns: List<String>? = null
                for (row in rows) {
                    val currentColumns = columns ?: row.keys.toList().also {
                        columns = it
                        writer.write(it.joinToString(","))
                        writer.newLine()
                    }

                    writer.write(currentColumns.joinToString(",") { row[it].orEmpty() })
                    writer.newLine()
                }
            }
        } finally {
            rows.cancel()
        }
    }

    fun log(vararg fields: Pair<String, Any?>) {
        log(linkedMapOf(*fields))
    }

    fun log(fields: Map<String, Any?>) {
        val row = fields.mapValues { (_, value) -> value?.toString().orEmpty() }
        rows.trySend(row).getOrThrow()
    }

    /** Waits for queued rows to reach the file and propagates any write failure. */
    fun close() {
        rows.close()
        runBlocking { writeJob.await() }
    }
}