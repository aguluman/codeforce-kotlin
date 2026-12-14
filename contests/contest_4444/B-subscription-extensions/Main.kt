// Codeforces 4444 — Problem B: Subscription Extensions

object In {
    private val stream = System.`in`
    private val buf = ByteArray(1 shl 16)
    private var len = 0
    private var pos = 0

    private fun read(): Int {
        if (pos == len) {
            len = stream.read(buf, 0, buf.size)
            pos = 0
            if (len <= 0) {
                len = 0
                return -1
            }
        }
        return buf[pos++].toInt()
    }

    private fun skipBlanks(): Int {
        var c = read()
        while (c != -1 && c <= ' '.code) c = read()
        return c
    }

    fun long(): Long {
        var c = skipBlanks()
        val negative = c == '-'.code
        if (negative) c = read()
        var r = 0L
        while (c >= '0'.code && c <= '9'.code) {
            r = r * 10 + (c - '0'.code)
            c = read()
        }
        return if (negative) -r else r
    }

    fun int(): Int = long().toInt()

    fun word(): String {
        val sb = StringBuilder()
        var c = skipBlanks()
        while (c > ' '.code) {
            sb.append(c.toChar())
            c = read()
        }
        return sb.toString()
    }
}

val out = StringBuilder()

fun solve() {
    val expiresAt = HashMap<String, Long>()
    repeat(In.int()) {
        val t = In.long()
        val type = In.word()
        val name = In.word()
        val expiry = expiresAt[name] ?: 0L
        val active = t < expiry
        if (type == "BUY") {
            val d = In.long()
            expiresAt[name] = (if (active) expiry else t) + d
        } else {
            out.append(if (active) "YES" else "NO").append('\n')
        }
    }
}

fun main() {
    solve()
    print(out)
}
