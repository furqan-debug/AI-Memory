package com.axiora.app.core.engine

import com.axiora.app.core.skills.SkillExecutor
import com.axiora.app.core.skills.SkillResult
import com.axiora.app.domain.models.ExecutionGraph
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskGraphPlanner @Inject constructor(
    private val skillExecutor: SkillExecutor
) {

    suspend fun executeGraph(graph: ExecutionGraph): List<SkillResult> {
        val results = mutableMapOf<String, SkillResult>()
        val nodes = graph.nodes.associateBy { it.nodeId }
        val executedNodes = mutableSetOf<String>()

        coroutineScope {
            // Very simple DAG traversal using Coroutines
            // We iteratively find nodes whose dependencies are met and launch them.
            // In a real robust system, we would build a full deferred graph.
            
            var progressMade = true
            while (progressMade && executedNodes.size < nodes.size) {
                progressMade = false
                
                val readyNodes = nodes.values.filter { node ->
                    !executedNodes.contains(node.nodeId) &&
                    node.dependsOn.all { executedNodes.contains(it) && results[it]?.success == true }
                }
                
                if (readyNodes.isNotEmpty()) {
                    progressMade = true
                    
                    // Execute ready nodes in parallel
                    val deferredResults = readyNodes.map { node ->
                        async {
                            val result = skillExecutor.executeNode(node)
                            node.nodeId to result
                        }
                    }
                    
                    val completed = deferredResults.awaitAll()
                    
                    for ((nodeId, result) in completed) {
                        results[nodeId] = result
                        executedNodes.add(nodeId)
                        // If a node failed, we stop executing further paths depending on it.
                        // The loop will naturally ignore nodes with failed dependencies.
                    }
                }
            }
        }
        
        return results.values.toList()
    }
}
