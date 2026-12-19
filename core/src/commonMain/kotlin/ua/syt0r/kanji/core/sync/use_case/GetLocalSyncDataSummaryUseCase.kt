package ua.syt0r.kanji.core.sync.use_case

import ua.syt0r.kanji.core.sync.SyncDataSummary
import ua.syt0r.kanji.core.user_data.database.UserDataDatabaseContract

interface GetLocalSyncDataSummaryUseCase {
    suspend operator fun invoke(): SyncDataSummary
}

class DefaultGetLocalSyncDataSummaryUseCase(
    private val userDataDatabaseManager: UserDataDatabaseContract.Manager
) : GetLocalSyncDataSummaryUseCase {

    override suspend fun invoke(): SyncDataSummary {
        return userDataDatabaseManager.readTransaction {
            val letterDecksCount = getAllLetterDecks().executeAsList().size
            val vocabDecksCount = getVocabDecks().executeAsList().size
            val reviewsCount = getTotalReviewsCount().executeAsOne()
            SyncDataSummary(
                decksCount = letterDecksCount + vocabDecksCount,
                reviewsCount = reviewsCount
            )
        }
    }

}
