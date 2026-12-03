class Day3(title: String) : DayX(title) {
    override fun part1(): Any {
        val grid = input.toCharGrid()

        val result = countSquares(grid)

        return result
    }

    private fun countSquares(grid: CharGrid): Long {
        var result = 0L
        for (r in grid.indices) {
            for (c in grid[r].indices) {
                val char = grid[r][c]
                if (char != '#') continue

                for (i in 1..minOf(grid.size - r - 1, grid[r].size - c - 1)) {
                    if (grid[r + i][c] == '#' && grid[r][c + i] == '#' && grid[r + i][c + i] == '#') {
                        result++
                    }
                }
            }
        }
        return result
    }

    override fun part2(): Any {
        val grid = input.toCharGrid()

        val result = countRotations(grid)

        return result
    }

    private fun countRotations(grid: CharGrid): Long {
        var result = 0L
        val rows = grid.size
        val cols = grid[0].size
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                // topleft: grid[r][c]
                val char = grid[r][c]
                if (char != '#') continue

                for (nextRow in r until rows) {
                    for (nextCol in c + 1 until cols) {
                        if (grid[nextRow][nextCol] != '#') continue
                        // topRight: grid[nextRow][nextCol]

                        val dr = nextRow - r
                        val dc = nextCol - c

                        // bottomRight: grid[nextRow + dc][nextCol - dr]
                        // bottomLeft: grid[r + dc][c - dr]

                        if (nextRow + dc !in 0 until rows || nextCol - dr !in 0 until cols) continue
                        if (r + dc !in 0 until rows || c - dr !in 0 until cols) continue

                        if (grid[nextRow + dc][nextCol - dr] == '#' && grid[r + dc][c - dr] == '#') {
                            result++
                        }
                    }
                }


            }
        }
        return result
    }
}

fun main() {
    val day = Day3("Day 2: Foggy Forest ")
    day.solve()
    // Part 1: 281
    // Part 2: 944
}
