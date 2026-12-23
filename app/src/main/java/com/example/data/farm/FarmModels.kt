package com.example.data.farm

data class CropDef(
    val id: String,
    val label: String,
    val wordEn: String,
    val meaningVi: String,
    val seedCost: Int,
    val sellValue: Int,
    val growSeconds: Int,
    val exampleEn: String,
    val exampleVi: String
)

data class AnimalDef(
    val id: String,
    val label: String,
    val wordEn: String,
    val meaningVi: String,
    val unlockCost: Int,
    val productId: String,
    val productNameVi: String,
    val productWordEn: String,
    val sellValue: Int,
    val readySeconds: Int,
    val exampleEn: String,
    val exampleVi: String
)

data class RecipeDef(
    val id: String,
    val label: String,
    val wordEn: String,
    val meaningVi: String,
    val ingredients: Map<String, Int>,
    val sellValue: Int,
    val exampleEn: String,
    val exampleVi: String
)

data class NpcDef(
    val id: String,
    val name: String,
    val role: String,
    val greetingEn: String
)

data class FarmPlot(
    val id: Int,
    val unlocked: Boolean,
    val cropId: String,
    val plantedAt: Long
)

data class FarmAnimal(
    val id: String,
    val unlocked: Boolean,
    val fedAt: Long
)

data class HarvestVocabToast(
    val word: String,
    val partOfSpeech: String,
    val meaningVi: String,
    val exampleEn: String,
    val exampleVi: String,
    val detail: String,
    val saved: Boolean = false
)

object FarmCatalog {
    val crops = listOf(
        CropDef("wheat", "Lúa mì", "wheat", "lúa mì / hạt ngũ cốc", 10, 22, 6,
            "Farmers harvest golden wheat in the morning.", "Nông dân thu hoạch lúa mì vàng vào buổi sáng."),
        CropDef("corn", "Ngô", "corn", "ngô / bắp", 15, 32, 8,
            "Sweet corn grows tall under the warm sun.", "Ngô ngọt mọc cao dưới ánh nắng ấm áp."),
        CropDef("pumpkin", "Bí ngô", "pumpkin", "bí ngô", 25, 50, 10,
            "We picked a giant pumpkin from the patch.", "Chúng tôi hái một quả bí ngô khổng lồ từ luống."),
        CropDef("chili", "Ớt", "chili", "ớt cay", 20, 42, 7,
            "Fresh red chili adds flavor to the pizza.", "Ớt đỏ tươi làm tăng hương vị cho bánh pizza."),
        CropDef("fruit", "Trái cây", "orchard", "vườn cây ăn quả", 30, 60, 12,
            "The sunny orchard is full of ripe apples.", "Vườn cây đầy nắng trĩu quả táo chín.")
    )

    val animals = listOf(
        AnimalDef("hen", "Gà mái", "hen", "gà mái", 0, "egg", "Trứng", "egg", 24, 7,
            "The brown hen laid two fresh eggs today.", "Cô gà mái nâu hôm nay đẻ được hai quả trứng tươi."),
        AnimalDef("duck", "Vịt", "duck", "con vịt", 90, "egg", "Trứng vịt", "duck", 30, 8,
            "A happy duck swims in the cool pond.", "Chú vịt vui vẻ bơi trong ao mát."),
        AnimalDef("pig", "Heo", "pig", "con heo", 140, "pork", "Thịt heo", "barn", 55, 10,
            "The pink pig rests inside the wooden barn.", "Chú heo hồng nghỉ ngơi trong chuồng gỗ."),
        AnimalDef("buffalo", "Trâu", "buffalo", "con trâu", 200, "milk", "Sữa tươi", "dairy", 70, 11,
            "Fresh dairy milk makes creamy cheese.", "Sữa tươi làm ra phô mai béo ngậy."),
        AnimalDef("sheep", "Cừu", "sheep", "con cừu", 240, "wool", "Len cừu", "wool", 80, 12,
            "Soft wool keeps us warm in winter.", "Len mềm giữ ấm cho chúng ta vào mùa đông.")
    )

    val recipes = listOf(
        RecipeDef("bread", "Bánh mì", "bakery", "tiệm bánh / đồ nướng",
            mapOf("wheat" to 2), 68,
            "Warm bread smells wonderful in the bakery.", "Bánh mì nóng thơm lừng trong tiệm bánh."),
        RecipeDef("pizza", "Pizza cay", "dough", "bột nhào",
            mapOf("wheat" to 1, "corn" to 1, "chili" to 1), 135,
            "He rolled the dough to make a spicy pizza.", "Anh ấy cán bột để làm chiếc bánh pizza cay."),
        RecipeDef("hamburger", "Hamburger", "ingredient", "nguyên liệu",
            mapOf("bread" to 1, "pork" to 1), 175,
            "A tasty hamburger needs fresh ingredients.", "Chiếc hamburger ngon cần nguyên liệu tươi.")
    )

    val npcs = listOf(
        NpcDef("tom", "Baker Tom", "Town Baker",
            "Welcome to the bakery! Do you have wheat or corn to bake warm bread today?"),
        NpcDef("may", "Farmer May", "Seed & Crop Expert",
            "Good morning! The sunshine is perfect for planting golden wheat and sweet pumpkins."),
        NpcDef("leo", "Chef Leo", "Farm Kitchen Chef",
            "Hello friend! Fresh chili and bread make the best homemade pizza on the farm.")
    )

    val itemLabelsVi: Map<String, String> = mapOf(
        "wheat" to "Lúa mì",
        "corn" to "Ngô",
        "pumpkin" to "Bí ngô",
        "chili" to "Ớt",
        "fruit" to "Trái cây",
        "egg" to "Trứng",
        "milk" to "Sữa",
        "pork" to "Thịt",
        "wool" to "Len",
        "bread" to "Bánh mì",
        "pizza" to "Pizza",
        "hamburger" to "Hamburger",
        "feed" to "Thức ăn"
    )

    fun cropById(id: String) = crops.firstOrNull { it.id == id }
    fun animalById(id: String) = animals.firstOrNull { it.id == id }
}
