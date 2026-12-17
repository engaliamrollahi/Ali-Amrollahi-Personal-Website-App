package com.example.data.model

enum class WebsitePage(
    val titleFa: String,
    val titleEn: String,
    val assetPath: String,
    val liveUrl: String
) {
    HOME(
        titleFa = "خانه",
        titleEn = "Home",
        assetPath = "file:///android_asset/website/index.html?app=1",
        liveUrl = "https://engaliamrollahi.github.io/index.html"
    ),
    ABOUT(
        titleFa = "درباره من",
        titleEn = "About",
        assetPath = "file:///android_asset/website/pages/about.html?app=1",
        liveUrl = "https://engaliamrollahi.github.io/pages/about.html"
    ),
    PROJECTS(
        titleFa = "پروژه‌ها",
        titleEn = "Projects",
        assetPath = "file:///android_asset/website/pages/projects.html?app=1",
        liveUrl = "https://engaliamrollahi.github.io/pages/projects.html"
    ),
    SKILLS(
        titleFa = "مهارت‌ها",
        titleEn = "Skills",
        assetPath = "file:///android_asset/website/pages/skills.html?app=1",
        liveUrl = "https://engaliamrollahi.github.io/pages/skills.html"
    ),
    CONTACT(
        titleFa = "تماس",
        titleEn = "Contact",
        assetPath = "file:///android_asset/website/pages/contact.html?app=1",
        liveUrl = "https://engaliamrollahi.github.io/pages/contact.html"
    )
}

enum class WebsiteSourceMode(val titleFa: String, val titleEn: String) {
    LOCAL_GITHUB_SOURCE("سورس کامل GitHub (آفلاین و آنی)", "Bundled GitHub Source (Offline & Instant)"),
    LIVE_GITHUB_PAGES("نسخه آنلاین GitHub Pages", "Live GitHub Pages")
}

enum class SiteLanguage(val code: String, val labelFa: String, val labelEn: String) {
    FA("fa", "فارسی (RTL)", "Persian (RTL)"),
    EN("en", "English (LTR)", "English (LTR)")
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

data class ResearchProject(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val categoryFa: String,
    val categoryEn: String,
    val tags: List<String>
)

data class SkillDomain(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String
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
