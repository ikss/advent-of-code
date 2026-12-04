class Day4(title: String) : DayX(title) {
    override fun part1(): Any {
        var result = 0L

        for (line in input) {
            val countOperations = countOperations(line)
            result += countOperations
        }

        return result
    }

    private fun countOperations(line: String): Int {
        for (l in 1 until line.length) {
            val prefix = line.substring(0, l).toCharArray()
            var next = l

            var matched = true
            while (next < line.length) {
                for (j in 0 until l) {
                    if (next + j == line.length) {
                        break
                    }
                    if (prefix[j] == '?' && line[next + j] != '?') {
                        prefix[j] = line[next + j]
                    }

                    if (line[next + j] != prefix[j] && line[next + j] != '?') {
                        matched = false
                        break
                    }
                }
                if (!matched) break
                next += l
            }
            if (matched) return l
        }
        return line.length
    }

    override fun part2(): Any {
        val oneLine = input.joinToString(separator = "")

        return countOperations(oneLine)
    }
}

fun main() {
    val day = Day4("Day 4: Perilous Pier")
    day.solve()
    // Part 1: 7934
    // Part 2: 1684
}
