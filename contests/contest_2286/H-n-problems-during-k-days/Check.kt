// Checker for 2286 H: any plan is accepted if it has k positive days summing to n with
// a[i] < a[i+1] <= 2 a[i]. NO is accepted only where an exhaustive search finds no plan,
// so it is checked for small n only. Run by scripts/validate.sh as:
// java -jar check.jar input output
import java.io.File

const val SEARCHABLE_N = 2000

fun main(args: Array<String>) {
    val (n, k) = File(args[0]).readText().trim().split(Regex("\\s+")).map { it.toInt() }
    val output = File(args[1]).readText().trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    when (output.firstOrNull()) {
        "NO" -> {
            if (output.size != 1) fail("extra output after NO")
            if (n > SEARCHABLE_N) fail("cannot confirm NO for n = $n > $SEARCHABLE_N")
            if (planExists(n, k, 0)) fail("printed NO but a plan exists")
        }
        "YES" -> {
            val plan = output.drop(1).map { it.toLongOrNull() ?: fail("non-integer token $it") }
            if (plan.size != k) fail("plan has ${plan.size} days, want $k")
            if (plan.sum() != n.toLong()) fail("plan sums to ${plan.sum()}, want $n")
            if (plan[0] < 1) fail("day 1 has ${plan[0]} problems")
            for (i in 1 until k) {
                if (plan[i] <= plan[i - 1] || plan[i] > 2 * plan[i - 1]) fail("day ${i + 1}: ${plan[i - 1]} then ${plan[i]}")
            }
        }
        else -> fail("first token must be YES or NO")
    }
}

/** Is there a plan for the remaining days, given yesterday's count (0 before day 1)? */
fun planExists(remaining: Int, days: Int, yesterday: Int): Boolean {
    if (days == 0) return remaining == 0
    val low = yesterday + 1
    val high = if (yesterday == 0) remaining else minOf(2 * yesterday, remaining)
    // Each later day holds more than today, so today * days must fit in what remains.
    return (low..high).any { today -> today.toLong() * days <= remaining && planExists(remaining - today, days - 1, today) }
}

fun fail(message: String): Nothing {
    println(message)
    kotlin.system.exitProcess(1)
}
