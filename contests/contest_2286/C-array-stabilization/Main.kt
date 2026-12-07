// Codeforces 2286 — Problem C: Array Stabilization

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

    fun ints(n: Int) = IntArray(n) { int() }
}

val out = StringBuilder()

/** Removing an inner element changes neither max nor min, so only removing the smallest or the largest can help. */
fun minimumInstability(sorted: List<Int>): Int {
    val n = sorted.size
    return minOf(sorted[n - 1] - sorted[1], sorted[n - 2] - sorted[0])
}

fun solve() {
    val n = In.int()
    // Boxed sort uses Java's merge sort; IntArray.sort() can be pushed to O(n^2) by anti-quicksort tests.
    val a = In.ints(n).sorted()
    out.append(minimumInstability(a)).append('\n')
}

fun main() {
    solve()
    print(out)
}
