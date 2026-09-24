import cs241e.assignments.{Assembler, A1, Reg}
import cs241e.assignments.Assembler.*
import cs241e.mips.*
import org.scalatest.funsuite.AnyFunSuite

/* This is an example of a class for running and testing your code. Add other testing methods here
 * and/or create additional classes like this one.
 *
 * Run the tests by right-clicking on the test code and selecting Run '(test name)' from the menu.
 *
 * You can also run the tests by right-clicking on a file or directory containing tests in the Project navigator
 * on the left.
 */


class A1Tests extends AnyFunSuite {
  def bits(s: String): Seq[Boolean] = s.map(_ == '1')
  def str(b: Seq[Boolean]): String = b.map(if _ then '1' else '0').mkString

  test("decodeUnsigned") {

    println("You can print output from your tests.")


    assert(1 + 1 == 2, "1 + 1 did not equal 2.")

    // The following will fail until you implement decodeUnsigned as part of Assignment 1.
    assert(Assembler.decodeUnsigned(Seq(false)) == 0)
    assert(Assembler.decodeUnsigned(Seq(true)) == 1)
    assert(Assembler.decodeUnsigned(Seq(true,true)) == 3)
    assert(Assembler.decodeUnsigned(Seq(true,false)) == 2)
    assert(Assembler.decodeUnsigned(Seq(false, true)) == 1)
    assert(Assembler.decodeSigned(Seq(false, true)) == 1)
    assert(Assembler.decodeSigned(Seq(false, false)) == 0)
    assert(Assembler.decodeSigned(Seq(true, true)) == -1)
    assert(Assembler.decodeSigned(Seq(true)) == -1)
    assert(Assembler.decodeSigned(List(true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true)) == -1)

    for (i <- -4 to 3) {
      assert(Assembler.decodeSigned(Assembler.encodeSigned(i, 3)) == i)
    }
    for (i <- 0 to 7) {
      assert(Assembler.decodeUnsigned(Assembler.encodeUnsigned(i, 3)) == i)
    }

    A1.loadAndRun(A1.transferTo31).reg(1)


    assert(A1.loadAndRun(A1.maximum, Word(Assembler.encodeSigned(3)), Word(Assembler.encodeSigned(4))).reg(3) == Word(Assembler.encodeSigned(4)))
  }

  test("unsigned edge cases") {
    assert(decodeUnsigned(Seq()) == 0)
    assert(decodeUnsigned(bits("1"*32)) == 4294967295L)
    assert(str(encodeUnsigned(10, 4)) == "1010")
    assert(str(encodeUnsigned(0, 0)) == "")
    assert(str(encodeUnsigned(4294967295L)) == "1"*32)
    for i <- Seq(0L, 1L, 255L, 65535L, 2147483647L, 2147483648L, 4294967295L) do
      assert(decodeUnsigned(encodeUnsigned(i)) == i)
    assertThrows[IllegalArgumentException](encodeUnsigned(16, 4))
    assertThrows[IllegalArgumentException](encodeUnsigned(-1, 4))
  }

  test("signed edge cases") {
    assert(decodeSigned(bits("10")) == -2)
    assert(decodeSigned(bits("0111")) == 7)
    assert(decodeSigned(bits("1000")) == -8)
    assert(decodeSigned(bits("1"+"0"*31)) == -2147483648L)
    assert(decodeSigned(bits("0"+"1"*31)) == 2147483647L)
    assert(str(encodeSigned(-1, 4)) == "1111")
    assert(str(encodeSigned(-8, 4)) == "1000")
    assert(str(encodeSigned(7, 4)) == "0111")
    assert(str(encodeSigned(-2147483648L)) == "1"+"0"*31)
    for i <- Seq(-2147483648L, -1L, 0L, 1L, 2147483647L, -32768L, 32767L) do
      assert(decodeSigned(encodeSigned(i)) == i)
    assertThrows[IllegalArgumentException](encodeSigned(8, 4))
    assertThrows[IllegalArgumentException](encodeSigned(-9, 4))
  }

  test("instruction encodings") {
    assert(ADD(Reg(3), Reg(1), Reg(2)) == Word("00000000001000100001100000100000"))
    assert(SUB(Reg(3), Reg(1), Reg(2)) == Word("00000000001000100001100000100010"))
    assert(MULT(Reg(1), Reg(2))        == Word("00000000001000100000000000011000"))
    assert(MULTU(Reg(1), Reg(2))       == Word("00000000001000100000000000011001"))
    assert(DIV(Reg(1), Reg(2))         == Word("00000000001000100000000000011010"))
    assert(DIVU(Reg(1), Reg(2))        == Word("00000000001000100000000000011011"))
    assert(MFHI(Reg(3))                == Word("00000000000000000001100000010000"))
    assert(MFLO(Reg(3))                == Word("00000000000000000001100000010010"))
    assert(LIS(Reg(3))                 == Word("00000000000000000001100000010100"))
    assert(LW(Reg(3), -4, Reg(1))      == Word("10001100001000111111111111111100"))
    assert(SW(Reg(3), 8, Reg(1))       == Word("10101100001000110000000000001000"))
    assert(SLT(Reg(3), Reg(1), Reg(2)) == Word("00000000001000100001100000101010"))
    assert(SLTU(Reg(3), Reg(1), Reg(2))== Word("00000000001000100001100000101011"))
    assert(BEQ(Reg(1), Reg(2), -1)     == Word("00010000001000101111111111111111"))
    assert(BNE(Reg(1), Reg(2), 5)      == Word("00010100001000100000000000000101"))
    assert(JR(Reg(31))                 == Word("00000011111000000000000000001000"))
    assert(JALR(Reg(31))               == Word("00000011111000000000000000001001"))
    assert(ADD(Reg(3), Reg(1)) == ADD(Reg(3), Reg(1), Reg.zero))
  }

  test("setMem") {
    val s = A1.setMem(Seq(Word("1"*32), Word("0"*31+"1")), State(), Word(encodeUnsigned(8)))
    assert(s.mem(Word(encodeUnsigned(8))) == Word("1"*32))
    assert(s.mem(Word(encodeUnsigned(12))) == Word("0"*31+"1"))
    assert(s.mem(Word(encodeUnsigned(16))) == Word.zero)
  }

  test("programs") {
    val w = (i: Long) => Word(encodeSigned(i))
    val u = (i: Long) => Word(encodeUnsigned(i))
    val s1 = A1.loadAndRun(A1.add134, w(7))
    assert(decodeSigned(s1.reg(3)) == 7); assert(decodeSigned(s1.reg(4)) == 14)
    for (a, b) <- Seq((1L, 2L), (2L, 1L), (-5L, 3L), (3L, -5L), (-9L, -2L), (5L, 5L), (2147483647L, -2147483648L)) do
      val s = A1.loadAndRun(A1.maximum, w(a), w(b))
      assert(decodeSigned(s.reg(3)) == math.max(a, b), s"max($a,$b)")
    for a <- Seq(0L, 41L, -1L, 2147483646L) do
      assert(decodeSigned(A1.loadAndRun(A1.addOne, w(a)).reg(3)) == a + 1)
    for a <- Seq(0L, 100L, 1000000L) do
      assert(decodeUnsigned(A1.loadAndRun(A1.followingAddress, u(a)).reg(3)) == a + 4)
  }
}
