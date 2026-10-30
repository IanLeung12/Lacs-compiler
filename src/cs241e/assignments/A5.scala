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
import cs241e.mips.*
import ProgramRepresentation.*
import CodeBuilders.*

object A5 {
  /** The code of `printInteger` from Assignment 4 encapsulated as a `Procedure`. The procedure should have
    * exactly one parameter, the integer to be printed. */
  lazy val printProcedure: Procedure = {
    val variable = new Variable("n")

    val procedure = new Procedure("printProcedure", Seq(variable))
    procedure.code = block(
      // You may add code here before and/or after `A4.printIntegerCode`. If you do not want any
      // code before or after, replace the ??? with an empty `block()`.
      block(read(Reg(1), variable)),
      A4.printIntegerCode,
      block()
    )
    procedure
  }

  /** This procedure will be executed with an array of 32-bit integers as in Assignment 4.
    * It should take two parameters: the first is the address of the beginning of the array
    * and the second is the number of elements in the array.
    * The procedure should call `printProcedure` for each integer in the array in turn,
    * to print all the integers, and return.
    *
    * Test this procedure by compiling it with `printProcedure` and running it on various arrays.
    */
  lazy val printArray: Procedure = {
    val addr = new Variable("addr")
    val len = new Variable("len")
    val i = new Variable("i")
    val procedure = new Procedure("printArray", Seq(addr, len))
    val elem: Code = block(
        read(Reg.result, i), LIS(Reg.scratch), Word(encodeSigned(4)),
        MULT(Reg.result, Reg.scratch), MFLO(Reg.result),
        read(Reg.scratch, addr), ADD(Reg.result, Reg.result, Reg.scratch),
        LW(Reg.result, 0, Reg.result))
    procedure.code = Scope(Seq(i), block(
      write(i, Reg.zero),
      whileLoop(read(Reg.result, i), ltCmp, read(Reg.result, len), block(
        call(printProcedure, elem),
        assign(i, binOp(read(Reg.result, i), plus, block(LIS(Reg.result), Word(encodeSigned(1)))))
        )
      )
    )
    )
    procedure
  }

  /** This procedure will be executed with an array of 32-bit integers as in Assignment 4.
    * It should take two parameters: the first is the address of the beginning of the array
    * and the second is the number of elements in the array.
    *
    * You may use multiple procedures if you wish. Generate them and return them in a `Seq`.
    * The tests will execute the first procedure in the sequence.
    *
    * The task is to determine the height of a binary tree and return it (in `Reg.result`).
    * Assume that every tree contains at least one node and hence has a height of at least one.
    * Each node of the tree is encoded in three consecutive elements (words) of the array:
    * a two's-complement integer stored at the node, the node's left child, and the node's right child.
    * Each child is specified as the array index of the first element of the child node.
    * The integer -1 indicates that a node does not have a left or right child. For example, the following tree:
    *
    *   77
    *  /  \
    * 22    -8
    *     /  \
    *   -36   999
    *
    * could be encoded by following array:
    *
    * A[0] = 77
    * A[1] = 3
    * A[2] = 6
    * A[3] = 22
    * A[4] = -1
    * A[5] = -1
    * A[6] = -8
    * A[7] = 9
    * A[8] = 12
    * A[9] = -36
    * A[10] = -1
    * A[11] = -1
    * A[12] = 999
    * A[13] = -1
    * A[14] = -1
    *
    * in which the root is encoded by the elements A[0], A[1] and A[2], the root's left child is encoded
    * by the elements A[3], A[4] and A[5], the root's right child is encoded by the elements A[6], A[7] and A[8],
    * the root's left-most grandchild is encoded by the elements A[9], A[10] and A[11],
    * and the root's right-most grandchild is encoded by the elements A[12], A[13] and A[14].
    *
    * This example tree has height 3.
    */
  lazy val treeHeight: Seq[Procedure] = {
    val array = new Variable("array")
    val length = new Variable("length")
    val treeHeight = new Procedure("treeHeight", Seq(array, length))

    val arr = new Variable("arr")
    val idx = new Variable("idx")
    val height = new Procedure("height", Seq(arr, idx))
    val l = new Variable("l")
    val r = new Variable("r")

    def num(n: Int) = block(LIS(Reg.result), Word(encodeSigned(n)))
    def get(array: Variable, index: Code): Code =
      deref(binOp(read(Reg.result, array), plus, binOp(index, times, num(4))))

    height.code = ifStmt(read(Reg.result, idx), eqCmp, num(-1), num(0),
      Scope(Seq(l, r), block(
        assign(l, call(height, read(Reg.result, arr), get(arr, binOp(read(Reg.result, idx), plus, num(1))))),
        assign(r, call(height, read(Reg.result, arr), get(arr, binOp(read(Reg.result, idx), plus, num(2))))),
        ifStmt(read(Reg.result, l), gtCmp, read(Reg.result, r),
          binOp(read(Reg.result, l), plus, num(1)),
          binOp(read(Reg.result, r), plus, num(1)))
      ))
    )
      
    
    treeHeight.code = call(height, read(Reg.result, array), num(0))
    /* You may, but are not required to, define and use more procedures in addition to `treeHeight`.
     * `treeHeight` must be the first procedure in the sequence that is returned.
     */
    Seq(treeHeight, height)
  }
}
