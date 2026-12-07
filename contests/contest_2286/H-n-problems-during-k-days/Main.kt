// Codeforces 2286 — Problem H: N Problems During K Days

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

/**
 * The smallest plan is 1, 2, .., k, so fewer than k(k+1)/2 problems is impossible. Otherwise, raise every day
 * by extra / k and the last extra % k days by one more: days stay strictly increasing and each step grows by
 * 1 or 2, which is within doubling for everyday holding at least 2. Only day 1 can hold 1, so the one break is
 * 1, 3, ..: moving one problem from day 2 to day k gives 1, 2, 4, .., k + 2, valid when k >= 4. For k = 2 or 3
 * that plan is the only spread of its total, so none exists.
 */
fun trainingPlan(n: Int, k: Int): IntArray? {
    val minimum = k.toLong() * (k + 1) / 2
    if (n < minimum) return null
    val extra = n - minimum
    val base = (extra / k).toInt()
    val raised = (extra % k).toInt()
    val plan = IntArray(k) { day -> day + 1 + base + if (day >= k - raised) 1 else 0 }
    if (k >= 2 && plan[1] > 2 * plan[0]) {
        if (k < 4) return null
        plan[1]--
        plan[k - 1]++
    }
    return plan
}

fun solve() {
    val n = In.int()
    val k = In.int()
    val plan = trainingPlan(n, k)
    if (plan == null) {
        out.append("NO\n")
        return
    }
    out.append("YES\n")
    plan.joinTo(out, " ")
    out.append('\n')
}

fun main() {
    solve()
    print(out)
}
