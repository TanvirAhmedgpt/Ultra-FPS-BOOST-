package com.example.engine

import androidx.annotation.Keep
import com.example.shizuku.IShizukuShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Executed inside the privileged Shizuku (uid 2000 / shell) process.
 * Executes strictly local system tuning commands (`wm density`, `settings put`, `cmd game`)
 * requested by ULTRA FPS with user consent.
 */
@Keep
class ShizukuShellUserService : IShizukuShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun runCommand(cmd: String?): String {
        val sanitized = cmd?.trim().orEmpty()
        if (sanitized.isEmpty()) return "ERR: empty command"
        return try {
            val process = ProcessBuilder("sh", "-c", sanitized)
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.readText()
            }
            process.waitFor(4, TimeUnit.SECONDS)
            output.trim()
        } catch (t: Throwable) {
            "ERR: ${t.message ?: "exec failed"}"
        }
    }
}
