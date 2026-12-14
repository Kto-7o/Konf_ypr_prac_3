private const val REGISTER_COUNT = 32
const val MEMORY_SIZE = 32768

/** Code bytes and 32-bit data share one address space. */
class Machine(program: ByteArray) {
    private val memory = IntArray(MEMORY_SIZE)
    private val registers = IntArray(REGISTER_COUNT)
    private val codeEnd = program.size
    private var pc = 0

    init {
        require(program.size <= memory.size) { "Program exceeds memory capacity" }
        program.forEachIndexed { index, byte -> memory[index] = byte.toInt() and BYTE_MASK }
    }

    fun run() {
        while (pc < codeEnd) {
            val instruction = MachineCode.decode(memory, pc, codeEnd)
            pc += instruction.command.bytes
            execute(instruction)
        }
    }

    private fun execute(instruction: Instruction) {
        val b = instruction.operands[0].toInt()
        val c = instruction.operands[1].toInt()
        when (instruction.command) {
            Command.LOAD -> registers[b] = c
            Command.READ -> registers[c] = read(b)
            Command.WRITE -> write(b, registers[c])
            Command.NOT -> executeNot(b, c, instruction.operands[2].toInt())
        }
    }

    /** Applies 32-bit bitwise complement to memory[register[D] + B]. */
    private fun executeNot(offset: Int, destination: Int, source: Int) {
        val address = registers[source].toLong() + offset
        require(address in 0 until memory.size.toLong()) { "Invalid source address: $address" }
        write(registers[destination], read(address.toInt()).inv())
    }

    private fun read(address: Int): Int {
        require(address in memory.indices) { "Memory address out of bounds: $address" }
        return memory[address]
    }

    private fun write(address: Int, value: Int) {
        require(address in memory.indices) { "Memory address out of bounds: $address" }
        memory[address] = value
    }

    /** Returns the inclusive address range as a JSON address-to-value object. */
    fun dump(start: Int, end: Int): String {
        require(start in memory.indices && end in start until memory.size) {
            "Invalid dump range: $start..$end"
        }
        return (start..end).joinToString(",\n", "{\n", "\n}\n") { address ->
            "  \"$address\": ${read(address)}"
        }
    }
}

