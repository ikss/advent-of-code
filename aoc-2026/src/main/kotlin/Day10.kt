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

    private fun bfs(robot: Point, grid: CharGrid): Long {
        val queue = java.util.ArrayDeque<Pair<Point, Long>>()
        queue.offer(robot to 0L)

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

    private fun getSameInstructions(grid: CharGrid): Long {
        val robots = grid.findAll('@')
        val shelters = grid.findAll('S')
        return bfsAll(robots, shelters.toSet(), grid)
    }

    private fun bfsAll(robots: List<Point>, shelters: Set<Point>, grid: CharGrid): Long {
        val queue = java.util.ArrayDeque<Pair<List<Point>, Long>>()
        queue.offer(robots to 0L)

        val visited = HashSet<List<Point>>()
        visited.add(robots)
        while (queue.isNotEmpty()) {
            val (currRobots, currStep) = queue.poll()

            if (shelters.containsAll(currRobots)) {
                return currStep
            }

            for (direction in Direction.entries) {
                val newRobots = ArrayList<Point>()
                for (robot in currRobots) {
                    var newPoint = robot + direction.next
                    if (newPoint !in grid || grid[newPoint] == '#') {
                        newPoint = robot
                    }
                    newRobots.add(newPoint)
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
