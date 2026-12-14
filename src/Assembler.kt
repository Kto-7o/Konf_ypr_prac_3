import java.io.File

/** Parses one instruction per line; semicolons start comments. */
object Assembler {
    private val separator = Regex("\\s+")

    fun parse(source: String): List<Instruction> =
        source.lineSequence().mapIndexedNotNull { index, raw ->
            val line = raw.substringBefore(';').trim()
            if (line.isEmpty()) null else parseLine(line, index + 1)
        }.toList()

    private fun parseLine(line: String, number: Int): Instruction {
        return try {
            val parts = line.split(separator, limit = 2)
            val command = Command.fromMnemonic(parts.first())
            val args = parts.getOrElse(1) { "" }.split(',').map(String::trim)
            require(args.size == command.widths.size) { "Wrong number of operands" }
            val values = args.zip(command.widths).map { (arg, width) ->
                parseOperand(arg, width)
            }
            Instruction(command, values)
        } catch (ex: IllegalArgumentException) {
            throw IllegalArgumentException("Line $number: ${ex.message}", ex)
        } catch (ex: IllegalStateException) {
            throw IllegalArgumentException("Line $number: ${ex.message}", ex)
        }
    }

    private fun parseOperand(arg: String, width: Int): Long {
        val value = if (arg.startsWith("0x", ignoreCase = true)) {
            arg.drop(2).toLong(16)
        } else {
            arg.toLong()
        }
        return if (width == WORD_BITS && value in Int.MIN_VALUE.toLong() until 0L) {
            value and ((1L shl WORD_BITS) - 1)
        } else {
            value
        }
    }

    fun read(file: File): List<Instruction> = parse(file.readText())
}

