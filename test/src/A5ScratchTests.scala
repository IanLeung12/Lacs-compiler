import cs241e.assignments.*
import cs241e.assignments.Assembler.*
import cs241e.assignments.ProgramRepresentation.*
import cs241e.assignments.Transformations.*
import cs241e.assignments.CodeBuilders.*
import cs241e.assignments.A4.loadAndRun
import cs241e.mips.Word
import org.scalatest.funsuite.AnyFunSuite

class A5ScratchTests extends AnyFunSuite {
  def result(code: MachineCode, a: Int, b: Int): Long =
    decodeSigned(loadAndRun(code, Word(encodeSigned(a)), Word(encodeSigned(b))).reg(3))

  test("main returns a - b (params only)") {
    val a = new Variable("a"); val b = new Variable("b")
    val main = new Procedure("main", Seq(a, b))
    main.code = binOp(read(Reg.result, a), minus, read(Reg.result, b))
    assert(result(compilerA5(Seq(main)), 10, 3) == 7)
  }

  test("main calls sub(b, a), arg order and locals") {
    val a = new Variable("a"); val b = new Variable("b")
    val x = new Variable("x"); val y = new Variable("y")
    val loc = new Variable("loc")
    val sub = new Procedure("sub", Seq(x, y))
    sub.code = binOp(read(Reg.result, x), minus, read(Reg.result, y))
    val main = new Procedure("main", Seq(a, b))
    main.code = Scope(Seq(loc), block(
      assign(loc, call(sub, read(Reg.result, b), read(Reg.result, a))),
      binOp(read(Reg.result, loc), plus, read(Reg.result, a))
    ))
    assert(result(compilerA5(Seq(main, sub)), 10, 3) == 3 - 10 + 10)
  }

  test("recursive sum(n) = n + sum(n-1), nested calls in args") {
    val a = new Variable("a"); val b = new Variable("b")
    val n = new Variable("n")
    val sum = new Procedure("sum", Seq(n))
    sum.code = ifStmt(read(Reg.result, n), eqCmp, block(LIS(Reg.result), Word(encodeSigned(0))),
      block(LIS(Reg.result), Word(encodeSigned(0))),
      binOp(read(Reg.result, n), plus,
        call(sum, binOp(read(Reg.result, n), minus, block(LIS(Reg.result), Word(encodeSigned(1)))))))
    val main = new Procedure("main", Seq(a, b))
    main.code = binOp(call(sum, read(Reg.result, a)), plus, call(sum, read(Reg.result, b)))
    assert(result(compilerA5(Seq(main, sum)), 10, 4) == 55 + 10)
  }

  test("printProcedure prints a then b") {
    val a = new Variable("a"); val b = new Variable("b")
    val main = new Procedure("main", Seq(a, b))
    main.code = block(call(A5.printProcedure, read(Reg.result, a)), call(A5.printProcedure, read(Reg.result, b)))
    println("---- expect -1234 then 0 ----")
    result(compilerA5(Seq(main, A5.printProcedure)), -1234, 0)
    println("----")
  }

  test("printArray") {
    val code = compilerA5(Seq(A5.printArray, A5.printProcedure))
    println("---- expect 5, -17, 0, 2147483647, -2147483648 ----")
    A4.loadAndRunArray(code, Seq(5, -17, 0, Int.MaxValue, Int.MinValue).map(x => Word(encodeSigned(x))))
    println("---- expect nothing (empty array) ----")
    A4.loadAndRunArray(code, Seq())
    println("----")
  }

  test("treeHeight") {
    val code = compilerA5(A5.treeHeight)
    def height(arr: Seq[Int]): Long =
      decodeSigned(A4.loadAndRunArray(code, arr.map(x => Word(encodeSigned(x)))).reg(3))
    // example from the handout
    assert(height(Seq(77, 3, 6, 22, -1, -1, -8, 9, 12, -36, -1, -1, 999, -1, -1)) == 3)
    // single node
    assert(height(Seq(5, -1, -1)) == 1)
    // left-leaning chain of 4, root not at the lowest-index-first layout
    assert(height(Seq(1, 9, -1, 3, -1, -1, 2, 3, -1, 4, 6, -1)) == 4)
    // right-only chain of 3
    assert(height(Seq(1, -1, 3, 2, -1, 6, 3, -1, -1)) == 3)
  }
}
