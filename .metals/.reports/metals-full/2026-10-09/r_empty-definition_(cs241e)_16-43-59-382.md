error id: file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/A4.scala:cs241e/mips/Word.
file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/A4.scala
empty definition using pc, found symbol in pc: cs241e/mips/Word.
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -Word.
	 -Word#
	 -Word().
	 -scala/Predef.Word.
	 -scala/Predef.Word#
	 -scala/Predef.Word().
offset: 6999
uri: file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/A4.scala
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
import Assembler.*
import Transformations.*
import ProgramRepresentation.*
import CodeBuilders.*
import A1.*

object A4 {
  /** This is an enhanced version of the loadAndRun method from Assignment 1.
    *
    * It loads the give machine language code into memory, writes the specified values to registers 1 and 2,
    * and then runs the CPU on the code that was loaded. The debugger can be invoked by passing the argument
    * debug = true.
    */
  def loadAndRun(code: MachineCode, register1: Word = Word.zero, register2: Word = Word.zero, debug: Boolean = false): State = {
    val initialState =
      setMem(code.words)
        .setReg(1, register1)
        .setReg(2, register2)
    if(debug) Debugger.debug(initialState, code.debugTable)
    else CPU.run(initialState)
  }
  
  def interactiveDebugger(code: MachineCode, register1: Word = Word.zero, register2: Word = Word.zero): Debugger.InteractiveDebugger = {
    val initialState =
      setMem(code.words)
        .setReg(1, register1)
        .setReg(2, register2)
    Debugger.interactive(initialState, code.debugTable)
  }

  /** A utility method that takes two sequences of words representing `code` and an `array`,
    * loads both into memory, and sets register 1 to the address of the beginning
    * of the array and register 2 to its length in words.
    */
  def loadCodeAndArray(code: Seq[Word], array: Seq[Word]): State = {
    val arrayAddress: Word = Word(encodeUnsigned(code.size * 4))
    val arrayLength: Word = Word(encodeUnsigned(array.size))
    val loadedCode: State = setMem(code)
    val loadedArray: State = setMem(array, loadedCode, arrayAddress)
    loadedArray.setReg(1, arrayAddress).setReg(2, arrayLength)
  }

  /** A utility method that loads code and an array into memory and runs the code.
    * The debugger can be invoked by passing the argument debug = true.
    */
  def loadAndRunArray(code: MachineCode, array: Seq[Word], debug: Boolean = false): State = {
    val state = loadCodeAndArray(code.words, array)
    if(debug) Debugger.debug(state, code.debugTable)
    else CPU.run(state)
  }

  /** Register 1 holds the address of the beginning of an array of 32-bit integers.
    * Register 2 holds the number of elements in the array.
    * If the array is empty place the value -1 in register 3.
    * Otherwise copy the last element of the array into register 3.
    */
  lazy val lastElement: MachineCode = {
    val code: Code = 
      ifStmt(ADD(Reg.result, Reg(2), Reg.zero), eqCmp, ADD(Reg.result, Reg.zero, Reg.zero), 
      block(LIS(Reg.result), Word(encodeSigned(-1)), ADD(Reg(3), Reg.zero, Reg.result)), 
      block(LIS(Reg.scratch), Word(encodeSigned(4)), MULT(Reg(2), Reg.scratch), MFLO(Reg.result), ADD(Reg.result, Reg.result, Reg(1)), LW(Reg.result, -4, Reg.result)))
    compilerA4(code)
  }

  /** Register 1 holds the address of the beginning of an array of 32-bit two's-complement integers.
    * Register 2 holds the number of elements in the array.
    * Determine the maximum of all the elements of the array, write it into register 3.
    * Assume the array is not empty.
    */
  lazy val arrayMaximum: MachineCode = {
    
    val code: Code = 
      val i = new Variable("i")
      val max = new Variable("max")
      val elem: Code = block(
        read(Reg.result, i), LIS(Reg.scratch), Word(encodeSigned(4)),
        MULT(Reg.result, Reg.scratch), MFLO(Reg.result),
        ADD(Reg.result, Reg.result, Reg(1)), LW(Reg.result, 0, Reg.result))
      Scope(Seq(i, max), block(
        write(i, Reg.zero),
        assign(max, deref(ADD(Reg.result, Reg(1)))),
        whileLoop(read(Reg.result, i), ltCmp, ADD(Reg.result, Reg(2)),
          block(
            ifStmt(elem, gtCmp, read(Reg.result, max), assign(max, elem)),
            read(Reg.scratch, i), LIS(Reg.result), Word(encodeSigned(1)),
            ADD(Reg.scratch, Reg.scratch, Reg.result), write(i, Reg.scratch))),
        read(Reg.result, max)))
      
    compilerA4(code)
  }

