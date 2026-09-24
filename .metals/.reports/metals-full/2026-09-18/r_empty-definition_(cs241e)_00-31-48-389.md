error id: file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/Assembler.scala:`<none>`.
file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/Assembler.scala
empty definition using pc, found symbol in pc: `<none>`.
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -cs241e/mips/Word.
	 -cs241e/mips/Word#
	 -cs241e/mips/Word().
	 -cs241e/Utils.Word.
	 -cs241e/Utils.Word#
	 -cs241e/Utils.Word().
	 -Word.
	 -Word#
	 -Word().
	 -scala/Predef.Word.
	 -scala/Predef.Word#
	 -scala/Predef.Word().
offset: 5383
uri: file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/Assembler.scala
text:
```scala
/*
   Copyright 2026 Ondrej Lhotak. All rights reserved.

   Permission is granted for private study use by students registered in
   CS 241E in the Fall 2026 term.

   The contents of this file may not be published, in whole or in part,
   in print or electronic form.

   The contents of this file may be included in work submitted for CS
   241E assignments in Fall 2026. The contents of this file may not be
   submitted, in whole or in part, for credit in any other course.
*/
package cs241e.assignments

import cs241e.mips.*
import cs241e.Utils.*

import scala.annotation.tailrec

/** An assembler that generates machine language words representing MIPS instructions. */

object Assembler {

  /* ## Assignment 1 */

  /* Complete the implementation of the following methods by replacing the `???`. */

  def toInt(b: Boolean): Int = {
    return if (b) 1 else 0
  }

  /** Given a sequence of bits, interpret it as an unsigned binary number and return the number.
    *
    * Scala hint: Consult the Scala library documentation for classes such as Seq:
    * https://www.scala-lang.org/api/current/scala/collection/immutable/Seq.html
    *
    * The purpose of this assignment is for *you* to write code that encodes/decodes numbers in binary.
    * Do not submit solutions that just call functions in the Java/Scala standard library to do the
    * conversion for you.
    **/
  def decodeUnsigned(bits: Seq[Boolean]): Long = {
    require(bits.length >= 0)
    require(bits.length <= 32)
    var num: Long = 0
    for i <- bits.indices do
      num = num * 2 + toInt(bits(i))
    num
  }

  /** Given a sequence of bits, interpret it as a signed two's-complement binary number and return the number. */
    def decodeSigned(bits: Seq[Boolean]): Long = {
      require(bits.length >= 1)
      require(bits.length <= 32)
      var neg: Long = if (bits(0)) -1 else 0
      var num: Long = 0
      for i <- 1.until(bits.length) do
        neg *= 2
        num = num * 2 + toInt(bits(i))
      num + neg
    }

  /** Given a non-negative number `i`, encode it as an unsigned binary number using the number of bits
    * specified by `bits`.
    *
    * Scala hint: The `bits: Int = 32` specifies `32` as the default value of bits. When calling this method, one
    * can specify the number of bits explicitly (e.g. `encodeUnsigned(42, 8)`), or leave it unspecified
    * (e.g. `encodeUnsigned(42)`), in which case the default value of 32 will be used.
    *
    * The length of the output sequence must be equal to `bits`.
    **/
  def encodeUnsigned(i: Long, bits: Int = 32): Seq[Boolean] = {
    require(bits >= 0)
    require(bits <= 32)
    require(i >= 0)
    require(i < twoTo(bits))
    var out = Seq.empty[Boolean]
    var rest = i
    for _ <- 0.until(bits) do
      out = (rest % 2 == 1) +: out
      rest /= 2
    out
  }

  /** Given a number `i`, encode it as a signed two's-complement binary number using the number of bits
    * specified by `bits`.
    *
    * The length of the output sequence must be equal to `bits`.
    **/
  def encodeSigned(i: Long, bits: Int = 32): Seq[Boolean] = {
    require(bits >= 1)
    require(bits <= 32)
    require(i >= -twoTo(bits-1))
    require(i < twoTo(bits-1))
    encodeUnsigned(if (i < 0) i + twoTo(bits) else i, bits)
  }


  /* Before continuing Assignment 1, go to `A1.scala` and complete the methods there. Then return here and implement
   * the following.
   */

  

  /* Each of the following methods should encode the corresponding MIPS machine language instruction as a 32-bit `Word`.
   *
   * Hint: One way to create a word is from a sequence of 32 Booleans.
   * One way to create a sequence of Booleans is using Bits.
   *
   * For example:
   * `val fourBits = Seq(true, false, true, false)`
   * `val moreBits = Bits("0101")`
   * `val eightBits = fourBits ++ moreBits`
   * `val word = Word(eightBits ++ eightBits ++ eightBits ++ eightBits)`
   */

  /* Hint: You may implement additional helper methods if you wish to factor out common code. */
  def rToStr(r: Reg): String = {
    var out: String = ""
    var rest = r.number
    for _ <- 0.until(5) do
      out = (if (rest % 2 == 1) "1" else "0") + out
      rest /= 2
    out
  }

  def iToStr(i: Int): String = {
    var out: String = ""
    var rest = i
    for _ <- 0.until(16) do
      out = (if (rest % 2 == 1) "1" else "0") + out
      rest /= 2
    out
  }

  def ADD(d: Reg, s: Reg, t: Reg = Reg.zero): Word = Word("000000" + rToStr(s) + rToStr(t) + rToStr(d) + "00000100000")
  def SUB(d: Reg, s: Reg, t: Reg): Word = Word("000000" + rToStr(s) + rToStr(t) + rToStr(d) + "00000100010")
  def MULT(s: Reg, t: Reg): Word = Word("000000" + rToStr(s) + rToStr(t) + "0000000000011000")
  def MULTU(s: Reg, t: Reg): Word = Word("000000" + rToStr(s) + rToStr(t) + "0000000000011001")
  def DIV(s: Reg, t: Reg): Word = Word("000000" + rToStr(s) + rToStr(t) + "0000000000011010")
  def DIVU(s: Reg, t: Reg): Word = Word("000000" + rToStr(s) + rToStr(t) + "0000000000011011")
  def MFHI(d: Reg): Word = Word("0000000000000000" + rToStr(d) + "00000010000")
  def MFLO(d: Reg): Word = Word("0000000000000000" + rToStr(d) + "00000010010")
  def LIS(d: Reg): Word = Word("0000000000000000" + rToStr(d) + "00000010100")
  def LW(t: Reg, i: Int, s: Reg): Word = Word("100011" + rToStr(s) + rToStr(t) + iToStr(i))
  def SW(t: Reg, i: Int, s: Reg): Word = ??W@@ord("100011" + rToStr(s) + rToStr(t) + iToStr(i))?
  def SLT(d: Reg, s: Reg, t: Reg): Word = ???
  def SLTU(d: Reg, s: Reg, t: Reg): Word = ???
  def BEQ(s: Reg, t: Reg, i: Int): Word = ???
  def BNE(s: Reg, t: Reg, i: Int): Word = ???
  def JR(s: Reg): Word = ???
  def JALR(s: Reg): Word = ???
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: `<none>`.