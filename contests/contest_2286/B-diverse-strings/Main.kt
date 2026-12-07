// Codeforces 2286 — Problem B: Diverse Strings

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

/** Distinct letters spanning exactly as many alphabet positions as there are letters leave no gap, and vice versa. */
fun isDiverse(s: String): Boolean =
    s.toSet().size == s.length && s.max() - s.min() + 1 == s.length

fun solve() {
    out.append(if (isDiverse(In.word())) "Yes" else "No").append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
