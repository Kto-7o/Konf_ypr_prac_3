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

fun main() {
    testFields()
    testParser()
    testInvalidInput()
    println("All tests passed")
}

