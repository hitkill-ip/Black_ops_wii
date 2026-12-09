package com.blackops.recomp.data

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class RvzInfo(
    val gameId: String,
    val isRvz: Boolean,
    val fileSize: Long,
    val headerSize: Long
)

object RvzReader {
    fun readInfo(file: File): RvzInfo {
        RandomAccessFile(file, "r").use { raf ->
            val header = ByteArray(0x70)
            raf.readFully(header)
            val isRvz = header[0] == 'R'.code.toByte() &&
                        header[1] == 'V'.code.toByte() &&
                        header[2] == 'Z'.code.toByte()
            val gameId = String(header, 0x58, 6, Charsets.US_ASCII)
            return RvzInfo(
                gameId = gameId,
                isRvz = isRvz,
                fileSize = file.length(),
                headerSize = 0x70
            )
        }
    }
}
