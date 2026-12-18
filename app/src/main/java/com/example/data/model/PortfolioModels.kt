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
        assetPath = "file:///android_asset/website/index.html?app=1#home",
        liveUrl = "https://engaliamrollahi.github.io/#home"
    ),
    ABOUT(
        titleFa = "معرفی و سوابق",
        titleEn = "About",
        assetPath = "file:///android_asset/website/index.html?app=1#profile",
        liveUrl = "https://engaliamrollahi.github.io/#profile"
    ),
    PROJECTS(
        titleFa = "پروژه‌ها",
        titleEn = "Projects",
        assetPath = "file:///android_asset/website/index.html?app=1#projects",
        liveUrl = "https://engaliamrollahi.github.io/#projects"
    ),
    SKILLS(
        titleFa = "مهارت‌ها",
        titleEn = "Skills",
        assetPath = "file:///android_asset/website/index.html?app=1#skills",
        liveUrl = "https://engaliamrollahi.github.io/#skills"
    ),
    CONTACT(
        titleFa = "تماس",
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

data class EducationItem(
    val id: String,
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
    val titleFa: String,
    val titleEn: String,
    val orgSubtitleFa: String,
    val orgSubtitleEn: String,
    val badgeFa: String,
    val badgeEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val tasksFa: List<String>,
    val tasksEn: List<String>
)

data class FeaturedGitHubProject(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val repoUrl: String
)

data class AcademicProjectItem(
    val id: String,
    val kindFa: String,
    val kindEn: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String
)

data class FieldVisualItem(
    val id: String,
    val kicker: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val descriptionEn: String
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
