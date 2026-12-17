package com.example

import com.example.ui.screens.CategoryDataStore
import com.example.ui.screens.CategoryItem
import com.example.ui.screens.ZikirDataStore
import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun analyzeAllCategoriesAndZikirs() {
        val homeZikirs = ZikirDataStore.getAllCardNumbers()
        println("=== ANA SAYFA ===")
        println("Ana Sayfa Kart Sayısı: ${homeZikirs.size}")

        println("\n=== KAYITLARIM KATEGORİLERİ ===")
        var totalCategories = 0
        var totalZikirs = 0

        fun printCategory(cat: CategoryItem, indent: String = "") {
            totalCategories++
            val zCount = cat.zikirs.size
            totalZikirs += zCount
            println("${indent}• [Kategori] ${cat.name} (id: ${cat.id}) -> $zCount zikir")
            for (sub in cat.subCategories) {
                printCategory(sub, "$indent   ")
            }
        }

        for (rootCat in CategoryDataStore.recordsCategories) {
            println("\n--- Ana Kök Kategori: ${rootCat.name} ---")
            printCategory(rootCat)
        }

        println("\n==========================================")
        println("Kayıtlarım Toplam Kategori Sayısı: $totalCategories")
        println("Kayıtlarım Toplam Zikir Sayısı: $totalZikirs")
        println("Genel Toplam (Ana Sayfa + Kayıtlarım):")
        println("Toplam Kategori: ${totalCategories + 1}")
        println("==========================================")
    }
}


















