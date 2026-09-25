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

import Assembler.*
import ProgramRepresentation.*
import Transformations.*
import cs241e.mips.*

object A2 {
  /* As part of Assignment 2, before implementing the methods in this file, first implement the methods in
   * Transformations.scala in the section for Assignment 2.
   */

  lazy val transferTo31 = Seq[Word](Word("00000011111000000000000000001000"))

  /* Registers 1 and 2 hold 32-bit integers (in two's-complement notation). Place the maximum of these integers
   * in register 3, and end execution.
   */
  lazy val maximum: Seq[Word] = {
    val elseLabel = new Label("else")
    val code = Seq[Code](toCodeWord(SLT(Reg(3), Reg(1), Reg(2))), beq(Reg(3), Reg.zero, elseLabel), toCodeWord(ADD(Reg(3), Reg(2), Reg.zero)), toCodeWord(transferTo31(0)), Define(elseLabel), toCodeWord(ADD(Reg(3), Reg(1), Reg.zero)), toCodeWord(transferTo31(0)))
    eliminateLabels(code)
  }

  /* Registers 1 and 2 hold 32-bit integers (in unsigned integer notation). Place the maximum of these integers
   * in register 3, and end execution.
   */
  lazy val maximumUnsigned: Seq[Word] = {
    val elseLabel = new Label("else")
    val code = Seq[Code](toCodeWord(SLTU(Reg(3), Reg(1), Reg(2))), beq(Reg(3), Reg.zero, elseLabel), toCodeWord(ADD(Reg(3), Reg(2), Reg.zero)), toCodeWord(transferTo31(0)), Define(elseLabel), toCodeWord(ADD(Reg(3), Reg(1), Reg.zero)), toCodeWord(transferTo31(0)))
    eliminateLabels(code)
  }

}

