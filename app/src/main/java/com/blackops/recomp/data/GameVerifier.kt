package com.blackops.recomp.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest

sealed class VerifyResult {
    data class Ok(val sha1: String, val gameId: String) : VerifyResult()
    data class Fail(val message: String) : VerifyResult()
}

/**
 * Verifica a cópia do usuário. Nada é baixado nem copiado: o arquivo é apenas lido.
 *
 * Observação: o SHA-1 de um RVZ depende das opções de compressão usadas pelo
 * usuário, então não existe um único hash "oficial". Por isso a verificação
 * combina: (1) magic "RVZ", (2) Game ID + região USA no cabeçalho do disco
 * embutido no RVZ, e (3) SHA-1 calculado (exibido e, se quiser rigor total,
 * comparado com KNOWN_SHA1).
 */
object GameVerifier {
    const val ERROR_MSG = "Versão não suportada. Use sua cópia original USA"

    /** Preencha com o(s) SHA-1 do SEU arquivo RVZ para checagem estrita. Vazio = só checa Game ID/região. */
    val KNOWN_SHA1: Set<String> = emptySet()

    // Game ID de Black Ops (Wii) USA: SBK + 'E' (região NTSC-U) + publisher.
    private const val ID_PREFIX = "SBK"
    private const val REGION_USA = 'E'

    suspend fun findRvz(context: Context, treeUri: Uri): DocumentFile? = withContext(Dispatchers.IO) {
        val dir = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext null
        dir.listFiles().firstOrNull { it.isFile && it.name?.endsWith(".rvz", true) == true }
    }

    suspend fun verify(
        context: Context,
        file: DocumentFile,
        onProgress: (Float) -> Unit
    ): VerifyResult = withContext(Dispatchers.IO) {
        try {
            val total = file.length().coerceAtLeast(1L)
            val md = MessageDigest.getInstance("SHA-1")
            context.contentResolver.openInputStream(file.uri)?.use { input ->
                val buf = ByteArray(1 shl 20)
                var read = 0L
                var header: ByteArray? = null
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    if (header == null) header = buf.copyOf(minOf(n, 0x60))
                    md.update(buf, 0, n)
                    read += n
                    onProgress(read.toFloat() / total)
                }
                val h = header ?: return@withContext VerifyResult.Fail(ERROR_MSG)
                if (h.size < 0x5E || String(h, 0, 4, Charsets.ISO_8859_1) != "RVZ\u0001")
                    return@withContext VerifyResult.Fail(ERROR_MSG)

                // Cabeçalho do disco embutido começa em 0x58 (Game ID = 6 bytes)
                val gameId = String(h, 0x58, 6, Charsets.US_ASCII)
                val sha1 = md.digest().joinToString("") { "%02x".format(it) }
                val idOk = gameId.startsWith(ID_PREFIX) && gameId[3] == REGION_USA
                val hashOk = KNOWN_SHA1.isEmpty() || sha1 in KNOWN_SHA1
                if (idOk && hashOk) VerifyResult.Ok(sha1, gameId) else VerifyResult.Fail(ERROR_MSG)
            } ?: VerifyResult.Fail("Não foi possível abrir o arquivo.")
        } catch (e: Exception) {
            VerifyResult.Fail("Erro ao ler o arquivo: ${e.message}")
        }
    }
}
