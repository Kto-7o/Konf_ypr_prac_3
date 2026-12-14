enum class Command(val opcode: Int, val bytes: Int, val widths: List<Int>) {
    LOAD(3, 5, listOf(5, 32)),
    READ(6, 3, listOf(11, 5)),
    WRITE(1, 3, listOf(11, 5)),
    NOT(0, 4, listOf(15, 5, 5));

    companion object {
        fun fromMnemonic(name: String): Command =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                ?: error("Unknown instruction: $name")

        fun fromOpcode(opcode: Int): Command =
            entries.firstOrNull { it.opcode == opcode }
                ?: error("Unknown opcode: $opcode")
    }
}

const val OPCODE_BITS = 3
const val BYTE_BITS = 8
const val BYTE_MASK = 0xFF
const val WORD_BITS = 32

/** Fields are unsigned bit patterns, in ascending bit order after A. */
data class Instruction(val command: Command, val operands: List<Long>) {
    init {
        require(operands.size == command.widths.size) { "Wrong number of operands" }
        operands.zip(command.widths).forEach { (value, width) ->
            require(value in 0 until (1L shl width)) { "Field exceeds $width bits: $value" }
        }
    }

    fun fields(): String =
        (listOf(command.opcode.toLong()) + operands)
            .mapIndexed { index, value -> "${'A' + index}=$value" }
            .joinToString(", ", "(", ")")
}

