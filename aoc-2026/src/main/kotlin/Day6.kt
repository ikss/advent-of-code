class Day6(title: String) : DayX(title) {
    override fun part1(): Any {
        val graph = readGraph(input)
        val distances = cornerDistances(graph)
        val centerDistance = distances.first().values.max() / 2

        return graph.keys.first { node ->
            distances.all { it[node] == centerDistance }
        }
    }

    override fun part2(): Any = locateTarget(input)

    internal fun locateTarget(input: List<String>): String {
        val graph = readGraph(input)
        val distances = cornerDistances(graph)
        val target = graph.keys.max()

        val coordinates = input.first { it.startsWith("coordinates:") }.substringAfter(": ")
            .split(';')
            .associate { entry ->
                val node = entry.substringBefore('-').toInt()
                val (x, y) = entry.substringAfter('-').split(',').map(String::toInt)

                node to Point(x, y)
            }

        // Distances from two adjacent corners give x + y and y - x up to a constant.
        val sum = projected(distances, coordinates, target) { (x, y) -> x + y }
        val difference = projected(distances, coordinates, target) { (x, y) -> y - x }

        return "${(sum - difference) / 2},${(sum + difference) / 2}"
    }

    private fun readGraph(input: List<String>): Map<Int, Set<Int>> {
        val graph = HashMap<Int, HashSet<Int>>()
        for (line in input) {
            if (line.isBlank() || line.startsWith("coordinates:")) continue

            val from = line.substringBefore('-').toInt()
            for (to in line.substringAfter('-').splitToNumbers(',').map(Long::toInt)) {
                graph.computeIfAbsent(from) { HashSet() }.add(to)
                graph.computeIfAbsent(to) { HashSet() }.add(from)
            }
        }
        return graph
    }

    private fun cornerDistances(graph: Map<Int, Set<Int>>): List<Map<Int, Int>> {
        return graph.filterValues { it.size == 2 }.keys.map { countDistances(it, graph) }
    }

    private fun countDistances(start: Int, graph: Map<Int, Set<Int>>): Map<Int, Int> {
        val distances = hashMapOf(start to 0)
        val queue = ArrayDeque<Int>()
        queue.addLast(start)

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val nextDistance = distances[node]!! + 1
            for (neigh in graph[node]!!) {
                if (distances.putIfAbsent(neigh, nextDistance) == null) {
                    queue.addLast(neigh)
                }
            }
        }
        return distances
    }

    private fun projected(
        cornerDistances: List<Map<Int, Int>>,
        coordinates: Map<Int, Point>,
        target: Int,
        project: (Point) -> Int,
    ): Int {
        val (anchorNode, anchorPoint) = coordinates.entries.first()
        val anchorProjection = project(anchorPoint)

        val distances = cornerDistances.single { cd ->
            val offset = anchorProjection - cd[anchorNode]!!
            coordinates.all { (node, point) ->
                cd[node]!! + offset == project(point)
            }
        }
        return anchorProjection + distances[target]!! - distances[anchorNode]!!
    }
}

fun main() {
    val day = Day6("Day 6: Obscured Airfield")
    day.solve()
    // Part 1: 535
    // Part 2: 41,37
}
