class Day1(title: String) : DayX(title) {

    override fun part1(): Any {
        val counts = IntArray(1000)
        for (number in input.readAllNumbers()) {
            counts[number.toInt()]++
        }

        return counts.asSequence().withIndex().sortedByDescending { it.value }.take(3).fold(1L) { acc, i -> acc * i.index }
    }

    override fun part2(): Any {
        val counts = IntArray(1000)
        for (number in input.readAllNumbers()) {
            counts[number.toInt()]++
        }
        return counts.asSequence().withIndex().filter { it.value > 0 }.sortedBy { it.value }.take(3).fold(1L) { acc, i -> acc * i.index }
    }
}

fun main() {
    val day = Day1("Day 1: Dusty Shed")
    day.solve()
    // Part 1: 182499840
    // Part 2: 138043584
}
