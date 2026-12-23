package de.topfsecret.app.data

import de.topfsecret.app.data.local.IngredientEntity
import de.topfsecret.app.data.local.RecipeEntity
import de.topfsecret.app.data.local.recipeImportKey
import de.topfsecret.app.data.local.withoutBakingNutrition
import de.topfsecret.app.data.local.withoutNutrition
import org.junit.Assert.*
import org.junit.Test

class BakingRecipeTest {
    @Test fun bakeryAmountsAreNotConvertedOrRounded() {
        val examples = listOf(
            "250 g Mehl" to BakingIngredientLine.Parts("250 g", "Mehl"),
            "½ TL Salz" to BakingIngredientLine.Parts("½ TL", "Salz"),
            "1,5 EL Milch" to BakingIngredientLine.Parts("1,5 EL", "Milch"),
            "2 Pck. Vanillezucker" to BakingIngredientLine.Parts("2 Pck.", "Vanillezucker"),
            "etwa 50 g Puderzucker" to BakingIngredientLine.Parts("etwa 50 g", "Puderzucker"),
            "100–150 g Schokolade" to BakingIngredientLine.Parts("100–150 g", "Schokolade"),
            "1 1/2 TL Backpulver" to BakingIngredientLine.Parts("1 1/2 TL", "Backpulver"),
            "2 Eier" to BakingIngredientLine.Parts("2", "Eier"),
            "1/2 Päckchen Hefe" to BakingIngredientLine.Parts("1/2 Päckchen", "Hefe"),
            "250g Mehl" to BakingIngredientLine.Parts("250g", "Mehl"),
            "Mehl zum Ausrollen" to BakingIngredientLine.Parts("", "Mehl zum Ausrollen")
        )
        examples.forEach { (line, expected) ->
            assertEquals(line, expected, BakingIngredientLine.parse(line))
        }
    }

    @Test fun repeatedIngredientsAndOriginalYieldArePreserved() {
        val lines = listOf("250 g Mehl", "50 g Zucker", "20 g Zucker")
        val parsed = lines.map(BakingIngredientLine::parse)
        assertEquals(3, parsed.size)
        assertEquals(listOf("Mehl", "Zucker", "Zucker"), parsed.map { it.name })
        assertEquals(listOf("250 g", "50 g", "20 g"), parsed.map { it.amount })
        val recipe = RecipeEntity(title = "Testgebäck", isBaking = true, bakingYield = "70–80 Stück")
        assertEquals("70–80 Stück", recipe.withoutBakingNutrition().bakingYield)
    }

    @Test fun cookingIsDefaultAndBakingClearsOnlyNutrition() {
        val cooking = RecipeEntity(title = "Testgericht", caloriesPerServing = 123.0, proteinPerServing = 4.0)
        assertFalse(cooking.isBaking)
        assertEquals(cooking, cooking.withoutBakingNutrition())
        val baked = cooking.copy(isBaking = true, bakingYield = "1 Blech", sugarsPerServing = 12.0).withoutBakingNutrition()
        assertTrue(baked.isBaking)
        assertEquals("1 Blech", baked.bakingYield)
        assertNull(baked.caloriesPerServing)
        assertNull(baked.proteinPerServing)
        assertNull(baked.sugarsPerServing)
        val ingredient = IngredientEntity(recipeId = 1, position = 0, name = "Mehl", amount = "250 g",
            barcode = "ABC", caloriesPer100 = 350.0, note = "sieben", sugarsPer100 = 3.0).withoutNutrition()
        assertEquals("250 g", ingredient.amount)
        assertEquals("Mehl", ingredient.name)
        assertEquals("sieben", ingredient.note)
        assertNull(ingredient.barcode)
        assertNull(ingredient.caloriesPer100)
        assertNull(ingredient.sugarsPer100)
    }

    @Test fun sameSourceAndTitleCanExistOncePerRecipeType() {
        val cook = recipeImportKey("Testrezept", "https://example.invalid/fixture", false)
        val bake = recipeImportKey("testrezept", "https://example.invalid/fixture", true)
        assertNotEquals(cook, bake)
        assertEquals(bake, recipeImportKey("TESTREZEPT", "https://example.invalid/fixture", true))
    }
}
