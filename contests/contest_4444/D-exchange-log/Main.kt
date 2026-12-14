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
    val q = In.int()
    val a = IntArray(q)
    val b = IntArray(q)
    for (i in 0 until q) {
        a[i] = In.int()
        b[i] = In.int()
    }

    val arr = IntArray(n + 1) { it }
    for (i in 0 until q) {
        val tmp = arr[a[i]]
        arr[a[i]] = arr[b[i]]
        arr[b[i]] = tmp
    }

    val misplaced = (1..n).filter { arr[it] != it }
    if (misplaced.size != 2) {
        out.append(0).append('\n')
        return
    }
    val u = misplaced[0]
    val v = misplaced[1]

    for (i in 0..n) arr[i] = i
    var count = 0
    for (i in 0 until q) {
        val x = arr[a[i]]
        val y = arr[b[i]]
        if ((x == u && y == v) || (x == v && y == u)) count++
        arr[a[i]] = y
        arr[b[i]] = x
    }
    out.append(count).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
