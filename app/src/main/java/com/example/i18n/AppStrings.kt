package com.example.i18n

import com.example.data.AchievementId
import com.example.data.AppLanguage
import com.example.data.DailyMissionType
import com.example.data.GameMode
import com.example.data.TargetPropType

object AppStrings {
    const val LINK_SUPPORT_TELEGRAM = "https://t.me/suppforce"
    const val LINK_SUPPORT_RUBIKA = "https://rubika.ir/suppforce"
    const val LINK_CHANNEL_TELEGRAM = "https://t.me/Dr_force1"
    const val LINK_PROMPT_CHANNEL = "https://t.me/ForcePrompt"
    const val LINK_GITHUB = "https://github.com/drforceai-pixel"

    fun formatDigits(value: String, lang: AppLanguage): String {
        if (lang != AppLanguage.FA) return value
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(('۰'.code + (ch - '0')).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun num(value: Int, lang: AppLanguage): String = formatDigits(value.toString(), lang)
    fun num(value: Long, lang: AppLanguage): String = formatDigits(value.toString(), lang)

    fun appName(lang: AppLanguage): String = if (lang == AppLanguage.FA) "نینجاشو" else "NinjaSho"
    fun brandSubtitle(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "دقت. تمرکز. پرتاب." else "PRECISION. FOCUS. STRIKE."

    fun madeBy(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "ساخته شده توسط Dr Force" else "Made by Dr Force"

    fun coins(lang: AppLanguage): String = if (lang == AppLanguage.FA) "سکه" else "Coins"
    fun streak(lang: AppLanguage): String = if (lang == AppLanguage.FA) "استریک" else "Streak"
    fun day(lang: AppLanguage): String = if (lang == AppLanguage.FA) "روز" else "Day"
    fun play(lang: AppLanguage): String = if (lang == AppLanguage.FA) "شروع بازی" else "PLAY"
    fun shop(lang: AppLanguage): String = if (lang == AppLanguage.FA) "فروشگاه" else "ARMORY"
    fun missions(lang: AppLanguage): String = if (lang == AppLanguage.FA) "مأموریت‌ها" else "Missions"
    fun stats(lang: AppLanguage): String = if (lang == AppLanguage.FA) "آمار" else "Stats"
    fun settings(lang: AppLanguage): String = if (lang == AppLanguage.FA) "تنظیمات" else "Settings"
    fun support(lang: AppLanguage): String = if (lang == AppLanguage.FA) "پشتیبانی" else "Support"
    fun back(lang: AppLanguage): String = if (lang == AppLanguage.FA) "بازگشت" else "Back"
    fun claim(lang: AppLanguage): String = if (lang == AppLanguage.FA) "دریافت" else "Claim"
    fun claimed(lang: AppLanguage): String = if (lang == AppLanguage.FA) "دریافت شد" else "Claimed"
    fun free(lang: AppLanguage): String = if (lang == AppLanguage.FA) "رایگان" else "FREE"
    fun owned(lang: AppLanguage): String = if (lang == AppLanguage.FA) "دارم" else "Owned"
    fun equipped(lang: AppLanguage): String = if (lang == AppLanguage.FA) "فعال" else "Equipped"
    fun equip(lang: AppLanguage): String = if (lang == AppLanguage.FA) "انتخاب" else "Equip"
    fun buy(lang: AppLanguage): String = if (lang == AppLanguage.FA) "خرید" else "Buy"
    fun all(lang: AppLanguage): String = if (lang == AppLanguage.FA) "همه" else "All"
    fun loadMore24(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "+۲۴ مورد بیشتر" else "+24 More"

    fun modeTitle(mode: GameMode, lang: AppLanguage): String = when (mode) {
        GameMode.LEVELS -> if (lang == AppLanguage.FA) "مرحله‌ای" else "Levels"
        GameMode.ENDLESS -> if (lang == AppLanguage.FA) "بی‌نهایت" else "Endless"
        GameMode.DAILY -> if (lang == AppLanguage.FA) "چالش روزانه" else "Daily"
        GameMode.TIME_ATTACK -> if (lang == AppLanguage.FA) "زمان‌دار" else "Time Attack"
    }

    fun modeDesc(mode: GameMode, lang: AppLanguage): String = when (mode) {
        GameMode.LEVELS -> if (lang == AppLanguage.FA) "مراحل بی‌نهایت و باس‌فایت" else "Infinite stages & bosses"
        GameMode.ENDLESS -> if (lang == AppLanguage.FA) "یک چرخه پیوسته و پرسرعت" else "Non-stop escalating waves"
        GameMode.DAILY -> if (lang == AppLanguage.FA) "سید مشترک امروز" else "Today's fixed seed"
        GameMode.TIME_ATTACK -> if (lang == AppLanguage.FA) "۶۰ ثانیه هیجان مطلق" else "60s high-speed rush"
    }

    fun tabBlades(lang: AppLanguage): String = if (lang == AppLanguage.FA) "تیغه‌ها" else "Blades"
    fun tabTargets(lang: AppLanguage): String = if (lang == AppLanguage.FA) "هدف‌ها" else "Targets"
    fun tabPowers(lang: AppLanguage): String = if (lang == AppLanguage.FA) "قدرت‌ها" else "Powers"

    fun levelLabel(level: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "مرحله ${num(level, lang)}" else "LEVEL $level"

    fun bossBadge(lang: AppLanguage): String = if (lang == AppLanguage.FA) "باس" else "BOSS"
    fun scoreLabel(lang: AppLanguage): String = if (lang == AppLanguage.FA) "امتیاز" else "SCORE"
    fun bestLabel(lang: AppLanguage): String = if (lang == AppLanguage.FA) "رکورد" else "BEST"
    fun comboLabel(combo: Int, lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "کمبو ${num(combo, lang)}x" else "${combo}x COMBO"

    fun closeCallText(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "نزدیک بود!" else "CLOSE CALL!"

    fun shieldSavedText(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "سپر نجات داد!" else "SHIELD SAVED!"

    fun crackedText(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "ترک خورد!" else "CRACKED!"

    fun slicedText(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "بریده شد!" else "SLICED!"

    fun stageClearText(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "مرحله تمام شد!" else "STAGE CLEAR!"

    fun bossDefeatedText(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "باس شکست خورد!" else "BOSS DEFEATED!"

    fun pause(lang: AppLanguage): String = if (lang == AppLanguage.FA) "توقف" else "Paused"
    fun resume(lang: AppLanguage): String = if (lang == AppLanguage.FA) "ادامه" else "Resume"
    fun restart(lang: AppLanguage): String = if (lang == AppLanguage.FA) "شروع مجدد" else "Restart"
    fun home(lang: AppLanguage): String = if (lang == AppLanguage.FA) "خانه" else "Home"
    fun gameOver(lang: AppLanguage): String = if (lang == AppLanguage.FA) "پایان بازی" else "GAME OVER"
    fun newRecord(lang: AppLanguage): String = if (lang == AppLanguage.FA) "رکورد جدید!" else "NEW RECORD!"
    fun shareCard(lang: AppLanguage): String = if (lang == AppLanguage.FA) "اشتراک کارت" else "Share Card"
    fun playAgain(lang: AppLanguage): String = if (lang == AppLanguage.FA) "بازی دوباره" else "Play Again"

    fun tutorialStep(step: Int, lang: AppLanguage): String = when (step) {
        0 -> if (lang == AppLanguage.FA) "برای پرتاب چاقو صفحه را لمس کن" else "Tap anywhere to throw a knife"
        1 -> if (lang == AppLanguage.FA) "به میوه‌ها بزن تا سکه و امتیاز بگیری" else "Slice fruits & props for bonus coins"
        else -> if (lang == AppLanguage.FA) "با چاقوهای قبلی برخورد نکن!" else "Avoid hitting stuck blades!"
    }

    fun tutorialSkip(lang: AppLanguage): String = if (lang == AppLanguage.FA) "متوجه شدم" else "Got it"
    fun tapToStart(lang: AppLanguage): String = if (lang == AppLanguage.FA) "لمس کن و پرتاب کن" else "Tap to throw"

    fun missionTitle(type: DailyMissionType, target: Int, lang: AppLanguage): String = when (type) {
        DailyMissionType.THROW_KNIVES ->
            if (lang == AppLanguage.FA) "${num(target, lang)} چاقو پرتاب کن" else "Throw $target knives"
        DailyMissionType.CLOSE_CALLS ->
            if (lang == AppLanguage.FA) "${num(target, lang)} پرتاب میلی‌متری (Close Call)" else "Land $target Close Calls"
        DailyMissionType.ROUND_SCORE ->
            if (lang == AppLanguage.FA) "در یک دور امتیاز ${num(target, lang)} بگیر" else "Score $target in one round"
        DailyMissionType.PLAY_ROUNDS ->
            if (lang == AppLanguage.FA) "${num(target, lang)} دور بازی کن" else "Play $target rounds"
    }

    fun achievementTitle(id: AchievementId, lang: AppLanguage): String = when (id) {
        AchievementId.FIRST_STRIKE -> if (lang == AppLanguage.FA) "نخستین ضربه" else "First Strike"
        AchievementId.RAZOR_FOCUS -> if (lang == AppLanguage.FA) "تمرکز تیغه‌ای" else "Razor Focus"
        AchievementId.BOSS_SLAYER -> if (lang == AppLanguage.FA) "قاتل باس" else "Boss Slayer"
        AchievementId.ARCHITECT -> if (lang == AppLanguage.FA) "معمار مراحل" else "Architect"
        AchievementId.COMBO_MASTER -> if (lang == AppLanguage.FA) "استاد کمبو" else "Combo Master"
        AchievementId.TIME_BENDER -> if (lang == AppLanguage.FA) "فرمانروای زمان" else "Time Bender"
        AchievementId.COLLECTOR -> if (lang == AppLanguage.FA) "کلکسیونر" else "Collector"
        AchievementId.RELENTLESS -> if (lang == AppLanguage.FA) "خستگی‌ناپذیر" else "Relentless"
    }

    fun achievementDesc(id: AchievementId, lang: AppLanguage): String = when (id) {
        AchievementId.FIRST_STRIKE ->
            if (lang == AppLanguage.FA) "۱۰ چاقو با موفقیت بزن" else "Hit 10 blades on target"
        AchievementId.RAZOR_FOCUS ->
            if (lang == AppLanguage.FA) "۵ پرتاب Close Call ثبت کن" else "Land 5 Close Calls"
        AchievementId.BOSS_SLAYER ->
            if (lang == AppLanguage.FA) "۱ باس را شکست بده" else "Defeat 1 Boss stage"
        AchievementId.ARCHITECT ->
            if (lang == AppLanguage.FA) "به مرحله ۱۵ برس" else "Reach Level 15"
        AchievementId.COMBO_MASTER ->
            if (lang == AppLanguage.FA) "به کمبو ۶x برس" else "Reach a 6x combo"
        AchievementId.TIME_BENDER ->
            if (lang == AppLanguage.FA) "امتیاز ۴۰۰ در زمان‌دار بگیر" else "Score 400 in Time Attack"
        AchievementId.COLLECTOR ->
            if (lang == AppLanguage.FA) "۳ اسکین هدف داشته باش" else "Own 3 target skins"
        AchievementId.RELENTLESS ->
            if (lang == AppLanguage.FA) "استریک روزانه را به ۳ برسان" else "Reach a 3-day streak"
    }

    fun propName(type: TargetPropType, lang: AppLanguage): String = when (type) {
        TargetPropType.WATERMELON -> if (lang == AppLanguage.FA) "هندوانه" else "Watermelon"
        TargetPropType.APPLE -> if (lang == AppLanguage.FA) "سیب" else "Apple"
        TargetPropType.ORANGE -> if (lang == AppLanguage.FA) "پرتقال" else "Orange"
        TargetPropType.BANANA -> if (lang == AppLanguage.FA) "موز" else "Banana"
        TargetPropType.PINEAPPLE -> if (lang == AppLanguage.FA) "آناناس" else "Pineapple"
        TargetPropType.STRAWBERRY -> if (lang == AppLanguage.FA) "توت‌فرنگی" else "Strawberry"
        TargetPropType.GRAPE -> if (lang == AppLanguage.FA) "انگور" else "Grape"
        TargetPropType.LEMON -> if (lang == AppLanguage.FA) "لیمو" else "Lemon"
        TargetPropType.COCONUT -> if (lang == AppLanguage.FA) "نارگیل" else "Coconut"
        TargetPropType.PEACH -> if (lang == AppLanguage.FA) "هلو" else "Peach"
        TargetPropType.PEAR -> if (lang == AppLanguage.FA) "گلابی" else "Pear"
        TargetPropType.POMEGRANATE -> if (lang == AppLanguage.FA) "انار" else "Pomegranate"
        TargetPropType.WOOD_CRATE -> if (lang == AppLanguage.FA) "جعبه چوبی" else "Wood Crate"
        TargetPropType.CRYSTAL_CORE -> if (lang == AppLanguage.FA) "هسته کریستالی" else "Crystal Core"
    }

    fun shareCaption(score: Int, level: Int, mode: GameMode, lang: AppLanguage): String =
        if (lang == AppLanguage.FA) {
            "در بازی نینجاشو (${modeTitle(mode, lang)}) امتیاز ${num(score, lang)} گرفتم و به مرحله ${num(level, lang)} رسیدم! 🗡️🍎\n${madeBy(lang)}"
        } else {
            "I scored $score and reached Level $level in NinjaSho (${modeTitle(mode, lang)})! 🗡️🍎\n${madeBy(lang)}"
        }

    fun powerDesc(id: String, lang: AppLanguage): String = when (id) {
        "slow_mo" ->
            if (lang == AppLanguage.FA) "سرعت هدف را ۵ ثانیه روی ۰.۴۲x کاهش می‌دهد"
            else "Slows target rotation to 0.42x for 5s"
        else ->
            if (lang == AppLanguage.FA) "یک برخورد مرگبار با چاقو را خنثی می‌کند"
            else "Absorbs one fatal blade collision"
    }

    fun musicSetting(lang: AppLanguage): String = if (lang == AppLanguage.FA) "موسیقی متن" else "Music"
    fun sfxSetting(lang: AppLanguage): String = if (lang == AppLanguage.FA) "افکت‌های صوتی" else "Sound Effects"
    fun hapticSetting(lang: AppLanguage): String = if (lang == AppLanguage.FA) "لرزش (Haptics)" else "Haptics"
    fun languageSetting(lang: AppLanguage): String = if (lang == AppLanguage.FA) "زبان بازی" else "Language"
    fun replayTutorial(lang: AppLanguage): String = if (lang == AppLanguage.FA) "تکرار آموزش" else "Replay Tutorial"
    fun tutorialResetToast(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "آموزش در بازی بعدی نمایش داده می‌شود"
        else "Tutorial will show on your next game"

    fun supportTitle(lang: AppLanguage): String = if (lang == AppLanguage.FA) "پشتیبانی و ارتباط" else "Support & Community"
    fun dailyBonusTitle(lang: AppLanguage): String = if (lang == AppLanguage.FA) "جایزه ورود روزانه" else "Daily Login Bonus"
    fun dailyMissionsTitle(lang: AppLanguage): String = if (lang == AppLanguage.FA) "مأموریت‌های امروز" else "Today's Missions"
    fun achievementsTitle(lang: AppLanguage): String = if (lang == AppLanguage.FA) "دستاوردها" else "Achievements"
    fun notEnoughCoins(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "سکه کافی نیست!" else "Not enough coins!"
    fun offlineBadge(lang: AppLanguage): String =
        if (lang == AppLanguage.FA) "آفلاین · نسخه ۱.۰" else "OFFLINE · v1.0"
}
