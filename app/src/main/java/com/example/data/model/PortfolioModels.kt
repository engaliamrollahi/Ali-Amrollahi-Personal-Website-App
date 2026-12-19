package com.example.data.model

// Exact 8 tabs mirroring <nav class="main-nav"> in website/index.html
enum class WebsitePage(
    val anchor: String,
    val titleFa: String,
    val titleEn: String,
    val assetPath: String,
    val liveUrl: String
) {
    PROFILE(
        anchor = "profile",
        titleFa = "معرفی",
        titleEn = "Profile",
        assetPath = "file:///android_asset/website/index.html?app=1#profile",
        liveUrl = "https://engaliamrollahi.github.io/#profile"
    ),
    EDUCATION(
        anchor = "education",
        titleFa = "تحصیلات",
        titleEn = "Education",
        assetPath = "file:///android_asset/website/index.html?app=1#education",
        liveUrl = "https://engaliamrollahi.github.io/#education"
    ),
    EXPERIENCE(
        anchor = "experience",
        titleFa = "سوابق",
        titleEn = "Experience",
        assetPath = "file:///android_asset/website/index.html?app=1#experience",
        liveUrl = "https://engaliamrollahi.github.io/#experience"
    ),
    PROJECTS(
        anchor = "projects",
        titleFa = "پروژه‌ها",
        titleEn = "Projects",
        assetPath = "file:///android_asset/website/index.html?app=1#projects",
        liveUrl = "https://engaliamrollahi.github.io/#projects"
    ),
    SKILLS(
        anchor = "skills",
        titleFa = "مهارت‌ها",
        titleEn = "Skills",
        assetPath = "file:///android_asset/website/index.html?app=1#skills",
        liveUrl = "https://engaliamrollahi.github.io/#skills"
    ),
    RESEARCH(
        anchor = "research",
        titleFa = "پژوهش",
        titleEn = "Research",
        assetPath = "file:///android_asset/website/index.html?app=1#research",
        liveUrl = "https://engaliamrollahi.github.io/#research"
    ),
    PUBLICATIONS(
        anchor = "publications",
        titleFa = "مقالات و تحقیقات",
        titleEn = "Articles & Research",
        assetPath = "file:///android_asset/website/index.html?app=1#publications",
        liveUrl = "https://engaliamrollahi.github.io/#publications"
    ),
    CONTACT(
        anchor = "contact",
        titleFa = "ارتباط حرفه‌ای",
        titleEn = "Contact",
        assetPath = "file:///android_asset/website/index.html?app=1#contact",
        liveUrl = "https://engaliamrollahi.github.io/#contact"
    )
}

enum class WebsiteSourceMode(val titleFa: String, val titleEn: String) {
    LOCAL_GITHUB_SOURCE("سورس کامل GitHub (آفلاین و آنی)", "Bundled GitHub Source (Offline & Instant)"),
    LIVE_GITHUB_PAGES("نسخه آنلاین GitHub Pages", "Live GitHub Pages")
}

enum class SiteLanguage(val code: String, val labelFa: String, val labelEn: String) {
    FA("fa", "فارسی", "Persian"),
    EN("en", "English", "English")
}

data class GitHubRepo(
    val id: Long,
    val name: String,
    val description: String,
    val htmlUrl: String,
    val language: String,
    val stars: Int,
    val forks: Int,
    val updatedAt: String
)

data class EducationItem(
    val id: String,
    val symbol: String,
    val degreeFa: String,
    val degreeEn: String,
    val fieldFa: String,
    val fieldEn: String,
    val universityFa: String,
    val universityEn: String,
    val periodFa: String,
    val periodEn: String,
    val statusFa: String,
    val statusEn: String,
    val isActive: Boolean
)

data class ExperienceItem(
    val id: String,
    val kind: String, // "solar" | "cycle" | "instrument"
    val symbol: String,
    val eyebrowFa: String,
    val eyebrowEn: String,
    val titleFa: String,
    val titleEn: String,
    val badgeFa: String,
    val badgeEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val tasksFa: List<String>,
    val tasksEn: List<String>
)

data class FeaturedGitHubProject(
    val id: String,
    val iconKey: String,
    val glyph: String,
    val startHex: Long,
    val endHex: Long,
    val categoryFa: String,
    val categoryEn: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val repoUrl: String
)

data class AcademicProjectItem(
    val id: String,
    val symbol: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String
)

data class FieldVisualItem(
    val id: String,
    val indexLabel: String,
    val drawableKey: String, // "solar_field" | "control_room" | "electronics"
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String
)

data class ResearchStepItem(
    val indexLabel: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String
)

data class ResearchProject(
    val id: String,
    val tagFa: String,
    val tagEn: String,
    val titleFa: String,
    val titleEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val tags: List<String>,
    val steps: List<ResearchStepItem>
)

data class SkillDomain(
    val id: String,
    val symbol: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val tagsFa: List<String>,
    val tagsEn: List<String>
)

data class PublicationItem(
    val id: String,
    val symbol: String,
    val typeFa: String,
    val typeEn: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val statusFa: String,
    val statusEn: String
)

data class SiteNotification(
    val id: String,
    val symbol: String,
    val titleFa: String,
    val titleEn: String,
    val messageFa: String,
    val messageEn: String,
    val metaFa: String,
    val metaEn: String
)

data class GuideSection(
    val id: String,
    val badgeFa: String,
    val badgeEn: String,
    val titleFa: String,
    val titleEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val stepsFa: List<String>,
    val stepsEn: List<String>
)
