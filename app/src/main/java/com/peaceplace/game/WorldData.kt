package com.peaceplace.game

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class GrowthStage(
    val title: String,
    val minXp: Int,
    val heightScale: Float,
    val hasScarf: Boolean,
    val hasHat: Boolean,
    val hasAura: Boolean
) {
    SPROUT("Little Sprout", 0, 0.90f, false, false, false),
    WANDERER("Curious Wanderer", 40, 1.00f, true, false, false),
    EXPLORER("Bright Youth", 100, 1.12f, true, true, false),
    SAGE("Peaceful Master", 180, 1.24f, true, true, true);

    companion object {
        fun forXp(xp: Int): GrowthStage {
            return entries.lastOrNull { xp >= it.minXp } ?: SPROUT
        }
    }
}

enum class HouseId {
    OUTSIDE,
    GRANDMA_COTTAGE,
    TEA_BAKERY,
    WINDMILL_LIBRARY,
    MUSIC_HALL
}

enum class VehicleType {
    BICYCLE,
    MOTORBIKE,
    COOL_CAR
}

data class VillageHouse(
    val id: HouseId,
    val name: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val roofColor: Color,
    val wallColor: Color,
    val doorX: Float,
    val doorY: Float
)

data class NpcCharacter(
    val id: String,
    val name: String,
    val role: String,
    val zone: HouseId,
    val x: Float,
    val y: Float,
    val shirtColor: Color,
    val hairColor: Color,
    val hasHat: Boolean,
    val lessonTitle: String,
    val dialogueLines: List<String>,
    val xpReward: Int
)

data class VillageTree(
    val x: Float,
    val y: Float,
    val radius: Float,
    val isSakura: Boolean
)

data class MovingVehicle(
    val type: VehicleType,
    var x: Float,
    val y: Float,
    val speed: Float, // positive = right, negative = left
    val bodyColor: Color
)

data class BreezePetal(
    var x: Float,
    var y: Float,
    val speedX: Float,
    val speedY: Float,
    val size: Float,
    val phase: Float,
    val color: Color
)

object WorldRepo {
    const val WORLD_W = 3200f
    const val WORLD_H = 2200f

    const val ROOM_W = 920f
    const val ROOM_H = 620f
    const val ROOM_DOOR_X = 460f
    const val ROOM_DOOR_Y = 555f

    const val ROAD_Y_TOP = 1040f
    const val ROAD_Y_BOTTOM = 1185f
    const val RIVER_X_LEFT = 2220f
    const val RIVER_X_RIGHT = 2360f

    val houses = listOf(
        VillageHouse(
            id = HouseId.GRANDMA_COTTAGE,
            name = "Grandma's Cottage",
            x = 640f, y = 760f, width = 220f, height = 170f,
            roofColor = Color(0xFFFB7185), wallColor = Color(0xFFFFF7ED),
            doorX = 640f, doorY = 865f
        ),
        VillageHouse(
            id = HouseId.TEA_BAKERY,
            name = "Sky Tea & Bakery",
            x = 1160f, y = 760f, width = 230f, height = 175f,
            roofColor = Color(0xFF38BDF8), wallColor = Color(0xFFFFFBEB),
            doorX = 1160f, doorY = 868f
        ),
        VillageHouse(
            id = HouseId.WINDMILL_LIBRARY,
            name = "Windmill Library",
            x = 1100f, y = 1480f, width = 220f, height = 180f,
            roofColor = Color(0xFFA78BFA), wallColor = Color(0xFFFEFCE8),
            doorX = 1100f, doorY = 1588f
        ),
        VillageHouse(
            id = HouseId.MUSIC_HALL,
            name = "River Music Hall",
            x = 1860f, y = 760f, width = 230f, height = 175f,
            roofColor = Color(0xFFFBBF24), wallColor = Color(0xFFFDF2F8),
            doorX = 1860f, doorY = 868f
        )
    )

