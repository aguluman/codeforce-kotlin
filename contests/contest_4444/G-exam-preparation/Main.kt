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

fun solve() {
    val n = In.int()
    val k = In.int()
    val a = IntArray(n + 1)
    for (i in 1..n) a[i] = In.int()

    val twoPre = LongArray(n + 2)
    val zeroPre = LongArray(n + 1)
    for (i in 1..n) {
        twoPre[i] = twoPre[i - 1] + (2 - a[i])
        zeroPre[i] = zeroPre[i - 1] + if (a[i] == 0) 1 else 0
    }
    val twoTotal = twoPre[n]

    fun fromLeft(l: Int): Long {
        val hi = minOf(n, l + k)
        return zeroPre[l - 1] + (twoTotal - twoPre[hi]) + zeroPre[hi]
    }

    fun fromRight(r: Int): Long {
        val lo = maxOf(0, r - k - 1)
        return twoPre[lo] - zeroPre[lo] - zeroPre[r]
    }

    var best = zeroPre[n]
    val deque = IntArray(n)
    var head = 0
    var tail = 0
    for (r in 1..n) {
        if (a[r] != 0) continue
        while (tail > head && fromLeft(deque[tail - 1]) >= fromLeft(r)) tail--
        deque[tail++] = r
        while (deque[head] < r - k) head++
        best = minOf(best, fromLeft(deque[head]) + fromRight(r))
    }
    out.append(best).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
