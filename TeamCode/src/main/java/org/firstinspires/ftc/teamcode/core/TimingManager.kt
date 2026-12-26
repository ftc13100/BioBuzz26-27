package org.firstinspires.ftc.teamcode.core

object TimingManager {
    var firstOnUpdate = true
    var startSystemTime = 0.toLong()
    var loopTime = 0.0
    var lastLoopTime = 0.0
    var maxLoopTime = 0.0
    var minLoopTime = Double.MAX_VALUE
    var lastTelemetryTime = 0.0
    var now = 0.0

    fun updateTiming() {
        now = System.nanoTime() / 1_000_000.0

        if (firstOnUpdate) {
            lastTelemetryTime = now
            lastLoopTime = now
            firstOnUpdate = false
            return
        }

        loopTime = now - lastLoopTime
        lastLoopTime = now
        if (loopTime > maxLoopTime) maxLoopTime = loopTime
        if (loopTime < minLoopTime) minLoopTime = loopTime
    }
}