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

    fun hex(bytes: ByteArray): String =
        bytes.joinToString(", ") { "0x%02X".format(it.toInt() and BYTE_MASK) }
}

