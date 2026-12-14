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

const val BIG = 1_000_000_000_000L

class MaxFlow(private val n: Int) {
    private val head = IntArray(n) { -1 }
    private var to = IntArray(64)
    private var next = IntArray(64)
    private var cap = LongArray(64)
    private var size = 0
    private val level = IntArray(n)
    private val iter = IntArray(n)
    private val queue = IntArray(n)

    private fun push(u: Int, v: Int, c: Long) {
        if (size == to.size) {
            to = to.copyOf(size * 2)
            next = next.copyOf(size * 2)
            cap = cap.copyOf(size * 2)
        }
        to[size] = v
        cap[size] = c
        next[size] = head[u]
        head[u] = size++
    }

    fun addEdge(u: Int, v: Int, c: Long) {
        if (c <= 0) return
        push(u, v, c)
        push(v, u, 0)
    }

    private fun bfs(s: Int, t: Int): Boolean {
        level.fill(-1)
        level[s] = 0
        var qh = 0
        var qt = 0
        queue[qt++] = s
        while (qh < qt) {
            val u = queue[qh++]
            var e = head[u]
            while (e != -1) {
                if (cap[e] > 0 && level[to[e]] < 0) {
                    level[to[e]] = level[u] + 1
                    queue[qt++] = to[e]
                }
                e = next[e]
            }
        }
        return level[t] >= 0
    }

    private fun dfs(u: Int, t: Int, f: Long): Long {
        if (u == t) return f
        while (iter[u] != -1) {
            val e = iter[u]
            val v = to[e]
            if (cap[e] > 0 && level[v] == level[u] + 1) {
                val d = dfs(v, t, minOf(f, cap[e]))
                if (d > 0) {
                    cap[e] -= d
                    cap[e xor 1] += d
                    return d
                }
            }
            iter[u] = next[e]
        }
        return 0
    }

    fun run(s: Int, t: Int): Long {
        var flow = 0L
        while (bfs(s, t)) {
            for (i in 0 until n) iter[i] = head[i]
            while (true) {
                val f = dfs(s, t, Long.MAX_VALUE)
                if (f == 0L) break
                flow += f
            }
        }
        return flow
    }
}

class Axis(val coord: IntArray) {
    val n = coord.size
    val values = coord.distinct().sorted().toIntArray()
    val group = IntArray(n) { values.binarySearch(coord[it]) }
    val size = IntArray(values.size).also { s -> group.forEach { s[it]++ } }
    val below = IntArray(values.size).also { b -> for (g in 1 until values.size) b[g] = b[g - 1] + size[g - 1] }

    fun gain(p: Int, forward: Boolean): Long {
        val g = group[p]
        return if (forward) (n - 2 * (below[g] + size[g]) + 1).toLong() else (2 * below[g] - n + 1).toLong()
    }

    fun options(): List<Pair<Int, Int>> {
        val m = values.size
        var low = 0
        var tie = 0
        for (g in 0 until m) {
            val v = n - 2 * below[g] - size[g]
            if (v > 0) low++ else if (v == 0) tie++
        }
        val result = mutableListOf<Pair<Int, Int>>()
        for (split in maxOf(0, low - 1)..minOf(m, low + tie + 1)) {
            if (split in 1 until m && values[split] - values[split - 1] == 1) {
                result.add(split to split - 1)
                result.add(split to split)
            } else {
                result.add(split to -1)
            }
        }
        return result
    }
}

fun maxGain(n: Int, xs: Axis, ys: Axis, xOpt: Pair<Int, Int>, yOpt: Pair<Int, Int>): Long {
    val source = 2 * n
    val sink = 2 * n + 1
    val flow = MaxFlow(2 * n + 2)
    val e0 = LongArray(2 * n)
    val e1 = LongArray(2 * n)
    var constant = 0L

    fun pair(a: Int, b: Int, ea: Long, eb: Long, ec: Long, ed: Long) {
        constant += ea
        e1[a] += ec - ea
        e1[b] += ed - ec
        flow.addEdge(a, b, eb + ec - ea - ed)
    }

    for (p in 0 until n) {
        val gx = xs.group[p]
        e1[p] += if (gx == xOpt.second) BIG else -xs.gain(p, gx < xOpt.first)
        val gy = ys.group[p]
        e0[n + p] += if (gy == yOpt.second) BIG else -ys.gain(p, gy < yOpt.first)
        pair(p, n + p, 0, 0, BIG, 0)
        for (q in p + 1 until n) {
            if (xs.group[q] == gx) pair(p, q, 0, 0, 0, -2)
            if (ys.group[q] == gy) pair(n + p, n + q, -2, 0, 0, 0)
        }
    }
    for (i in 0 until 2 * n) {
        if (e1[i] > e0[i]) {
            constant += e0[i]
            flow.addEdge(source, i, e1[i] - e0[i])
        } else {
            constant += e1[i]
            flow.addEdge(i, sink, e0[i] - e1[i])
        }
    }
    return -(constant + flow.run(source, sink))
}

fun solve() {
    val n = In.int()
    val x = IntArray(n)
    val y = IntArray(n)
    for (i in 0 until n) {
        x[i] = In.int()
        y[i] = In.int()
    }
    var total = 0L
    for (i in 0 until n) for (j in i + 1 until n) total += Math.abs(x[i] - x[j]) + Math.abs(y[i] - y[j])

    val xs = Axis(x)
    val ys = Axis(y)
    var best = 0L
    for (xOpt in xs.options()) for (yOpt in ys.options()) {
        best = maxOf(best, maxGain(n, xs, ys, xOpt, yOpt))
    }
    out.append(total - best).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
