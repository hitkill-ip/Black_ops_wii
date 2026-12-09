package com.blackops.recomp.data

import java.io.File

object RecompEngine {
    fun start(file: File, onProgress: (Int) -> Unit): String {
        val info = RvzReader.readInfo(file)
        if (!info.isRvz) return "Arquivo não é RVZ"
        if (info.gameId != "SC7E52") return "ID errado: ${info.gameId}"
        for (p in 0..100 step 10) {
            Thread.sleep(100)
            onProgress(p)
        }
        return "OK: ${info.gameId} - ${info.fileSize / 1024 / 1024} MB lido"
    }
}
