package ua.syt0r.kanji.presentation.screen.main.screen.about

interface AboutScreenContract {

    interface ViewModel {
        fun reportUrlClick(url: String)
    }

}

const val EijiGithubLink = "https://github.com/auren0/Eiji"
const val KanjiDojoGithubLink = "https://github.com/syt0r/Kanji-Dojo"
const val GplV3LicenseLink = "https://www.gnu.org/licenses/gpl-3.0.html"