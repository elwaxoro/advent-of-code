package org.elwaxoro.advent.y2026

//import com.microsoft.z3.Context
//import com.microsoft.z3.RealExpr
//import com.microsoft.z3.Status
import org.elwaxoro.advent.Coord
import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 7: Lava Flows
 */
class Dec07 : PuzzleDayTester(7, 2026) {

    override fun part1(): Any = solve("SHOVEL")

    override fun part2(): Any = "Enable Z3 in build.gradle.kts then uncomment Z3 code in this file" //solveZ3("X")

    /**
     * Idea: just keep looping the equations, solving all possible locations until the target is found
     * This works for SHOVEL but never returns for X
     * Turns out this approach can solve for about 350 of the locations before getting stuck
     */
    private fun solve(target: String): Coord {
        val equations = loader()
        val locations = mutableMapOf<String, Coord>()

        // these don't need to be solved so just do them once up front
        equations.filterIsInstance<Equation.Assign>().forEach { eq ->
            locations[eq.target] = eq.coord
        }

        while (locations[target] == null) {
            equations.forEach { eq ->
                when (eq) {
                    /*
                        Y is -2,+8 from X
                        this can potentially solve Y OR X
                        if X is known, offset to get Y
                        if Y is known, negative offset to get X
                     */
                    is Equation.Offset -> {
                        val target = locations[eq.target]
                        val p1 = locations[eq.p1]

                        if (target == null && p1 != null) {
                            locations[eq.target] = p1 + eq.offset
                        } else if (p1 == null && target != null) {
                            locations[eq.p1] = target - eq.offset
                        }
                    }

                    /*
                        Z is between X and Y
                        this can potentially solve any of the 3 if the other 2 are present:
                        if X and Y are solved, Z is the midpoint
                        if Z and X are solved, extend the line to Y
                        if Z and Y are solved, extend the line to X
                     */
                    is Equation.Between -> {
                        val target = locations[eq.target]
                        val p1 = locations[eq.p1]
                        val p2 = locations[eq.p2]

                        if (target == null && p1 != null && p2 != null) {
                            locations[eq.target] = Coord((p1.x + p2.x) / 2, (p1.y + p2.y) / 2)
                        } else if (p1 == null && target != null && p2 != null) {
                            locations[eq.p1] = Coord(2 * target.x - p2.x, 2 * target.y - p2.y)
                        } else if (p2 == null && target != null && p1 != null) {
                            locations[eq.p2] = Coord(2 * target.x - p1.x, 2 * target.y - p1.y)
                        }
                    }
                }
            }
        }

        return locations.getValue(target)
    }

    /**
     * I don't know Z3 very well, used Gemini for most of this
     */
    /*
    private fun solveZ3(target: String): Coord {
        val equations = loader()
        Context().use { ctx ->
            val solver = ctx.mkSolver()
            val xVars = mutableMapOf<String, RealExpr>()
            val yVars = mutableMapOf<String, RealExpr>()

            fun xOf(name: String): RealExpr = xVars.getOrPut(name) { ctx.mkRealConst("${name}_x") }
            fun yOf(name: String): RealExpr = yVars.getOrPut(name) { ctx.mkRealConst("${name}_y") }

            for (eq in equations) {
                when (eq) {
                    is Equation.Assign -> {
                        solver.add(ctx.mkEq(xOf(eq.target), ctx.mkReal(eq.coord.x)))
                        solver.add(ctx.mkEq(yOf(eq.target), ctx.mkReal(eq.coord.y)))
                    }

                    is Equation.Offset -> {
                        solver.add(ctx.mkEq(xOf(eq.target), ctx.mkAdd(xOf(eq.p1), ctx.mkReal(eq.offset.x))))
                        solver.add(ctx.mkEq(yOf(eq.target), ctx.mkAdd(yOf(eq.p1), ctx.mkReal(eq.offset.y))))
                    }

                    is Equation.Between -> {
                        // 2 * mid == p1 + p2 (avoids division and stays exact)
                        val two = ctx.mkReal(2)
                        solver.add(ctx.mkEq(ctx.mkMul(two, xOf(eq.target)), ctx.mkAdd(xOf(eq.p1), xOf(eq.p2))))
                        solver.add(ctx.mkEq(ctx.mkMul(two, yOf(eq.target)), ctx.mkAdd(yOf(eq.p1), yOf(eq.p2))))
                    }
                }
            }

            check(solver.check() == Status.SATISFIABLE) { "Z3 could not satisfy equations" }
            val model = solver.model

            val locations = buildMap {
                for (name in xVars.keys) {
                    val rx = model.eval(xOf(name), false)
                    val ry = model.eval(yOf(name), false)
                    if (rx.isRatNum && ry.isRatNum) {
                        val xInt = rx.toString().toIntOrNull()
                        val yInt = ry.toString().toIntOrNull()
                        if (xInt != null && yInt != null) {
                            put(name, Coord(xInt, yInt))
                        } else {
                            // for my input, didn't actually need these, but if they were important swap to float-based coordinates
                            //println("Ignored non-integer coordinates: $name = $rx,$ry")
                        }
                    }
                }
            }

            return locations.getValue(target)
        }
    }
     */

    /**
     * some locations have multiple rows so can't store the equations as a map
     * this doesn't show up in the sample, but broke on real input:
     * KDQ is between JRK and JNNTK
     * KDQ is between KG and JNNTK
     * Instead of trying for Map<String, Equation> just use a regular list with no keys
     * Technically each equation has a "target" but some of these can be solved for values on the right side instead
     */
    private fun loader(): List<Equation> = load().map { line ->
        val (name, rule) = line.split(" is ")
        when {
            rule.contains("at") -> {
                val (x, y) = rule.replace("at ", "").split(",").map { it.toInt() }
                Equation.Assign(name, Coord(x, y))
            }

            rule.contains("from") -> {
                val (offset, target) = rule.split(" from ")
                Equation.Offset(target = name, p1 = target, offset = Coord.parse(offset))
            }

            rule.contains("between") -> {
                val (p1, p2) = rule.replace("between ", "").split(" and ")
                Equation.Between(target = name, p1 = p1, p2 = p2)
            }

            else -> error("Can't parse: $line")
        }
    }

    private interface Equation {
        data class Assign(val target: String, val coord: Coord) : Equation
        data class Offset(val target: String, val p1: String, val offset: Coord) : Equation
        data class Between(val target: String, val p1: String, val p2: String) : Equation
    }
}
