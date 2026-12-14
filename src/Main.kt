import java.io.File
import kotlin.system.exitProcess

private const val ASSEMBLE_ARGS = 2
private const val ASSEMBLE_TEST_ARGS = 3
private const val INTERPRET_ARGS = 4

fun main(args: Array<String>) {
    try {
        runCli(args.toList())
    } catch (ex: Exception) {
        System.err.println("Error: ${ex.message}")
        exitProcess(1)
    }
}

fun runCli(args: List<String>) {
    when (args.firstOrNull()) {
        "assemble" -> assemble(args.drop(1))
        "interpret" -> interpret(args.drop(1))
        else -> error(usage())
    }
}

private fun usage(): String =
    "Usage: assemble <source.asm> <output.bin> [--test]\n" +
        "       interpret <program.bin> <dump.json> <start> <end>"

private fun assemble(args: List<String>) {
    require(args.size in ASSEMBLE_ARGS..ASSEMBLE_TEST_ARGS) { usage() }
    val test = args.size == ASSEMBLE_TEST_ARGS
    require(!test || args.last() == "--test") { usage() }
    val instructions = Assembler.read(File(args.first()))
    val bytes = MachineCode.encode(instructions)
    File(args[1]).writeBytes(bytes)
    println("Binary size: ${bytes.size} bytes")
    if (test) instructions.forEach {
        println(MachineCode.hex(MachineCode.encode(listOf(it))))
    }
}

private fun interpret(args: List<String>) {
    require(args.size == INTERPRET_ARGS) { usage() }
    val machine = Machine(File(args[0]).readBytes())
    val start = args[2].toInt()
    val end = args[3].toInt()
    machine.run()
    File(args[1]).writeText(machine.dump(start, end))
    println("Memory dump: ${args[1]}")
}

