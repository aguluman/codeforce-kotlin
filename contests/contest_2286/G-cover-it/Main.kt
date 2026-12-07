// Codeforces 2286 — Problem G: Cover It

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

/** Vertices 1..size with each edge stored both ways in flat arrays: the neighbours of v are target[start[v] until start[v + 1]]. */
class Graph(val size: Int, from: IntArray, to: IntArray) {
    private val start = IntArray(size + 2)
    private val target = IntArray(2 * from.size)

    init {
        for (e in from.indices) {
            start[from[e] + 1]++
            start[to[e] + 1]++
        }
        for (v in 1..size) start[v + 1] += start[v]
        val next = start.copyOf()
        for (e in from.indices) {
            target[next[from[e]]++] = to[e]
            target[next[to[e]]++] = from[e]
        }
    }

    fun forEachNeighbour(v: Int, action: (Int) -> Unit) {
        for (i in start[v] until start[v + 1]) action(target[i])
    }
}

/**
 * Split the vertices by the parity of their BFS depth from vertex 1. Every vertex but 1 has its BFS parent
 * one layer up, and vertex 1 has a child because the graph is connected with n >= 2, so each class covers
 * the other. The smaller class has at most n / 2 vertices.
 */
fun coveringSet(graph: Graph): List<Int> {
    val depth = IntArray(graph.size + 1) { -1 }
    val queue = IntArray(graph.size)
    var head = 0
    var tail = 0
    depth[1] = 0
    queue[tail++] = 1
    while (head < tail) {
        val v = queue[head++]
        graph.forEachNeighbour(v) { u ->
            if (depth[u] < 0) {
                depth[u] = depth[v] + 1
                queue[tail++] = u
            }
        }
    }
    val (even, odd) = (1..graph.size).partition { depth[it] % 2 == 0 }
    return if (even.size <= odd.size) even else odd
}

fun solve() {
    val n = In.int()
    val m = In.int()
    val from = IntArray(m)
    val to = IntArray(m)
    for (e in 0 until m) {
        from[e] = In.int()
        to[e] = In.int()
    }
    val chosen = coveringSet(Graph(n, from, to))
    out.append(chosen.size).append('\n')
    chosen.joinTo(out, " ")
    out.append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
