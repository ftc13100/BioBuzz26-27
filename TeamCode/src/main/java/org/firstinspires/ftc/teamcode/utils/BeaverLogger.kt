package org.firstinspires.ftc.teamcode.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.FileWriter

class BeaverLogger(path: String = "/sdcard/FIRST/log.csv") {
    private val rows = Channel<Map<String, String>>(Channel.UNLIMITED)
    private val file = File(path)

    init {
        try {
            file.parentFile?.mkdirs()
        } catch (_: Exception) {
            // Protect against missing storage permissions or directory creation failure
        }
    }

    private val writeJob = CoroutineScope(Dispatchers.IO).async {
        try {
            if (file.parentFile?.exists() == true || file.parentFile?.mkdirs() == true) {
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
            }
        } catch (_: Exception) {
            // Prevent I/O errors from crashing the OpMode thread
        } finally {
            rows.cancel()
        }
    }

    fun log(vararg fields: Pair<String, Any?>) {
        log(linkedMapOf(*fields))
    }

    fun log(fields: Map<String, Any?>) {
        val row = fields.mapValues { (_, value) -> value?.toString().orEmpty() }
        try {
            rows.trySend(row)
        } catch (_: Exception) {
            // Ignore channel send exceptions
        }
    }

    /** Waits for queued rows to reach the file and propagates any write failure. */
    fun close() {
        rows.close()
        try {
            runBlocking { writeJob.await() }
        } catch (_: Exception) {
            // Ignore exception on close
        }
    }
}