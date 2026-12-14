import java.math.BigInteger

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

class Mat(val a: BigInteger, val b: BigInteger, val c: BigInteger, val d: BigInteger) {
    operator fun times(o: Mat) = Mat(
        a.multiply(o.a).add(b.multiply(o.c)),
        a.multiply(o.b).add(b.multiply(o.d)),
        c.multiply(o.a).add(d.multiply(o.c)),
        c.multiply(o.b).add(d.multiply(o.d)),
    )
}

fun product(p: IntArray, from: Int, to: Int): Pair<Mat, BigInteger> {
    if (to - from == 1) {
        val on = BigInteger.valueOf(p[from] - 1L)
        return Mat(on, BigInteger.ONE, on, BigInteger.ZERO) to BigInteger.valueOf(p[from].toLong())
    }
    val mid = (from + to) / 2
    val (lm, lp) = product(p, from, mid)
    val (rm, rp) = product(p, mid, to)
    return (lm * rm) to lp.multiply(rp)
}

fun solve() {
    val n = In.int()
    val p = IntArray(n) { In.int() }
    val (m, total) = product(p, 0, n)
    val good = m.a.add(m.d)
    out.append(total.subtract(good).toString()).append('\n')
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
