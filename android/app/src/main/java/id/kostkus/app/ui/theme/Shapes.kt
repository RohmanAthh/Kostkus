package id.kostkus.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object KostkusSpace {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val sectionGap = 14.dp
    val lg = 16.dp
    val screenHorizontal = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val touchMin = 48.dp
    val slideTrackHeight = 54.dp
    val slideThumbSize = 42.dp
    val slideTrackPad = 6.dp
    val swipeRevealMax = 92.dp
    val stepNodeSize = 10.dp
    val stepTrackHeight = 1.5.dp
    val shuttleCircle = 36.dp
    val shuttleCircleCompact = 32.dp
    val iconMd = 18.dp
    val iconLg = 20.dp
    val hairline = 1.dp
    val cardElevation = 2.dp
    val focusStroke = 1.5.dp
    val focusRing = 2.dp
    val dockBottomClearance = 104.dp
    val fabBottomClearance = 112.dp
}

object KostkusRadii {
    val stage = RoundedCornerShape(24.dp)
    val sheet = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val formCard = RoundedCornerShape(22.dp)
    val card = RoundedCornerShape(20.dp)
    val contextual = RoundedCornerShape(18.dp)
    val cell = RoundedCornerShape(14.dp)
    val pill = RoundedCornerShape(999.dp)
}

val KostkusMaterialShapes = Shapes(
    extraSmall = KostkusRadii.cell,
    small = KostkusRadii.cell,
    medium = KostkusRadii.contextual,
    large = KostkusRadii.card,
    extraLarge = KostkusRadii.stage,
)
