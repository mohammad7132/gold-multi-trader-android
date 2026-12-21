
private fun neon(
    color: Int,
    stroke: Int,
    width: Int,
    radius: Int
): LayerDrawable {

    val isGreen = Color.green(stroke) >
            Color.red(stroke) * 1.4

    val outerColor = if (isGreen)
        Color.rgb(0, 245, 65)
    else
        Color.rgb(145, 35, 255)

    val innerColor = if (isGreen)
        Color.rgb(100, 255, 135)
    else
        Color.rgb(225, 125, 255)

    val outer = GradientDrawable().apply {
        setColor(Color.rgb(8, 3, 17))
        cornerRadius = dp(radius + 3).toFloat()
        setStroke(dp(2), outerColor)
    }

    val middle = GradientDrawable().apply {
        setColor(Color.rgb(12, 6, 22))
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(2), innerColor)
    }

    val face = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(
            lighten(color, 1.5f),
            color,
            darken(color, 0.65f)
        )
    ).apply {
        cornerRadius = dp(radius - 3).toFloat()
    }

    return LayerDrawable(arrayOf(outer, middle, face)).apply {
        setLayerInset(1, dp(4), dp(4), dp(4), dp(6))
        setLayerInset(2, dp(9), dp(9), dp(9), dp(11))
    }
}
