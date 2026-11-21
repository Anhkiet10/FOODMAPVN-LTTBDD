package com.example.foodmapvn.domain

/** Bỏ chữ "Mẫu" khỏi tên quán của dữ liệu demo cũ (khớp tools/build_seed.py > DEMO_RENAMES). */
object SampleNames {
    private val DEMO = mapOf(
        "Bún bò Mẫu A" to "Bún bò Huế Dì Hai",
        "Bún bò Mẫu B" to "Bún bò Huế Cô Tư",
        "Nhà hàng Mẫu C" to "Nhà hàng Cố Đô Xưa",
        "Chè Mẫu D" to "Chè Huế Cô Ba",
        "Cơm hến Mẫu E" to "Cơm hến Bà Sáu",
        "Bánh canh Mẫu F" to "Bánh canh Nam Phổ Dì Mười",
        "Bánh khoái Mẫu G" to "Bánh khoái Chú Lộc",
        "Bánh bèo Mẫu H" to "Bánh bèo Cô Hạnh",
    )

    fun hasSample(name: String?): Boolean = name != null && "Mẫu" in name

    private val ADDRESS_PREFIXES = listOf("Quán tưởng tượng để demo – ", "Dữ liệu mẫu – ")
    fun hasSampleAddress(address: String?): Boolean = address != null && ADDRESS_PREFIXES.any { address.startsWith(it) }

    /** "Quán tưởng tượng để demo – gần chợ, Huế" -> "Gần chợ, Huế". */
    fun cleanAddress(address: String): String {
        var s = address
        ADDRESS_PREFIXES.forEach { if (s.startsWith(it)) s = s.removePrefix(it) }
        return s.trim().replaceFirstChar { it.uppercase() }
    }

    fun clean(name: String): String {
        var s = name.replace("(Mẫu)", "").replace(Regex("\\s+"), " ").trim()
        DEMO.forEach { (old, new) -> s = s.replace(old, new) }
        return s
    }
}
