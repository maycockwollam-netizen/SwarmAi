package com.swarmai.app.assistant

/**
 * Logic bám cạnh (snap-to-edge) thuần túy cho bong bóng nổi — tách riêng
 * để dễ kiểm thử đơn vị và tái sử dụng giữa service và UI giả lập.
 */
object EdgeSnapper {

    /**
     * Vị trí X sau khi thả bong bóng: bám về mép gần nhất.
     * @param x vị trí hiện tại (px, so với 0 = mép trái)
     * @param screenWidth chiều rộng màn hình (px)
     * @param contentWidth chiều rộng bong bóng (px)
     * @param margin lề tối thiểu (px)
     */
    fun snapX(x: Float, screenWidth: Int, contentWidth: Int, margin: Int): Int {
        val maxX = maxOf(0, screenWidth - contentWidth)
        val rightSnap = screenWidth - contentWidth - margin
        val target = if (x + contentWidth / 2f <= screenWidth / 2f) margin else rightSnap
        return target.coerceIn(0, maxX)
    }
}