private const val ZERO_PADDING = 0L

/** Packs and unpacks the little-endian bit fields defined by the VM. */
object MachineCode {
    fun encode(program: List<Instruction>): ByteArray =
        program.flatMap { encodeInstruction(it).asIterable() }.toByteArray()

    private fun encodeInstruction(instruction: Instruction): ByteArray {
        var word = instruction.command.opcode.toLong()
        var shift = OPCODE_BITS
        instruction.operands.zip(instruction.command.widths).forEach { (value, width) ->
            word = word or (value shl shift)
            shift += width
        }
        return ByteArray(instruction.command.bytes) { index ->
            (word ushr (index * BYTE_BITS)).toByte()
        }
    }

    /** Decodes an instruction from VM memory, checking the code boundary. */
    fun decode(memory: IntArray, address: Int, end: Int): Instruction {
        require(address in 0 until end) { "Invalid code address: $address" }
        val opcode = readByte(memory, address) and ((1 shl OPCODE_BITS) - 1)
        val command = Command.fromOpcode(opcode)
        require(command.bytes <= end - address) { "Truncated instruction at $address" }
        var word = 0L
        repeat(command.bytes) { index ->
            word = word or (readByte(memory, address + index).toLong() shl (index * BYTE_BITS))
        }
        var shift = OPCODE_BITS
        val values = command.widths.map { width ->
            val value = (word ushr shift) and ((1L shl width) - 1)
            shift += width
            value
        }
        require(word ushr shift == ZERO_PADDING) { "Nonzero padding at $address" }
        return Instruction(command, values)
    }

    private fun readByte(memory: IntArray, address: Int): Int {
        val value = memory[address]
        require(value in 0..BYTE_MASK) { "Code cell $address is not a byte" }
        return value
    }

    fun hex(bytes: ByteArray): String =
        bytes.joinToString(", ") { "0x%02X".format(it.toInt() and BYTE_MASK) }
}

