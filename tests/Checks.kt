import java.io.File

private fun testFields() {
    val program = Assembler.read(File("examples/spec.asm"))
    val expected = listOf(
        "(A=3, B=8, C=313)",
        "(A=6, B=756, C=2)",
        "(A=1, B=24, C=21)",
        "(A=0, B=193, C=2, D=25)"
    )
    check(program.map(Instruction::fields) == expected)
}

private fun testParser() {
    val program = Assembler.parse(" ; comment\nload 31, -1\nREAD 2047, 0 ; end")
    check(program.first().operands == listOf(31L, 4294967295L))
    check(program.last().operands == listOf(2047L, 0L))
}

private fun testInvalidInput() {
    val invalid = listOf("LOAD 32, 1", "READ -1, 0", "NOT 32768, 0, 0", "LOAD 0")
    invalid.forEach { line ->
        val result = runCatching { Assembler.parse(line) }
        check(result.exceptionOrNull() is IllegalArgumentException)
    }
    check(runCatching { Assembler.parse("UNKNOWN 1") }.isFailure)
}

private fun testEncoding() {
    val program = Assembler.read(File("examples/spec.asm"))
    val expected = listOf(
        "0x43, 0x39, 0x01, 0x00, 0x00",
        "0xA6, 0x97, 0x00",
        "0xC1, 0x40, 0x05",
        "0x08, 0x06, 0x88, 0x0C"
    )
    val actual = program.map { MachineCode.hex(MachineCode.encode(listOf(it))) }
    check(actual == expected)
}

private fun testCopy() {
    val machine = Machine(MachineCode.encode(Assembler.read(File("examples/copy.asm"))))
    machine.run()
    val expected = "{\n  \"512\": 12,\n  \"513\": -34,\n  \"514\": 0,\n" +
        "  \"515\": 2147483647\n}\n"
    check(machine.dump(512, 515) == expected)
}

private fun testDecoder() {
    val source = Assembler.read(File("examples/spec.asm"))
    val binary = MachineCode.encode(source)
    val memory = binary.map { it.toInt() and BYTE_MASK }.toIntArray()
    var address = 0
    source.forEach { expected ->
        val actual = MachineCode.decode(memory, address, memory.size)
        check(actual == expected)
        address += actual.command.bytes
    }
    check(runCatching { Machine(byteArrayOf(3)).run() }.isFailure)
    check(runCatching { Machine(byteArrayOf(7)).run() }.isFailure)
}

private fun testUnifiedMemory() {
    val program = Assembler.parse("READ 0, 0\nWRITE 100, 0")
    val machine = Machine(MachineCode.encode(program))
    machine.run()
    check(machine.dump(100, 100) == "{\n  \"100\": 6\n}\n")
    check(runCatching { machine.dump(100, 99) }.isFailure)
}

private fun testNot() {
    val program = Assembler.read(File("examples/not.asm"))
    val machine = Machine(MachineCode.encode(program))
    machine.run()
    check(machine.dump(512, 512) == "{\n  \"512\": -43\n}\n")
    val invalid = Assembler.parse("LOAD 0, -1\nNOT 0, 0, 0")
    check(runCatching { Machine(MachineCode.encode(invalid)).run() }.isFailure)
}

private fun testVector(file: String, expected: List<Int>) {
    val machine = Machine(MachineCode.encode(Assembler.read(File(file))))
    machine.run()
    val json = expected.mapIndexed { index, value ->
        "  \"${600 + index}\": $value"
    }.joinToString(",\n", "{\n", "\n}\n")
    check(machine.dump(600, 606) == json)
    val original = expected.mapIndexed { index, value ->
        "  \"${500 + index}\": ${value.inv()}"
    }.joinToString(",\n", "{\n", "\n}\n")
    check(machine.dump(500, 506) == original)
}

private fun testVectors() {
    testVector("examples/vector1.asm", listOf(-1, -2, -3, -4, -5, -6, -7))
    testVector("examples/vector2.asm", listOf(0, 1, 2, -18, 41, -100, -1))
    testVector(
        "examples/vector3.asm",
        listOf(-2147483648, 2147483647, -256, -257, -65536, -65537, -1431655766)
    )
}

fun main() {
    testVectors()
    testNot()
    testCopy()
    testDecoder()
    testUnifiedMemory()
    testEncoding()
    testFields()
    testParser()
    testInvalidInput()
    println("All tests passed")
}

