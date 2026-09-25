error id: file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/A2.scala:`<none>`.
file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/A2.scala
empty definition using pc, found symbol in pc: `<none>`.
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -Assembler.transferTo31.
	 -Assembler.transferTo31#
	 -Assembler.transferTo31().
	 -ProgramRepresentation.transferTo31.
	 -ProgramRepresentation.transferTo31#
	 -ProgramRepresentation.transferTo31().
	 -Transformations.transferTo31.
	 -Transformations.transferTo31#
	 -Transformations.transferTo31().
	 -cs241e/mips/transferTo31.
	 -cs241e/mips/transferTo31#
	 -cs241e/mips/transferTo31().
	 -transferTo31.
	 -transferTo31#
	 -transferTo31().
	 -scala/Predef.transferTo31.
	 -scala/Predef.transferTo31#
	 -scala/Predef.transferTo31().
offset: 1093
uri: file:///C:/Users/ianto/dev/cs241e/src/cs241e/assignments/A2.scala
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

import Assembler.*
import ProgramRepresentation.*
import Transformations.*
import cs241e.mips.*

object A2 {
  /* As part of Assignment 2, before implementing the methods in this file, first implement the methods in
   * Transformations.scala in the section for Assignment 2.
   */

  /* Registers 1 and 2 hold 32-bit integers (in two's-complement notation). Place the maximum of these integers
   * in register 3, and end execution.
   */
  lazy val maximum: Seq[Word] = {
    val code = Seq[Word](SLT(Reg(3),Reg(1),Reg(2)), BEQ(Reg(3), Reg.zero, 2), ADD(Reg(3), Reg(2), Reg.zero), @@Word("00000011111000000000000000001000"), ADD(Reg(3), Reg(1), Reg.zero), transferTo31(0))
    eliminateLabels(code)
  }

  /* Registers 1 and 2 hold 32-bit integers (in unsigned integer notation). Place the maximum of these integers
   * in register 3, and end execution.
   */
  lazy val maximumUnsigned: Seq[Word] = {
    val code = Seq[Code](???)
    eliminateLabels(code)
  }

}


```


#### Short summary: 

empty definition using pc, found symbol in pc: `<none>`.