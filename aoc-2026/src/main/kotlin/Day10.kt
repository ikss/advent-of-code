class Day10(title: String) : DayX(title) {
    override fun part1(): Any {
        val regions = input.splitBy { it == "" }
        val result = regions.parallelStream()
            .map { getInstructions(it.toCharGrid()) }
            .reduce { a, b -> a * b }
            .get()
        return result
    }

    private fun getInstructions(grid: CharGrid): Long {
        val robots = grid.findAll('@')
        var result = 0L
        for (robot in robots) {
            result += bfs(robot, grid)
        }
        return result
    }

    private fun bfs(robot: Point, grid: CharGrid): Int {
        val queue = java.util.ArrayDeque<Pair<Point, Int>>()
        queue.offer(robot to 0)

        val visited = HashSet<Point>()
        visited.add(robot)
        while (queue.isNotEmpty()) {
            val (currPoint, currStep) = queue.poll()

            if (currPoint in grid && grid[currPoint] == 'S') {
                return currStep
            }

            for (direction in Direction.entries) {
                val newPoint = currPoint + direction.next
                if (newPoint !in grid || grid[newPoint] == '#' || !visited.add(newPoint)) {
                    continue
                }
                queue.offer(newPoint to currStep + 1)
            }
        }
        throw IllegalStateException()
    }

    override fun part2(): Any {
        val regions = input.splitBy { it == "" }
        val result = regions.parallelStream()
            .map { getSameInstructions(it.toCharGrid()) }
            .reduce { a, b -> a * b }
            .get()
        return result
    }

    internal fun getSameInstructions(grid: CharGrid): Int {
        val robots = grid.findAll('@')
        val shelters = grid.findAll('S')
        return bfsAll(robots, shelters, grid)
    }

    private fun bfsAll(robots: List<Point>, shelters: List<Point>, grid: CharGrid): Int {
        fun cellId(point: Point): Int = point.first * grid[0].size + point.second

        val start = robots.map(::cellId)
        val shelterIds = shelters.mapTo(HashSet(), ::cellId)
        val queue = java.util.ArrayDeque<Pair<List<Int>, Int>>()
        queue.offer(start to 0)

        val visited = HashSet<List<Int>>()
        visited.add(start)
        while (queue.isNotEmpty()) {
            val (currRobots, currStep) = queue.poll()

            if (shelterIds.containsAll(currRobots)) {
                return currStep
            }

            for (direction in Direction.entries) {
                val (rowOffset, colOffset) = direction.next
                val newRobots = ArrayList<Int>(currRobots.size)
                for (position in currRobots) {
                    val row = (position / grid[0].size) + rowOffset
                    val col = (position % grid[0].size) + colOffset
                    val next = if (row in grid.indices && col in grid[row].indices && grid[row][col] != '#') {
                        row * grid[0].size + col
                    } else {
                        position
                    }
                    newRobots.add(next)
                }
                if (!visited.add(newRobots)) {
                    continue
                }
                queue.offer(newRobots to currStep + 1)
            }
        }
        throw IllegalStateException()
    }
}

fun main() {
    val day = Day10("Day 10: Icy Expanse")
    day.solve()
    // Part 1: 32286965760
    // Part 2: 669222000
}