  def printChar(c: Code): Code = block(c, LIS(Reg.scratch), CPU.printAddr, SW(Reg.result, 0, Reg.scratch))

  /** Register 1 holds the address of the beginning of an array of 32-bit integers, each representing a character.
    * The integer zero represents a space, and each integer i (1 <= i <= 26) represents the i'th letter of the
    * uppercase alphabet.
    * Register 2 holds the number of elements in the array (can be empty).
    * Your program should output the uppercase characters represented by the integers in the array.
    * The MIPS system allows you to output one character at a time, by storing its ASCII value into the
    * special memory location CPU.printAddr (1111 1111 1111 1111 0000 0000 0000 1100).
    *
    * Hint: use Google to find an ASCII code table.
    */
  
  lazy val outputLetters: MachineCode = {
    
    val code: Code = 
      val i = new Variable("i")
      val elem: Code = block(
        read(Reg.result, i), LIS(Reg.scratch), Word(encodeSigned(4)),
        MULT(Reg.result, Reg.scratch), MFLO(Reg.result),
        ADD(Reg.result, Reg.result, Reg(1)), LW(Reg.result, 0, Reg.result))
      Scope(Seq(i), block(
        write(i, Reg.zero),
        whileLoop(read(Reg.result, i), ltCmp, ADD(Reg.result, Reg(2)),
          block(ifStmt(elem, eqCmp, ADD(Reg.result, Reg.zero), printChar(block(LIS(Reg.result), Word(encodeSigned(32)))), printChar(binOp(elem, plus, block(LIS(Reg.result), Word(encodeSigned(64)))))), 
            read(Reg.scratch, i), LIS(Reg.result), Word(encodeSigned(1)),
            ADD(Reg.scratch, Reg.scratch, Reg.result), write(i, Reg.scratch)))
      ))
    compilerA4(code)
  }

  /** Register 1 holds a 32-bit integer (in two's-complement notation).
    * Your program should format this integer in base 10, print it, then print a newline character.
    */

  lazy val printIntegerCode: Code = {
    val n = new Variable("n")
    val p = new Variable("p")
    Scope(Seq(n, p), block(
      write(n, Reg(1)),
      ifStmt(read(Reg.result, n), ltCmp, ADD(Reg.result, Reg.zero, Reg.zero),
        block(printChar(block(LIS(Reg.result), Word(encodeSigned(45)))), assign(n, binOp(ADD(Reg.result, Reg.zero, Reg.zero), minus, read(Reg.result, n))))),
      assign(p, block(LIS(Reg.result), Word(encodeSigned(1)))),
      whileLoop(binOp(read(Reg.result, n), divideUnsigned, read(Reg.result, p)), gtUnsignedCmp, block(LIS(Reg.result), Word(encodeSigned(9))),
        assign(p, binOp(read(Reg.result, p), times, block(LIS(Reg.result), Word@@(encodeSigned(10)))))),
      whileLoop(read(Reg.result, p), neCmp, <const 0>,
        block(
          printChar(binOp(binOp(binOp(read(Reg.result, n), divideUnsigned, read(Reg.result, p)),
                                remainderUnsigned, block(LIS(Reg.result), Word(encodeSigned(10)))), plus, block(LIS(Reg.result), Word(encodeSigned(48))))),
          assign(p, binOp(read(Reg.result, p), divideUnsigned, block(LIS(Reg.result), Word(encodeSigned(10))))))),
      printChar(block(LIS(Reg.result), Word(encodeSigned(10))))
    ))
  }
  lazy val printInteger: MachineCode = compilerA4(printIntegerCode)
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: cs241e/mips/Word.