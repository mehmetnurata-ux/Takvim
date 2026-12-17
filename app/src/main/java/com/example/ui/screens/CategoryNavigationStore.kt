package com.example.ui.screens

/**
 * Stores and preserves navigation, scroll and page positions across
 * categories, subcategories, and salavat/zikir cards.
 */
object CategoryNavigationStore {
    // categoryId -> (firstVisibleItemIndex, firstVisibleItemScrollOffset)
    private val scrollPositions = mutableMapOf<String, Pair<Int, Int>>()

    // categoryId -> currentPage in VerticalPager
    private val pagerPages = mutableMapOf<String, Int>()

    // categoryId -> lastClickedZikirId
    private val lastSelectedZikirIds = mutableMapOf<String, String>()

    // categoryId -> (subcategories list firstVisibleItemIndex, scrollOffset)
    private val subCategoryListPositions = mutableMapOf<String, Pair<Int, Int>>()

    // categoryId -> selectedSubCategoryId
    private val selectedSubCategoryIds = mutableMapOf<String, String>()

    fun saveSelectedSubCategory(categoryId: String, subCategoryId: String?) {
        if (subCategoryId == null) {
            selectedSubCategoryIds.remove(categoryId)
        } else {
            selectedSubCategoryIds[categoryId] = subCategoryId
        }
    }

    fun getSelectedSubCategoryId(categoryId: String): String? {
        return selectedSubCategoryIds[categoryId]
    }

    fun clearSelectedSubCategory(categoryId: String) {
        selectedSubCategoryIds.remove(categoryId)
    }

    fun clearAllSelectedSubCategories() {
        selectedSubCategoryIds.clear()
    }

    fun saveScrollPosition(categoryId: String, index: Int, offset: Int) {
        scrollPositions[categoryId] = Pair(index, offset)
    }

    fun getScrollIndex(categoryId: String): Int {
        return scrollPositions[categoryId]?.first ?: 0
    }

    fun getScrollOffset(categoryId: String): Int {
        return scrollPositions[categoryId]?.second ?: 0
    }

    fun savePagerPage(categoryId: String, page: Int) {
        pagerPages[categoryId] = page
    }

    fun getPagerPage(categoryId: String, maxCount: Int = Int.MAX_VALUE): Int {
        val p = pagerPages[categoryId] ?: 0
        return if (maxCount > 0) p.coerceIn(0, (maxCount - 1).coerceAtLeast(0)) else 0
    }

    fun saveLastSelectedZikir(categoryId: String, zikirId: String, index: Int) {
        lastSelectedZikirIds[categoryId] = zikirId
        pagerPages[categoryId] = index
        scrollPositions[categoryId] = Pair(index, 0)
    }

    fun getLastSelectedZikirId(categoryId: String): String? {
        return lastSelectedZikirIds[categoryId]
    }

    fun clearLastSelectedZikir(categoryId: String) {
        lastSelectedZikirIds.remove(categoryId)
    }

    fun saveSubCategoryListPosition(categoryId: String, index: Int, offset: Int) {
        subCategoryListPositions[categoryId] = Pair(index, offset)
    }

    fun getSubCategoryListIndex(categoryId: String): Int {
        return subCategoryListPositions[categoryId]?.first ?: 0
    }

    fun getSubCategoryListOffset(categoryId: String): Int {
        return subCategoryListPositions[categoryId]?.second ?: 0
    }
}

/**
 * Stores and preserves navigation, scroll and page positions for unified search results.
 */
object SearchNavigationStore {
    private var lastQuery: String = ""
    private var scrollIndex: Int = 0
    private var scrollOffset: Int = 0
    private var pagerPage: Int = 0

    fun onQueryChanged(query: String) {
        val trimmed = query.trim()
        if (trimmed != lastQuery) {
            lastQuery = trimmed
            scrollIndex = 0
            scrollOffset = 0
            pagerPage = 0
        }
    }

    fun saveScrollPosition(query: String, index: Int, offset: Int) {
        lastQuery = query.trim()
        scrollIndex = index
        scrollOffset = offset
    }

    fun savePagerPage(query: String, page: Int) {
        lastQuery = query.trim()
        pagerPage = page
    }

    fun saveClickedIndex(query: String, index: Int) {
        lastQuery = query.trim()
        scrollIndex = index
        scrollOffset = 0
        pagerPage = index
    }

    fun getScrollIndex(query: String): Int {
        return if (query.trim() == lastQuery) scrollIndex else 0
    }

    fun getScrollOffset(query: String): Int {
        return if (query.trim() == lastQuery) scrollOffset else 0
    }

    fun getPagerPage(query: String, maxCount: Int = Int.MAX_VALUE): Int {
        if (query.trim() != lastQuery) return 0
        return if (maxCount > 0) pagerPage.coerceIn(0, (maxCount - 1).coerceAtLeast(0)) else 0
    }

    fun clear() {
        lastQuery = ""
        scrollIndex = 0
        scrollOffset = 0
        pagerPage = 0
    }
}
