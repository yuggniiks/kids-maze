package com.yug.kidsmaze

enum class Level(
    val title: String,
    val ages: String,
    val cols: Int,
    val rows: Int,
    val color: Int,
) {
    TINY("Tiny", "Age 4", 6, 4, 0xFF4CD964.toInt()),
    EASY("Easy", "Ages 5-6", 10, 6, 0xFF3FA9F5.toInt()),
    MEDIUM("Medium", "Ages 6-7", 14, 8, 0xFFB06CFF.toInt()),
    HARD("Hard", "Ages 8-9", 20, 12, 0xFFFF9F1C.toInt()),
    EXPERT("Expert", "Ages 10+", 28, 17, 0xFFFF4D6D.toInt()),
}
