pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        maven("https://maven.aliyun.com/repository/public")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        maven("https://maven.aliyun.com/repository/public")
        google()
        mavenCentral()
        // 金标联盟（ITGSA，小米/OPPO/vivo/荣耀）统一「一镜到底」动画套件仓库
        maven("http://nexus.itgsa.com:5566/repository/sharedViewKit/") {
            isAllowInsecureProtocol = true
        }
    }
}

rootProject.name = "LinkGrab"
include(":app")
