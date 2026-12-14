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

fun solve() {
    val n = In.long()
    val m = In.int()
    val a = In.ints(m)
    val b = In.ints(m)

    val joined = IntArray(m)
    for (i in 1 until m) {
        val connected = a[i - 1] == a[i] || b[i - 1].toLong() + b[i] > n
        joined[i] = joined[i - 1] + if (connected) 1 else 0
    }

    repeat(In.int()) {
        val l = In.int() - 1
        val r = In.int() - 1
        out.append(r - l + 1 - (joined[r] - joined[l])).append('\n')
    }
}

fun main() {
    solve()
    print(out)
}
