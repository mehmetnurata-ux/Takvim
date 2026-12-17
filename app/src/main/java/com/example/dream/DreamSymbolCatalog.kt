package com.example.dream

internal object DreamSymbolCatalog {
    val builtInSymbols: List<DreamSymbol> by lazy {
        val combined = buildList {
            addAll(DreamSymbolCatalogPart1.objectsAndNature)
            addAll(DreamSymbolCatalogPart2.animalsPeoplePlaces)
            addAll(DreamSymbolCatalogPart3.foodActionsColorsBody)
            addAll(DreamSymbolCatalogPart4.extendedSymbols)
            addAll(DreamSymbolCatalogPart5.additionalSymbols)
        }
        // Ensure unique IDs defensively
        val seen = HashSet<String>(combined.size)
        combined.filter { seen.add(it.id) }
    }
}
