import java.io.File
import kotlin.system.exitProcess

private const val ASSEMBLE_ARGS = 2
private const val ASSEMBLE_TEST_ARGS = 3

fun main(args: Array<String>) {
    try {
        runCli(args.toList())
    } catch (ex: Exception) {
        System.err.println("Error: ${ex.message}")
        exitProcess(1)
    }
}

fun runCli(args: List<String>) {
    require(args.firstOrNull() == "assemble") { usage() }
    assemble(args.drop(1))
}

private fun usage(): String = "Usage: assemble <source.asm> <output.bin> [--test]"

private fun assemble(args: List<String>) {
    require(args.size in ASSEMBLE_ARGS..ASSEMBLE_TEST_ARGS) { usage() }
    val test = args.size == ASSEMBLE_TEST_ARGS
    require(!test || args.last() == "--test") { usage() }
    val instructions = Assembler.read(File(args.first()))
    if (test) instructions.forEach { println(it.fields()) }
    else println("Parsed instructions: ${instructions.size}")
}

