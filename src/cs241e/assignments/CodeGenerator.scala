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

import cs241e.*
import ProgramRepresentation.*
import CodeBuilders.*
import Typer.*
import scanparse.Grammars.*
import cs241e.mips.* 
import Assembler.*
import scala.annotation.meta.param

/** A code generator that converts a Lacs parse tree into the intermediate language developed in Assignment 1 to 6. */
object CodeGenerator {
  def generateProcedures(typedProcedures: TypedProcedures) = {

    /** Given a `procedureScope`, generates the `Code` implementing the procedure, and assigns it to
      * `procedureScope.procedure.code`.
      */
    def generateCode(procedureScope: ProcedureScope): Unit = {

      val symbolTable = typedProcedures.symbolTables(procedureScope)

      /** Generates the `Code` that implements `tree`.
        *
        * This method will be called from the outside only on `tree`s rooted at nodes of kind "expras".
        * However, if it calls itself recursively on other kinds of nodes, it needs to be able to handle
        * those node kinds as well.
        */
      def recur(tree: Tree): Code = tree.production match {
        case "expras expra SEMI expras" => block(recur(tree.children(0)), recur(tree.children(2)))
        case "expras expra" | "expra expr" | "expr term" | "term factor" => recur(tree.children(0))
        case "expra ID BECOMES expr" => 
          val Seq(id, _, rhs) = tree.children
          val tv = symbolTable(id.lhs.lexeme).asInstanceOf[TypedVariable]
          assign(tv.variable, recur(rhs))
        case "expr IF LPAREN test RPAREN LBRACE expras RBRACE ELSE LBRACE expras RBRACE" => 
          val Seq(_, _, test, _, _, thens, _, _, _, elses, _) = tree.children
          val Seq(l, cmp, r) = test.children
          val elseLabel = new Label("elselabel")
          val comp: Label => Code = cmp.lhs.kind match {
            case "EQ" => eqCmp
            case "NE" => neCmp
            case "LT" => ltCmp
            case "LE" => leCmp
            case "GT" => gtCmp
            case "GE" => geCmp
          }
          IfStmt(elseLabel, recur(l), comp(elseLabel), recur(r), recur(thens), recur(elses))
        case "expr expr PLUS term" => binOp(recur(tree.children(0)), plus, recur(tree.children(2)))
        case "expr expr MINUS term" => binOp(recur(tree.children(0)), minus, recur(tree.children(2)))
        case "term term STAR factor" => binOp(recur(tree.children(0)), times, recur(tree.children(2)))
        case "term term SLASH factor" => binOp(recur(tree.children(0)), divide, recur(tree.children(2)))
        case "term term PCT factor" => binOp(recur(tree.children(0)), remainder, recur(tree.children(2)))
        case "factor ID" => symbolTable(tree.children(0).lhs.lexeme) match {
          case TypedVariable(vari, _) => read(Reg.result, vari)
          case p: ProcedureScope => Closure(p.procedure)
        }
        case "factor NUM" => block(LIS(Reg.result), Word(encodeSigned(tree.children(0).lhs.lexeme.toInt)))
        case "factor LPAREN expr RPAREN" => recur(tree.children(1))
        case "factor factor LPAREN argsopt RPAREN" => 
          val args = collect(tree.children(2), "expr").map(recur)
          val callee = tree.children(0)
          if (callee.production == "factor ID" && symbolTable(callee.children(0).lhs.lexeme).isInstanceOf[ProcedureScope]) then {
            val scope = symbolTable(callee.children(0).lhs.lexeme).asInstanceOf[ProcedureScope]
            Call(scope.procedure, args)
          } else {
            typedProcedures.typeMap(callee) match {
              case FunctionType(paramTypes, _) =>
                val params = paramTypes.map(t => makeVariable("arg", t))
                CallClosure(recur(callee), args, params)
            }
          }
        case p => sys.error(s"recur: unhandled production $p")
      }
      /* Main body of generateCode. */
      procedureScope.procedure.code = Scope(procedureScope.variables.map(_.variable), recur(procedureScope.expras))
    }

    /* Main body of generateProcedures. */

    typedProcedures.procedureScopes.foreach(generateCode)
    typedProcedures.procedureScopes.map(_.procedure)
  }
}
