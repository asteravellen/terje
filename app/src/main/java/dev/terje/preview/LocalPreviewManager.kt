package dev.terje.preview

import dev.terje.engine.process.LongRunningProcessSpec
import dev.terje.engine.process.ProcessSupervisor
import java.io.IOException

data class PreviewSession(val processId: String, val endpoint: PreviewEndpoint)

class LocalPreviewManager(
    private val processes: ProcessSupervisor = ProcessSupervisor(),
    private val probeIntervalMillis: Long = 250
) {
    fun start(
        command: LongRunningProcessSpec,
        endpoint: PreviewEndpoint,
        readinessTimeoutMillis: Long = 30_000
    ): PreviewSession {
        val processId = processes.start(command)
        val deadline = System.nanoTime() + readinessTimeoutMillis * 1_000_000
        try {
            while (System.nanoTime() < deadline) {
                val snapshot = processes.snapshot(processId)
                if (snapshot == null || !snapshot.running) {
                    throw IOException("Development server exited before becoming ready: ${snapshot?.output.orEmpty()}")
                }
                if (PortProbe.isAcceptingConnections(endpoint)) {
                    return PreviewSession(processId, endpoint)
                }
                Thread.sleep(probeIntervalMillis)
            }
            throw IOException("Development server did not open ${endpoint.url} before timeout")
        } catch (error: Throwable) {
            processes.stop(processId)
            throw error
        }
    }

    fun stop(session: PreviewSession): Boolean = processes.stop(session.processId)
    fun output(session: PreviewSession): String = processes.snapshot(session.processId)?.output.orEmpty()
}
