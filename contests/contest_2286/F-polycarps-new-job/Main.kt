// Codeforces 2286 — Problem F: Polycarps New Job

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

/**
 * A bill fits a wallet exactly when its short side fits the wallet's short side and its long side the long one,
 * so all bills fit exactly when the largest short side and the largest long side do. Nothing else is kept.
 */
class Bills {
    private var largestShortSide = 0
    private var largestLongSide = 0

    fun add(x: Int, y: Int) {
        largestShortSide = maxOf(largestShortSide, minOf(x, y))
        largestLongSide = maxOf(largestLongSide, maxOf(x, y))
    }

    fun fitIn(h: Int, w: Int): Boolean = largestShortSide <= minOf(h, w) && largestLongSide <= maxOf(h, w)
}

fun solve() {
    val bills = Bills()
    repeat(In.int()) {
        val query = In.word()
        val a = In.int()
        val b = In.int()
        if (query == "+") bills.add(a, b)
        else out.append(if (bills.fitIn(a, b)) "YES" else "NO").append('\n')
    }
}

fun main() {
    solve()
    print(out)
}
