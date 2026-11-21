package com.example.foodmapvn.data.repository

/**
 * Lý do báo cáo (UC-15). [code] khớp danh sách cho phép trong firestore.rules > isValidReport.
 * Nhãn hiển thị theo Figma "Báo cáo vi phạm".
 */
enum class ReportReason(val code: String, val label: String, val shortLabel: String) {
    FAKE("OTHER", "Đánh giá giả / spam", "Đánh giá giả"),
    CLOSED("NOT_EXIST", "Quán đã đóng cửa", "Quán đóng cửa"),
    WRONG_INFO("WRONG_PRICE", "Thông tin sai (giá, giờ mở, địa chỉ)", "Thông tin sai"),
    BAD_CONTENT("BAD_CONTENT", "Nội dung không phù hợp", "Không phù hợp"),
    ;

    companion object {
        fun fromCode(code: String?): ReportReason = entries.firstOrNull { it.code == code } ?: FAKE
    }
}

/** Gửi báo cáo vi phạm cho Admin xử lý (reports/{id}). */
interface ReportRepository {
    /** @param targetType "REVIEW" hoặc "PLACE". */
    suspend fun report(targetType: String, targetId: String, reason: ReportReason, note: String): Result<Unit>
}