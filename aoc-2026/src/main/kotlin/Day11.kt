import java.util.function.LongBinaryOperator

class Day11(title: String) : DayX(title) {
    var commands: List<Pair<(Long) -> Long, (Long) -> Boolean>> = ArrayList()
    val trueCond = { _: Long -> true }
    override fun part1(): Any {
        commands = input.map { readCommand(it) }
        var acc = 2026L

        acc = lng(acc)

        return acc
    }

    private fun lng(acc: Long): Long {
        var acc1 = acc
        for ((command, condition) in commands) {
            if (condition(acc1)) {
                acc1 = command(acc1)
            }
        }
        return acc1
    }

    private fun readCommand(line: String): Pair<(Long) -> Long, (Long) -> Boolean> {
        val realline = if (line.contains(" if ")) {
            line
        } else {
            line + " if "
        }
        val (commandStr, conditionStr) = realline.substringAfter(" = ").split(" if ")
        val (applies) = readCondition(conditionStr)
        val condition = { it: Long -> it in applies }
        lateinit var operand: LongBinaryOperator
        val (left, right) = if (commandStr.contains(" + ")) {
            operand = { l1, l2 -> l1 + l2 }
            commandStr.split(" + ")
        } else {
            operand = { l1, l2 -> l1 - l2 }
            commandStr.split(" - ")
        }

        return { it: Long ->
            val leftOperand = if (left.contains("acc")) {
                if (left.startsWith('-')) {
                    -it
                } else {
                    it
                }
            } else {
                if (left.startsWith('-')) {
                    -left.substring(1).toLong()
                } else {
                    left.toLong()
                }
            }
            val rightOperand = if (right.contains("acc")) {
                if (right.startsWith('-')) {
                    -it
                } else {
                    it
                }
            } else {
                if (right.startsWith('-')) {
                    -right.substring(1).toLong()
                } else {
                    right.toLong()
                }
            }
            operand.applyAsLong(leftOperand, rightOperand)
        } to condition

    }

    override fun part2(): Any {
        return countStartingValues(input)
    }

    internal fun countStartingValues(lines: List<String>): Long {
        var ranges = listOf(2026L..2026L)
        val reversedCommands = lines.asReversed()
            .map(::readReversedCommand)

        for ((command, condition) in reversedCommands) {
            val (applies, skips) = condition
            val newRanges = ArrayList<LongRange>()

            for (after in ranges) {
                for (before in command(after)) {
                    addIntersection(newRanges, before, applies)
                }
                addIntersection(newRanges, after, skips)
            }

            ranges = newRanges.sortedBy { it.first }.mergeRanges()
        }

        return ranges.sumOf { it.size() }
    }

    private fun addIntersection(ranges: MutableList<LongRange>, first: LongRange, second: LongRange) {
        val start = maxOf(first.first, second.first)
        val end = minOf(first.last, second.last)
        if (start <= end) ranges.add(start..end)
    }

    private fun readCondition(condition: String): Pair<LongRange, LongRange> {
        if (condition.isBlank()) return (Long.MIN_VALUE..Long.MAX_VALUE) to LongRange.EMPTY

        if ('>' in condition) {
            val limit = condition.substringAfter(" > ").toLong()
            val applies = if (limit == Long.MAX_VALUE) LongRange.EMPTY else (limit + 1)..Long.MAX_VALUE
            return applies to (Long.MIN_VALUE..limit)
        }
        val limit = condition.substringAfter(" < ").toLong()
        return (Long.MIN_VALUE until limit) to (limit..Long.MAX_VALUE)
    }

    private fun readReversedCommand(line: String): Pair<(LongRange) -> List<LongRange>, Pair<LongRange, LongRange>> {
        val realline = if (line.contains(" if ")) {
            line
        } else {
            line + " if "
        }
        val (commandStr, conditionStr) = realline.substringAfter(" = ").split(" if ")
        val condition = readCondition(conditionStr)
        lateinit var operand: LongBinaryOperator
        val (left, right) = if (commandStr.contains(" + ")) {
            operand = { l1, l2 -> l1 - l2 }
            commandStr.split(" + ")
        } else {
            val operands = commandStr.split(" - ")
            operand = if (operands[0].contains("acc")) {
                { l1, l2 -> l1 + l2 }
            } else {
                { l1, l2 -> l2 - l1 }
            }
            operands
        }

        val accOnLeft = left.contains("acc")
        val accOperand = if (accOnLeft) left else right
        val number = (if (accOnLeft) right else left).toLong()
        val negate = accOperand.startsWith('-')
        val reverseEndpoints = (commandStr.contains(" - ") && !accOnLeft) != negate
        val inverse = { result: Long ->
            val before = operand.applyAsLong(result, number)
            if (negate) -before else before
        }

        return { it: LongRange ->
            val first = inverse(if (reverseEndpoints) it.last else it.first)
            val last = inverse(if (reverseEndpoints) it.first else it.last)
            if (first <= last) {
                listOf(first..last)
            } else {
                listOf(Long.MIN_VALUE..last, first..Long.MAX_VALUE)
            }
        } to condition
    }


}

fun main() {
    val day = Day11("Day 11: Sprawling Warehouse")
    day.solve()
    // Part 1: 1997740
    // Part 2: 217035305109676
}
