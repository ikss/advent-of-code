import Day5.Button.Companion.toButton

class Day5(title: String) : DayX(title) {
    override fun part1(): Any {
        val buttons = input[0].split(" ").map { it.toButton() }
        val numbers = HashSet<Long>()
        val seen = HashSet<String>()
        recurse("0", numbers, 0, buttons, seen, true)

        return numbers.sum()
    }

    private fun recurse(
        str: String,
        numbers: HashSet<Long>,
        pressed: Int,
        buttons: List<Button>,
        seen: HashSet<String>,
        byPresses: Boolean
    ) {
        if (byPresses && pressed == 3) {
            numbers.add(str.toLong())
            return
        }
        if (str.length > 4) {
            return
        }
        if (!byPresses) {
            numbers.add(str.toLong())
            if (!seen.add(str)) {
                return
            }
        }

        for (b in buttons) {
            val newStr = b.apply(str)
            recurse(newStr, numbers, pressed + 1, buttons, seen, byPresses)
        }
    }


    override fun part2(): Any {
        val buttons = input[0].split(" ").map { it.toButton() }
        val numbers = HashSet<Long>()
        val seen = HashSet<String>()
        recurse("0", numbers, 0, buttons, seen, false)

        return numbers.sum()
    }

    private sealed interface Button {
        fun apply(str: String): String

        companion object {
            fun String.toButton(): Button {
                val rule = this.substring(1, this.length - 1)

                when (rule) {
                    "oct" -> return OctButton
                    "bksp" -> return BkspButton
                }
                when (rule[0]) {
                    '*' -> return MulButton(rule.substring(1).toInt())
                    '/' -> return DivButton(rule.substring(1).toInt())
                }
                if ("->" in rule) {
                    return ChangeButton(rule.substringBefore('-').toInt(), rule.substringAfter('>').toInt())
                }
                return AppendButton(rule.toInt())
            }
        }
    }

    private data class AppendButton(val num: Int) : Button {
        override fun apply(str: String): String {
            if (str == "0") {
                return num.toString()
            }
            return str + num
        }
    }

    private data class MulButton(val num: Int) : Button {
        override fun apply(str: String): String {
            return (str.toInt() * num).toString()
        }
    }

    private data class DivButton(val num: Int) : Button {
        override fun apply(str: String): String {
            return (str.toInt() / num).toString()
        }
    }

    private data class ChangeButton(val from: Int, val to: Int) : Button {
        override fun apply(str: String): String {
            return str.replace(from.toString(), to.toString())
        }
    }

    private data object OctButton : Button {
        override fun apply(str: String): String {
            return Integer.toString(str.toInt(), 8)
        }

    }

    private data object BkspButton : Button {
        override fun apply(str: String): String {
            if (str.length == 1) {
                return "0"
            }
            return str.substring(0, str.length - 1)
        }
    }
}

fun main() {
    val day = Day5("Day 5: Rhythmic Factory")
    day.solve()
    // Part 1: 15355
    // Part 2: 43548514
}
