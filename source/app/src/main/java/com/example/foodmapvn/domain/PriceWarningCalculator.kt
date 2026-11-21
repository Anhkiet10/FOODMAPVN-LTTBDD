package com.example.foodmapvn.domain

/**
 * BR-07: cảnh báo giá khi giá trung vị người dùng trả tại quán vượt cận trên mặt bằng giá (P75) của món chính
 * quá [BusinessRules.priceWarningThreshold] (mặc định 20%). Dùng chung cho app (tính tự động) và Admin (hiển thị).
 */
class PriceWarningCalculator(private val rules: BusinessRules = BusinessRules()) {

    fun median(prices: List<Long>): Long? {
        if (prices.isEmpty()) return null
        val s = prices.sorted()
        val mid = s.size / 2
        return if (s.size % 2 == 1) s[mid] else (s[mid - 1] + s[mid]) / 2
    }

    /** Ngưỡng giá (đ) mà trung vị vượt qua thì cảnh báo; null nếu món chưa có mặt bằng giá. */
    fun limit(bandHigh: Long?): Long? = bandHigh?.takeIf { it > 0 }?.let { (it * (1 + rules.priceWarningThreshold)).toLong() }

    fun isWarning(prices: List<Long>, bandHigh: Long?): Boolean {
        val m = median(prices) ?: return false
        val l = limit(bandHigh) ?: return false
        return m > l
    }
}
