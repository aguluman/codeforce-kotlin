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

fun splitLimits(s: String): ShortArray {
    val n = s.length
    val width = n + 2
    val nxt = IntArray((n + 1) * 26) { n }
    for (q in n - 1 downTo 0) {
        for (c in 0 until 26) nxt[q * 26 + c] = nxt[(q + 1) * 26 + c]
        nxt[q * 26 + (s[q] - 'a')] = q
    }

    val nodes = (n + 1) * width
    val head = IntArray(nodes) { -1 }
    val sibling = IntArray(nodes)
    for (i in 0 until n) {
        val c = s[i] - 'a'
        for (q in i + 1..n + 1) {
            val p = if (q <= n) nxt[q * 26 + c] else n
            val parent = (i + 1) * width + (if (p < n) p + 1 else n + 1)
            val node = i * width + q
            sibling[node] = head[parent]
            head[parent] = node
        }
    }

    val end = ShortArray(n * n)
    val pathQ = IntArray(n + 1)
    val stack = IntArray(nodes)
    for (root in 0..n + 1) {
        var top = 0
        stack[top++] = n * width + root
        while (top > 0) {
            val node = stack[--top]
            val i = node / width
            val q = node % width
            pathQ[i] = q
            if (i < n && q < n) end[i * n + q] = pathQ[q].toShort()
            var child = head[node]
            while (child != -1) {
                stack[top++] = child
                child = sibling[child]
            }
        }
    }

    val limit = ShortArray(n * n)
    for (l in 0 until n) {
        var m = l
        for (r in l until n) {
            while (m + 1 <= r && end[l * n + m + 1] <= r + 1) m++
            limit[l * n + r] = m.toShort()
        }
    }
    return limit
}

fun solve() {
    val n = In.int()
    val k = In.int()
    val s = In.word()
    if (k == 0) {
        out.append(n).append('\n')
        return
    }

    val leftLimit = splitLimits(s)
    val reversedLimit = splitLimits(s.reversed())
    val rightLimit = ShortArray(n * n)
    for (l in 0 until n) for (r in l until n) {
        rightLimit[l * n + r] = (n - 1 - reversedLimit[(n - 1 - r) * n + (n - 1 - l)]).toShort()
    }

    var prev = ShortArray(n * n)
    for (l in 0 until n) for (r in l until n) prev[l * n + r] = (r - l + 1).toShort()
    var cur = ShortArray(n * n)
    val deque = IntArray(n)

    repeat(k) {
        for (r in 0 until n) {
            var head = 0
            var tail = 0
            var added = 0
            for (l in 0..r) {
                val hi = leftLimit[l * n + r].toInt()
                while (added <= hi) {
                    if (added > l) {
                        val v = prev[added * n + r]
                        while (tail > head && prev[deque[tail - 1] * n + r] >= v) tail--
                        deque[tail++] = added
                    }
                    added++
                }
                while (tail > head && deque[head] <= l) head++
                var best = r - l + 1
                if (tail > head) best = minOf(best, prev[deque[head] * n + r].toInt())
                cur[l * n + r] = best.toShort()
            }
        }
        for (l in 0 until n) {
            var head = 0
            var tail = 0
            var added = l
            for (r in l until n) {
                while (added < r) {
                    val v = prev[l * n + added]
                    while (tail > head && prev[l * n + deque[tail - 1]] >= v) tail--
                    deque[tail++] = added
                    added++
                }
                val lo = rightLimit[l * n + r].toInt()
                while (tail > head && deque[head] < lo) head++
                if (tail > head) {
                    val v = prev[l * n + deque[head]]
                    if (v < cur[l * n + r]) cur[l * n + r] = v
                }
            }
        }
        val tmp = prev
        prev = cur
        cur = tmp
    }
    out.append(prev[n - 1].toInt()).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
