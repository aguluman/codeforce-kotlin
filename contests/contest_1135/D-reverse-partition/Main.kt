// Codeforces 1135 — Problem D: Reverse-Partition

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

    fun longs(n: Int) = LongArray(n) { long() }
}

val out = StringBuilder()

const val MAX_N = 200_000

object Binomial {
    private const val MODULUS = 1_000_000_007L

    private fun power(base: Long, exponent: Long): Long {
        var result = 1L
        var factor = base % MODULUS
        var remaining = exponent
        while (remaining > 0) {
            if ((remaining and 1L) == 1L) result = result * factor % MODULUS
            factor = factor * factor % MODULUS
            remaining = remaining shr 1
        }
        return result
    }

    private val factorial = LongArray(MAX_N + 1).also { f ->
        f[0] = 1
        for (i in 1..MAX_N) f[i] = f[i - 1] * i % MODULUS
    }

    private val inverseFactorial = LongArray(MAX_N + 1).also { inv ->
        inv[MAX_N] = power(factorial[MAX_N], MODULUS - 2)
        for (i in MAX_N downTo 1) inv[i - 1] = inv[i] * i % MODULUS
    }

    fun choose(n: Int, r: Int): Long =
        if (r !in 0..n) 0
        else factorial[n] * inverseFactorial[r] % MODULUS * inverseFactorial[n - r] % MODULUS
}

inline fun firstIndex(from: Int, until: Int, reached: (Int) -> Boolean): Int {
    var low = from
    var high = until
    while (low < high) {
        val middle = (low + high) ushr 1
        if (reached(middle)) high = middle else low = middle + 1
    }
    return low
}

fun cutDifferences(a: LongArray): LongArray {
    val n = a.size
    val difference = LongArray(n)
    for (k in 1 until n) difference[k] = difference[k - 1] + a[k - 1] - a[n - k]
    return difference
}

class CutIndex(difference: LongArray) {
    private val cuts = (1 until difference.size).sortedBy { difference[it] }.toIntArray()
    private val sortedDifference = LongArray(cuts.size) { difference[cuts[it]] }

    fun count(value: Long, range: IntRange): Int {
        val groupStart = firstIndex(0, cuts.size) { sortedDifference[it] >= value }
        val groupEnd = firstIndex(groupStart, cuts.size) { sortedDifference[it] > value }
        val inRange = firstIndex(groupStart, groupEnd) { cuts[it] >= range.first }
        val pastRange = firstIndex(groupStart, groupEnd) { cuts[it] > range.last }
        return pastRange - inRange
    }
}


fun specialPartitions(n: Int, m: Int, zeroCuts: Int, index: CutIndex, i: Int, v: Long): Long {
    val j = n + 1 - i
    val changed = minOf(i, j) until maxOf(i, j)
    val shift = if (i < j) v else -v
    val zeros = zeroCuts - index.count(0, changed) + index.count(-shift, changed)
    return Binomial.choose(zeros, m - 1)
}

fun solve() {
    val n = In.int()
    val m = In.int()
    val q = In.int()
    val a = In.longs(n)

    val index = CutIndex(cutDifferences(a))
    val zeroCuts = index.count(0, 1 until n)

    repeat(q) {
        val i = In.int()
        val v = In.long()
        out.append(specialPartitions(n, m, zeroCuts, index, i, v)).append('\n')
    }
}

fun main() {
    repeat(In.int()) { solve() }
    print(out)
}
