package com.example.calendar.util

import android.icu.util.ChineseCalendar
import java.util.Calendar

object LunarUtils {
    private val heavenlyStems = arrayOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
    private val earthlyBranches = arrayOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
    private val lunarMonths = arrayOf("正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊")
    private val lunarDays = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    fun getLunarInfo(calendar: Calendar): LunarInfo {
        val cc = ChineseCalendar()
        cc.timeInMillis = calendar.timeInMillis
        val lunarYear = cc.get(ChineseCalendar.EXTENDED_YEAR) - 2637 // convert to lunar year (甲子年起)
        val lunarMonth = cc.get(ChineseCalendar.MONTH) // 0-based, leap months are marked separately
        val lunarDay = cc.get(ChineseCalendar.DAY_OF_MONTH) // 1-30
        val isLeap = cc.get(ChineseCalendar.IS_LEAP_MONTH) == 1

        val lunarYearName = heavenlyStems[(lunarYear - 4) % 10] + earthlyBranches[(lunarYear - 4) % 12]
        val monthName = (if (isLeap) "闰" else "") + lunarMonths[lunarMonth.coerceIn(0, lunarMonths.lastIndex)] + "月"
        val dayName = lunarDays[lunarDay - 1]
        val monthDayText = "$monthName$dayName"

        val festival = getTraditionalFestival(cc, lunarMonth, lunarDay, isLeap)
        val displayText = festival ?: monthDayText

        return LunarInfo(
            lunarYearName = lunarYearName,
            lunarMonthDay = monthDayText,
            isLeapMonth = isLeap,
            festival = festival,
            displayText = displayText
        )
    }

    /**
     * Traditional Chinese festivals (mostly lunar-based).
     * Notes:
     * - We usually don't mark festivals on leap months (闰月) to avoid duplicates.
     * - 除夕 is the last day of 腊月.
     */
    private fun getTraditionalFestival(
        cc: ChineseCalendar,
        lunarMonth0: Int,
        lunarDay: Int,
        isLeap: Boolean
    ): String? {
        if (isLeap) return null

        // lunarMonth0: 0=正月 ... 11=腊月
        return when (lunarMonth0) {
            0 -> when (lunarDay) {
                1 -> "春节"
                15 -> "元宵节"
                else -> null
            }
            4 -> when (lunarDay) {
                5 -> "端午节"
                else -> null
            }
            6 -> when (lunarDay) {
                7 -> "七夕"
                15 -> "中元节"
                else -> null
            }
            7 -> when (lunarDay) {
                15 -> "中秋节"
                else -> null
            }
            8 -> when (lunarDay) {
                9 -> "重阳节"
                else -> null
            }
            11 -> {
                val maxDay = cc.getActualMaximum(ChineseCalendar.DAY_OF_MONTH)
                when (lunarDay) {
                    8 -> "腊八节"
                    23 -> "小年"
                    24 -> "小年"
                    maxDay -> "除夕"
                    else -> null
                }
            }
            else -> null
        }
    }

    data class LunarInfo(
        val lunarYearName: String,
        val lunarMonthDay: String,
        val isLeapMonth: Boolean,
        val festival: String?,
        val displayText: String
    )
}

