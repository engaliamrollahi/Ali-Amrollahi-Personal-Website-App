package com.example.data.repository

import com.example.data.model.AcademicProjectItem
import com.example.data.model.EducationItem
import com.example.data.model.ExperienceItem
import com.example.data.model.FeaturedGitHubProject
import com.example.data.model.FieldVisualItem
import com.example.data.model.GitHubRepo
import com.example.data.model.GuideSection
import com.example.data.model.PublicationItem
import com.example.data.model.ResearchProject
import com.example.data.model.ResearchStepItem
import com.example.data.model.SiteNotification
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
            symbol = "博士",
            degreeFa = "دکتری مهندسی برق",
            degreeEn = "PhD in Electrical Engineering",
            fieldFa = "گرایش سیستم‌های قدرت",
            fieldEn = "Power Systems",
            universityFa = "دانشگاه یزد",
            universityEn = "University of Yazd",
            periodFa = "۱۴۰۵ — اکنون",
            periodEn = "2026 — Present",
            statusFa = "در حال تحصیل",
            statusEn = "In Progress",
            isActive = true
        ),
        EducationItem(
            id = "edu_msc",
            symbol = "MSc",
            degreeFa = "کارشناسی ارشد مهندسی برق",
            degreeEn = "MSc in Electrical Engineering",
            fieldFa = "گرایش سیستم‌های قدرت",
            fieldEn = "Power Systems",
            universityFa = "دانشگاه یزد",
            universityEn = "University of Yazd",
            periodFa = "۱۴۰۳ — ۱۴۰۵",
            periodEn = "2024 — 2026",
            statusFa = "فارغ‌التحصیل",
            statusEn = "Graduated",
            isActive = false
        ),
        EducationItem(
            id = "edu_bsc",
            symbol = "BSc",
            degreeFa = "کارشناسی مهندسی برق",
            degreeEn = "BSc in Electrical Engineering",
            fieldFa = "گرایش الکترونیک",
            fieldEn = "Electronics",
            universityFa = "دانشگاه اردکان",
            universityEn = "Ardakan University",
            periodFa = "۱۳۹۷ — ۱۴۰۲",
            periodEn = "2018 — 2023",
            statusFa = "فارغ‌التحصیل",
            statusEn = "Graduated",
            isActive = false
        )
    )

    val experienceItems: List<ExperienceItem> = listOf(
        ExperienceItem(
            id = "exp_solar",
            kind = "solar",
            symbol = "☀",
            eyebrowFa = "نیروگاه خورشیدی",
            eyebrowEn = "SOLAR POWER PLANT",
            titleFa = "مدیریت و بهره‌برداری نیروگاه خورشیدی امید چادرملو",
            titleEn = "Management & Operations — Omid Chadormalu Solar Plant",
            badgeFa = "۱۰ مگاوات",
            badgeEn = "10 MW",
            summaryFa = "فعالیت در مدیریت نیروگاه، اتاق فرمان و کنترل و پیگیری وضعیت عملکرد تجهیزات و رخدادهای عملیاتی.",
            summaryEn = "Working in solar plant management and the control room, tracking equipment performance and operational events.",
            tasksFa = listOf(
                "پایش اینورترها و سامانه مانیتورینگ نیروگاه",
                "عیب‌یابی اولیه ارتباطات و شبکه تجهیزات",
                "بررسی آلارم‌ها، خطاها و افت عملکرد",
                "هماهنگی بازدیدها و تعمیرات پیشگیرانه",
                "پیگیری وضعیت ردیاب‌ها و حالت ایمن در شرایط باد",
                "بازرسی پنل‌ها و ثبت موارد مشکوک به ترک یا آسیب",
                "تهیه گزارش‌های شیفت، روزانه و فنی"
            ),
            tasksEn = listOf(
                "Monitoring inverters and the plant monitoring system",
                "Initial troubleshooting of equipment communications and networks",
                "Reviewing alarms, faults, and performance drops",
                "Coordinating inspections and preventive maintenance",
                "Tracking solar trackers and safe-position behavior in windy conditions",
                "Inspecting panels and recording suspected cracks or damage",
                "Preparing shift, daily, and technical reports"
            )
        ),
        ExperienceItem(
            id = "exp_ccpp",
            kind = "cycle",
            symbol = "⚙",
            eyebrowFa = "نیروگاه حرارتی",
            eyebrowEn = "THERMAL POWER GENERATION",
            titleFa = "نیروگاه سیکل ترکیبی چادرملو",
            titleEn = "Chadormalu Combined-Cycle Power Plant",
            badgeFa = "بهره‌برداری",
            badgeEn = "Operations",
            summaryFa = "تجربه و آشنایی عملیاتی با فرایندهای بهره‌برداری نیروگاه سیکل ترکیبی و تجهیزات اصلی و کمکی.",
            summaryEn = "Operational experience and familiarity with combined-cycle plant processes and main and auxiliary equipment.",
            tasksFa = listOf(
                "فرایند راه‌اندازی، سنکرون، بارگیری و توقف واحد",
                "پایش وضعیت‌های غیرعادی، حفاظت‌ها و تریپ‌ها",
                "سامانه‌های روغن‌کاری و تجهیزات کمکی",
                "کنترل توربین، شیرهای گاورنر و پایش عملکرد واحد"
            ),
            tasksEn = listOf(
                "Unit start-up, synchronization, loading, and shutdown processes",
                "Monitoring abnormal conditions, protections, and trips",
                "Lubrication systems and auxiliary equipment",
                "Turbine control, governor valves, and unit performance monitoring"
            )
        ),
        ExperienceItem(
            id = "exp_instr",
            kind = "instrument",
            symbol = "⌁",
            eyebrowFa = "ابزار دقیق و اتوماسیون",
            eyebrowEn = "INSTRUMENTATION & AUTOMATION",
            titleFa = "ابزار دقیق، کالیبراسیون و پروژه‌های صنعتی",
            titleEn = "Instrumentation, Calibration & Industrial Projects",
            badgeFa = "فنی",
            badgeEn = "Technical",
            summaryFa = "تجربه پروژه‌ای مرتبط با ابزار دقیق و کالیبراسیون در محیط صنعتی، از جمله پروژه مرتبط با واحد احیای مستقیم چادرملو و همکاری مرتبط با شرکت شاخص صنعت کویر.",
            summaryEn = "Project-related experience in instrumentation and calibration in industrial environments, including work associated with Chadormalu's direct-reduction plant and Shakhes Sanat Kavir.",
            tasksFa = listOf(
                "تجهیزات اندازه‌گیری و ابزار دقیق",
                "کالیبراسیون و بررسی صحت اندازه‌گیری",
                "آشنایی با PLC و اتوماسیون صنعتی",
                "سامانه‌های پنوماتیکی و تجهیزات کنترلی"
            ),
            tasksEn = listOf(
                "Measurement equipment and instrumentation",
                "Calibration and measurement accuracy checks",
                "Familiarity with PLCs and industrial automation",
                "Pneumatic systems and control equipment"
            )
        )
    )

    val featuredGitHubProjects: List<FeaturedGitHubProject> = listOf(
        FeaturedGitHubProject(
            id = "gh1",
            iconKey = "chadormalu",
            glyph = "⚙",
            startHex = 0xFF0F766EL,
            endHex = 0xFFA7F3D0L,
            categoryFa = "اپلیکیشن اندروید",
            categoryEn = "Android Application",
            titleFa = "سوپر اپلیکیشن چادرملو",
            titleEn = "Chadormalu Super App",
            descriptionFa = "اپلیکیشن مهندسی و آموزشی برای محیط‌های معدنی و صنعتی، تجهیزات و محتوای تخصصی.",
            descriptionEn = "An engineering and learning app for mining and industrial environments, equipment, and technical content.",
            repoUrl = "https://github.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company"
        ),
        FeaturedGitHubProject(
            id = "gh2",
            iconKey = "war-chess",
            glyph = "♟",
            startHex = 0xFF8B5E3CL,
            endHex = 0xFFE9CDA3L,
            categoryFa = "بازی اندروید",
            categoryEn = "Android Game",
            titleFa = "شطرنج جنگی",
            titleEn = "War Chess",
            descriptionFa = "بازی استراتژیک شطرنج با حالت‌های دوبعدی و سه‌بعدی و شخصی‌سازی ارتش‌ها.",
            descriptionEn = "A strategy chess game featuring 2D and 3D modes and customizable armies.",
            repoUrl = "https://github.com/engaliamrollahi/War-Chess"
        ),
        FeaturedGitHubProject(
            id = "gh3",
            iconKey = "bashghahchi",
            glyph = "✚",
            startHex = 0xFFBE185DL,
            endHex = 0xFFFBCFE8L,
            categoryFa = "سلامت و تناسب اندام",
            categoryEn = "Fitness & Wellness",
            titleFa = "باشگاه‌چی",
            titleEn = "Bashghahchi",
            descriptionFa = "دستیار هوشمند تمرین، تغذیه، برنامه‌ریزی و پیگیری پیشرفت ورزشی.",
            descriptionEn = "An intelligent assistant for workouts, nutrition, planning, and fitness progress.",
            repoUrl = "https://github.com/engaliamrollahi/Bashghahchi"
        ),
        FeaturedGitHubProject(
            id = "gh4",
            iconKey = "moshaereh",
            glyph = "✒",
            startHex = 0xFF7C3AEDL,
            endHex = 0xFFDDD6FEL,
            categoryFa = "بازی واژگانی",
            categoryEn = "Word & Poetry Game",
            titleFa = "مشاعره",
            titleEn = "Moshaereh",
            descriptionFa = "بازی فارسی مشاعره با محور شعر و رقابت واژگانی.",
            descriptionEn = "A Persian poetry game built around verses and word-based competition.",
            repoUrl = "https://github.com/engaliamrollahi/Moshaereh"
        ),
        FeaturedGitHubProject(
            id = "gh5",
            iconKey = "goal-list",
            glyph = "✓",
            startHex = 0xFF2563EBL,
            endHex = 0xFFBFDBFEL,
            categoryFa = "بهره‌وری شخصی",
            categoryEn = "Personal Productivity",
            titleFa = "لیست اهداف",
            titleEn = "Goal List",
            descriptionFa = "برنامه‌ریزی هدف‌ها، زیرمرحله‌ها، ثبت پیشرفت و دستیار هوشمند.",
            descriptionEn = "Goal planning, subtasks, progress tracking, and an intelligent assistant.",
            repoUrl = "https://github.com/engaliamrollahi/Goal-List"
        ),
        FeaturedGitHubProject(
            id = "gh6",
            iconKey = "esm-famil",
            glyph = "آ",
            startHex = 0xFFB45309L,
            endHex = 0xFFFDE68AL,
            categoryFa = "بازی اندروید",
            categoryEn = "Android Game",
            titleFa = "اسم‌فامیل",
            titleEn = "Esm Famil",
            descriptionFa = "نسخه تعاملی بازی کلاسیک اسم‌فامیل با قابلیت‌های هوشمند و بازی گروهی.",
            descriptionEn = "An interactive version of the classic Name-Family game with smart and multiplayer features.",
            repoUrl = "https://github.com/engaliamrollahi/Esm-Famil"
        ),
        FeaturedGitHubProject(
            id = "gh7",
            iconKey = "personal-app",
            glyph = "A",
            startHex = 0xFF0F4C81L,
            endHex = 0xFFBAE6FDL,
            categoryFa = "اندروید و وب",
            categoryEn = "Android & Web",
            titleFa = "اپلیکیشن وب‌سایت شخصی",
            titleEn = "Personal Website App",
            descriptionFa = "پروژه همراه وب‌سایت شخصی برای ارائه سوابق، پروژه‌ها و اطلاعات حرفه‌ای.",
            descriptionEn = "A companion project for presenting professional profile, experience, and projects.",
            repoUrl = "https://github.com/engaliamrollahi/Ali-Amrollahi-Personal-Website-App"
        ),
        FeaturedGitHubProject(
            id = "gh8",
            iconKey = "unhider",
            glyph = "◉",
            startHex = 0xFF475569L,
            endHex = 0xFFCBD5E1L,
            categoryFa = "ابزار ویندوز",
            categoryEn = "Windows Utility",
            titleFa = "UnHider",
            titleEn = "UnHider",
            descriptionFa = "ابزار خط فرمان برای نمایش دوباره فایل‌ها و پوشه‌های مخفی در مسیر جاری.",
            descriptionEn = "A command-line utility to unhide files and folders in the current directory.",
            repoUrl = "https://github.com/engaliamrollahi/UnHider"
        ),
        FeaturedGitHubProject(
            id = "gh9",
            iconKey = "battery",
            glyph = "▰",
            startHex = 0xFF15803DL,
            endHex = 0xFFBBF7D0L,
            categoryFa = "ابزار ویندوز",
            categoryEn = "Windows Utility",
            titleFa = "Battery Health Reporter",
            titleEn = "Battery Health Reporter",
            descriptionFa = "ابزار سبک برای تولید گزارش وضعیت سلامت باتری.",
            descriptionEn = "A lightweight utility that reports battery health information.",
            repoUrl = "https://github.com/engaliamrollahi/Battery.Health.Reporter"
        ),
        FeaturedGitHubProject(
            id = "gh10",
            iconKey = "show-ip",
            glyph = "IP",
            startHex = 0xFF4338CAL,
            endHex = 0xFFC7D2FEL,
            categoryFa = "ابزار شبکه",
            categoryEn = "Network Utility",
            titleFa = "Show IP",
            titleEn = "Show IP",
            descriptionFa = "ابزار ساده برای نمایش آدرس IP سیستم.",
            descriptionEn = "A simple utility for displaying the system IP address.",
            repoUrl = "https://github.com/engaliamrollahi/Show.IP"
        ),
        FeaturedGitHubProject(
            id = "gh11",
            iconKey = "website",
            glyph = "↗",
            startHex = 0xFF0369A1L,
            endHex = 0xFFBAE6FDL,
            categoryFa = "وب‌سایت",
            categoryEn = "Website",
            titleFa = "وب‌سایت شخصی",
            titleEn = "Personal Website",
            descriptionFa = "وب‌سایت رزومه و نمونه‌کارهای مهندسی، انرژی و توسعه نرم‌افزار.",
            descriptionEn = "A portfolio website for engineering, energy, and software development.",
            repoUrl = "https://github.com/engaliamrollahi/EngAliAmrollahi.github.io"
        )
    )

    val academicProjects: List<AcademicProjectItem> = listOf(
        AcademicProjectItem(
            id = "ac1",
            symbol = "⚡",
            titleFa = "دستگاه هوشمند تشخیص",
            titleEn = "Intelligent Detection Device",
            descriptionFa = "پروژه طراحی و ساخت سامانه تشخیص هوشمند.",
            descriptionEn = "Design and development of an intelligent detection system."
        ),
        AcademicProjectItem(
            id = "ac2",
            symbol = "∿",
            titleFa = "مبدل AC–AC",
            titleEn = "AC–AC Converter",
            descriptionFa = "طراحی و بررسی مبدل جریان متناوب به جریان متناوب.",
            descriptionEn = "Design and study of an AC-to-AC converter."
        ),
        AcademicProjectItem(
            id = "ac3",
            symbol = "⌖",
            titleFa = "گزارش موقعیت با پیامک",
            titleEn = "SMS Location Reporting",
            descriptionFa = "سامانه ارسال اطلاعات موقعیت از طریق پیامک.",
            descriptionEn = "A system for sending location information via SMS."
        )
    )

    val skillDomains: List<SkillDomain> = listOf(
        SkillDomain(
            id = "sk1",
            symbol = "☀",
            titleFa = "مدیریت نیروگاه خورشیدی",
            titleEn = "Solar Plant Management",
            descriptionFa = "بهره‌برداری، کنترل، پایش تجهیزات و پیگیری رخدادهای عملیاتی.",
            descriptionEn = "Plant operations, control, equipment monitoring, and event follow-up.",
            tagsFa = listOf("اتاق فرمان", "مانیتورینگ", "نگهداری"),
            tagsEn = listOf("Control room", "Monitoring", "Maintenance")
        ),
        SkillDomain(
            id = "sk2",
            symbol = "⚡",
            titleFa = "مهندسی برق و سیستم‌های قدرت",
            titleEn = "Electrical & Power Systems",
            descriptionFa = "مبانی سیستم قدرت، اتصال منابع تجدیدپذیر و مطالعه پایداری شبکه.",
            descriptionEn = "Power systems fundamentals, renewable integration, and grid stability.",
            tagsFa = listOf("توان اکتیو/راکتیو", "پایداری شبکه"),
            tagsEn = listOf("Active/reactive power", "Grid stability")
        ),
        SkillDomain(
            id = "sk3",
            symbol = "⌁",
            titleFa = "ابزار دقیق و اتوماسیون",
            titleEn = "Instrumentation & Automation",
            descriptionFa = "تجهیزات اندازه‌گیری، کالیبراسیون، PLC و سامانه‌های پنوماتیکی.",
            descriptionEn = "Measurement devices, calibration, PLCs, and pneumatic systems.",
            tagsFa = listOf("کالیبراسیون", "PLC", "پنوماتیک"),
            tagsEn = listOf("Calibration", "PLC", "Pneumatics")
        ),
        SkillDomain(
            id = "sk4",
            symbol = "⌘",
            titleFa = "توسعه اندروید",
            titleEn = "Android Development",
            descriptionFa = "توسعه اپلیکیشن‌های کاربردی و بازی‌های اندرویدی در پروژه‌های شخصی.",
            descriptionEn = "Building practical Android applications and games for personal projects.",
            tagsFa = listOf("اپلیکیشن", "بازی", "Kotlin"),
            tagsEn = listOf("Apps", "Games", "Kotlin")
        ),
        SkillDomain(
            id = "sk5",
            symbol = "⌘",
            titleFa = "توسعه وب",
            titleEn = "Web Development",
            descriptionFa = "طراحی وب‌سایت‌های واکنش‌گرا، HTML، CSS و JavaScript.",
            descriptionEn = "Responsive websites using HTML, CSS, and JavaScript.",
            tagsFa = listOf("HTML", "CSS", "JavaScript"),
            tagsEn = listOf("HTML", "CSS", "JavaScript")
        ),
        SkillDomain(
            id = "sk6",
            symbol = "▤",
            titleFa = "گزارش‌نویسی و تحلیل فنی",
            titleEn = "Technical Reporting & Analysis",
            descriptionFa = "ثبت رخدادها، تدوین گزارش‌های فنی و تحلیل اولیه وضعیت تجهیزات.",
            descriptionEn = "Event logging, technical reports, and initial equipment analysis.",
            tagsFa = listOf("گزارش شیفت", "عیب‌یابی"),
            tagsEn = listOf("Shift reports", "Troubleshooting")
        ),
        SkillDomain(
            id = "sk7",
            symbol = "∿",
            titleFa = "الکترونیک و مبدل‌ها",
            titleEn = "Electronics & Converters",
            descriptionFa = "تجربه آموزشی و پروژه‌ای در مدارهای الکترونیکی و مبدل AC–AC.",
            descriptionEn = "Academic and project experience with electronic circuits and AC–AC conversion.",
            tagsFa = listOf("مدار", "الکترونیک قدرت"),
            tagsEn = listOf("Circuits", "Power electronics")
        ),
        SkillDomain(
            id = "sk8",
            symbol = "⌬",
            titleFa = "پژوهش و مدل‌سازی",
            titleEn = "Research & Modeling",
            descriptionFa = "مسیر پژوهشی در کنترل تطبیقی و مدل‌سازی با MATLAB / Simulink.",
            descriptionEn = "Research direction in adaptive control and MATLAB / Simulink modeling.",
            tagsFa = listOf("پژوهش دکتری", "MATLAB"),
            tagsEn = listOf("PhD research", "MATLAB")
        )
    )

    val fieldVisualItems: List<FieldVisualItem> = listOf(
        FieldVisualItem(
            id = "fv1",
            indexLabel = "01",
            drawableKey = "solar_field",
            titleFa = "نیروگاه خورشیدی",
            titleEn = "Solar Power Plant",
            descriptionFa = "مدیریت، بهره‌برداری و پایش تجهیزات",
            descriptionEn = "Plant management, operations, and equipment monitoring"
        ),
        FieldVisualItem(
            id = "fv2",
            indexLabel = "02",
            drawableKey = "control_room",
            titleFa = "اتاق فرمان و کنترل",
            titleEn = "Control Room & Operations",
            descriptionFa = "پیگیری رخدادها، آلارم‌ها و وضعیت عملکرد",
            descriptionEn = "Event, alarm, and performance monitoring"
        ),
        FieldVisualItem(
            id = "fv3",
            indexLabel = "03",
            drawableKey = "electronics",
            titleFa = "الکترونیک و ابزار دقیق",
            titleEn = "Electronics & Instrumentation",
            descriptionFa = "اندازه‌گیری، کالیبراسیون و مدارهای الکترونیکی",
            descriptionEn = "Measurement, calibration, and electronic circuits"
        ),
        FieldVisualItem(
            id = "fv4",
            indexLabel = "04",
            drawableKey = "control_room",
            titleFa = "نیروگاه سیکل ترکیبی",
            titleEn = "Combined-Cycle Plant",
            descriptionFa = "فرایندهای بهره‌برداری و تجهیزات کمکی",
            descriptionEn = "Plant operations and auxiliary systems"
        )
    )

    val researchProject: ResearchProject = ResearchProject(
        id = "rp1",
        tagFa = "موضوع رساله دکتری",
        tagEn = "PhD Research Topic",
        titleFa = "اثر کنترل تطبیقی توان اکتیو و راکتیو نیروگاه خورشیدی در بهبود پایداری ولتاژ و فرکانس شبکه توزیع",
        titleEn = "The Effect of Adaptive Active and Reactive Power Control of a Solar Power Plant on Improving Voltage and Frequency Stability in a Distribution Network",
        summaryFa = "محورهای پژوهش شامل مدل‌سازی اتصال فتوولتائیک به شبکه توزیع، راهبردهای کنترل P/Q و ارزیابی پاسخ ولتاژ و فرکانس در سناریوهای مختلف است.",
        summaryEn = "The research covers photovoltaic grid integration, P/Q control strategies, and evaluation of voltage and frequency responses under different scenarios.",
        tags = listOf("Adaptive Control", "Active / Reactive Power", "Voltage Stability", "MATLAB / Simulink"),
        steps = listOf(
            ResearchStepItem(
                indexLabel = "01",
                titleFa = "مدل‌سازی شبکه",
                titleEn = "Grid Modeling",
                descriptionFa = "تعریف ساختار و سناریوهای اتصال نیروگاه خورشیدی",
                descriptionEn = "Defining solar plant grid-connection scenarios"
            ),
            ResearchStepItem(
                indexLabel = "02",
                titleFa = "راهبرد کنترلی",
                titleEn = "Control Strategy",
                descriptionFa = "مطالعه روش‌های کنترل تطبیقی توان اکتیو و راکتیو",
                descriptionEn = "Studying adaptive active and reactive power control"
            ),
            ResearchStepItem(
                indexLabel = "03",
                titleFa = "ارزیابی پایداری",
                titleEn = "Stability Evaluation",
                descriptionFa = "بررسی شاخص‌های ولتاژ و فرکانس پس از اعتبارسنجی مدل",
                descriptionEn = "Evaluating voltage and frequency indicators after model validation"
            )
        )
    )

    val publicationItems: List<PublicationItem> = listOf(
        PublicationItem(
            id = "pub1",
            symbol = "✎",
            typeFa = "مقالات",
            typeEn = "ARTICLES",
            titleFa = "مقالات علمی و تخصصی",
            titleEn = "Scientific & Technical Articles",
            descriptionFa = "مقاله‌های منتشرشده یا در حال نگارش در حوزه مهندسی برق، انرژی و فناوری در این قسمت قرار می‌گیرند.",
            descriptionEn = "Published or in-progress articles on electrical engineering, energy, and technology will appear here.",
            statusFa = "آماده افزودن محتوا",
            statusEn = "Ready for content"
        ),
        PublicationItem(
            id = "pub2",
            symbol = "⌁",
            typeFa = "تحقیقات",
            typeEn = "RESEARCH",
            titleFa = "پروژه‌ها و گزارش‌های پژوهشی",
            titleEn = "Research Projects & Reports",
            descriptionFa = "خلاصه تحقیقات، روش‌شناسی، نتایج شبیه‌سازی و گزارش‌های فنی آینده در این بخش ثبت می‌شوند.",
            descriptionEn = "Research summaries, methodologies, simulation results, and future technical reports will be collected here.",
            statusFa = "آماده افزودن محتوا",
            statusEn = "Ready for content"
        ),
        PublicationItem(
            id = "pub3",
            symbol = "◎",
            typeFa = "پایان‌نامه و کنفرانس",
            typeEn = "THESIS & CONFERENCES",
            titleFa = "دستاوردهای دانشگاهی",
            titleEn = "Academic Outputs",
            descriptionFa = "اطلاعات پایان‌نامه، مقاله‌های کنفرانسی، پوسترها و ارائه‌های دانشگاهی بعداً به این قسمت اضافه می‌شوند.",
            descriptionEn = "Thesis details, conference papers, posters, and academic presentations can be added here later.",
            statusFa = "آماده افزودن محتوا",
            statusEn = "Ready for content"
        )
    )

    val siteNotifications: List<SiteNotification> = listOf(
        SiteNotification(
            id = "notif1",
            symbol = "✦",
            titleFa = "به‌روزرسانی نسخه ۱۲",
            titleEn = "Version 12 Update",
            messageFa = "آیکون اصلی برنامه یکپارچه شد و تداخل سربرگ با نوار ساعت و اعلان گوشی به‌طور کامل برطرف گردید.",
            messageEn = "Adaptive launcher icon unified and top header overlap with status bar fixed.",
            metaFa = "اعلان محلی · نسخه ۱۲",
            metaEn = "Local notification · Version 12"
        ),
        SiteNotification(
            id = "notif2",
            symbol = "⚡",
            titleFa = "به‌روزرسانی بخش حرفه‌ای",
            titleEn = "Professional section updated",
            messageFa = "اطلاعات مهندسی، نیروگاه و توسعه نرم‌افزار در دسترس است.",
            messageEn = "Engineering, power-plant, and software development details are available.",
            metaFa = "اعلان محلی · جدید",
            metaEn = "Local notification · New"
        )
    )

    val guideSections: List<GuideSection> = listOf(
        GuideSection(
            id = "gd1",
            badgeFa = "نسخه ۱۲ · اصلاح نمایش و آیکون",
            badgeEn = "Version 12 · Display & Icon Fixes",
            titleFa = "رفع تداخل نوار ساعت و یکپارچه‌سازی آیکون اصلی",
            titleEn = "Safe Status-Bar Padding & Unified Adaptive Icon",
            summaryFa = "در نسخه ۱۲، سربرگ برنامه و تمام صفحات فرعی با فاصله ایمن زیر نوار ساعت، اعلان‌ها و بریدگی دوربین گوشی قرار گرفته‌اند و آیکون تطبیقی لانچر دقیقاً مطابق تصویر اصلی پنل خورشیدی و برج خنک‌کننده تنظیم شده است.",
            summaryEn = "Version 12 adds proper safe-drawing top and cutout insets so the header sits cleanly below the status bar, and updates the adaptive launcher icon to match the exact solar & cooling tower artwork.",
            stepsFa = listOf(
                "پس‌زمینه سربرگ تا زیر نوار وضعیت امتداد می‌یابد تا ظاهر مدرن تمام‌صفحه حفظ شود و نوشته‌ها روی ساعت یا باتری نیفتند.",
                "آیکون صفحه اصلی گوشی و لوگوی داخل سربرگ اکنون از یک منبع تصویر واحد با پس‌زمینه همرنگ (#000329) استفاده می‌کنند.",
                "شماره‌گذاری نسخه به‌صورت عدد طبیعی (نسخه ۱۲، کد ساخت ۱۲) ثبت شده است."
            ),
            stepsEn = listOf(
                "The header surface extends edge-to-edge while logo, title, and buttons sit cleanly below the status bar.",
                "Both the home-screen adaptive icon and the in-app header logo use the exact same solar & cooling tower artwork on #000329.",
                "Natural integer versioning continues at Version 12 (versionCode = 12)."
            )
        ),
        GuideSection(
            id = "gd2",
            badgeFa = "صفحه اصلی و منوی ۲×۳",
            badgeEn = "Unified Home & 2×3 Hub Menu",
            titleFa = "ناوبری یکپارچه بدون تب با منوی شیشه‌ای ۲×۳",
            titleEn = "Tab-Free Home & Full-Screen Icon Grid Menu",
            summaryFa = "تمام ۸ بخش رزومه در یک صفحه اصلی اسکرول‌پذیر قرار دارند و دکمه منو (≡) یک منوی تمام‌صفحه ۲×۳ مشابه زبان اشاره باز می‌کند.",
            summaryEn = "All 8 portfolio sections live on one scrollable Home screen, paired with a clean 2×3 Hub Menu overlay.",
            stepsFa = listOf(
                "برای دسترسی به نمای وب، دستیار جمنای، راهنما، درباره ما و تنظیمات، دکمه منو (≡) بالا را لمس کنید.",
                "کلیدهای سریع پایین منو امکان تغییر آنی تم، زبان فارسی/انگلیسی و اعلان‌ها را فراهم می‌کنند."
            ),
            stepsEn = listOf(
                "Tap the menu icon (≡) to open Web View, Gemini AI, Guide, About, or Settings.",
                "Use the bottom quick chips to switch Theme, Language, or view Alerts."
            )
        ),
        GuideSection(
            id = "gd3",
            badgeFa = "تنظیمات پوشه‌بندی‌شده",
            badgeEn = "Accordion Settings Folders",
            titleFa = "سازماندهی هر تنظیم در پوشه اختصاصی خود",
            titleEn = "Every Control Organized Into 5 Folders",
            summaryFa = "تمام گزینه‌های ظاهری و سیستمی در ۵ پوشه بازشونده مرتب شده‌اند.",
            summaryEn = "All preferences are cleanly grouped inside 5 expandable accordion folders.",
            stepsFa = listOf(
                "پوشه ۱ — ظاهر، قالب و تم: انتخاب قالب فارسی/انگلیسی، تم تاریک/روشن، پیروی از سیستم و کنتراست بالا.",
                "پوشه ۲ — تایپوگرافی و خوانایی: اندازه متن، مقیاس تیترها، فاصله خطوط و کاهش انیمیشن.",
                "پوشه ۳ — نمای وب و همگام‌سازی: سورس آفلاین داخل برنامه یا نسخه آنلاین GitHub Pages و JavaScript.",
                "پوشه ۴ — اعلان‌ها و دستیار هوش مصنوعی: مدیریت اعلان‌های محلی و باز کردن جمنای.",
                "پوشه ۵ — سیستم و به‌روزرسانی: نسخه ۱۲، بررسی آپدیت کم‌حجم گوگل‌پلی و بازنشانی تنظیمات."
            ),
            stepsEn = listOf(
                "Folder 1 — Appearance, Template & Theme",
                "Folder 2 — Typography & Readability",
                "Folder 3 — Web Source & GitHub Sync",
                "Folder 4 — Notifications & Gemini AI",
                "Folder 5 — System, Version 12 & Play Updates"
            )
        ),
        GuideSection(
            id = "gd4",
            badgeFa = "آپدیت و هوش مصنوعی",
            badgeEn = "Updates & Gemini AI",
            titleFa = "دستیار جمنای بدون ورود گوگل و آپدیت کم‌حجم گوگل‌پلی",
            titleEn = "No-Login Gemini AI & Flexible Play Updates",
            summaryFa = "دکمه شناور «✦ AI» همیشه روی صفحه اصلی در دسترس است و از طریق Firebase AI Logic بدون نیاز به لاگین گوگل پاسخ می‌دهد. به‌روزرسانی برنامه نیز به‌صورت سبک از گوگل‌پلی انجام می‌شود.",
            summaryEn = "The floating AI button uses Firebase AI Logic with App Check (no Google Sign-In). Updates use Google Play Flexible In-App Updates.",
            stepsFa = listOf(
                "عبارت‌های فنی مثل 10 MW در حالت فارسی با جهت صحیح چپ‌به‌راست نمایش داده می‌شوند.",
                "سورس مستقل HTML/CSS/JS وب‌سایت در پوشه website/ کاملاً با اپلیکیشن همگام است."
            ),
            stepsEn = listOf(
                "Technical metrics like 10 MW render left-to-right even inside RTL Persian mode.",
                "The standalone /website/ source remains synced with the app."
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
