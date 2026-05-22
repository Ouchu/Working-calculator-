package com.example.model

data class ProductionRow(
    val labor: Int,
    val totalProduct: Double,
    val averageProduct: Double,
    val marginalProduct: Double,
    val stage: String // Stage 1, Stage 2, Stage 3
)

object EconomicsCalculator {

    // Default classic textbook data for production analysis
    val CLASSIC_DATA = listOf(
        Pair(0, 0.0),
        Pair(1, 10.0),
        Pair(2, 22.0),
        Pair(3, 36.0),
        Pair(4, 48.0),
        Pair(5, 58.0),
        Pair(6, 66.0),
        Pair(7, 72.0),
        Pair(8, 74.0),
        Pair(9, 74.0),
        Pair(10, 70.0)
    )

    /**
     * Given a raw list of (Labor, TotalProduct) inputs, calculates AP, MP and assigns
     * their production stage according to the Law of Variable Proportions.
     */
    fun calculateProduction(rawInputs: List<Pair<Int, Double>>): List<ProductionRow> {
        if (rawInputs.isEmpty()) return emptyList()

        // Sort inputs by Labor units ascending
        val sortedInputs = rawInputs.sortedBy { it.first }

        // Calculate basic AP and MP
        val intermediateRows = mutableListOf<ProductionIntermediate>()
        for (i in sortedInputs.indices) {
            val (l, tp) = sortedInputs[i]
            val ap = if (l > 0) tp / l else 0.0
            
            val mp = if (i > 0) {
                val dl = l - sortedInputs[i - 1].first
                if (dl > 0) {
                    (tp - sortedInputs[i - 1].second) / dl
                } else {
                    0.0
                }
            } else {
                if (l > 0) tp / l else 0.0
            }
            intermediateRows.add(ProductionIntermediate(l, tp, ap, mp))
        }

        // Find critical points for Stage Boundaries
        // Stage 1 Ends: Where Average Product (AP) is maximized (usually AP equals MP or AP starts descending)
        var maxApValue = -1.0
        var maxApLabor = 0
        for (row in intermediateRows) {
            // Find peak AP
            if (row.averageProduct > maxApValue) {
                maxApValue = row.averageProduct
                maxApLabor = row.labor
            } else if (row.averageProduct == maxApValue && maxApValue > 0.0) {
                // If there's a plateau, the end of the plateau is standard transition
                maxApLabor = row.labor
            }
        }

        // Stage 2 Ends: Where Total Product (TP) is maximized (or MP becomes <= 0)
        var maxTpValue = -1.0
        var maxTpLabor = 0
        for (row in intermediateRows) {
            if (row.totalProduct >= maxTpValue) {
                maxTpValue = row.totalProduct
                maxTpLabor = row.labor
            }
        }

        // Generate final ProductionRow with Stage classification
        return intermediateRows.map { row ->
            val stage = when {
                row.labor == 0 -> "Stage 1" // Start is always Stage 1
                row.labor <= maxApLabor -> "Stage 1" // AP is rising or at peak
                row.marginalProduct < 0.0 || row.labor > maxTpLabor -> "Stage 3" // MP is negative or TP is decreasing
                else -> "Stage 2" // Diminishing returns between peak AP and peak TP
            }
            ProductionRow(
                labor = row.labor,
                totalProduct = row.totalProduct,
                averageProduct = row.averageProduct,
                marginalProduct = row.marginalProduct,
                stage = stage
            )
        }
    }

    private data class ProductionIntermediate(
        val labor: Int,
        val totalProduct: Double,
        val averageProduct: Double,
        val marginalProduct: Double
    )
}
