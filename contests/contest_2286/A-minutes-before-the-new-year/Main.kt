// Codeforces 2286 — Problem A: minutes-before-the-new-year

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
}

val out = StringBuilder()

const val MINUTES_PER_DAY = 24 * 60

/** Midnight is excluded by the statement, so the result is always in 1 until MINUTES_PER_DAY. */
fun minutesUntilMidnight(hours: Int, minutes: Int): Int = MINUTES_PER_DAY - (hours * 60 + minutes)

fun solve() {
    val hours = In.int()
    val minutes = In.int()
    out.append(minutesUntilMidnight(hours, minutes)).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
