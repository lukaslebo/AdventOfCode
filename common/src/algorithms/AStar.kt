package algorithms

import java.util.PriorityQueue

data class Node<T>(
    val parent: Node<T>?,
    val value: T,
    val cost: Int,
    val heuristic: Int,
) {
    fun path(): List<T> = (parent?.path() ?: emptyList()) + value
}

fun <T> aStar(
    from: T,
    goal: (T) -> Boolean,
    neighboursWithCost: T.() -> Collection<Pair<T, Int>>,
    heuristic: (T) -> Int = { 0 },
): Node<T>? {
    val minCostByNode = mutableMapOf<T, Int>()
    val queue = PriorityQueue(compareBy<Node<T>> { it.cost + it.heuristic })

    minCostByNode[from] = 0
    queue += Node(null, from, 0, heuristic(from))

    while (queue.isNotEmpty()) {
        val current = queue.poll()

        val bestKnownCost = minCostByNode[current.value]
        if (bestKnownCost != null && current.cost > bestKnownCost) continue

        if (goal(current.value)) return current

        for ((next, stepCost) in current.value.neighboursWithCost()) {
            val cost = current.cost + stepCost
            val minCost = minCostByNode[next]

            if (minCost == null || cost < minCost) {
                minCostByNode[next] = cost
                queue += Node(current, next, cost, heuristic(next))
            }
        }
    }
    return null
}

fun <T> allBestPaths(
    from: T,
    goal: (T) -> Boolean,
    neighboursWithCost: T.() -> Collection<Pair<T, Int>>,
    heuristic: (T) -> Int = { 0 },
): List<Node<T>> {
    val results = mutableListOf<Node<T>>()
    val queue = PriorityQueue(compareBy<Node<T>> { it.cost + it.heuristic })
    queue += Node(null, from, 0, heuristic(from))
    val costByKey = mutableMapOf<T, Int>()

    while (queue.isNotEmpty()) {
        val current = queue.poll()
        val costForPos = costByKey.getOrPut(current.value) { current.cost }
        if (current.cost > costForPos) continue

        if (results.isNotEmpty() && current.cost > results.first().cost) {
            break
        }

        if (goal(current.value)) {
            results += current
            continue
        }

        for ((next, cost) in current.value.neighboursWithCost()) {
            queue += Node(current, next, current.cost + cost, heuristic(next))
        }
    }
    return results
}
