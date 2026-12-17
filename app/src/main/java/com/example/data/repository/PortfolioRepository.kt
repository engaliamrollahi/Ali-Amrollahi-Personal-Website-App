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

    val skillKeywords: List<String> = listOf(
        "Power Systems",
        "Photovoltaic Systems",
        "Grid Stability",
        "Adaptive Control",
        "Technical Reporting",
        "MATLAB / Simulink"
    )

    val guideSections: List<GuideSection> = listOf(
        GuideSection(
            id = "gd1",
            badgeFa = "ناوبری یکپارچه (نسخه ۷.۰)",
            badgeEn = "App Navigation (v7.0)",
            titleFa = "انتقال تب‌های سایت به تب‌های اصلی برنامه",
            titleEn = "Website Pages Elevated to Native App Tabs",
            summaryFa = "در نسخه ۷.۰، تمام بخش‌های سایت شامل خانه، درباره من، پروژه‌ها، مهارت‌ها و تماس به تب‌های بومی اپلیکیشن منتقل شده‌اند و صفحه اصلی بدون تب‌های تکراری نمایش داده می‌شود.",
            summaryEn = "In v7.0, Home, About, Projects, Skills, and Contact are elevated directly into Android app tabs while keeping the homepage ultra-clean.",
            stepsFa = listOf(
                "از نوار پایین برنامه می‌توانید مستقیم بین تب‌های «خانه»، «درباره من»، «پروژه‌ها»، «مهارت‌ها» و «تماس» جابه‌جا شوید.",
                "در تب «خانه»، با لمس هر کارت یا دکمه در صفحه اصلی سایت، اپلیکیشن به‌صورت خودکار وارد تب بومی متناظر می‌شود.",
                "تب‌های «جمنای»، «راهنما» و «تنظیمات» نیز در نوار بالای برنامه همیشه با یک لمس در دسترس هستند."
            ),
            stepsEn = listOf(
                "Switch directly among Home, About, Projects, Skills, and Contact from the bottom navigation bar.",
                "Tapping any card on the Home web view automatically navigates to its corresponding native app tab.",
                "Gemini AI, Guide, and Settings are pinned in the top bar for instant one-tap access."
            )
        ),
        GuideSection(
            id = "gd2",
            badgeFa = "هوش مصنوعی بدون لاگین",
            badgeEn = "Gemini AI (No Login)",
            titleFa = "دستیار هوشمند جمنای با Firebase AI Logic",
            titleEn = "Gemini AI Assistant via Firebase AI Logic",
            summaryFa = "ارتباط مستقیم با مدل‌های Gemini از طریق Firebase App Check انجام می‌شود و نیازی به ورود اجباری حساب گوگل یا وارد کردن دستی کلید API ندارد.",
            summaryEn = "Direct streaming access to Gemini models secured by Firebase App Check—no mandatory Google Sign-In or exposed API key.",
            stepsFa = listOf(
                "از نوار بالایی دکمه «جمنای» را بزنید تا دستیار هوشمند مهندسی برق و پرتفولیو باز شود.",
                "سوال خود را به فارسی یا انگلیسی درباره سیستم‌های قدرت، نیروگاه‌های خورشیدی یا پروژه‌ها بپرسید.",
                "در صورت شلوغی یا تاخیر سرور، سیستم به‌صورت خودکار به مدل سریع پشتیبان سوئیچ می‌کند."
            ),
            stepsEn = listOf(
                "Tap Gemini in the top bar to open the bilingual Power Systems & Portfolio assistant.",
                "Ask questions in Persian or English about Ali Amrollahi's research, solar plants, or GitHub work.",
                "Automatic failover switches smoothly to the fast lite model on transient timeouts."
            )
        ),
        GuideSection(
            id = "gd3",
            badgeFa = "آپدیت گوگل‌پلی",
            badgeEn = "Play Updates",
            titleFa = "سیستم به‌روزرسانی کم‌حجم گوگل‌پلی (Flexible Update)",
            titleEn = "Lightweight Google Play In-App Updates",
            summaryFa = "اپلیکیشن از ماژول سبک Google Play App Update با حالت Flexible پشتیبانی می‌کند تا دانلود نسخه‌های جدید در پس‌زمینه و بدون مزاحمت انجام شود.",
            summaryEn = "Uses the lightweight Google Play Core Flexible Update flow so new versions download quietly in the background.",
            stepsFa = listOf(
                "هنگام اجرای برنامه، وضعیت نسخه جدید به‌صورت خودکار از گوگل‌پلی استعلام می‌شود.",
                "همچنین از تب «تنظیمات» یا «درباره من» می‌توانید هر زمان دکمه بررسی آپدیت را بزنید.",
                "پس از دانلود در پس‌زمینه، یک پیام برای نصب فوری و راه‌اندازی مجدد نمایش داده می‌شود."
            ),
            stepsEn = listOf(
                "On startup, the app checks Google Play for newer releases using Flexible Update.",
                "You can also trigger a manual check anytime from Settings or About.",
                "Once downloaded in background, tap the prompt to install and restart seamlessly."
            )
        ),
        GuideSection(
            id = "gd4",
            badgeFa = "ساختار دوگانه وب و اندروید",
            badgeEn = "Dual Web + Android",
            titleFa = "همگام‌سازی هم‌زمان پوشه website/ و برنامه",
            titleEn = "Synchronized /website/ & Android Build",
            summaryFa = "فایل‌های HTML، CSS و JS در پوشه website/ در ریشه پروژه نگه‌داری می‌شوند و Gradle آن‌ها را پیش از هر بیلد با اپلیکیشن همگام می‌کند.",
            summaryEn = "Standalone HTML/CSS/JS live in root /website/ and Gradle's syncWebsiteAssets task syncs them before every Android build.",
            stepsFa = listOf(
                "پوشه website/ مستقیماً در مرورگر و GitHub Pages قابل اجراست.",
                "هر تغییر در ظاهر و بخش‌های برنامه به‌صورت هم‌زمان در وب‌سایت و اپلیکیشن اعمال می‌شود."
            ),
            stepsEn = listOf(
                "The /website/ folder deploys directly to browsers or GitHub Pages.",
                "Every update keeps the standalone web site and Android app visually consistent."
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
