class Day2(title: String) : DayX(title) {
    val endpoints = "roygbv"
    val indices = mapOf(
        'r' to 0,
        'o' to 1,
        'y' to 2,
        'g' to 3,
        'b' to 4,
        'v' to 5,
    )

    override fun part1(): Any {
        val results = input.map { program ->
            var distance = 0L
            var current = 0

            for (c in program) {
                val endpoint = indices[c]!!

                val travelled = if (endpoint > current) {
                    endpoint - current
                } else {
                    endpoints.length + endpoint - current
                }
                current = endpoint
                distance += travelled
            }
            distance
        }
        return results
    }

    override fun part2(): Any {
        val sorted = HashMap(indices)
        sorted['r'] = 6
        val results = input.map { program ->
            val rearranged = program.toCharArray().sortedByDescending { sorted[it]  }
            var distance = 0L
            var current = 0

            for (c in rearranged) {
                val endpoint = endpoints.indexOf(c)

                val travelled = if (endpoint > current) {
                    endpoint - current
                } else {
                    endpoints.length + endpoint - current
                }
                current = endpoint
                distance += travelled
            }
            distance
        }
        return results
    }
}

fun main() {
    val day = Day2("Day 2: Fulminating Farmland")
    day.solve()
    // Part 1: 3559
    // Part 2: 5833
}
