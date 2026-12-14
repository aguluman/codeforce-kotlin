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
    val c = IntArray(n) { In.int() - 1 }
    val w = LongArray(k) { In.long() }
    val total = w.sum()

    val inf = Long.MAX_VALUE / 4
    var cur = Array(2) { LongArray(n) { inf } }
    var nxt = Array(2) { LongArray(n) { inf } }
    cur[0][0] = 0
    cur[1][0] = 0
    var best = inf
    val cnt = IntArray(k)

    for (left in 0 until n) {
        for (side in 0..1) nxt[side].fill(inf)
        cnt.fill(0)
        var remaining = total
        for (i in 0..left) {
            val color = c[(n - i) % n]
            if (cnt[color]++ == 0) remaining -= w[color]
        }
        for (right in 0 until n - left) {
            if (right > 0) {
                val color = c[right]
                if (cnt[color]++ == 0) remaining -= w[color]
            }
            val atLeft = cur[0][right]
            val atRight = cur[1][right]
            if (atLeft >= inf && atRight >= inf) continue
            if (remaining == 0L) {
                best = minOf(best, atLeft, atRight)
                continue
            }
            if (left + right + 1 >= n) continue
            val span = (left + right + 1).toLong()
            if (atLeft < inf) {
                nxt[0][right] = minOf(nxt[0][right], atLeft + remaining)
                cur[1][right + 1] = minOf(cur[1][right + 1], atLeft + remaining * span)
            }
            if (atRight < inf) {
                cur[1][right + 1] = minOf(cur[1][right + 1], atRight + remaining)
                nxt[0][right] = minOf(nxt[0][right], atRight + remaining * span)
            }
        }
        val tmp = cur
        cur = nxt
        nxt = tmp
    }
    out.append(best).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
