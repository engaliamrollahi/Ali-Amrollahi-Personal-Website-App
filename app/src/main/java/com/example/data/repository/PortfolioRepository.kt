package com.example.data.repository

import com.example.data.model.GitHubRepo
import com.example.data.model.GuideSection
import com.example.data.model.ResearchProject
import com.example.data.model.SkillDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class PortfolioRepository {

    val researchProjects: List<ResearchProject> = listOf(
        ResearchProject(
            id = "rp1",
            titleFa = "کنترل تطبیقی توان اکتیو و راکتیو نیروگاه خورشیدی",
            titleEn = "Adaptive active/reactive power control for PV plants",
            summaryFa = "پژوهش دکتری درباره اثر راهبردهای کنترل توان بر پایداری ولتاژ و فرکانس شبکه توزیع دارای نیروگاه خورشیدی.",
            summaryEn = "Doctoral research into power-control strategies for voltage and frequency stability in distribution grids with PV generation.",
            categoryFa = "پژوهش دکتری",
            categoryEn = "Doctoral Research",
            tags = listOf("Power Systems", "PV Plants", "Voltage Stability", "Adaptive Control")
        ),
        ResearchProject(
            id = "rp2",
            titleFa = "پایش و بهره‌برداری نیروگاه خورشیدی",
            titleEn = "Solar plant monitoring & operations",
            summaryFa = "پایش تجهیزات، تحلیل عملکرد، بررسی رخدادها و شناسایی فرصت‌های بهبود قابلیت اطمینان و بهره‌برداری.",
            summaryEn = "Equipment monitoring, performance analysis, event review, and operational improvement.",
            categoryFa = "صنعت انرژی",
            categoryEn = "Energy Operations",
            tags = listOf("Solar Energy", "Monitoring", "Reliability", "O&M")
        ),
        ResearchProject(
            id = "rp3",
            titleFa = "تحلیل و مستندسازی فنی",
            titleEn = "Technical analysis & documentation",
            summaryFa = "تبدیل مشاهدات بهره‌برداری به اطلاعات قابل پیگیری برای تصمیم‌گیری و نگهداری.",
            summaryEn = "Turning operational observations into actionable information for maintenance and decisions.",
            categoryFa = "مهندسی کاربردی",
            categoryEn = "Applied Engineering",
            tags = listOf("Technical Reporting", "Diagnostics", "Grid Integration")
        )
    )

    val skillDomains: List<SkillDomain> = listOf(
        SkillDomain(
            id = "sk1",
            titleFa = "سیستم‌های قدرت",
            titleEn = "Power systems",
            descriptionFa = "تحلیل شبکه، پایداری ولتاژ و فرکانس و یکپارچه‌سازی تولید پراکنده.",
            descriptionEn = "Grid analysis, voltage/frequency stability, and distributed generation integration."
        ),
        SkillDomain(
            id = "sk2",
            titleFa = "نیروگاه‌های خورشیدی",
            titleEn = "Solar power plants",
            descriptionFa = "بهره‌برداری، پایش تجهیزات، بررسی رخدادها و بهبود عملکرد.",
            descriptionEn = "Operations, equipment monitoring, event review, and performance improvement."
        ),
        SkillDomain(
            id = "sk3",
            titleFa = "کنترل توان",
            titleEn = "Power control",
            descriptionFa = "کنترل توان اکتیو و راکتیو و راهبردهای تطبیقی در سامانه‌های متصل به شبکه.",
            descriptionEn = "Active/reactive power control and adaptive strategies in grid-connected systems."
        ),
        SkillDomain(
            id = "sk4",
            titleFa = "MATLAB / Simulink",
            titleEn = "MATLAB / Simulink",
            descriptionFa = "ابزارهای هدف برای مدل‌سازی و شبیه‌سازی پژوهش؛ هماهنگ با نیازهای مدلسازی شبکه قدرت.",
            descriptionEn = "Tools intended for research modeling and simulation in power-system stability studies."
        )
    )

    val guideSections: List<GuideSection> = listOf(
        GuideSection(
            id = "gd1",
            badgeFa = "اجرای آفلاین و آنلاین",
            badgeEn = "Offline & Live",
            titleFa = "ساختار دوگانه وب‌سایت و اپلیکیشن (نسخه ۶.۰)",
            titleEn = "Unified Standalone Website & Android Structure (v6.0)",
            summaryFa = "کدهای وب‌سایت (HTML, CSS, JS) به‌صورت مستقل در پوشه website/ در ریشه پروژه نگهداری می‌شوند تا هم در مرورگر و گیت‌هاب پیج اجرا شوند و هم در اندروید همگام‌سازی خودکار داشته باشند.",
            summaryEn = "Website files (HTML, CSS, JS) live independently in the root website/ folder for direct browser/GitHub Pages hosting while Gradle syncs them automatically into Android.",
            stepsFa = listOf(
                "پوشه website/ در ریشه پروژه دقیقاً شامل index.html، README.md، assets/ و pages/ است و مستقیم در مرورگر قابل اجراست.",
                "در هنگام بیلد اندروید، تسک syncWebsiteAssets تمام تغییرات پوشه website/ را خودکار به assets/website/ کپی می‌کند.",
                "هر تغییر جدید هم‌زمان در کدهای HTML/CSS/JS وب‌سایت و کدهای Kotlin/Compose اپلیکیشن اعمال می‌شود تا ظاهر هر دو کاملاً یکسان بماند."
            ),
            stepsEn = listOf(
                "The root website/ folder mirrors the GitHub repo (index.html, README.md, assets/, pages/) and opens directly in any browser.",
                "During Android builds, Gradle task syncWebsiteAssets automatically copies website/ into Android assets/website/.",
                "Updates are applied simultaneously to both HTML/CSS/JS and Kotlin/Compose so visual appearance stays 100% consistent."
            )
        ),
        GuideSection(
            id = "gd2",
            badgeFa = "دوزبانه و پوسته",
            badgeEn = "Bilingual & Theme",
            titleFa = "همگام‌سازی زبان (فارسی / انگلیسی) و تم تاریک",
            titleEn = "Synchronized FA/EN Language & Dark/Light Theme",
            summaryFa = "اپلیکیشن و وب‌سایت داخلی هر دو از حالت تاریک مهندسی (#071426) و حالت روشن به همراه تغییر زبان فوری پشتیبانی می‌کنند.",
            summaryEn = "Both the native Android shell and embedded website support the signature #071426 dark theme, light theme, and instant FA/EN switching.",
            stepsFa = listOf(
                "از تب «تنظیمات» می‌توانید زبان کل برنامه و وب‌سایت را بین فارسی (RTL) و انگلیسی (LTR) جابه‌جا کنید.",
                "با تغییر تم در تنظیمات، هم رابط کاربری اندروید و هم صفحات HTML سایت داخلی به‌صورت خودکار هماهنگ می‌شوند."
            ),
            stepsEn = listOf(
                "Switch between Persian (RTL) and English (LTR) in Settings to update both native screens and the embedded website.",
                "Toggling Dark/Light theme automatically synchronizes the Android Material 3 shell and the embedded CSS theme."
            )
        ),
        GuideSection(
            id = "gd3",
            badgeFa = "گیت‌هاب زنده",
            badgeEn = "Live GitHub",
            titleFa = "دریافت زنده مخزن‌های عمومی GitHub",
            titleEn = "Live GitHub Repositories Sync",
            summaryFa = "تب «پروژه‌ها» علاوه بر معرفی پژوهش‌های دکتری و نیروگاه خورشیدی، مخزن‌های عمومی شما را از GitHub API دریافت می‌کند.",
            summaryEn = "The Projects tab displays your doctoral/solar research areas and syncs your public repositories directly from the GitHub API.",
            stepsFa = listOf(
                "با زدن دکمه بروزرسانی در تب پروژه‌ها، لیست مخازن عمومی حساب engaliamrollahi در لحظه دریافت می‌شود.",
                "با لمس هر مخزن، صفحه پروژه در مرورگر یا گیت‌هاب باز می‌شود."
            ),
            stepsEn = listOf(
                "Tap Refresh in the Projects tab to fetch live public repositories for engaliamrollahi.",
                "Tap any repository card to open its full GitHub page."
            )
        )
    )

    suspend fun fetchPublicRepos(): Result<List<GitHubRepo>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://api.github.com/users/engaliamrollahi/repos?sort=updated&per_page=10")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "AliAmrollahi-Android-App")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                error("HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(body)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        GitHubRepo(
                            id = obj.optLong("id"),
                            name = obj.optString("name"),
                            description = obj.optString("description").takeIf { it.isNotBlank() && it != "null" }
                                ?: "مخزن عمومی مهندسی برق و توسعه نرم‌افزار",
                            htmlUrl = obj.optString("html_url"),
                            language = obj.optString("language").takeIf { it.isNotBlank() && it != "null" }
                                ?: "HTML/CSS",
                            stars = obj.optInt("stargazers_count", 0),
                            forks = obj.optInt("forks_count", 0),
                            updatedAt = obj.optString("updated_at").take(10)
                        )
                    )
                }
            }
        }
    }
}
