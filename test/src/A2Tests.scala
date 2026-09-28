import cs241e.assignments.*
import cs241e.assignments.Assembler.*
import cs241e.assignments.ProgramRepresentation.*
import cs241e.assignments.Transformations.*
import cs241e.mips.{CPU, Word}
import org.scalatest.funsuite.AnyFunSuite

/* This is an example of a class for running and testing your code. Add other testing methods here
 * and/or create additional classes like this one.
 *
 * Run the tests by right-clicking on the test code and selecting Run '(test name)' from the menu.
 *
 * You can also run the tests by right-clicking on a file or directory containing tests in the Project navigator
 * on the left.
 */

class A2Tests extends AnyFunSuite {
  val foo1 = Seq[Word](
    LIS(Reg(1)),
    Word(encodeSigned(-2)),
    LIS(Reg(2)),
    Word(encodeSigned(2)),
    JR(Reg(31))
  )
  test("print foo 1"){
    println(foo1)
    codePrinter.pprintln(foo1)
    disassemblingCodePrinter.pprintln(foo1)
  }
  val foo2 = block(
    LIS(Reg(1)),
    Word(encodeSigned(-2)),
    LIS(Reg(2)),
    Word(encodeSigned(2)),
    JR(Reg(31))
  )
  test("print foo 2"){
    disassemblingCodePrinter.pprintln(foo2)
    disassemblingCodePrinter.pprintln(eliminateBlocks(foo2))
  }
  val foo3 = block(
    LIS(Reg(1)),
    Comment("This is a comment"),
    block(LIS(Reg(2)),
      Word(encodeSigned(2))),
    Word(encodeSigned(-2)),
    LIS(Reg(2)),
    Word(encodeSigned(2)),
    JR(Reg(31))
  )
  test("print foo 3") {
    disassemblingCodePrinter.pprintln(foo3)
    disassemblingCodePrinter.pprintln(eliminateBlocks(foo3))
    disassemblingCodePrinter.pprintln(eliminateComments(eliminateBlocks(foo3)))
  }
  val label1 = Label("first label")
  val bar1 = block(
    LIS(Reg(2)),
    Use(label1),
    LIS(Reg(1)),
    Define(label1),
    Word(encodeSigned(-3)),
    Comment("BREAK now adding two numbers"),
    ADD(Reg(3), Reg(1), Reg(2)),
    JR(Reg(31))
  )

  test("print bar 1") {
    val machineCode = eliminateLabels(eliminateComments(eliminateBlocks(bar1)))
    val initState = A1.setMem(machineCode)
    val endState = CPU.run(initState)
    println(initState)
    println(endState)
    val debugTable = createDebugTable(eliminateBlocks(bar1))
    codePrinter.pprintln(debugTable)
    val endState2 = Debugger.debug(initState, debugTable)
    println(endState2)
  }



}