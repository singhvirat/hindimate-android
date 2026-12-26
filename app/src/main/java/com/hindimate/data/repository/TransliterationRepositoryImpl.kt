package com.hindimate.data.repository

import com.hindimate.core.common.AppResult
import com.hindimate.domain.model.IndicLanguage
import com.hindimate.domain.model.TransliterationSuggestion
import com.hindimate.domain.repository.TransliterationProvider
import com.hindimate.domain.repository.TransliterationRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransliterationRepositoryImpl @Inject constructor(
    private val provider: TransliterationProvider
) : TransliterationRepository {

    override suspend fun getSuggestions(
        input: String,
        context: String?
    ): AppResult<List<TransliterationSuggestion>> {
        return getSuggestions(
            input = input,
            targetLanguage = IndicLanguage.HINDI,
            context = context
        )
    }

    override suspend fun getSuggestions(
        input: String,
        targetLanguage: IndicLanguage,
        context: String?
    ): AppResult<List<TransliterationSuggestion>> {
        return try {
            val suggestions = if (targetLanguage == IndicLanguage.HINDI) {
                provider.getSuggestions(
                    input = input,
                    context = context
                )
            } else {
                provider.getSuggestions(
                    input = input,
                    targetLanguage = targetLanguage,
                    context = context
                )
            }
            AppResult.Success(suggestions)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            AppResult.Error(
                message = "Unable to transliterate text right now. Please try again.",
                cause = t
            )
        }
    }
}