    val trees = listOf(
        VillageTree(320f, 520f, 65f, true),
        VillageTree(460f, 440f, 75f, false),
        VillageTree(880f, 520f, 68f, true),
        VillageTree(1410f, 420f, 72f, false),
        VillageTree(1740f, 450f, 70f, true),
        VillageTree(2050f, 420f, 66f, false),
        VillageTree(360f, 1460f, 72f, false),
        VillageTree(580f, 1680f, 76f, true),
        VillageTree(860f, 1780f, 68f, false),
        VillageTree(1780f, 1520f, 74f, true),
        VillageTree(2020f, 1720f, 68f, false),
        // Blossom Hilltop Grove (East of river)
        VillageTree(2550f, 340f, 78f, true),
        VillageTree(2860f, 360f, 82f, true),
        VillageTree(2960f, 620f, 72f, true),
        VillageTree(2580f, 820f, 68f, false),
        VillageTree(2580f, 1420f, 76f, true),
        VillageTree(2920f, 1460f, 80f, true),
        VillageTree(2740f, 1820f, 74f, false)
    )

    val npcs = listOf(
        // Outdoor side characters
        NpcCharacter(
            id = "farmer_bento",
            name = "Uncle Bento",
            role = "Meadow Gardener",
            zone = HouseId.OUTSIDE,
            x = 450f, y = 1320f,
            shirtColor = Color(0xFF34D399), hairColor = Color(0xFF475569), hasHat = true,
            lessonTitle = "Patience of Seeds",
            dialogueLines = listOf(
                "Good day, little friend! Feel that heavenly breeze?",
                "A tiny seed never rushes to become a big tree. It drinks sunlight one day at a time.",
                "Remember: growing gently is the strongest way to grow!"
            ),
            xpReward = 25
        ),
        NpcCharacter(
            id = "biker_riku",
            name = "Riku",
            role = "Village Rider",
            zone = HouseId.OUTSIDE,
            x = 920f, y = 1235f,
            shirtColor = Color(0xFFFB7185), hairColor = Color(0xFF1E293B), hasHat = false,
            lessonTitle = "Joy of the Journey",
            dialogueLines = listOf(
                "Hey hey! Watching the bicycles, motorbikes, and cars zoom by?",
                "Tap the blue Bike button anytime if you want to cruise the village roads faster!",
                "Even when going fast, never forget to smile at the people along the road."
            ),
            xpReward = 25
        ),
        NpcCharacter(
            id = "painter_yuna",
            name = "Yuna",
            role = "Riverside Painter",
            zone = HouseId.OUTSIDE,
            x = 2120f, y = 960f,
            shirtColor = Color(0xFFF472B6), hairColor = Color(0xFF78350F), hasHat = true,
            lessonTitle = "Colors of Calm",
            dialogueLines = listOf(
                "Look how the sky dances on top of Emerald River...",
                "When your mind feels noisy, pause and notice three pretty colors around you.",
                "Cross the wooden bridge ahead to see the Blossom Shrine!"
            ),
            xpReward = 30
        ),
        NpcCharacter(
            id = "monk_kael",
            name = "Elder Kael",
            role = "Blossom Shrine Keeper",
            zone = HouseId.OUTSIDE,
            x = 2740f, y = 560f,
            shirtColor = Color(0xFFFBBF24), hairColor = Color(0xFFF1F5F9), hasHat = false,
            lessonTitle = "Heart Like Heaven",
            dialogueLines = listOf(
                "Welcome to Blossom Hill, young traveler. You walked so far!",
                "Heaven is not only a place far away—it lives inside a kind and peaceful heart.",
                "Carry this calm breeze with you everywhere you go."
            ),
            xpReward = 40
        ),
        NpcCharacter(
            id = "stargazer_leo",
            name = "Leo",
            role = "Cloud Watcher",
            zone = HouseId.OUTSIDE,
            x = 2760f, y = 1560f,
            shirtColor = Color(0xFF60A5FA), hairColor = Color(0xFF312E81), hasHat = false,
            lessonTitle = "Dream Big",
            dialogueLines = listOf(
                "Have you noticed the clouds never argue over who gets the sky?",
                "There is enough room in this world for everyone's dreams to shine!",
                "Keep exploring every house in the village!"
            ),
            xpReward = 30
        ),

        // Indoor side characters (inside houses!)
        NpcCharacter(
            id = "grandma_hana",
            name = "Grandma Hana",
            role = "Storyteller",
            zone = HouseId.GRANDMA_COTTAGE,
            x = 460f, y = 260f,
            shirtColor = Color(0xFFFB7185), hairColor = Color(0xFFE2E8F0), hasHat = false,
            lessonTitle = "Warmth of Home",
            dialogueLines = listOf(
                "Oh, come inside dear! Sit by the warm rug and rest your feet.",
                "A kind word can warm someone's heart better than the hottest soup.",
                "Always come back to visit whenever you want peace!"
            ),
            xpReward = 30
        ),
        NpcCharacter(
            id = "chef_kenji",
            name = "Chef Kenji",
            role = "Tea & Sweet Maker",
            zone = HouseId.TEA_BAKERY,
            x = 340f, y = 250f,
            shirtColor = Color(0xFF38BDF8), hairColor = Color(0xFF1E293B), hasHat = true,
            lessonTitle = "Sharing Brings Sweetness",
            dialogueLines = listOf(
                "Welcome to Sky Tea & Bakery! Fresh honey melon bread just came out!",
                "Good food tastes twice as sweet when you share a bite with a friend.",
                "Here is a cup of blossom tea for your journey!"
            ),
            xpReward = 25
        ),
        NpcCharacter(
            id = "baker_mei",
            name = "Mei",
            role = "Pastry Helper",
            zone = HouseId.TEA_BAKERY,
            x = 610f, y = 320f,
            shirtColor = Color(0xFFF9A8D4), hairColor = Color(0xFF451A03), hasHat = false,
            lessonTitle = "Little Efforts Matter",
            dialogueLines = listOf(
                "One tiny pinch of sugar, one gentle stir—small daily care makes magic!",
                "Don't underestimate the little good things you do every day!"
            ),
            xpReward = 20
        ),
        NpcCharacter(
            id = "scholar_aria",
            name = "Scholar Aria",
            role = "Book Keeper",
            zone = HouseId.WINDMILL_LIBRARY,
            x = 460f, y = 250f,
            shirtColor = Color(0xFFA78BFA), hairColor = Color(0xFF3B0764), hasHat = false,
            lessonTitle = "Curiosity is Wings",
            dialogueLines = listOf(
                "Shh—welcome to the Windmill Library! Listen to the windmill turning outside.",
                "Every question you ask gives your mind a brand-new pair of wings.",
                "Never stop learning—that is how you truly grow up!"
            ),
            xpReward = 35
        ),
        NpcCharacter(
            id = "flutist_sora",
            name = "Sora",
            role = "Village Musician",
            zone = HouseId.MUSIC_HALL,
            x = 460f, y = 260f,
            shirtColor = Color(0xFFFBBF24), hairColor = Color(0xFF0F172A), hasHat = false,
            lessonTitle = "Harmony in Listening",
            dialogueLines = listOf(
                "Hear that melody floating through the open windows?",
                "Music happens when notes listen to each other—just like good friends do.",
                "Take a deep breath and let your heart dance!"
            ),
            xpReward = 30
        )
    )
}

class PeacePrefs(context: Context) {
    private val prefs = context.getSharedPreferences("peaceplace_save", Context.MODE_PRIVATE)

    fun getXp(): Int = prefs.getInt("xp", 0)
    fun setXp(xp: Int) = prefs.edit().putInt("xp", xp).apply()

    fun getTalkedIds(): Set<String> = prefs.getStringSet("talked", emptySet())?.toSet() ?: emptySet()
    fun markTalked(id: String) {
        val next = getTalkedIds().toMutableSet()
        next.add(id)
        prefs.edit().putStringSet("talked", next).apply()
    }

    fun isMuted(): Boolean = prefs.getBoolean("muted", false)
    fun setMuted(muted: Boolean) = prefs.edit().putBoolean("muted", muted).apply()
}
