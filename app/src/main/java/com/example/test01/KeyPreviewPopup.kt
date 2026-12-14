package com.example.test01

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.PopupWindow
import android.widget.TextView

/**

키보드 키를 눌렀을 때, 그 키 바로 위에서 "확" 튀어나오듯 표시되는 미리보기 팝업.

사용법 (키보드 뷰의 onTouchEvent ACTION_DOWN 등에서):

KeyPreviewPopup.show(

anchor = this,

label = keyLabel,

touchXInAnchor = event.x,

touchYInAnchor = event.y,

keyWidth = key.width,

keyHeight = key.height

)

// ACTION_UP / ACTION_CANCEL 에서:

KeyPreviewPopup.dismiss()

특징:

위치: 누른 키의 상단 바로 위(공간 부족 시 아래로 폴백)

pivot 을 팝업 하단 중앙에 두어 키에서 자라나오는 느낌

0.5 -> 1.0 스케일, Overshoot(3.2) 보간으로 살짝 튀어오르는 "확" 모션(약 110ms)

화면 밖으로 나가지 않도록 x/y 클램핑
*/
object KeyPreviewPopup {
private var popup: PopupWindow? = null

fun show(
anchor: View,
label: String,
touchXInAnchor: Float,
touchYInAnchor: Float,
keyWidth: Int,
keyHeight: Int
) {
dismiss()
val ctx = anchor.context
val density = ctx.resources.displayMetrics.density

val width = (keyWidth * 1.35f).toInt().coerceAtLeast((36 * density).toInt())
val height = (keyHeight * 1.5f).toInt().coerceAtLeast((52 * density).toInt())

val tv = TextView(ctx).apply {
text = label
setTextColor(Color.WHITE)
textSize = if (label.length > 2) 18f else 26f
gravity = Gravity.CENTER
background = GradientDrawable().apply {
cornerRadius = 14f * density
setColor(Color.parseColor("#2E2E2E"))
}
if (Build.VERSION.SDK_INT >= 21) {
elevation = 12f * density
}
}

val pw = PopupWindow(tv, width, height, false).apply {
isOutsideTouchable = false
isFocusable = false
}
popup = pw

val screenW = ctx.resources.displayMetrics.widthPixels
val screenH = ctx.resources.displayMetrics.heightPixels
val loc = IntArray(2)
anchor.getLocationOnScreen(loc)

val gap = (6 * density).toInt()
var x = loc[0] + touchXInAnchor.toInt() - width / 2
var y = loc[1] + touchYInAnchor.toInt() - height - gap
if (y < 0) {
// 위 공간이 부족하면 키 아래쪽으로 폴백
y = loc[1] + touchYInAnchor.toInt() + gap
}
if (x < 0) x = 0
if (x + width > screenW) x = screenW - width
if (y + height > screenH) y = screenH - height

// 하단 중앙을 pivot 으로 두어 키에서 "자라나는" 느낌
tv.pivotX = width / 2f
tv.pivotY = height.toFloat()
tv.scaleX = 0.5f
tv.scaleY = 0.5f
tv.alpha = 0f

pw.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y)

// 확 튀어나오는 스냅 애니메이션
tv.animate()
.scaleX(1f)
.scaleY(1f)
.alpha(1f)
.setDuration(110L)
.setInterpolator(OvershootInterpolator(3.2f))
.start()
}

fun dismiss() {
popup?.dismiss()
popup = null
}
}
