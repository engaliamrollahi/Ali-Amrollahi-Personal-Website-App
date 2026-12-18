package com.example.data.repository

import com.example.data.model.AcademicProjectItem
import com.example.data.model.EducationItem
import com.example.data.model.ExperienceItem
import com.example.data.model.FeaturedGitHubProject
import com.example.data.model.FieldVisualItem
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

    val educationItems: List<EducationItem> = listOf(
        EducationItem(
            id = "edu_phd",
            degreeFa = "دکتری",
            degreeEn = "PhD",
            fieldFa = "مهندسی برق ـ سیستم‌های قدرت",
            fieldEn = "Electrical Engineering — Power Systems",
            universityFa = "دانشگاه یزد",
            universityEn = "University of Yazd",
            periodFa = "۱۴۰۵ تا کنون",
            periodEn = "2026–Present",
            statusFa = "در حال تحصیل",
            statusEn = "In Progress",
            isActive = true
        ),
        EducationItem(
            id = "edu_msc",
            degreeFa = "کارشناسی ارشد",
            degreeEn = "M.Sc.",
            fieldFa = "مهندسی برق ـ گرایش سیستم‌های قدرت",
            fieldEn = "Electrical Engineering — Power Systems",
            universityFa = "دانشگاه یزد",
            universityEn = "University of Yazd",
            periodFa = "۱۴۰۳ تا ۱۴۰۵",
            periodEn = "2024–2026",
            statusFa = "فارغ‌التحصیل",
            statusEn = "Graduated",
            isActive = false
        ),
        EducationItem(
            id = "edu_bsc",
            degreeFa = "کارشناسی",
            degreeEn = "B.Sc.",
            fieldFa = "مهندسی برق ـ گرایش الکترونیک",
            fieldEn = "Electrical Engineering — Electronics",
            universityFa = "دانشگاه اردکان",
            universityEn = "Ardakan University",
            periodFa = "—",
            periodEn = "—",
            statusFa = "فارغ‌التحصیل",
            statusEn = "Graduated",
            isActive = false
        )
    )

    val experienceItems: List<ExperienceItem> = listOf(
        ExperienceItem(
            id = "exp_solar",
            titleFa = "بهره‌برداری و نگهداری نیروگاه خورشیدی امید چادرملو",
            titleEn = "Omid Chadormalu Solar Power Plant O&M",
            orgSubtitleFa = "نیروگاه خورشیدی مقیاس صنعتی (10 MW · 202 اینورتر) · استان یزد",
            orgSubtitleEn = "Utility-scale PV Plant (10 MW · 202 Inverters) · Yazd Province",
            badgeFa = "تجربه عملیاتی",
            badgeEn = "Operations",
            summaryFa = "فعالیت‌های مرتبط با پایش و عیب‌یابی تجهیزات نیروگاه خورشیدی و پیگیری رخدادهای عملیاتی.",
            summaryEn = "Monitoring and troubleshooting solar power plant equipment and following up on operational events.",
            tasksFa = listOf(
                "پایش وضعیت اینورترها و سامانه مانیتورینگ",
                "پیگیری اختلالات ارتباطی و شبکه تجهیزات",
                "بررسی آلارم‌ها، خطاها و افت عملکرد تجهیزات",
                "همکاری در تعمیرات پیشگیرانه و بازدیدهای فنی",
                "پیگیری وضعیت ردیاب‌ها و حالت ایمن در شرایط باد",
                "ثبت و تدوین گزارش‌های روزانه و فنی",
                "بررسی تجهیزات شست‌وشوی پنل و جک‌های سرویس",
                "بازرسی پنل‌ها و ثبت موارد مشکوک به ترک یا آسیب"
            ),
            tasksEn = listOf(
                "Monitoring inverters and the plant monitoring system",
                "Troubleshooting equipment communications and networking",
                "Investigating alarms, faults, and reduced equipment performance",
                "Supporting preventive maintenance and technical inspections",
                "Monitoring trackers and safe-position operation in windy conditions",
                "Preparing daily and technical reports",
                "Inspecting panel-washing equipment and service jacks",
                "Inspecting panels and recording suspected cracks or damage"
            )
        ),
        ExperienceItem(
            id = "exp_ccpp",
            titleFa = "نیروگاه سیکل ترکیبی چادرملو",
            titleEn = "Chadormalu Combined-Cycle Power Plant",
            orgSubtitleFa = "بهره‌برداری نیروگاهی · توربین گاز، بویلر بازیاب حرارت و توربین بخار",
            orgSubtitleEn = "Power Plant Operations · Gas Turbine, HRSG & Steam Turbine",
            badgeFa = "تجربه نیروگاهی",
            badgeEn = "Power Plant Experience",
            summaryFa = "آشنایی و فعالیت در فضای عملیاتی نیروگاه سیکل ترکیبی و فرایندهای بهره‌برداری تجهیزات اصلی و کمکی.",
            summaryEn = "Experience in a combined-cycle power plant environment and the operation of main and auxiliary systems.",
            tasksFa = listOf(
                "آشنایی با مراحل راه‌اندازی، سنکرون‌کردن، بارگیری و توقف واحد",
                "آشنایی با حفاظت‌ها، تریپ‌ها و پیگیری شرایط غیرعادی",
                "شناخت سامانه‌های روغن‌کاری و تجهیزات کمکی",
                "آشنایی با کنترل توربین، شیرهای گاورنر و پایش عملکرد واحد"
            ),
            tasksEn = listOf(
                "Familiarity with unit startup, synchronization, loading, and shutdown",
                "Familiarity with protections, trips, and abnormal-condition follow-up",
                "Knowledge of lubrication systems and auxiliary equipment",
                "Familiarity with turbine control, governor valves, and unit performance monitoring"
            )
        ),
        ExperienceItem(
            id = "exp_instr",
            titleFa = "ابزار دقیق و کالیبراسیون",
            titleEn = "Instrumentation & Calibration",
            orgSubtitleFa = "واحد احیای مستقیم چادرملو و همکاری با شرکت شاخص صنعت کویر",
            orgSubtitleEn = "Chadormalu DRI Unit & Shakhes Sanat Kavir Collaboration",
            badgeFa = "فنی و صنعتی",
            badgeEn = "Technical & Industrial",
            summaryFa = "تجربه مرتبط با ابزار دقیق، کالیبراسیون، PLC و تجهیزات کنترلی در محیط صنعتی.",
            summaryEn = "Industrial instrumentation, calibration, PLC automation, and process control field work.",
            tasksFa = listOf(
                "ابزار دقیق و تجهیزات اندازه‌گیری",
                "کالیبراسیون و پیگیری صحت اندازه‌گیری",
                "آشنایی با PLC و اتوماسیون صنعتی",
                "سامانه‌های پنوماتیکی و تجهیزات کنترلی"
            ),
            tasksEn = listOf(
                "Instrumentation and measurement devices",
                "Calibration and measurement accuracy verification",
                "PLC systems and industrial automation",
                "Pneumatic systems and control equipment"
            )
        )
    )

    val researchProjects: List<ResearchProject> = listOf(
        ResearchProject(
            id = "rp1",
            titleFa = "اثر کنترل تطبیقی توان اکتیو و راکتیو نیروگاه خورشیدی در بهبود پایداری ولتاژ و فرکانس شبکه توزیع",
            titleEn = "Adaptive Active and Reactive Power Control of Solar Plants to Improve Voltage and Frequency Stability in Distribution Networks",
            summaryFa = "محورهای مورد بررسی: مدل‌سازی اتصال منابع فتوولتائیک، طراحی راهبرد کنترل تطبیقی P/Q، پاسخ ولتاژ و فرکانس، و ارزیابی پایداری پس از اعتبارسنجی مدل.",
            summaryEn = "Doctoral research covering PV grid modeling, adaptive P/Q control strategy design, voltage and frequency response, and post-validation stability evaluation.",
            categoryFa = "پژوهش دکتری · دانشگاه یزد",
            categoryEn = "Doctoral Research · Yazd University",
            tags = listOf("Adaptive Control", "Active / Reactive Power", "Voltage Stability", "MATLAB / Simulink")
        )
    )

    val featuredGitHubProjects: List<FeaturedGitHubProject> = listOf(
        FeaturedGitHubProject(
            id = "gh1",
            titleFa = "سوپر اپلیکیشن چادرملو",
            titleEn = "Chadormalu Mining & Industrial Super App",
            descriptionFa = "اپلیکیشن اندرویدی مهندسی و آموزشی برای مجتمع‌های معدنی و صنعتی؛ شامل کتابخانه فنی، آموزش تجهیزات و ابزارهای هوشمند.",
            descriptionEn = "An engineering and training Android app for mining and industrial operations with a technical library and smart tools.",
            repoUrl = "https://github.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company"
        ),
        FeaturedGitHubProject(
            id = "gh2",
            titleFa = "شطرنج جنگی",
            titleEn = "War Chess",
            descriptionFa = "بازی استراتژیک اندرویدی با صفحه دوبعدی و سه‌بعدی، شخصی‌سازی ارتش‌ها و هوش مصنوعی.",
            descriptionEn = "An Android strategy chess game featuring 2D and 3D boards, army customization, and AI.",
            repoUrl = "https://github.com/engaliamrollahi/War-Chess"
        ),
        FeaturedGitHubProject(
            id = "gh3",
            titleFa = "باشگاه‌چی",
            titleEn = "Bashgahchi",
            descriptionFa = "دستیار هوشمند بدنسازی، تغذیه، برنامه تمرینی و پایش پیشرفت.",
            descriptionEn = "An intelligent assistant for fitness, nutrition, workout planning, and progress tracking.",
            repoUrl = "https://github.com/engaliamrollahi/Bashghahchi"
        ),
        FeaturedGitHubProject(
            id = "gh4",
            titleFa = "مشاعره",
            titleEn = "Moshaereh",
            descriptionFa = "بازی مشاعره فارسی با انتخاب شاعر، رقابت و امکانات هوشمند شعر.",
            descriptionEn = "A Persian poetry game with poet selection, competitive play, and smart poetry features.",
            repoUrl = "https://github.com/engaliamrollahi/Moshaereh"
        ),
        FeaturedGitHubProject(
            id = "gh5",
            titleFa = "لیست اهداف",
            titleEn = "Goal List",
            descriptionFa = "اپلیکیشن برنامه‌ریزی هدف‌ها، زیرمرحله‌ها، آمار پیشرفت و دستیار هوشمند.",
            descriptionEn = "A goal-planning app with subtasks, progress analytics, and an AI assistant.",
            repoUrl = "https://github.com/engaliamrollahi/Goal-List"
        ),
        FeaturedGitHubProject(
            id = "gh6",
            titleFa = "اسم‌فامیل",
            titleEn = "Esm Famil",
            descriptionFa = "بازی فارسی اسم‌فامیل با قابلیت‌های تعاملی و ابزارهای هوشمند.",
            descriptionEn = "A Persian Name–Family word game with interactive features and smart tools.",
            repoUrl = "https://github.com/engaliamrollahi/Esm-Famil"
        ),
        FeaturedGitHubProject(
            id = "gh7",
            titleFa = "اپلیکیشن وب‌سایت شخصی",
            titleEn = "Personal Website App",
            descriptionFa = "اپلیکیشن اندرویدی و محتوای وب‌سایت شخصی مهندسی برق.",
            descriptionEn = "An Android companion app and website content for an electrical engineering portfolio.",
            repoUrl = "https://github.com/engaliamrollahi/Ali-Amrollahi-Personal-Website-App"
        ),
        FeaturedGitHubProject(
            id = "gh8",
            titleFa = "UnHider",
            titleEn = "UnHider",
            descriptionFa = "ابزار ویندوزی برای نمایش دوباره فایل‌ها و پوشه‌های مخفی در مسیر جاری.",
            descriptionEn = "A Windows utility to unhide files and folders in the current directory.",
            repoUrl = "https://github.com/engaliamrollahi/UnHider"
        ),
        FeaturedGitHubProject(
            id = "gh9",
            titleFa = "Battery Health Reporter",
            titleEn = "Battery Health Reporter",
            descriptionFa = "ابزار گزارش وضعیت سلامت باتری.",
            descriptionEn = "A utility that reports battery health status.",
            repoUrl = "https://github.com/engaliamrollahi/Battery.Health.Reporter"
        ),
        FeaturedGitHubProject(
            id = "gh10",
            titleFa = "Show IP",
            titleEn = "Show IP",
            descriptionFa = "ابزار ساده نمایش آدرس IP.",
            descriptionEn = "A simple IP address display utility.",
            repoUrl = "https://github.com/engaliamrollahi/Show.IP"
        ),
        FeaturedGitHubProject(
            id = "gh11",
            titleFa = "وب‌سایت شخصی (EngAliAmrollahi.github.io)",
            titleEn = "Personal Portfolio Website",
            descriptionFa = "وب‌سایت رزومه، سوابق تحصیلی، فعالیت‌های مهندسی و پروژه‌ها.",
            descriptionEn = "Resume, education, engineering experience, and project showcase website.",
            repoUrl = "https://github.com/engaliamrollahi/EngAliAmrollahi.github.io"
        )
    )

    val academicProjects: List<AcademicProjectItem> = listOf(
        AcademicProjectItem(
            id = "ac1",
            kindFa = "پروژه دانشگاهی · الکترونیک",
            kindEn = "Academic · Electronics",
            titleFa = "دستگاه هوشمند تشخیص",
            titleEn = "Intelligent Detection System",
            descriptionFa = "پروژه طراحی و ساخت سامانه تشخیص هوشمند.",
            descriptionEn = "Design and implementation of an intelligent detection system."
        ),
        AcademicProjectItem(
            id = "ac2",
            kindFa = "پروژه دانشگاهی · الکترونیک قدرت",
            kindEn = "Academic · Power Electronics",
            titleFa = "مبدل AC–AC",
            titleEn = "AC–AC Converter",
            descriptionFa = "طراحی و بررسی مبدل جریان متناوب به جریان متناوب.",
            descriptionEn = "Design and study of an AC–AC converter."
        ),
        AcademicProjectItem(
            id = "ac3",
            kindFa = "پروژه دانشگاهی · ارتباطات",
            kindEn = "Academic · Communications",
            titleFa = "گزارش موقعیت از طریق پیامک",
            titleEn = "SMS Location Reporting",
            descriptionFa = "سامانه ارسال اطلاعات موقعیت با پیامک.",
            descriptionEn = "A system that sends location information by SMS."
        ),
        AcademicProjectItem(
            id = "ac4",
            kindFa = "پژوهش دکتری · سیستم‌های قدرت",
            kindEn = "PhD Research · Power Systems",
            titleFa = "کنترل تطبیقی توان اکتیو و راکتیو",
            titleEn = "Adaptive Active/Reactive Power Control",
            descriptionFa = "بررسی اثر کنترل تطبیقی نیروگاه خورشیدی بر پایداری ولتاژ و فرکانس شبکه توزیع.",
            descriptionEn = "Study of adaptive solar-plant control for voltage and frequency stability in a distribution network."
        )
    )

    val fieldVisualItems: List<FieldVisualItem> = listOf(
        FieldVisualItem(
            id = "fv1",
            kicker = "RENEWABLE ENERGY",
            titleFa = "نیروگاه خورشیدی",
            titleEn = "Solar Power Plant",
            descriptionFa = "سامانه فتوولتائیک، آرایه پنل‌ها و اتصال به شبکه",
            descriptionEn = "PV system, solar arrays, and grid interconnection"
        ),
        FieldVisualItem(
            id = "fv2",
            kicker = "COMBINED CYCLE",
            titleFa = "نیروگاه سیکل ترکیبی",
            titleEn = "Combined-Cycle Plant",
            descriptionFa = "بهره‌برداری واحدهای گاز و بخار، سامانه‌های کمکی و کنترل نیروگاه",
            descriptionEn = "Gas & steam units operation, auxiliaries, and plant control"
        ),
        FieldVisualItem(
            id = "fv3",
            kicker = "POWER CONVERSION",
            titleFa = "اینورتر و پایش",
            titleEn = "Inverters & Monitoring",
            descriptionFa = "تبدیل توان، ارتباطات تجهیزات و بررسی وضعیت عملیاتی",
            descriptionEn = "Power conversion, field comms, and operational telemetry"
        ),
        FieldVisualItem(
            id = "fv4",
            kicker = "TRACKER & O&M",
            titleFa = "ردیاب و نگهداری",
            titleEn = "Trackers & O&M",
            descriptionFa = "ردیابی خورشید، وضعیت ایمن و سرویس تجهیزات",
            descriptionEn = "Solar tracking, wind stow safety, and preventive service"
        ),
        FieldVisualItem(
            id = "fv5",
            kicker = "ELECTRONICS",
            titleFa = "الکترونیک و ابزار دقیق",
            titleEn = "Electronics & Instrumentation",
            descriptionFa = "مدار، اندازه‌گیری، کالیبراسیون و کنترل صنعتی",
            descriptionEn = "Circuits, measurement, calibration, and industrial control"
        )
    )

    val skillDomains: List<SkillDomain> = listOf(
        SkillDomain(
            id = "sk1",
            titleFa = "سیستم‌های قدرت",
            titleEn = "Power systems",
            descriptionFa = "پایداری شبکه، اتصال منابع تجدیدپذیر، کنترل توان اکتیو و راکتیو",
            descriptionEn = "Grid stability, renewable integration, active/reactive power control"
        ),
        SkillDomain(
            id = "sk2",
            titleFa = "نیروگاه خورشیدی",
            titleEn = "Solar power plants",
            descriptionFa = "پایش، بهره‌برداری، عیب‌یابی اولیه و نگهداری تجهیزات",
            descriptionEn = "Monitoring, operation, initial troubleshooting, and equipment maintenance"
        ),
        SkillDomain(
            id = "sk3",
            titleFa = "ابزار دقیق و اتوماسیون",
            titleEn = "Instrumentation & Automation",
            descriptionFa = "ابزار دقیق، کالیبراسیون، PLC، پنوماتیک و فرایندهای صنعتی",
            descriptionEn = "Instrumentation, calibration, PLCs, pneumatics, and industrial processes"
        ),
        SkillDomain(
            id = "sk4",
            titleFa = "نرم‌افزار و تحلیل",
            titleEn = "Software & Analysis",
            descriptionFa = "مسیر پژوهشی در MATLAB / Simulink و تحلیل عملکرد سیستم",
            descriptionEn = "Research work with MATLAB / Simulink and system performance analysis"
        )
    )

    val skillKeywords: List<String> = listOf(
        "Power Systems",
        "Photovoltaic Systems (10 MW)",
        "Grid Stability",
        "Adaptive P/Q Control",
        "PLC & Instrumentation",
        "MATLAB / Simulink",
        "Combined-Cycle O&M",
        "Android & Kotlin"
    )

    val guideSections: List<GuideSection> = listOf(
        GuideSection(
            id = "gd1",
            badgeFa = "همگام‌سازی نسخه ۸.۰",
            badgeEn = "Source Sync (v8.0)",
            titleFa = "بروزرسانی کامل مطابق رزومه و ساختار جدید سایت",
            titleEn = "Synced with Updated Single-Page Portfolio Source",
            summaryFa = "در نسخه ۸.۰ تمام محتوای سورس جدید گیت‌هاب (شامل تصویر واقعی، آمار نیروگاه ۱۰ مگاوات / ۲۰۲ اینورتر، جدول تحصیلات، سوابق صنعتی و ۱۱ پروژه گیت‌هاب) همراه با لوگوی رسمی سایت به برنامه اضافه شده است.",
            summaryEn = "v8.0 pulls the full updated GitHub source including portrait photography, 10 MW / 202 inverters specs, Education, Experience, 11 GitHub projects, Academic projects, and the exact favicon logo.",
            stepsFa = listOf(
                "آیکون اپلیکیشن دقیقاً از روی favicon.svg وب‌سایت (#0B1C32 با نشان A فیروزه‌ای-آبی و نقطه بنفش) بازسازی شده است.",
                "تب‌های پایین (خانه، درباره من، پروژه‌ها، مهارت‌ها، تماس) هر بخش از رزومه جدید را به‌صورت بومی و همراه با امکان مشاهده بخش متناظر وب‌سایت نمایش می‌دهند.",
                "در تب «درباره من» می‌توانید سوابق تحصیلی (دکتری/ارشد یزد و کارشناسی اردکان) و سوابق کاری چادرملو را ببینید."
            ),
            stepsEn = listOf(
                "The Android launcher icon and top brand logo match the website favicon.svg (#0B1C32 chevron and purple accent dot).",
                "Bottom tabs (Home, About, Projects, Skills, Contact) display updated resume sections natively with optional anchor-scrolled web view.",
                "The About tab showcases Education history and industrial plant experience at Chadormalu."
            )
        ),
        GuideSection(
            id = "gd2",
            badgeFa = "هوش مصنوعی بدون لاگین",
            badgeEn = "Gemini AI (No Login)",
            titleFa = "دستیار هوشمند جمنای با Firebase AI Logic",
            titleEn = "Gemini AI Assistant via Firebase AI Logic",
            summaryFa = "دستیار هوشمند جمنای با اطلاعات به‌روز رزومه، نیروگاه خورشیدی ۱۰ مگاوات و پروژه‌های گیت‌هاب آموزش داده شده و بدون نیاز به ورود اجباری گوگل پاسخ‌گویی می‌کند.",
            summaryEn = "Knowledge-aware Gemini assistant backed by Firebase App Check—no Google Sign-In required.",
            stepsFa = listOf(
                "از نوار بالایی دکمه «جمنای» را بزنید تا گفت‌وگو با هوش مصنوعی باز شود.",
                "درباره سوابق نیروگاهی چادرملو، پژوهش دکتری یا مخزن‌های اندرویدی سوال بپرسید."
            ),
            stepsEn = listOf(
                "Tap Gemini in the top bar to open the AI engineering assistant.",
                "Ask about Chadormalu solar/CCPP experience, PhD stability research, or GitHub apps."
            )
        ),
        GuideSection(
            id = "gd3",
            badgeFa = "آپدیت گوگل‌پلی",
            badgeEn = "Play Updates",
            titleFa = "سیستم به‌روزرسانی کم‌حجم گوگل‌پلی (Flexible Update)",
            titleEn = "Lightweight Google Play In-App Updates",
            summaryFa = "بررسی و دانلود نسخه‌های جدید به‌صورت سبک در پس‌زمینه از طریق Google Play App Update انجام می‌شود.",
            summaryEn = "Background Flexible Update checks & downloads via Google Play Core.",
            stepsFa = listOf(
                "در تب‌های «تنظیمات» و «درباره من» می‌توانید وضعیت نسخه را مستقیماً بررسی کنید.",
                "پس از دانلود نسخه جدید در پس‌زمینه، بنر نصب سریع در بالای صفحه نمایش داده می‌شود."
            ),
            stepsEn = listOf(
                "Check Play Store update status anytime in Settings or About.",
                "Once downloaded in background, tap the top banner to install and restart."
            )
        )
    )

    suspend fun fetchPublicRepos(): Result<List<GitHubRepo>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://api.github.com/users/engaliamrollahi/repos?sort=updated&per_page=15")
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
                                ?: "HTML/Kotlin",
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
