import java.math.BigInteger
import kotlin.collections.set

class Day7(title: String) : DayX(title) {
    override fun part1(): Any {
        val locations = input.map { it.parseToLocation() }.associateBy { it.node }.toMutableMap()

        return find(locations, "SHOVEL").p
    }

    private fun find(locations: MutableMap<String, Location>, nodeToFind: String): ExactLocation {
        val node = locations[nodeToFind]
        if (node == null) {
            println("NODE NOT FOUND: $nodeToFind")
            node!!
        }

        return when (node) {
            is ExactLocation -> node
            is RelativeLocation -> {
                val from = find(locations, node.original)
                val new = from.p + node.diff
                ExactLocation(node.node, new).also { locations[node.node] = it }
            }

            is BetweenLocation -> {
                val one = find(locations, node.one)
                val another = find(locations, node.another)

                val new = one.p + another.p

                ExactLocation(node.node, new.first / 2 to new.second / 2).also { locations[node.node] = it }
            }
        }
    }

    override fun part2(): Any = findX(input)

    internal fun findX(clues: List<String>): Any {
        // An X pivot has no variables after it, so its row gives X directly.
        val order = compareBy<String>({ it == "X" }, { it })
        val pivots = mutableMapOf<String, Equation>()
        for (line in clues) {
            val (terms, point) = when (val clue = line.parseToLocation()) {
                is ExactLocation -> listOf(clue.node to 1) to clue.p
                is RelativeLocation -> listOf(clue.node to 1, clue.original to -1) to clue.diff
                is BetweenLocation -> listOf(clue.node to 2, clue.one to -1, clue.another to -1) to (0 to 0)
            }
            val coefficients = sortedMapOf<String, BigInteger>(order)
            for ((node, weight) in terms) {
                coefficients.merge(node, weight.toBigInteger(), BigInteger::add)
            }
            coefficients.values.removeAll { it == BigInteger.ZERO }
            var x = point.first.toBigInteger()
            var y = point.second.toBigInteger()

            while (coefficients.isNotEmpty()) {
                val node = coefficients.firstKey()
                val pivot = pivots[node]
                if (pivot == null) {
                    pivots[node] = Equation(coefficients, x, y)
                    break
                }

                // Scale both rows to cancel the pivot using integer arithmetic.
                val leading = coefficients.getValue(node)
                val pivotLeading = pivot.coefficients.getValue(node)
                val common = leading.gcd(pivotLeading)
                val rowScale = pivotLeading / common
                val pivotScale = leading / common
                coefficients.replaceAll { _, weight -> weight * rowScale }
                for ((column, weight) in pivot.coefficients) {
                    coefficients.merge(column, -weight * pivotScale, BigInteger::add)
                }
                coefficients.values.removeAll { it == BigInteger.ZERO }
                x = x * rowScale - pivot.x * pivotScale
                y = y * rowScale - pivot.y * pivotScale
            }
            check(coefficients.isNotEmpty() || (x == BigInteger.ZERO && y == BigInteger.ZERO)) {
                "Inconsistent clue: $line"
            }
        }

        val target = checkNotNull(pivots["X"]) { "The clues do not determine X" }
        val weight = target.coefficients.getValue("X")
        val (x, remainderX) = target.x.divideAndRemainder(weight)
        val (y, remainderY) = target.y.divideAndRemainder(weight)
        check(remainderX == BigInteger.ZERO && remainderY == BigInteger.ZERO) { "X has fractional coordinates" }
        return ExactLocation("X", x.intValueExact() to y.intValueExact()).p
    }

    private data class Equation(val coefficients: Map<String, BigInteger>, val x: BigInteger, val y: BigInteger)

    private fun String.parseToLocation(): Location {
        if (this.contains(" is at ")) {
            val node = this.substringBefore(" is at ")
            val (from, to) = this.substringAfter("is at ").split(',')
            return ExactLocation(node, from.toInt() to to.toInt())
        }

        if (this.contains(" is between ")) {
            val node = this.substringBefore(" is between ")
            val (from, to) = this.substringAfter("is between ").split(" and ")
            return BetweenLocation(node, from, to)
        }

        val (node, rest) = this.split(" is ")
        val (dirs, otherNode) = rest.split(" from ")

        return RelativeLocation(node, readDirs(dirs), otherNode)
    }

    private fun readDirs(dirs: String): Point {
        val (x, y) = dirs.split(",")
        val numx = if (x[0] == '-') -x.substring(1).toInt() else x.substring(1).toInt()
        val numy = if (y[0] == '-') -y.substring(1).toInt() else y.substring(1).toInt()

        return numx to numy
    }

    sealed interface Location {
        val node: String
    }

    data class ExactLocation(override val node: String, var p: Point) : Location
    data class RelativeLocation(override val node: String, val diff: Point, val original: String) : Location
    data class BetweenLocation(override val node: String, val one: String, val another: String) : Location
}

fun main() {
    val day = Day7("Day 7: Lava Flows")
    day.solve()
    // Part 1: 10976,14391
    // Part 2: 14912,13324 gaussian elimination (instead of z3)
}
