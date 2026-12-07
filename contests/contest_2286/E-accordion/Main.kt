// Codeforces 2286 — Problem E: Accordion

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

/**
 * Take the first '[' and the first ':' after it, and the last ']' and the last ':' before it:
 * any other choice of the four ends encloses a sub-range of this one, so it cannot hold more '|'.
 */
fun longestAccordion(s: String): Int {
    val open = s.indexOf('[')
    if (open < 0) return -1
    val firstColon = s.indexOf(':', open + 1)
    if (firstColon < 0) return -1
    val close = s.lastIndexOf(']')
    val lastColon = s.lastIndexOf(':', close - 1)
    if (lastColon <= firstColon) return -1
    return 4 + (firstColon + 1 until lastColon).count { s[it] == '|' }
}

fun solve() {
    out.append(longestAccordion(In.word())).append('\n')
}

fun main() {
    solve()
    print(out)
}
