// Codeforces 2286 — Problem D: Berland Poker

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

/**
 * The winner takes as many jokers as one hand holds; the leftover jokers are spread as evenly
 * as possible over the other k - 1 players, so the runner-up holds the ceiling of leftover / (k - 1).
 */
fun maxPoints(n: Int, m: Int, k: Int): Int {
    val winner = minOf(m, n / k)
    val leftover = m - winner
    val runnerUp = (leftover + k - 2) / (k - 1)
    return winner - runnerUp
}

fun solve() {
    val n = In.int()
    val m = In.int()
    val k = In.int()
    out.append(maxPoints(n, m, k)).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
