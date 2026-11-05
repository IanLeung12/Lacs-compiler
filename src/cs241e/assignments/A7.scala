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

import cs241e.scanparse.DFAs.*

object A7 {
  /** A sample DFA with alphabet {0,1} that recognizes binary integers that have no useless (leading) zeroes. */
  val binaryNumbers = DFA(
    alphabet = "01".toSet,
    states = Set("start", "0", "not0"),
    start = "start",
    accepting = Set("0", "not0"),
    transition = {
      case ("start", '0') => "0"
      case ("start", '1') => "not0"
      case ("not0", _) => "not0"
    })

  /** A DFA with alphabet {0,1} that recognizes binary integers that have no useless (leading) zeroes
    * and are not divisible by 3.
    */
  lazy val notDiv3 = DFA(
    alphabet = "01".toSet,
    states = Set("start", "r0", "r1", "r2"),
    start = "start",
    accepting = Set("r1", "r2"),
    transition = {
      case ("start", '1') => "r1"
      case ("r0", '1') => "r1"
      case ("r0", '0') => "r0"
      case ("r1", '1') => "r0"
      case ("r1", '0') => "r2"
      case ("r2", '1') => "r2"
      case ("r2", '0') => "r1"
    }
  )

  /** A DFA with alphabet {0,1} that recognizes binary integers that have no useless (leading) zeroes
    * and are not divisible by 2 or by 3.
    */
  lazy val notDiv23 = DFA(
    alphabet = "01".toSet,
    states = Set("start", "r0", "r1", "r2", "r3", "r4", "r5"),
    start = "start",
    accepting = Set("r1", "r5"),
    transition = {
      case ("start", '1') => "r1"
      case ("r0", '1') => "r1"
      case ("r0", '0') => "r0"
      case ("r1", '1') => "r3"
      case ("r1", '0') => "r2"
      case ("r2", '1') => "r5"
      case ("r2", '0') => "r4"
      case ("r3", '1') => "r1"
      case ("r3", '0') => "r0"
      case ("r4", '1') => "r3"
      case ("r4", '0') => "r2"
      case ("r5", '1') => "r5"
      case ("r5", '0') => "r4"
    }
  )
  /** A DFA that recognizes a decimal number between -128 and 127 inclusive, with no useless zeroes.
    * (Zeroes are required and only permitted if removing them changes the meaning of the number.)
    * The alphabet symbols are {0,1,2,3,4,5,6,7,8,9,-}.
    */
  lazy val decimalNumber = DFA(
    alphabet = "-0123456789".toSet,
    states = Set("start","-", "0", 
                "1", "x", "10-11", "12", "xx", "xxx",
                "-1", "-x", "-10-11", "-12", "-xx", "-xxx"),
    start = "start",
    accepting = Set("0", "1", "x", "10-11", "12", "xx", "-1", "-x", "-10-11", "-12", "-xx", "xxx", "-xxx"),
    transition = {
      case ("start", '-') => "-"
      case ("start", '1') => "1"
      case ("start", '0') => "0"
      case ("start", _) => "x"
      case ("-", '1') => "-1"
      case ("-", c) if c >= '2' && c <= '9' => "-x"
      case ("1", '1') => "10-11"
      case ("1", '0') => "10-11"
      case ("1", '2') => "12"
      case ("1", c) if c.isDigit => "xx"
      case ("x", c) if c.isDigit => "xx"
      case ("-1", '1') => "-10-11"
      case ("-1", '0') => "-10-11"
      case ("-1", '2') => "-12"
      case ("-1", c) if c.isDigit => "-xx"
      case ("-x", c) if c.isDigit => "-xx"
      case ("10-11", c) if c.isDigit => "xxx"
      case ("12", c) if c >= '0' && c <= '7' => "xxx"
      case ("-10-11", c) if c.isDigit => "-xxx"
      case ("-12", c) if c >= '0' && c <= '8' => "-xxx"
    }
  )

  /** A DFA with alphabet {a, b, c} that recognizes any string that contains all three letters in
    * alphabetical order (i.e. "abc"), possibly interspersed with more letters. For example, "acbac"
    * and "cbacbacba" are in the language, but not "acba".
    */
  lazy val abc = DFA(
    alphabet = "abc".toSet,
    states = Set("start", "seenA", "seenAB", "done"),
    start = "start",
    accepting = Set("done"),
    transition = {
      case ("start", 'a') => "seenA"
      case ("seenA", 'b') => "seenAB"
      case ("seenAB", 'c') => "done"
      case (s, _) => s
    }
  )

  /** A DFA that recognizes any string from the alphabet {a,b,c} containing abc as a substring. */
  lazy val abcSubstring = DFA(
    alphabet = "abc".toSet,
    states = Set("start", "seenA", "seenAB", "done"),
    start = "start",
    accepting = Set("done"),
    transition = {
      case("done", _) => "done"
      case (_, 'a') => "seenA"
      case ("seenA", 'b') => "seenAB"
      case ("seenAB", 'c') => "done"
      case (s, _) => "start"
    }
  )
}
