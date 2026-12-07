import com.google.common.base.Stopwatch

abstract class DayX(val title: String = "") {
    protected lateinit var input: List<String>

    protected abstract fun part1(): Any

    protected abstract fun part2(): Any

    private fun runPart(part: () -> Any): Pair<String, String> {
        val stopwatch = Stopwatch.createStarted()
        val result = runCatching(part)
        stopwatch.stop()
        val text = result.fold(Any::toString) { "Exception: ${it.message ?: it.javaClass.simpleName}" }

        return text to stopwatch.toString()
    }

    fun solve() {
        println(title.ifEmpty { this.javaClass.simpleName })
        val exampleInput = readExampleInput()
        if (exampleInput != null) {
            input = exampleInput
            solveInternal("EXAMPLE")
        }
        input = readInput()
        solveInternal("REAL")
    }

    private fun solveInternal(title: String) {
        val (firstResult, firstTime) = runPart(::part1)
        val (secondResult, secondTime) = runPart(::part2)
        val labelWidth = 7
        val partWidth = maxOf(
            "Part 1".length,
            firstResult.length,
            secondResult.length,
            firstTime.length,
            secondTime.length,
        )

        val partBorder = "-".repeat(partWidth + 2)
        val border = "+${"-".repeat(labelWidth + 2)}+$partBorder+$partBorder+"
        fun row(label: String, first: String, second: String) {
            println("| ${label.padEnd(labelWidth)} | ${first.padEnd(partWidth)} | ${second.padEnd(partWidth)} |")
        }

        println(border)
        row(title, "Part 1", "Part 2")
        println(border)
        row("Result", firstResult, secondResult)
        row("Timing", firstTime, secondTime)
        println(border)
    }
}
