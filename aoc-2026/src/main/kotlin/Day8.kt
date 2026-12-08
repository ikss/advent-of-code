class Day8(title: String) : DayX(title) {
    override fun part1(): Any {
        val seed = input[0].substringAfter("Seed: ")
        val start = input[1].substringAfter("start: ").toInt()
        val length = input[2].substringAfter("length: ").toInt()
        val string = StringBuilder(seed)

        var istart = 0
        var count = 1
        while (string.length < length + start) {
            for (i in istart + count - 1 downTo istart) {
                string.append(string[i])
            }
            istart++
            count++
        }
        println(string)

        return string.substring(start - 1, start - 1 + length)
    }

    override fun part2(): Any {
        val seed = input[0].substringAfter("Seed: ")
        val start = input[1].substringAfter("start: ").toLong() + 100_000_000_000_000L
        val length = input[2].substringAfter("length: ").toInt()

        return buildString(length) {
            for (i in 0 until length) {
                var position = start + i
                while (position > seed.length) {
                    position = fold(seed.length, position)
                }
                append(seed[(position - 1).toInt()])
            }
        }
    }

    private fun fold(seedLength: Int, position: Long): Long {
        val addedPosition = position - seedLength

        var low = 1L
        var high = minOf(addedPosition, 1L shl 32)
        while (low < high) {
            val step = (low + high + 1) / 2
            if (addedBefore(step) < addedPosition) {
                low = step
            } else {
                high = step - 1
            }
        }

        val offset = addedPosition - addedBefore(low) - 1
        return 2 * low - 1 - offset
    }

    private fun addedBefore(step: Long): Long =
        step * (step - 1) / 2
}

fun main() {
    val day = Day8("Day 8: Word Pass")
    day.solve()
    // Part 1: dfkhtpfbdhtpvkpf
    // Part 2: kfpvdhtpvkbdhtfp
}
