package org.elwaxoro.advent.y2026

import org.elwaxoro.advent.Coord
import org.elwaxoro.advent.Dir
import org.elwaxoro.advent.Node
import org.elwaxoro.advent.PuzzleDayTester

/**
 * Day 6: Obscured Airfield
 */
class Dec06 : PuzzleDayTester(6, 2026) {

    /**
     * idea: there are 4 corners (Nodes with only 2 edges) the center will be the single Node where the distance is the same for all 4 corners
     * Node already had dijkstra, so use that to build distance maps for the corners. BFS would also work
     */
    override fun part1(): Any = loader().values.let { nodes ->
        val corners = nodes.filter { it.edges.size == 2 }
        val cornerDistMaps = corners.map { corner ->
            corner.dijkstra()
            nodes.associateWith { it.shortestDistance }
        }
        nodes.single { node -> cornerDistMaps.map { it[node] }.distinct().size == 1 }.name
    }

    /**
     * This requires the nodes to get matched to 2D Coords
     * Idea: build all possible coordinate grids (there are 8)
     * 1. for each corner, set it to Coord(0,0)
     * 2. pick each edge (there are only 2) to be +y and +x (N and E using Dir)
     * 3. build coordinate grid by first exploring the 2 known sides then flood fill the middle
     * 4. certain nodes are anchored at specific Coords, so if they all match this is the correct orientation
     * ARG this did not work correctly out of the box
     * For a correct solution there is a required offset because the corner isn't actually at 0,0
     */
    override fun part2(): Any = loader().let { nodes ->
        val corners = nodes.values.filter { it.edges.size == 2 }
        val anchors = listOf(
            nodes.getValue("1") to Coord(47, 30),
            nodes.getValue("2") to Coord(29, 59),
            nodes.getValue("3") to Coord(56, 35)
        )

        // Test all 8 orientations (4 corners x 2 choices for East vs North)
        val (grid, offset) = corners.flatMap { origin ->
            val (a, b) = origin.edges.keys.toList()
            listOf(
                buildGrid(origin, east = a, north = b),
                buildGrid(origin, east = b, north = a)
            )
        }.firstNotNullOf { grid ->
            // since this ALMOST worked but not quite. need to calculate some offsets and see if any actually math
            // instead of looking for exact matches in the grid against the anchors, calculate each anchor's offset
            // Each anchor gives a candidate translation shift: anchorCoord = localCoord + offset
            // If all the offsets are identical, this is the correctly oriented grid!
            anchors.map { (anchorNode, anchorCoord) ->
                anchorCoord - grid.getValue(anchorNode)
            }.distinct().singleOrNull()?.let { grid to it }
        }

        // get the node, get the coord and apply the offset!
        val node2026 = nodes.getValue("2026")
        val coord2026 = grid.getValue(node2026) + offset
        "${coord2026.x},${coord2026.y}"
    }

    /**
     * Starting at a corner Node with Coord(0, 0)
     * Designate one edge as "east" and the other as "north"
     * Explore the Nodes and assign each one to a Coord
     * First get the known edges fully assigned
     * Then use flood fill to get the rest!
     */
    private fun buildGrid(corner: Node, east: Node, north: Node): Map<Node, Coord> {
        // First, corner plus the two connected edges
        val grid = mutableMapOf(corner to Coord(0, 0))
        grid.putAll(walkEdge(corner, east, Dir.E))
        grid.putAll(walkEdge(corner, north, Dir.N))
        val occupied = grid.values.toMutableSet()

        // Second, flood fill
        val queue = ArrayDeque(grid.keys)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val coord = grid.getValue(node)
            // for flood fill there's 2 potentially valid spots: one north and one east
            val openCoords = listOf(coord.move(Dir.N), coord.move(Dir.E)).filter { it !in occupied }
            val openNodes = node.edges.keys.filter { it !in grid }

            openNodes.forEach { next ->
                val placedNeighbors = next.edges.keys.mapNotNull { grid[it] }
                // If next has 2 or more neighbors with a known coordinate, we can assign it
                // it will be the only open coord where the placed neighbors are adjacent
                if (placedNeighbors.size >= 2) {
                    val nextCoord = openCoords.single { c -> placedNeighbors.all { it in c.neighbors() } }
                    grid[next] = nextCoord
                    occupied.add(nextCoord)
                    queue.add(next)
                }
            }
        }
        return grid
    }

    /**
     * Initial setup to build the grid: 
     * Starting from the corner's two neighbors
     * walk the edge in a single direction until hitting another corner
     * if we're on an edge, the Node's next neighbor also on the edge will be
     * one that hasn't been visited yet (prev) AND will be the one with 2 or 3 edges
     * the corner is the one with 2 edges, stop there
     */
    private fun walkEdge(origin: Node, firstStep: Node, dir: Dir): Map<Node, Coord> = buildMap {
        var prev = origin
        var curr = firstStep
        var coord = Coord(0, 0)

        while (true) {
            coord = coord.move(dir)
            put(curr, coord)
            if (curr.edges.size == 2) break
            val next = curr.edges.keys.single { it != prev && it.edges.size <= 3 }
            prev = curr
            curr = next
        }
    }

    private fun loader(): Map<String, Node> = buildMap {
        load().forEach { line ->
            val (name, neighbors) = line.split("-")
            val node = getOrPut(name) { Node(name) }
            neighbors.split(",").forEach { neighbor ->
                val nn = getOrPut(neighbor) { Node(neighbor) }
                node.addEdge(nn, 1)
                nn.addEdge(node, 1)
            }
        }
    }
}
