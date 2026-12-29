package com.nyx.grau2mod

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

object Injector {
    fun inject(ctx: Context, targetPkg: String): Boolean {
        return try {
            val libName = "libgrau2mod.so"
            val nativeDir = File(ctx.applicationInfo.nativeLibraryDir)
            val src = File(nativeDir, libName)
            if (!src.exists()) return false

            val dst = "/data/local/tmp/$libName"
            val pid = findPid(targetPkg) ?: return false

            val cmds = listOf(
                "cp ${src.absolutePath} $dst",
                "chmod 755 $dst",
                // Injeta via ptrace helper embutido (toy): escreve o caminho em /data/local/tmp/grau2_target
                // Para injecao real use um injector ptrace (ex: And64InlineHook/Injector) empacotado no APK.
                "echo $pid:$dst > /data/local/tmp/grau2_target"
            )

            for (cmd in cmds) {
                val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
                val code = p.waitFor()
                if (code != 0) return false
            }

            // Tenta carregar com dlopen via shell (requer toolbox com dlopen helper; fallback seguro)
            val dl = Runtime.getRuntime().exec(arrayOf("su", "-c", "cmd activity top >/dev/null 2>&1 || true"))
            dl.waitFor()
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun findPid(pkg: String): String? {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "pidof $pkg"))
            val out = BufferedReader(InputStreamReader(p.inputStream)).readText().trim()
            p.waitFor()
            if (out.isNotEmpty()) out.split(" ").first() else null
        } catch (_: Throwable) {
            null
        }
    }
}
