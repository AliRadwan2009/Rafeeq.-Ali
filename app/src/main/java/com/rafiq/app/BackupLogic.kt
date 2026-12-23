package com.rafiq.app

import java.io.ByteArrayOutputStream
import java.io.InputStream

const val MAX_BACKUP_BYTES = 10 * 1024 * 1024

/** Reads UTF-8 text and stops as soon as the input exceeds [maxBytes]. */
fun readUtf8Limited(input: InputStream, maxBytes: Int): String {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        require(out.size() + read <= maxBytes) { "حجم النسخة أكبر من الحد المسموح (10 ميجابايت)." }
        out.write(buffer, 0, read)
    }
    return out.toString("UTF-8")
}

/** Items from [incoming] whose key is neither in [existing] nor repeated within [incoming]. */
fun <T, K> onlyNew(existing: List<T>, incoming: List<T>, key: (T) -> K): List<T> {
    val known = existing.map(key).toHashSet()
    return incoming.filter { known.add(key(it)) }
}
