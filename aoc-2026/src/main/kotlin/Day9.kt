class Day9(title: String) : DayX(title) {
    override fun part1(): Any {
        val grid = input.toCharGrid().also(::fillForcedPipes)
        return getPrintTime(grid)
    }

    override fun part2(): Any {
        val grid = input.toCharGrid().also(::fillForcedPipes)
        check(completeLoop(grid)) { "Could not complete a single pipe loop" }
        return getPrintTime(grid)
    }

    private fun fillForcedPipes(grid: CharGrid) {
        var changed: Boolean
        do {
            changed = false
            for (point in grid.pointIterator()) {
                if (grid[point] != '.') continue
                val pipe = possiblePipes(grid, point).singleOrNull() ?: continue
                grid[point] = pipe
                changed = true
            }
        } while (changed)
    }

    private fun possiblePipes(grid: CharGrid, point: Point): List<Char> {
        val knownEdges = Direction.entries.mapNotNull { direction ->
            val neighbor = point + direction
            val tile = if (neighbor in grid) grid[neighbor] else '#'
            if (tile == '.') return@mapNotNull null
            direction to (direction.getOpposite() in pipes[tile]?.openings.orEmpty())
        }
        return pipes.keys.filter { tile ->
            val openings = pipes[tile]!!.openings
            knownEdges.all { (direction, open) -> (direction in openings) == open }
        }
    }

    private fun completeLoop(grid: CharGrid): Boolean {
        val dots = grid.pointIterator().asSequence().filter { grid[it] == '.' }.toList()
        val pipeCount = grid.sumOf { row -> row.count { it != '#' } }

        fun place(index: Int): Boolean {
            if (index == dots.size) return hasSingleComponent(grid, pipeCount)

            val point = dots[index]
            for (pipe in possiblePipes(grid, point)) {
                grid[point] = pipe
                if (!closesShortLoop(grid, point, pipeCount) && place(index + 1)) return true
            }
            grid[point] = '.'
            return false
        }

        return place(0)
    }

    internal fun closesShortLoop(grid: CharGrid, start: Point, pipeCount: Int): Boolean {
        val length = closedLoopLength(grid, start) ?: return false
        return length < pipeCount
    }

    internal fun hasSingleComponent(
        grid: CharGrid,
        pipeCount: Int = grid.sumOf { row -> row.count { it != '#' } },
    ): Boolean = closedLoopLength(grid, 0 to 0) == pipeCount

    private fun closedLoopLength(grid: CharGrid, start: Point): Int? {
        if (start !in grid) return null
        val startOpenings = pipes[grid[start]]?.openings ?: return null
        for (opening in startOpenings) {
            val next = start + opening
            if (next !in grid || grid[next] == '.') return null
        }

        var length = 0
        var direction = startOpenings.first()
        var point = start

        // A reciprocal path with two openings per tile can only repeat its start.
        do {
            point += direction
            if (point !in grid) return null
            val openings = pipes[grid[point]]?.openings ?: return null
            val entry = direction.getOpposite()
            if (entry !in openings) return null
            length++
            direction = openings.first { it != entry }
        } while (point != start)
        return length
    }

    private fun getPrintTime(grid: CharGrid): Long =
        grid.pointIterator().asSequence().sumOf { (row, col) ->
            val time = pipes[grid[row][col]]?.time ?: 0
            time * (1L + row + col * 1000L)
        }

    private data class Pipe(val time: Int, val openings: List<Direction>)

    private val pipes = mapOf(
        '|' to Pipe(2, listOf(Direction.UP, Direction.DOWN)),
        '-' to Pipe(3, listOf(Direction.LEFT, Direction.RIGHT)),
        'F' to Pipe(5, listOf(Direction.RIGHT, Direction.DOWN)),
        '7' to Pipe(7, listOf(Direction.LEFT, Direction.DOWN)),
        'L' to Pipe(11, listOf(Direction.UP, Direction.RIGHT)),
        'J' to Pipe(13, listOf(Direction.UP, Direction.LEFT)),
    )
}

fun main() {
    val day = Day9("Day 9: Peaceful Parlor")
    day.solve()
    // Part 1: 8039704492
    // Part 2: 8713616219
}
