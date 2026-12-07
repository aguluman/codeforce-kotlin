// Checker for 2286 G: any set is accepted if it has 1..n/2 distinct vertices and every
// unchosen vertex has a chosen neighbour. Run by scripts/validate.sh as:
// java -jar check.jar input output
import java.io.File

fun main(args: Array<String>) {
    val input = File(args[0]).readText().trim().split(Regex("\\s+")).map { it.toInt() }
    val output = File(args[1]).readText().trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    var inAt = 0
    var outAt = 0
    val t = input[inAt++]
    for (case in 0 until t) {
        val n = input[inAt++]
        val m = input[inAt++]
        val adjacent = List(n + 1) { mutableListOf<Int>() }
        repeat(m) {
            val v = input[inAt++]
            val u = input[inAt++]
            adjacent[v].add(u)
            adjacent[u].add(v)
        }
        fun next(): Int = output.getOrNull(outAt++)?.toIntOrNull() ?: fail(case, "missing or non-integer token")
        val k = next()
        if (k !in 1..n / 2) fail(case, "chose $k vertices, want 1..${n / 2}")
        val chosen = BooleanArray(n + 1)
        repeat(k) {
            val v = next()
            if (v !in 1..n) fail(case, "vertex $v is outside 1..$n")
            if (chosen[v]) fail(case, "vertex $v chosen twice")
            chosen[v] = true
        }
        for (v in 1..n) {
            if (!chosen[v] && adjacent[v].none { chosen[it] }) fail(case, "vertex $v is not covered")
        }
    }
    if (outAt != output.size) fail(t - 1, "extra output after the last case")
}

fun fail(case: Int, message: String): Nothing {
    println("case ${case + 1}: $message")
    kotlin.system.exitProcess(1)
}
