// ملف مولَّد تلقائيًا — لا تعدّله يدويًا.
// المصدر: tools/icons/icons.mjs و tools/icons/illustrations.mjs — التوليد: node tools/icons/build.mjs
@file:Suppress("unused", "SpellCheckingInspection")

package com.abosmra.app.ui.icons

import com.abosmra.app.ui.icons.IconRole.AccentFill
import com.abosmra.app.ui.icons.IconRole.AccentSoft
import com.abosmra.app.ui.icons.IconRole.AccentStroke
import com.abosmra.app.ui.icons.IconRole.CutFill
import com.abosmra.app.ui.icons.IconRole.CutStroke
import com.abosmra.app.ui.icons.IconRole.Fill
import com.abosmra.app.ui.icons.IconRole.Soft
import com.abosmra.app.ui.icons.IconRole.Stroke
import com.abosmra.app.ui.icons.IconRole.Surface

private fun L(role: IconRole, d: String, evenOdd: Boolean = false, width: Float? = null) =
    IconLayer(role, d, evenOdd, width)

/** مكتبة أيقونات أبو سمرة (24×24، خط 1.8) */
object AboIcons {
    val Logo = AboIcon(
        name = "logo",
        label = "الشعار",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M10.9 6.17H13.1A4.4 4.4 0 0 1 17.5 10.57V16.9A1.76 1.76 0 0 1 15.74 18.66H8.26A1.76 1.76 0 0 1 6.5 16.9V10.57A4.4 4.4 0 0 1 10.9 6.17Z"),
            L(Stroke, "M10.9 6.17H13.1A4.4 4.4 0 0 1 17.5 10.57V16.9A1.76 1.76 0 0 1 15.74 18.66H8.26A1.76 1.76 0 0 1 6.5 16.9V10.57A4.4 4.4 0 0 1 10.9 6.17Z"),
            L(Stroke, "M8.7 7.3V4A1.4 1.4 0 0 1 10.1 2.6H13.9A1.4 1.4 0 0 1 15.3 4V7.3"),
            L(Fill, "M11.72 4.21H12.28A0.65 0.65 0 0 1 12.93 4.86V6.06A0.65 0.65 0 0 1 12.28 6.71H11.72A0.65 0.65 0 0 1 11.07 6.06V4.86A0.65 0.65 0 0 1 11.72 4.21Z"),
            L(Stroke, "M8.7 21.4L15.3 21.4"),
            L(AccentFill, "M12 9.27C13.29 10.79 14.8 12.19 14.8 14.26A2.8 2.8 0 1 1 9.2 14.26C9.2 13.14 9.65 12.3 10.26 11.68C10.35 12.49 10.74 13 11.36 13.22C11.47 11.82 11.19 10.62 12 9.27Z"),
        )
    )

    val Cylinder = AboIcon(
        name = "cylinder",
        label = "اسطوانة",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M10.9 6.17H13.1A4.4 4.4 0 0 1 17.5 10.57V16.9A1.76 1.76 0 0 1 15.74 18.66H8.26A1.76 1.76 0 0 1 6.5 16.9V10.57A4.4 4.4 0 0 1 10.9 6.17Z"),
            L(Stroke, "M10.9 6.17H13.1A4.4 4.4 0 0 1 17.5 10.57V16.9A1.76 1.76 0 0 1 15.74 18.66H8.26A1.76 1.76 0 0 1 6.5 16.9V10.57A4.4 4.4 0 0 1 10.9 6.17Z"),
            L(Stroke, "M8.7 7.3V4A1.4 1.4 0 0 1 10.1 2.6H13.9A1.4 1.4 0 0 1 15.3 4V7.3"),
            L(Fill, "M11.72 4.21H12.28A0.65 0.65 0 0 1 12.93 4.86V6.06A0.65 0.65 0 0 1 12.28 6.71H11.72A0.65 0.65 0 0 1 11.07 6.06V4.86A0.65 0.65 0 0 1 11.72 4.21Z"),
            L(Stroke, "M8.7 21.4L15.3 21.4"),
            L(AccentStroke, "M6.5 12.42L17.5 12.42"),
        )
    )

    val CylinderFull = AboIcon(
        name = "cylinder_full",
        label = "اسطوانة ممتلئة",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Fill, "M10.9 6.17H13.1A4.4 4.4 0 0 1 17.5 10.57V16.9A1.76 1.76 0 0 1 15.74 18.66H8.26A1.76 1.76 0 0 1 6.5 16.9V10.57A4.4 4.4 0 0 1 10.9 6.17Z"),
            L(Stroke, "M8.7 7.3V4A1.4 1.4 0 0 1 10.1 2.6H13.9A1.4 1.4 0 0 1 15.3 4V7.3"),
            L(Fill, "M11.72 4.21H12.28A0.65 0.65 0 0 1 12.93 4.86V6.06A0.65 0.65 0 0 1 12.28 6.71H11.72A0.65 0.65 0 0 1 11.07 6.06V4.86A0.65 0.65 0 0 1 11.72 4.21Z"),
            L(Stroke, "M8.7 21.4L15.3 21.4"),
            L(CutFill, "M12 8.51C13.43 10.18 15.1 11.73 15.1 14.02A3.1 3.1 0 1 1 8.9 14.02C8.9 12.78 9.4 11.85 10.08 11.17C10.17 12.07 10.61 12.63 11.29 12.88C11.41 11.33 11.1 9.99 12 8.51Z"),
            L(AccentFill, "M12 9.97C13.06 11.21 14.3 12.36 14.3 14.06A2.3 2.3 0 1 1 9.7 14.06C9.7 13.14 10.07 12.45 10.57 11.95C10.64 12.61 10.97 13.03 11.47 13.21C11.56 12.06 11.33 11.07 12 9.97Z"),
        )
    )

    val CylinderEmpty = AboIcon(
        name = "cylinder_empty",
        label = "اسطوانة فارغة",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M10.9 6.17H13.1A4.4 4.4 0 0 1 17.5 10.57V16.9A1.76 1.76 0 0 1 15.74 18.66H8.26A1.76 1.76 0 0 1 6.5 16.9V10.57A4.4 4.4 0 0 1 10.9 6.17Z"),
            L(Stroke, "M8.7 7.3V4A1.4 1.4 0 0 1 10.1 2.6H13.9A1.4 1.4 0 0 1 15.3 4V7.3"),
            L(Fill, "M11.72 4.21H12.28A0.65 0.65 0 0 1 12.93 4.86V6.06A0.65 0.65 0 0 1 12.28 6.71H11.72A0.65 0.65 0 0 1 11.07 6.06V4.86A0.65 0.65 0 0 1 11.72 4.21Z"),
            L(Stroke, "M8.7 21.4L15.3 21.4"),
            L(AccentStroke, "M9.6 16.26L14.4 16.26"),
        )
    )

    val CylinderCustomer = AboIcon(
        name = "cylinder_customer",
        label = "اسطوانة عند الزبون",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6.26 7.31H8.14A3.76 3.76 0 0 1 11.9 11.07V17.23A1.5 1.5 0 0 1 10.4 18.73H4A1.5 1.5 0 0 1 2.5 17.23V11.07A3.76 3.76 0 0 1 6.26 7.31Z"),
            L(Stroke, "M6.26 7.31H8.14A3.76 3.76 0 0 1 11.9 11.07V17.23A1.5 1.5 0 0 1 10.4 18.73H4A1.5 1.5 0 0 1 2.5 17.23V11.07A3.76 3.76 0 0 1 6.26 7.31Z"),
            L(Stroke, "M4.38 8.35V5.4A1.4 1.4 0 0 1 5.78 4H8.62A1.4 1.4 0 0 1 10.02 5.4V8.35"),
            L(Fill, "M6.96 5.49H7.44A0.56 0.56 0 0 1 8 6.05V7.29A0.56 0.56 0 0 1 7.44 7.85H6.96A0.56 0.56 0 0 1 6.4 7.29V6.05A0.56 0.56 0 0 1 6.96 5.49Z"),
            L(Stroke, "M4.38 21.4L10.02 21.4"),
            L(AccentStroke, "M14.7 10.4a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(AccentStroke, "M12.9 20.6V20A4.4 4.4 0 0 1 21.7 20V20.6"),
        )
    )

    val CylinderWarning = AboIcon(
        name = "cylinder_warning",
        label = "مخزون منخفض",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M7.9 6.17H10.1A4.4 4.4 0 0 1 14.5 10.57V16.9A1.76 1.76 0 0 1 12.74 18.66H5.26A1.76 1.76 0 0 1 3.5 16.9V10.57A4.4 4.4 0 0 1 7.9 6.17Z"),
            L(Stroke, "M7.9 6.17H10.1A4.4 4.4 0 0 1 14.5 10.57V16.9A1.76 1.76 0 0 1 12.74 18.66H5.26A1.76 1.76 0 0 1 3.5 16.9V10.57A4.4 4.4 0 0 1 7.9 6.17Z"),
            L(Stroke, "M5.7 7.3V4A1.4 1.4 0 0 1 7.1 2.6H10.9A1.4 1.4 0 0 1 12.3 4V7.3"),
            L(Fill, "M8.72 4.21H9.28A0.65 0.65 0 0 1 9.93 4.86V6.06A0.65 0.65 0 0 1 9.28 6.71H8.72A0.65 0.65 0 0 1 8.07 6.06V4.86A0.65 0.65 0 0 1 8.72 4.21Z"),
            L(Stroke, "M5.7 21.4L12.3 21.4"),
            L(CutFill, "M11.2 17.5a6.3 6.3 0 1 0 12.6 0a6.3 6.3 0 1 0 -12.6 0Z"),
            L(AccentFill, "M12.9 17.5a4.6 4.6 0 1 0 9.2 0a4.6 4.6 0 1 0 -9.2 0Z"),
            L(CutFill, "M17.5 14.5H17.5A0.85 0.85 0 0 1 18.35 15.35V17.55A0.85 0.85 0 0 1 17.5 18.4H17.5A0.85 0.85 0 0 1 16.65 17.55V15.35A0.85 0.85 0 0 1 17.5 14.5Z"),
            L(CutFill, "M16.55 20.1a0.95 0.95 0 1 0 1.9 0a0.95 0.95 0 1 0 -1.9 0Z"),
        )
    )

    val Flame = AboIcon(
        name = "flame",
        label = "لهب",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M12 2.3C15.13 5.97 18.8 9.37 18.8 14.4A6.8 6.8 0 1 1 5.2 14.4C5.2 11.68 6.29 9.64 7.78 8.15C7.99 10.12 8.94 11.34 10.44 11.89C10.71 8.49 10.03 5.56 12 2.3Z"),
            L(Stroke, "M12 2.3C15.13 5.97 18.8 9.37 18.8 14.4A6.8 6.8 0 1 1 5.2 14.4C5.2 11.68 6.29 9.64 7.78 8.15C7.99 10.12 8.94 11.34 10.44 11.89C10.71 8.49 10.03 5.56 12 2.3Z"),
            L(AccentFill, "M12 10.4C13.38 12.01 14.99 13.39 14.99 15.58A2.99 2.99 0 1 1 9.01 15.58C9.01 13.97 10.16 12.7 10.97 11.9C11.08 12.82 11.54 13.39 12.23 13.62C12.29 12.59 11.77 11.55 12 10.4Z"),
        )
    )

    val Valve = AboIcon(
        name = "valve",
        label = "صمام",
        group = "الهوية والمخزون",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4 21V18.5A6.5 6.5 0 0 1 10.5 12H13.5A6.5 6.5 0 0 1 20 18.5V21Z"),
            L(Stroke, "M4 21V18.5A6.5 6.5 0 0 1 10.5 12H13.5A6.5 6.5 0 0 1 20 18.5V21"),
            L(Stroke, "M10.5 7.2H13.5A1.1 1.1 0 0 1 14.6 8.3V10.9A1.1 1.1 0 0 1 13.5 12H10.5A1.1 1.1 0 0 1 9.4 10.9V8.3A1.1 1.1 0 0 1 10.5 7.2Z"),
            L(AccentStroke, "M14.6 9.6L18.2 9.6"),
            L(AccentStroke, "M18.2 8L18.2 11.2"),
            L(Stroke, "M12 7.2L12 5.2"),
            L(AccentSoft, "M7.6 4.1a4.4 1.5 0 1 0 8.8 0a4.4 1.5 0 1 0 -8.8 0Z"),
            L(AccentStroke, "M7.6 4.1a4.4 1.5 0 1 0 8.8 0a4.4 1.5 0 1 0 -8.8 0Z"),
        )
    )

    val Sale = AboIcon(
        name = "sale",
        label = "بيع",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3.5 5.2V11A2 2 0 0 0 4.1 12.4L12.4 20.7A2 2 0 0 0 15.2 20.7L20.7 15.2A2 2 0 0 0 20.7 12.4L12.4 4.1A2 2 0 0 0 11 3.5H5.2A1.7 1.7 0 0 0 3.5 5.2Z"),
            L(Stroke, "M3.5 5.2V11A2 2 0 0 0 4.1 12.4L12.4 20.7A2 2 0 0 0 15.2 20.7L20.7 15.2A2 2 0 0 0 20.7 12.4L12.4 4.1A2 2 0 0 0 11 3.5H5.2A1.7 1.7 0 0 0 3.5 5.2Z"),
            L(AccentFill, "M6.4 8.1a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0Z"),
            L(AccentStroke, "M11.5 14.5L14.5 11.5"),
        )
    )

    val Payment = AboIcon(
        name = "payment",
        label = "تسديد / قبض",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4.7 9H19.3A2.2 2.2 0 0 1 21.5 11.2V18.8A2.2 2.2 0 0 1 19.3 21H4.7A2.2 2.2 0 0 1 2.5 18.8V11.2A2.2 2.2 0 0 1 4.7 9Z"),
            L(Stroke, "M4.7 9H19.3A2.2 2.2 0 0 1 21.5 11.2V18.8A2.2 2.2 0 0 1 19.3 21H4.7A2.2 2.2 0 0 1 2.5 18.8V11.2A2.2 2.2 0 0 1 4.7 9Z"),
            L(Stroke, "M9.4 15a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(Fill, "M5.05 15a0.95 0.95 0 1 0 1.9 0a0.95 0.95 0 1 0 -1.9 0Z"),
            L(Fill, "M17.05 15a0.95 0.95 0 1 0 1.9 0a0.95 0.95 0 1 0 -1.9 0Z"),
            L(AccentStroke, "M12 2.6L12 6.8"),
            L(AccentStroke, "M9.6 4.6L12 7L14.4 4.6"),
        )
    )

    val FactoryPayment = AboIcon(
        name = "factory_payment",
        label = "دفعة للمعمل",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4.7 9H19.3A2.2 2.2 0 0 1 21.5 11.2V18.8A2.2 2.2 0 0 1 19.3 21H4.7A2.2 2.2 0 0 1 2.5 18.8V11.2A2.2 2.2 0 0 1 4.7 9Z"),
            L(Stroke, "M4.7 9H19.3A2.2 2.2 0 0 1 21.5 11.2V18.8A2.2 2.2 0 0 1 19.3 21H4.7A2.2 2.2 0 0 1 2.5 18.8V11.2A2.2 2.2 0 0 1 4.7 9Z"),
            L(Stroke, "M9.4 15a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(Fill, "M5.05 15a0.95 0.95 0 1 0 1.9 0a0.95 0.95 0 1 0 -1.9 0Z"),
            L(Fill, "M17.05 15a0.95 0.95 0 1 0 1.9 0a0.95 0.95 0 1 0 -1.9 0Z"),
            L(AccentStroke, "M12 7L12 2.8"),
            L(AccentStroke, "M9.6 5L12 2.6L14.4 5"),
        )
    )

    val Refill = AboIcon(
        name = "refill",
        label = "تعبئة",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6.6 6.33H8.6A4 4 0 0 1 12.6 10.33V17.07A1.6 1.6 0 0 1 11 18.67H4.2A1.6 1.6 0 0 1 2.6 17.07V10.33A4 4 0 0 1 6.6 6.33Z"),
            L(Stroke, "M6.6 6.33H8.6A4 4 0 0 1 12.6 10.33V17.07A1.6 1.6 0 0 1 11 18.67H4.2A1.6 1.6 0 0 1 2.6 17.07V10.33A4 4 0 0 1 6.6 6.33Z"),
            L(Stroke, "M4.6 7.41V4.2A1.4 1.4 0 0 1 6 2.8H9.2A1.4 1.4 0 0 1 10.6 4.2V7.41"),
            L(Fill, "M7.35 4.39H7.86A0.6 0.6 0 0 1 8.45 4.99V6.28A0.6 0.6 0 0 1 7.86 6.87H7.35A0.6 0.6 0 0 1 6.75 6.28V4.99A0.6 0.6 0 0 1 7.35 4.39Z"),
            L(Stroke, "M4.6 21.4L10.6 21.4"),
            L(AccentFill, "M7.6 10.32C8.57 11.46 9.7 12.51 9.7 14.06A2.1 2.1 0 1 1 5.5 14.06C5.5 13.22 5.84 12.59 6.3 12.13C6.36 12.74 6.65 13.12 7.12 13.28C7.2 12.23 6.99 11.33 7.6 10.32Z"),
            L(AccentStroke, "M15 8.8L20.8 8.8"),
            L(AccentStroke, "M18.4 6.4L20.8 8.8L18.4 11.2"),
            L(AccentStroke, "M20.8 16.2L15 16.2"),
            L(AccentStroke, "M17.4 13.8L15 16.2L17.4 18.6"),
        )
    )

    val Truck = AboIcon(
        name = "truck",
        label = "توصيل",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3.6 5.5H12.4A1.6 1.6 0 0 1 14 7.1V14.9A1.6 1.6 0 0 1 12.4 16.5H3.6A1.6 1.6 0 0 1 2 14.9V7.1A1.6 1.6 0 0 1 3.6 5.5Z"),
            L(Stroke, "M3.6 5.5H12.4A1.6 1.6 0 0 1 14 7.1V14.9A1.6 1.6 0 0 1 12.4 16.5H3.6A1.6 1.6 0 0 1 2 14.9V7.1A1.6 1.6 0 0 1 3.6 5.5Z"),
            L(Stroke, "M14 9H17.6A1.6 1.6 0 0 1 18.9 9.7L21.2 12.9A1.6 1.6 0 0 1 21.5 13.8V16.5H14"),
            L(CutFill, "M3.2 18.3a3.3 3.3 0 1 0 6.6 0a3.3 3.3 0 1 0 -6.6 0Z"),
            L(CutFill, "M14 18.3a3.3 3.3 0 1 0 6.6 0a3.3 3.3 0 1 0 -6.6 0Z"),
            L(Stroke, "M4.4 18.3a2.1 2.1 0 1 0 4.2 0a2.1 2.1 0 1 0 -4.2 0Z"),
            L(Stroke, "M15.2 18.3a2.1 2.1 0 1 0 4.2 0a2.1 2.1 0 1 0 -4.2 0Z"),
            L(AccentStroke, "M5.9 8.4H6.1A1.2 1.2 0 0 1 7.3 9.6V12.6A1.2 1.2 0 0 1 6.1 13.8H5.9A1.2 1.2 0 0 1 4.7 12.6V9.6A1.2 1.2 0 0 1 5.9 8.4Z"),
            L(AccentStroke, "M9.9 8.4H10.1A1.2 1.2 0 0 1 11.3 9.6V12.6A1.2 1.2 0 0 1 10.1 13.8H9.9A1.2 1.2 0 0 1 8.7 12.6V9.6A1.2 1.2 0 0 1 9.9 8.4Z"),
        )
    )

    val Exchange = AboIcon(
        name = "exchange",
        label = "تبديل فارغ بممتلئ",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M6 9.6H7.5A3 3 0 0 1 10.5 12.6V17A1.2 1.2 0 0 1 9.3 18.2H4.2A1.2 1.2 0 0 1 3 17V12.6A3 3 0 0 1 6 9.6Z"),
            L(Stroke, "M4.5 10.54V8.3A1.3 1.3 0 0 1 5.8 7H7.7A1.3 1.3 0 0 1 9 8.3V10.54"),
            L(Fill, "M6.53 8.17H6.98A0.52 0.52 0 0 1 7.5 8.7V9.62A0.52 0.52 0 0 1 6.98 10.14H6.53A0.52 0.52 0 0 1 6 9.62V8.7A0.52 0.52 0 0 1 6.53 8.17Z"),
            L(Fill, "M16.5 9.6H18A3 3 0 0 1 21 12.6V17A1.2 1.2 0 0 1 19.8 18.2H14.7A1.2 1.2 0 0 1 13.5 17V12.6A3 3 0 0 1 16.5 9.6Z"),
            L(Stroke, "M15 10.54V8.3A1.3 1.3 0 0 1 16.3 7H18.2A1.3 1.3 0 0 1 19.5 8.3V10.54"),
            L(Fill, "M17.02 8.17H17.48A0.52 0.52 0 0 1 18 8.7V9.62A0.52 0.52 0 0 1 17.48 10.14H17.02A0.52 0.52 0 0 1 16.5 9.62V8.7A0.52 0.52 0 0 1 17.02 8.17Z"),
            L(AccentStroke, "M6.8 5.4C8.6 2.5 15.4 2.5 17.2 5.4"),
            L(AccentStroke, "M14.9 5.7L17.3 5.6L17.7 3.2"),
            L(AccentStroke, "M17.2 20.2C15.4 23 8.6 23 6.8 20.2"),
            L(AccentStroke, "M9.1 19.9L6.7 20L6.3 22.4"),
        )
    )

    val Receipt = AboIcon(
        name = "receipt",
        label = "إيصال",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 3.5H18V20.5L16 19L14 20.5L12 19L10 20.5L8 19L6 20.5Z"),
            L(Stroke, "M6 3.5H18V20.5L16 19L14 20.5L12 19L10 20.5L8 19L6 20.5Z"),
            L(Stroke, "M9 8L15 8"),
            L(Stroke, "M9 11.5L15 11.5"),
            L(AccentStroke, "M9 15L12.5 15"),
        )
    )

    val Ledger = AboIcon(
        name = "ledger",
        label = "دفتر الحسابات",
        group = "العمليات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M5 18.5V5.5A2.5 2.5 0 0 1 7.5 3H19V16H7.5A2.5 2.5 0 0 0 5 18.5Z"),
            L(Stroke, "M5 18.5V5.5A2.5 2.5 0 0 1 7.5 3H19V16H7.5A2.5 2.5 0 0 0 5 18.5Z"),
            L(Stroke, "M5 18.5A2.5 2.5 0 0 0 7.5 21H19V16"),
            L(Stroke, "M8.5 7.5L12 7.5"),
            L(Stroke, "M8.5 11L13 11"),
            L(AccentFill, "M14.5 3L17.5 3L17.5 9.5L16 8.3L14.5 9.5Z"),
        )
    )

    val Customer = AboIcon(
        name = "customer",
        label = "زبون",
        group = "الأشخاص والأماكن",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M8.4 7.8a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
            L(Stroke, "M8.4 7.8a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
            L(AccentStroke, "M5 20.5V19.8A5.6 5.6 0 0 1 10.6 14.2H13.4A5.6 5.6 0 0 1 19 19.8V20.5"),
        )
    )

    val Customers = AboIcon(
        name = "customers",
        label = "الزبائن",
        group = "الأشخاص والأماكن",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 7.8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0Z"),
            L(Stroke, "M6 7.8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0Z"),
            L(Stroke, "M3 20.5V19.8A5.5 5.5 0 0 1 8.5 14.3H10.5A5.5 5.5 0 0 1 16 19.8V20.5"),
            L(AccentStroke, "M15.3 4.6A3.2 3.2 0 0 1 15.3 11"),
            L(AccentStroke, "M18.3 14.4A5 5 0 0 1 21.5 19V20.5"),
        )
    )

    val CustomerAdd = AboIcon(
        name = "customer_add",
        label = "زبون جديد",
        group = "الأشخاص والأماكن",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 7.8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0Z"),
            L(Stroke, "M6 7.8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0Z"),
            L(Stroke, "M3 20.5V19.8A5.5 5.5 0 0 1 8.5 14.3H10.5A5.5 5.5 0 0 1 16 19.8V20.5"),
            L(AccentStroke, "M19 7.5L19 13.5"),
            L(AccentStroke, "M16 10.5L22 10.5"),
        )
    )

    val Area = AboIcon(
        name = "area",
        label = "منطقة / قرية",
        group = "الأشخاص والأماكن",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M12 21.5C12 21.5 18.5 15.4 18.5 10A6.5 6.5 0 0 0 5.5 10C5.5 15.4 12 21.5 12 21.5Z"),
            L(Stroke, "M12 21.5C12 21.5 18.5 15.4 18.5 10A6.5 6.5 0 0 0 5.5 10C5.5 15.4 12 21.5 12 21.5Z"),
            L(AccentFill, "M9.6 10a2.4 2.4 0 1 0 4.8 0a2.4 2.4 0 1 0 -4.8 0Z"),
        )
    )

    val Factory = AboIcon(
        name = "factory",
        label = "معمل",
        group = "الأشخاص والأماكن",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3 20V10.5L8 13.5V10.5L13 13.5V9.5H15.5V7H19V20A1 1 0 0 1 18 21H4A1 1 0 0 1 3 20Z"),
            L(Stroke, "M3 20V10.5L8 13.5V10.5L13 13.5V9.5H15.5V7H19V20A1 1 0 0 1 18 21H4A1 1 0 0 1 3 20Z"),
            L(Fill, "M6.6 16H7.6A0.6 0.6 0 0 1 8.2 16.6V17.6A0.6 0.6 0 0 1 7.6 18.2H6.6A0.6 0.6 0 0 1 6 17.6V16.6A0.6 0.6 0 0 1 6.6 16Z"),
            L(Fill, "M11 16H12A0.6 0.6 0 0 1 12.6 16.6V17.6A0.6 0.6 0 0 1 12 18.2H11A0.6 0.6 0 0 1 10.4 17.6V16.6A0.6 0.6 0 0 1 11 16Z"),
            L(AccentFill, "M17.25 1.3C18.03 2.22 18.95 3.07 18.95 4.33A1.7 1.7 0 1 1 15.55 4.33C15.55 3.65 15.82 3.14 16.2 2.76C16.25 3.26 16.49 3.56 16.86 3.7C16.93 2.85 16.76 2.12 17.25 1.3Z"),
        )
    )

    val Agent = AboIcon(
        name = "agent",
        label = "وكيل",
        group = "الأشخاص والأماكن",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M5.9 7.6a3.4 3.4 0 1 0 6.8 0a3.4 3.4 0 1 0 -6.8 0Z"),
            L(Stroke, "M5.9 7.6a3.4 3.4 0 1 0 6.8 0a3.4 3.4 0 1 0 -6.8 0Z"),
            L(Stroke, "M2.8 20.5V19.7A5.4 5.4 0 0 1 8.2 14.3H10.4A5.4 5.4 0 0 1 12.6 14.8"),
            L(AccentSoft, "M17.72 12.8H18.98A2.52 2.52 0 0 1 21.5 15.32V20.19A1.01 1.01 0 0 1 20.49 21.2H16.21A1.01 1.01 0 0 1 15.2 20.19V15.32A2.52 2.52 0 0 1 17.72 12.8Z"),
            L(AccentStroke, "M17.72 12.8H18.98A2.52 2.52 0 0 1 21.5 15.32V20.19A1.01 1.01 0 0 1 20.49 21.2H16.21A1.01 1.01 0 0 1 15.2 20.19V15.32A2.52 2.52 0 0 1 17.72 12.8Z"),
            L(AccentStroke, "M16.46 13.68V11.6A1.2 1.2 0 0 1 17.66 10.4H19.04A1.2 1.2 0 0 1 20.24 11.6V13.68"),
            L(AccentFill, "M18.19 11.48H18.51A0.37 0.37 0 0 1 18.89 11.85V12.97A0.37 0.37 0 0 1 18.51 13.34H18.19A0.37 0.37 0 0 1 17.81 12.97V11.85A0.37 0.37 0 0 1 18.19 11.48Z"),
        )
    )

    val Debt = AboIcon(
        name = "debt",
        label = "دين",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H18.5V8Z"),
            L(Stroke, "M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H11.5"),
            L(Stroke, "M13.5 3L18.5 8V11.2"),
            L(Stroke, "M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5"),
            L(Stroke, "M8 11L13 11"),
            L(Stroke, "M8 14.5L10.8 14.5"),
            L(AccentFill, "M12.4 17a4.6 4.6 0 1 0 9.2 0a4.6 4.6 0 1 0 -9.2 0Z"),
            L(CutStroke, "M15 17L19 17"),
        )
    )

    val Paid = AboIcon(
        name = "paid",
        label = "مسدّد",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H18.5V8Z"),
            L(Stroke, "M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H11.5"),
            L(Stroke, "M13.5 3L18.5 8V11.2"),
            L(Stroke, "M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5"),
            L(Stroke, "M8 11L13 11"),
            L(Stroke, "M8 14.5L10.8 14.5"),
            L(AccentFill, "M12.4 17a4.6 4.6 0 1 0 9.2 0a4.6 4.6 0 1 0 -9.2 0Z"),
            L(CutStroke, "M15 17.1L16.5 18.6L19.1 15.8"),
        )
    )

    val Wallet = AboIcon(
        name = "wallet",
        label = "محفظة",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 6.5H18A2.5 2.5 0 0 1 20.5 9V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V9A2.5 2.5 0 0 1 6 6.5Z"),
            L(Stroke, "M6 6.5H18A2.5 2.5 0 0 1 20.5 9V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V9A2.5 2.5 0 0 1 6 6.5Z"),
            L(Stroke, "M6.2 6.5L15.4 3.5A1.5 1.5 0 0 1 17.4 4.9V6.5"),
            L(Stroke, "M20.5 10.8H16.8A2.7 2.7 0 0 0 16.8 16.2H20.5"),
            L(AccentFill, "M15.85 13.5a1.05 1.05 0 1 0 2.1 0a1.05 1.05 0 1 0 -2.1 0Z"),
        )
    )

    val Coins = AboIcon(
        name = "coins",
        label = "مبالغ",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(AccentSoft, "M5 6.6a7 2.8 0 1 0 14 0a7 2.8 0 1 0 -14 0Z"),
            L(AccentStroke, "M5 6.6a7 2.8 0 1 0 14 0a7 2.8 0 1 0 -14 0Z"),
            L(Stroke, "M5 6.6V11.6C5 13.1 8.1 14.4 12 14.4C15.9 14.4 19 13.1 19 11.6V6.6"),
            L(Stroke, "M5 11.6V16.6C5 18.1 8.1 19.4 12 19.4C15.9 19.4 19 18.1 19 16.6V11.6"),
        )
    )

    val Percent = AboIcon(
        name = "percent",
        label = "نسبة",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M18.5 5.5L5.5 18.5"),
            L(AccentSoft, "M4.7 7.2a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0Z"),
            L(AccentStroke, "M4.7 7.2a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0Z"),
            L(AccentSoft, "M14.3 16.8a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0Z"),
            L(AccentStroke, "M14.3 16.8a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0Z"),
        )
    )

    val Chart = AboIcon(
        name = "chart",
        label = "تقارير",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M5.4 12.5H6.8A1.4 1.4 0 0 1 8.2 13.9V19.1A1.4 1.4 0 0 1 6.8 20.5H5.4A1.4 1.4 0 0 1 4 19.1V13.9A1.4 1.4 0 0 1 5.4 12.5Z"),
            L(Stroke, "M11.3 8H12.7A1.4 1.4 0 0 1 14.1 9.4V19.1A1.4 1.4 0 0 1 12.7 20.5H11.3A1.4 1.4 0 0 1 9.9 19.1V9.4A1.4 1.4 0 0 1 11.3 8Z"),
            L(AccentSoft, "M17.2 3.5H18.6A1.4 1.4 0 0 1 20 4.9V19.1A1.4 1.4 0 0 1 18.6 20.5H17.2A1.4 1.4 0 0 1 15.8 19.1V4.9A1.4 1.4 0 0 1 17.2 3.5Z"),
            L(AccentStroke, "M17.2 3.5H18.6A1.4 1.4 0 0 1 20 4.9V19.1A1.4 1.4 0 0 1 18.6 20.5H17.2A1.4 1.4 0 0 1 15.8 19.1V4.9A1.4 1.4 0 0 1 17.2 3.5Z"),
        )
    )

    val TrendUp = AboIcon(
        name = "trend_up",
        label = "صعود",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M3 17L9 11L13 15L20.5 7.5"),
            L(AccentStroke, "M15 7L21 7L21 13"),
        )
    )

    val TrendDown = AboIcon(
        name = "trend_down",
        label = "هبوط",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M3 7L9 13L13 9L20.5 16.5"),
            L(AccentStroke, "M21 11L21 17L15 17"),
        )
    )

    val Profit = AboIcon(
        name = "profit",
        label = "ربح",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3.2 12a8.8 8.8 0 1 0 17.6 0a8.8 8.8 0 1 0 -17.6 0Z"),
            L(Stroke, "M3.2 12a8.8 8.8 0 1 0 17.6 0a8.8 8.8 0 1 0 -17.6 0Z"),
            L(AccentStroke, "M12 16.6L12 7.6"),
            L(AccentStroke, "M8.6 11L12 7.6L15.4 11"),
        )
    )

    val Calendar = AboIcon(
        name = "calendar",
        label = "تقويم",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 5H18A2.5 2.5 0 0 1 20.5 7.5V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V7.5A2.5 2.5 0 0 1 6 5Z"),
            L(Stroke, "M6 5H18A2.5 2.5 0 0 1 20.5 7.5V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V7.5A2.5 2.5 0 0 1 6 5Z"),
            L(Stroke, "M3.5 10L20.5 10"),
            L(Stroke, "M8 3L8 7"),
            L(Stroke, "M16 3L16 7"),
            L(AccentFill, "M14.3 13H16A1 1 0 0 1 17 14V15.7A1 1 0 0 1 16 16.7H14.3A1 1 0 0 1 13.3 15.7V14A1 1 0 0 1 14.3 13Z"),
        )
    )

    val DayClose = AboIcon(
        name = "day_close",
        label = "إقفال اليوم",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 5H18A2.5 2.5 0 0 1 20.5 7.5V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V7.5A2.5 2.5 0 0 1 6 5Z"),
            L(Stroke, "M6 5H18A2.5 2.5 0 0 1 20.5 7.5V18A2.5 2.5 0 0 1 18 20.5H6A2.5 2.5 0 0 1 3.5 18V7.5A2.5 2.5 0 0 1 6 5Z"),
            L(Stroke, "M3.5 10L20.5 10"),
            L(Stroke, "M8 3L8 7"),
            L(Stroke, "M16 3L16 7"),
            L(AccentStroke, "M8.8 15.2L11 17.4L15.3 13.1"),
        )
    )

    val Clock = AboIcon(
        name = "clock",
        label = "عمر الدين",
        group = "المال والتحليل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3.4 12a8.6 8.6 0 1 0 17.2 0a8.6 8.6 0 1 0 -17.2 0Z"),
            L(Stroke, "M3.4 12a8.6 8.6 0 1 0 17.2 0a8.6 8.6 0 1 0 -17.2 0Z"),
            L(AccentStroke, "M12 7.4L12 12L15.2 14"),
        )
    )

    val Add = AboIcon(
        name = "add",
        label = "إضافة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M12 5L12 19"),
            L(Stroke, "M5 12L19 12"),
        )
    )

    val Minus = AboIcon(
        name = "minus",
        label = "إنقاص",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M5 12L19 12"),
        )
    )

    val Search = AboIcon(
        name = "search",
        label = "بحث",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4 10.5a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0Z"),
            L(Stroke, "M4 10.5a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0Z"),
            L(AccentStroke, "M15.4 15.4L20 20"),
        )
    )

    val Filter = AboIcon(
        name = "filter",
        label = "فلتر",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4.5 4H19.5L14 11.5V18.5L10 20.5V11.5Z"),
            L(Stroke, "M4.5 4H19.5L14 11.5V18.5L10 20.5V11.5Z"),
            L(AccentStroke, "M10 11.5L14 11.5"),
        )
    )

    val Sort = AboIcon(
        name = "sort",
        label = "ترتيب",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M8 20L8 4"),
            L(Stroke, "M4.5 7.5L8 4L11.5 7.5"),
            L(AccentStroke, "M16 4L16 20"),
            L(AccentStroke, "M12.5 16.5L16 20L19.5 16.5"),
        )
    )

    val Edit = AboIcon(
        name = "edit",
        label = "تعديل",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M15 4.5L19.5 9L9 19.5L4 20L4.5 15Z"),
            L(Stroke, "M15 4.5L19.5 9L9 19.5L4 20L4.5 15Z"),
            L(Stroke, "M12.8 6.7L17.3 11.2"),
            L(AccentStroke, "M13.5 20L20 20"),
        )
    )

    val Delete = AboIcon(
        name = "delete",
        label = "حذف",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 6.5L6.9 19.1A2 2 0 0 0 8.9 21H15.1A2 2 0 0 0 17.1 19.1L18 6.5Z"),
            L(Stroke, "M4 6.5L20 6.5"),
            L(Stroke, "M9 6.5V5A2 2 0 0 1 11 3H13A2 2 0 0 1 15 5V6.5"),
            L(Stroke, "M6 6.5L6.9 19.1A2 2 0 0 0 8.9 21H15.1A2 2 0 0 0 17.1 19.1L18 6.5"),
            L(AccentStroke, "M10 10.5L10 17"),
            L(AccentStroke, "M14 10.5L14 17"),
        )
    )

    val RestoreTrash = AboIcon(
        name = "restore_trash",
        label = "المحذوفات",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 6.5L6.9 19.1A2 2 0 0 0 8.9 21H15.1A2 2 0 0 0 17.1 19.1L18 6.5Z"),
            L(Stroke, "M4 6.5L20 6.5"),
            L(Stroke, "M9 6.5V5A2 2 0 0 1 11 3H13A2 2 0 0 1 15 5V6.5"),
            L(Stroke, "M6 6.5L6.9 19.1A2 2 0 0 0 8.9 21H15.1A2 2 0 0 0 17.1 19.1L18 6.5"),
            L(AccentStroke, "M12 17.5L12 10.5"),
            L(AccentStroke, "M9.6 12.9L12 10.5L14.4 12.9"),
        )
    )

    val Call = AboIcon(
        name = "call",
        label = "اتصال",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M7.4 3.6L9.1 7.4C9.4 8.1 9.2 8.9 8.6 9.4L7.8 10.1C9.1 12.6 11.4 14.9 13.9 16.2L14.6 15.4C15.1 14.8 15.9 14.6 16.6 14.9L20.4 16.6C21 16.9 21.2 17.5 21 18.1L20.2 19.9C19.8 20.7 18.9 21.1 18.1 20.9C10.6 19.4 4.6 13.4 3.1 5.9C2.9 5.1 3.3 4.2 4.1 3.8L5.9 3C6.5 2.8 7.1 3 7.4 3.6Z"),
            L(Stroke, "M7.4 3.6L9.1 7.4C9.4 8.1 9.2 8.9 8.6 9.4L7.8 10.1C9.1 12.6 11.4 14.9 13.9 16.2L14.6 15.4C15.1 14.8 15.9 14.6 16.6 14.9L20.4 16.6C21 16.9 21.2 17.5 21 18.1L20.2 19.9C19.8 20.7 18.9 21.1 18.1 20.9C10.6 19.4 4.6 13.4 3.1 5.9C2.9 5.1 3.3 4.2 4.1 3.8L5.9 3C6.5 2.8 7.1 3 7.4 3.6Z"),
            L(AccentStroke, "M14.6 3.4A6.3 6.3 0 0 1 20.6 9.4"),
            L(AccentStroke, "M14.6 6.9A2.8 2.8 0 0 1 17.1 9.4"),
        )
    )

    val Whatsapp = AboIcon(
        name = "whatsapp",
        label = "واتساب",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M12 3A9 9 0 0 1 12 21C10.5 21 9.1 20.6 7.9 20L3.5 21L4.6 16.9C3.6 15.5 3 13.8 3 12A9 9 0 0 1 12 3Z"),
            L(Stroke, "M12 3A9 9 0 0 1 12 21C10.5 21 9.1 20.6 7.9 20L3.5 21L4.6 16.9C3.6 15.5 3 13.8 3 12A9 9 0 0 1 12 3Z"),
            L(AccentFill, "M10.06 8.46L10.77 10.06C10.9 10.35 10.81 10.69 10.56 10.9L10.23 11.19C10.77 12.24 11.74 13.21 12.79 13.75L13.08 13.42C13.29 13.17 13.63 13.08 13.92 13.21L15.52 13.92C15.77 14.05 15.85 14.3 15.77 14.55L15.43 15.31C15.27 15.64 14.89 15.81 14.55 15.73C11.4 15.1 8.88 12.58 8.25 9.43C8.17 9.09 8.34 8.71 8.67 8.55L9.43 8.21C9.68 8.13 9.93 8.21 10.06 8.46Z"),
        )
    )

    val Message = AboIcon(
        name = "message",
        label = "رسالة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M12 3.8C16.9 3.8 20.5 7.1 20.5 11.3C20.5 15.5 16.9 18.8 12 18.8C11 18.8 10.1 18.7 9.2 18.4L4.5 20.4L5.6 16.3C4.3 14.9 3.5 13.2 3.5 11.3C3.5 7.1 7.1 3.8 12 3.8Z"),
            L(Stroke, "M12 3.8C16.9 3.8 20.5 7.1 20.5 11.3C20.5 15.5 16.9 18.8 12 18.8C11 18.8 10.1 18.7 9.2 18.4L4.5 20.4L5.6 16.3C4.3 14.9 3.5 13.2 3.5 11.3C3.5 7.1 7.1 3.8 12 3.8Z"),
            L(AccentFill, "M7.15 11.3a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0Z"),
            L(AccentFill, "M10.85 11.3a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0Z"),
            L(AccentFill, "M14.55 11.3a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0Z"),
        )
    )

    val Share = AboIcon(
        name = "share",
        label = "مشاركة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M8.7 10.7L15.3 6.8"),
            L(Stroke, "M8.7 13.3L15.3 17.2"),
            L(AccentSoft, "M14.9 5.6a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(AccentStroke, "M14.9 5.6a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(AccentSoft, "M3.9 12a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(AccentStroke, "M3.9 12a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(AccentSoft, "M14.9 18.4a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
            L(AccentStroke, "M14.9 18.4a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
        )
    )

    val Export = AboIcon(
        name = "export",
        label = "تصدير",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M4 14.5V18A2.5 2.5 0 0 0 6.5 20.5H17.5A2.5 2.5 0 0 0 20 18V14.5"),
            L(AccentStroke, "M12 15L12 3.6"),
            L(AccentStroke, "M7.8 7.8L12 3.6L16.2 7.8"),
        )
    )

    val Import = AboIcon(
        name = "import",
        label = "استيراد",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M4 14.5V18A2.5 2.5 0 0 0 6.5 20.5H17.5A2.5 2.5 0 0 0 20 18V14.5"),
            L(AccentStroke, "M12 3.6L12 15"),
            L(AccentStroke, "M7.8 10.8L12 15L16.2 10.8"),
        )
    )

    val Backup = AboIcon(
        name = "backup",
        label = "نسخ احتياطي",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4.6 4H19.4A1.6 1.6 0 0 1 21 5.6V7.4A1.6 1.6 0 0 1 19.4 9H4.6A1.6 1.6 0 0 1 3 7.4V5.6A1.6 1.6 0 0 1 4.6 4Z"),
            L(Stroke, "M4.6 4H19.4A1.6 1.6 0 0 1 21 5.6V7.4A1.6 1.6 0 0 1 19.4 9H4.6A1.6 1.6 0 0 1 3 7.4V5.6A1.6 1.6 0 0 1 4.6 4Z"),
            L(Stroke, "M4.8 9V18.5A2 2 0 0 0 6.8 20.5H17.2A2 2 0 0 0 19.2 18.5V9"),
            L(AccentStroke, "M12 17.5L12 12.2"),
            L(AccentStroke, "M9.7 14.5L12 12.2L14.3 14.5"),
        )
    )

    val Restore = AboIcon(
        name = "restore",
        label = "استعادة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3.8 12a8.2 8.2 0 1 0 16.4 0a8.2 8.2 0 1 0 -16.4 0Z"),
            L(Stroke, "M5.4 7.2A8.2 8.2 0 1 1 3.8 12"),
            L(Stroke, "M5.1 3.3L5.4 7.3L9.4 7.1"),
            L(AccentStroke, "M12 8L12 12L14.8 13.8"),
        )
    )

    val Update = AboIcon(
        name = "update",
        label = "تحديث",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z"),
            L(Stroke, "M4.5 9.3A8 8 0 0 1 19.5 9.3"),
            L(Stroke, "M21.2 5.7L19.5 9.3L15.9 7.6"),
            L(Stroke, "M19.5 14.7A8 8 0 0 1 4.5 14.7"),
            L(Stroke, "M2.8 18.3L4.5 14.7L8.1 16.4"),
            L(AccentStroke, "M12 8.2L12 15"),
            L(AccentStroke, "M9.2 12.6L12 15.4L14.8 12.6"),
        )
    )

    val Lock = AboIcon(
        name = "lock",
        label = "قفل",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M7.1 10H16.9A2.6 2.6 0 0 1 19.5 12.6V18.4A2.6 2.6 0 0 1 16.9 21H7.1A2.6 2.6 0 0 1 4.5 18.4V12.6A2.6 2.6 0 0 1 7.1 10Z"),
            L(Stroke, "M7.1 10H16.9A2.6 2.6 0 0 1 19.5 12.6V18.4A2.6 2.6 0 0 1 16.9 21H7.1A2.6 2.6 0 0 1 4.5 18.4V12.6A2.6 2.6 0 0 1 7.1 10Z"),
            L(Stroke, "M8 10V7.5A4 4 0 0 1 16 7.5V10"),
            L(AccentFill, "M10.45 14.6a1.55 1.55 0 1 0 3.1 0a1.55 1.55 0 1 0 -3.1 0Z"),
            L(AccentStroke, "M12 15.4L12 17.6"),
        )
    )

    val Fingerprint = AboIcon(
        name = "fingerprint",
        label = "بصمة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M5.8 7.4A8 8 0 0 1 18.2 7.4"),
            L(Stroke, "M4.3 13.2A7.8 7.8 0 0 1 4.6 10.4"),
            L(Stroke, "M7.4 20A12.8 12.8 0 0 1 6.6 15.4V14.6A5.4 5.4 0 0 1 17.4 14.6V15.6"),
            L(Stroke, "M10.2 21A10.6 10.6 0 0 1 9.4 17V14.8A2.6 2.6 0 0 1 14.6 14.8V17.2A9 9 0 0 0 15.2 20.4"),
            L(AccentStroke, "M12 14.9V17.4A7.6 7.6 0 0 0 12.8 20.8"),
            L(Stroke, "M19.7 12A9 9 0 0 1 19.9 13.6"),
        )
    )

    val Settings = AboIcon(
        name = "settings",
        label = "الإعدادات",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M10.34 5.1L10.61 2.7A9.4 9.4 0 0 1 13.39 2.7L13.66 5.1A7.1 7.1 0 0 1 15.71 5.95L17.59 4.44A9.4 9.4 0 0 1 19.56 6.41L18.05 8.29A7.1 7.1 0 0 1 18.9 10.34L21.3 10.61A9.4 9.4 0 0 1 21.3 13.39L18.9 13.66A7.1 7.1 0 0 1 18.05 15.71L19.56 17.59A9.4 9.4 0 0 1 17.59 19.56L15.71 18.05A7.1 7.1 0 0 1 13.66 18.9L13.39 21.3A9.4 9.4 0 0 1 10.61 21.3L10.34 18.9A7.1 7.1 0 0 1 8.29 18.05L6.41 19.56A9.4 9.4 0 0 1 4.44 17.59L5.95 15.71A7.1 7.1 0 0 1 5.1 13.66L2.7 13.39A9.4 9.4 0 0 1 2.7 10.61L5.1 10.34A7.1 7.1 0 0 1 5.95 8.29L4.44 6.41A9.4 9.4 0 0 1 6.41 4.44L8.29 5.95A7.1 7.1 0 0 1 10.34 5.1Z"),
            L(Stroke, "M10.34 5.1L10.61 2.7A9.4 9.4 0 0 1 13.39 2.7L13.66 5.1A7.1 7.1 0 0 1 15.71 5.95L17.59 4.44A9.4 9.4 0 0 1 19.56 6.41L18.05 8.29A7.1 7.1 0 0 1 18.9 10.34L21.3 10.61A9.4 9.4 0 0 1 21.3 13.39L18.9 13.66A7.1 7.1 0 0 1 18.05 15.71L19.56 17.59A9.4 9.4 0 0 1 17.59 19.56L15.71 18.05A7.1 7.1 0 0 1 13.66 18.9L13.39 21.3A9.4 9.4 0 0 1 10.61 21.3L10.34 18.9A7.1 7.1 0 0 1 8.29 18.05L6.41 19.56A9.4 9.4 0 0 1 4.44 17.59L5.95 15.71A7.1 7.1 0 0 1 5.1 13.66L2.7 13.39A9.4 9.4 0 0 1 2.7 10.61L5.1 10.34A7.1 7.1 0 0 1 5.95 8.29L4.44 6.41A9.4 9.4 0 0 1 6.41 4.44L8.29 5.95A7.1 7.1 0 0 1 10.34 5.1Z"),
            L(AccentSoft, "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z"),
            L(AccentStroke, "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z"),
        )
    )

    val Bell = AboIcon(
        name = "bell",
        label = "تنبيه",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 16.5V11A6 6 0 0 1 18 11V16.5L19.5 18.5H4.5Z"),
            L(Stroke, "M6 16.5V11A6 6 0 0 1 18 11V16.5L19.5 18.5H4.5Z"),
            L(Stroke, "M12 3L12 5"),
            L(AccentStroke, "M10 20.6A2 2 0 0 0 14 20.6"),
        )
    )

    val Success = AboIcon(
        name = "success",
        label = "نجاح",
        group = "الحالات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
            L(Stroke, "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
            L(AccentStroke, "M8 12.3L10.8 15L16.2 9.6"),
        )
    )

    val Warning = AboIcon(
        name = "warning",
        label = "تحذير",
        group = "الحالات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M10.3 4.3A2 2 0 0 1 13.7 4.3L21.2 17.2A2 2 0 0 1 19.5 20.2H4.5A2 2 0 0 1 2.8 17.2Z"),
            L(Stroke, "M10.3 4.3A2 2 0 0 1 13.7 4.3L21.2 17.2A2 2 0 0 1 19.5 20.2H4.5A2 2 0 0 1 2.8 17.2Z"),
            L(AccentStroke, "M12 9.6L12 13.6"),
            L(AccentFill, "M10.85 16.7a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0Z"),
        )
    )

    val Info = AboIcon(
        name = "info",
        label = "معلومات",
        group = "الحالات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
            L(Stroke, "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
            L(AccentStroke, "M12 11L12 16.4"),
            L(AccentFill, "M10.85 7.8a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0Z"),
        )
    )

    val Undo = AboIcon(
        name = "undo",
        label = "تراجع",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = true,
        layers = listOf(
            L(Stroke, "M4 9.5H14.5A5.5 5.5 0 0 1 14.5 20.5H10"),
            L(AccentStroke, "M8.5 5L4 9.5L8.5 14"),
        )
    )

    val Note = AboIcon(
        name = "note",
        label = "ملاحظة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M5 5.5A2 2 0 0 1 7 3.5H17A2 2 0 0 1 19 5.5V14.5L14 20.5H7A2 2 0 0 1 5 18.5Z"),
            L(Stroke, "M5 5.5A2 2 0 0 1 7 3.5H17A2 2 0 0 1 19 5.5V14.5L14 20.5H7A2 2 0 0 1 5 18.5Z"),
            L(Stroke, "M19 14.5H15.5A1.5 1.5 0 0 0 14 16V20.5"),
            L(AccentStroke, "M8.5 8.5L15.5 8.5"),
            L(AccentStroke, "M8.5 12L13 12"),
        )
    )

    val Document = AboIcon(
        name = "document",
        label = "مستند PDF",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H18.5V8Z"),
            L(Stroke, "M13.5 3H6.5A1.5 1.5 0 0 0 5 4.5V19.5A1.5 1.5 0 0 0 6.5 21H18.5V8Z"),
            L(Stroke, "M13.5 3V6.5A1.5 1.5 0 0 0 15 8H18.5"),
            L(AccentStroke, "M8 12L15.5 12"),
            L(AccentStroke, "M8 15.5L15.5 15.5"),
            L(AccentStroke, "M8 19L12 19"),
        )
    )

    val Image = AboIcon(
        name = "image",
        label = "صورة",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M6 4.5H18A2.5 2.5 0 0 1 20.5 7V17A2.5 2.5 0 0 1 18 19.5H6A2.5 2.5 0 0 1 3.5 17V7A2.5 2.5 0 0 1 6 4.5Z"),
            L(Stroke, "M6 4.5H18A2.5 2.5 0 0 1 20.5 7V17A2.5 2.5 0 0 1 18 19.5H6A2.5 2.5 0 0 1 3.5 17V7A2.5 2.5 0 0 1 6 4.5Z"),
            L(Stroke, "M4.2 17.6L8.6 13.2L12.4 17L15 14.4L19.8 19"),
            L(AccentFill, "M13.6 9.3a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0 -3.6 0Z"),
        )
    )

    val Backspace = AboIcon(
        name = "backspace",
        label = "مسح",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = true,
        layers = listOf(
            L(Soft, "M8.6 5H18.5A2 2 0 0 1 20.5 7V17A2 2 0 0 1 18.5 19H8.6A1.5 1.5 0 0 1 7.5 18.5L3 12L7.5 5.5A1.5 1.5 0 0 1 8.6 5Z"),
            L(Stroke, "M8.6 5H18.5A2 2 0 0 1 20.5 7V17A2 2 0 0 1 18.5 19H8.6A1.5 1.5 0 0 1 7.5 18.5L3 12L7.5 5.5A1.5 1.5 0 0 1 8.6 5Z"),
            L(AccentStroke, "M11.6 9.6L16.4 14.4"),
            L(AccentStroke, "M16.4 9.6L11.6 14.4"),
        )
    )

    val Star = AboIcon(
        name = "star",
        label = "الأفضل",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(AccentSoft, "M12 3.6L14.53 9.12L20.56 9.82L16.09 13.93L17.29 19.88L12 16.9L6.71 19.88L7.91 13.93L3.44 9.82L9.47 9.12Z"),
            L(AccentStroke, "M12 3.6L14.53 9.12L20.56 9.82L16.09 13.93L17.29 19.88L12 16.9L6.71 19.88L7.91 13.93L3.44 9.82L9.47 9.12Z"),
        )
    )

    val Sparkle = AboIcon(
        name = "sparkle",
        label = "جديد",
        group = "الإجراءات",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(AccentFill, "M10.5 5.8C12.08 11.42 12.08 11.42 17.7 13C12.08 14.58 12.08 14.58 10.5 20.2C8.92 14.58 8.92 14.58 3.3 13C8.92 11.42 8.92 11.42 10.5 5.8Z"),
            L(Fill, "M18.2 2.3C18.84 4.56 18.84 4.56 21.1 5.2C18.84 5.84 18.84 5.84 18.2 8.1C17.56 5.84 17.56 5.84 15.3 5.2C17.56 4.56 17.56 4.56 18.2 2.3Z"),
        )
    )

    val Sun = AboIcon(
        name = "sun",
        label = "فاتح",
        group = "المظهر",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(AccentSoft, "M7.8 12a4.2 4.2 0 1 0 8.4 0a4.2 4.2 0 1 0 -8.4 0Z"),
            L(AccentStroke, "M7.8 12a4.2 4.2 0 1 0 8.4 0a4.2 4.2 0 1 0 -8.4 0Z"),
            L(Stroke, "M12 5L12 2.8M16.95 7.05L18.51 5.49M19 12L21.2 12M16.95 16.95L18.51 18.51M12 19L12 21.2M7.05 16.95L5.49 18.51M5 12L2.8 12M7.05 7.05L5.49 5.49"),
        )
    )

    val Moon = AboIcon(
        name = "moon",
        label = "داكن",
        group = "المظهر",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M20 14.6A8.5 8.5 0 1 1 9.4 4A6.8 6.8 0 0 0 20 14.6Z"),
            L(Stroke, "M20 14.6A8.5 8.5 0 1 1 9.4 4A6.8 6.8 0 0 0 20 14.6Z"),
            L(AccentFill, "M17.4 3C17.93 4.87 17.93 4.87 19.8 5.4C17.93 5.93 17.93 5.93 17.4 7.8C16.87 5.93 16.87 5.93 15 5.4C16.87 4.87 16.87 4.87 17.4 3Z"),
        )
    )

    val ThemeAuto = AboIcon(
        name = "theme_auto",
        label = "حسب النظام",
        group = "المظهر",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M3.4 12a8.6 8.6 0 1 0 17.2 0a8.6 8.6 0 1 0 -17.2 0Z"),
            L(AccentFill, "M12 3.4A8.6 8.6 0 0 1 12 20.6Z"),
        )
    )

    val Palette = AboIcon(
        name = "palette",
        label = "معرض التصميم",
        group = "المظهر",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M12 3.5A8.5 8.5 0 0 0 12 20.5C13.4 20.5 14 19.4 13.5 18.3C13 17.2 13.7 16 15 16H17A3.5 3.5 0 0 0 20.5 12.5C20.5 7.5 16.7 3.5 12 3.5Z"),
            L(Stroke, "M12 3.5A8.5 8.5 0 0 0 12 20.5C13.4 20.5 14 19.4 13.5 18.3C13 17.2 13.7 16 15 16H17A3.5 3.5 0 0 0 20.5 12.5C20.5 7.5 16.7 3.5 12 3.5Z"),
            L(AccentFill, "M6.55 11.6a1.35 1.35 0 1 0 2.7 0a1.35 1.35 0 1 0 -2.7 0Z"),
            L(AccentFill, "M9.05 7.6a1.35 1.35 0 1 0 2.7 0a1.35 1.35 0 1 0 -2.7 0Z"),
            L(AccentFill, "M13.55 7.9a1.35 1.35 0 1 0 2.7 0a1.35 1.35 0 1 0 -2.7 0Z"),
        )
    )

    val ArrowBack = AboIcon(
        name = "arrow_back",
        label = "رجوع",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = true,
        layers = listOf(
            L(Stroke, "M19.5 12L4.8 12"),
            L(Stroke, "M10.8 5.8L4.5 12L10.8 18.2"),
        )
    )

    val ChevronEnd = AboIcon(
        name = "chevron_end",
        label = "التالي",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = true,
        layers = listOf(
            L(Stroke, "M9.5 5.5L16 12L9.5 18.5"),
        )
    )

    val ChevronStart = AboIcon(
        name = "chevron_start",
        label = "السابق",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = true,
        layers = listOf(
            L(Stroke, "M14.5 5.5L8 12L14.5 18.5"),
        )
    )

    val ChevronDown = AboIcon(
        name = "chevron_down",
        label = "قائمة",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M6 9.5L12 15.5L18 9.5"),
        )
    )

    val ChevronUp = AboIcon(
        name = "chevron_up",
        label = "طيّ",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M6 14.5L12 8.5L18 14.5"),
        )
    )

    val Close = AboIcon(
        name = "close",
        label = "إغلاق",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M6.5 6.5L17.5 17.5"),
            L(Stroke, "M17.5 6.5L6.5 17.5"),
        )
    )

    val Check = AboIcon(
        name = "check",
        label = "تم",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M5 12.5L9.8 17.2L19 7.5"),
        )
    )

    val More = AboIcon(
        name = "more",
        label = "المزيد",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Fill, "M10.3 5.5a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0Z"),
            L(Fill, "M10.3 12a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0Z"),
            L(Fill, "M10.3 18.5a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0 -3.4 0Z"),
        )
    )

    val Grid = AboIcon(
        name = "grid",
        label = "معرض الأيقونات",
        group = "الواجهة",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Stroke, "M5.3 3.5H8.7A1.8 1.8 0 0 1 10.5 5.3V8.7A1.8 1.8 0 0 1 8.7 10.5H5.3A1.8 1.8 0 0 1 3.5 8.7V5.3A1.8 1.8 0 0 1 5.3 3.5Z"),
            L(Stroke, "M15.3 3.5H18.7A1.8 1.8 0 0 1 20.5 5.3V8.7A1.8 1.8 0 0 1 18.7 10.5H15.3A1.8 1.8 0 0 1 13.5 8.7V5.3A1.8 1.8 0 0 1 15.3 3.5Z"),
            L(Stroke, "M5.3 13.5H8.7A1.8 1.8 0 0 1 10.5 15.3V18.7A1.8 1.8 0 0 1 8.7 20.5H5.3A1.8 1.8 0 0 1 3.5 18.7V15.3A1.8 1.8 0 0 1 5.3 13.5Z"),
            L(AccentSoft, "M15.3 13.5H18.7A1.8 1.8 0 0 1 20.5 15.3V18.7A1.8 1.8 0 0 1 18.7 20.5H15.3A1.8 1.8 0 0 1 13.5 18.7V15.3A1.8 1.8 0 0 1 15.3 13.5Z"),
            L(AccentStroke, "M15.3 13.5H18.7A1.8 1.8 0 0 1 20.5 15.3V18.7A1.8 1.8 0 0 1 18.7 20.5H15.3A1.8 1.8 0 0 1 13.5 18.7V15.3A1.8 1.8 0 0 1 15.3 13.5Z"),
        )
    )

    val Home = AboIcon(
        name = "home",
        label = "الرئيسية",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Soft, "M3.5 10.6L11.1 4.3A1.4 1.4 0 0 1 12.9 4.3L20.5 10.6V19A2 2 0 0 1 18.5 21H5.5A2 2 0 0 1 3.5 19Z"),
            L(Stroke, "M3.5 10.6L11.1 4.3A1.4 1.4 0 0 1 12.9 4.3L20.5 10.6V19A2 2 0 0 1 18.5 21H5.5A2 2 0 0 1 3.5 19Z"),
            L(AccentStroke, "M9.5 21V15.5A1.5 1.5 0 0 1 11 14H13A1.5 1.5 0 0 1 14.5 15.5V21"),
        )
    )

    val HomeFill = AboIcon(
        name = "home_fill",
        label = "الرئيسية (محدد)",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Fill, "M3.5 10.6L11.1 4.3A1.4 1.4 0 0 1 12.9 4.3L20.5 10.6V19A2 2 0 0 1 18.5 21H5.5A2 2 0 0 1 3.5 19ZM9.5 21V15.5A1.5 1.5 0 0 1 11 14H13A1.5 1.5 0 0 1 14.5 15.5V21Z", evenOdd = true),
            L(AccentFill, "M10.6 21V16A.9.9 0 0 1 11.5 15.1H12.5A.9.9 0 0 1 13.4 16V21Z"),
        )
    )

    val CustomersFill = AboIcon(
        name = "customers_fill",
        label = "الزبائن (محدد)",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(AccentFill, "M12.5 7.9a3.1 3.1 0 1 0 6.2 0a3.1 3.1 0 1 0 -6.2 0Z"),
            L(AccentFill, "M14.6 14H17A4.6 4.6 0 0 1 21.6 18.6V20.2A.8.8 0 0 1 20.8 21H15Z"),
            L(CutFill, "M4.5 7.8a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z"),
            L(CutStroke, "M3 20.5V19.8A5.5 5.5 0 0 1 8.5 14.3H10.5A5.5 5.5 0 0 1 16 19.8V20.5", width = 3.4f),
            L(Fill, "M6 7.8a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0 -7 0Z"),
            L(Fill, "M3 20.2V19.8A5.5 5.5 0 0 1 8.5 14.3H10.5A5.5 5.5 0 0 1 16 19.8V20.2A.8.8 0 0 1 15.2 21H3.8A.8.8 0 0 1 3 20.2Z"),
        )
    )

    val FactoryFill = AboIcon(
        name = "factory_fill",
        label = "المعامل (محدد)",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Fill, "M3 20V10.5L8 13.5V10.5L13 13.5V9.5H15.5V7H19V20A1 1 0 0 1 18 21H4A1 1 0 0 1 3 20ZM6.6 16H7.6A0.6 0.6 0 0 1 8.2 16.6V17.6A0.6 0.6 0 0 1 7.6 18.2H6.6A0.6 0.6 0 0 1 6 17.6V16.6A0.6 0.6 0 0 1 6.6 16ZM11 16H12A0.6 0.6 0 0 1 12.6 16.6V17.6A0.6 0.6 0 0 1 12 18.2H11A0.6 0.6 0 0 1 10.4 17.6V16.6A0.6 0.6 0 0 1 11 16Z", evenOdd = true),
            L(AccentFill, "M17.25 1.3C18.03 2.22 18.95 3.07 18.95 4.33A1.7 1.7 0 1 1 15.55 4.33C15.55 3.65 15.82 3.14 16.2 2.76C16.25 3.26 16.49 3.56 16.86 3.7C16.93 2.85 16.76 2.12 17.25 1.3Z"),
        )
    )

    val ChartFill = AboIcon(
        name = "chart_fill",
        label = "التقارير (محدد)",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Fill, "M5.4 12.5H6.8A1.4 1.4 0 0 1 8.2 13.9V19.1A1.4 1.4 0 0 1 6.8 20.5H5.4A1.4 1.4 0 0 1 4 19.1V13.9A1.4 1.4 0 0 1 5.4 12.5Z"),
            L(Fill, "M11.3 8H12.7A1.4 1.4 0 0 1 14.1 9.4V19.1A1.4 1.4 0 0 1 12.7 20.5H11.3A1.4 1.4 0 0 1 9.9 19.1V9.4A1.4 1.4 0 0 1 11.3 8Z"),
            L(AccentFill, "M17.2 3.5H18.6A1.4 1.4 0 0 1 20 4.9V19.1A1.4 1.4 0 0 1 18.6 20.5H17.2A1.4 1.4 0 0 1 15.8 19.1V4.9A1.4 1.4 0 0 1 17.2 3.5Z"),
        )
    )

    val SettingsFill = AboIcon(
        name = "settings_fill",
        label = "الإعدادات (محدد)",
        group = "التنقل",
        viewport = 24f,
        stroke = 1.8f,
        autoMirror = false,
        layers = listOf(
            L(Fill, "M10.34 5.1L10.61 2.7A9.4 9.4 0 0 1 13.39 2.7L13.66 5.1A7.1 7.1 0 0 1 15.71 5.95L17.59 4.44A9.4 9.4 0 0 1 19.56 6.41L18.05 8.29A7.1 7.1 0 0 1 18.9 10.34L21.3 10.61A9.4 9.4 0 0 1 21.3 13.39L18.9 13.66A7.1 7.1 0 0 1 18.05 15.71L19.56 17.59A9.4 9.4 0 0 1 17.59 19.56L15.71 18.05A7.1 7.1 0 0 1 13.66 18.9L13.39 21.3A9.4 9.4 0 0 1 10.61 21.3L10.34 18.9A7.1 7.1 0 0 1 8.29 18.05L6.41 19.56A9.4 9.4 0 0 1 4.44 17.59L5.95 15.71A7.1 7.1 0 0 1 5.1 13.66L2.7 13.39A9.4 9.4 0 0 1 2.7 10.61L5.1 10.34A7.1 7.1 0 0 1 5.95 8.29L4.44 6.41A9.4 9.4 0 0 1 6.41 4.44L8.29 5.95A7.1 7.1 0 0 1 10.34 5.1ZM8.9 12a3.1 3.1 0 1 0 6.2 0a3.1 3.1 0 1 0 -6.2 0Z", evenOdd = true),
            L(AccentFill, "M10.5 12a1.5 1.5 0 1 0 3 0a1.5 1.5 0 1 0 -3 0Z"),
        )
    )

    val all: List<AboIcon> = listOf(
        Logo,
        Cylinder,
        CylinderFull,
        CylinderEmpty,
        CylinderCustomer,
        CylinderWarning,
        Flame,
        Valve,
        Sale,
        Payment,
        FactoryPayment,
        Refill,
        Truck,
        Exchange,
        Receipt,
        Ledger,
        Customer,
        Customers,
        CustomerAdd,
        Area,
        Factory,
        Agent,
        Debt,
        Paid,
        Wallet,
        Coins,
        Percent,
        Chart,
        TrendUp,
        TrendDown,
        Profit,
        Calendar,
        DayClose,
        Clock,
        Add,
        Minus,
        Search,
        Filter,
        Sort,
        Edit,
        Delete,
        RestoreTrash,
        Call,
        Whatsapp,
        Message,
        Share,
        Export,
        Import,
        Backup,
        Restore,
        Update,
        Lock,
        Fingerprint,
        Settings,
        Bell,
        Success,
        Warning,
        Info,
        Undo,
        Note,
        Document,
        Image,
        Backspace,
        Star,
        Sparkle,
        Sun,
        Moon,
        ThemeAuto,
        Palette,
        ArrowBack,
        ChevronEnd,
        ChevronStart,
        ChevronDown,
        ChevronUp,
        Close,
        Check,
        More,
        Grid,
        Home,
        HomeFill,
        CustomersFill,
        FactoryFill,
        ChartFill,
        SettingsFill,
    )
}
