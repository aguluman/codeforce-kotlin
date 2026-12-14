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

fun minCost(n: Int, a: LongArray, gap: Int, dp: LongArray, deque: IntArray): Long {
    dp[0] = 0
    var head = 0
    var tail = 0
    deque[tail++] = 0
    for (i in 1..n) {
        while (deque[head] < i - gap - 1) head++
        dp[i] = a[i] + dp[deque[head]]
        while (tail > head && dp[deque[tail - 1]] >= dp[i]) tail--
        deque[tail++] = i
    }
    var best = Long.MAX_VALUE
    for (j in maxOf(0, n - gap)..n) best = minOf(best, dp[j])
    return best
}

fun solve() {
    val n = In.int()
    val k = In.long()
    val a = LongArray(n + 1)
    for (i in 1..n) a[i] = In.long()

    val dp = LongArray(n + 1)
    val deque = IntArray(n + 1)
    var lo = 0
    var hi = n
    while (lo < hi) {
        val mid = (lo + hi) / 2
        if (minCost(n, a, mid, dp, deque) <= k) hi = mid else lo = mid + 1
    }
    out.append(lo).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
