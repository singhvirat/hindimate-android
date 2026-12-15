package com.hindimate.data.transliteration

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

interface LexiconDataSource {
    fun openHinglishLexicon(): InputStream
    fun openEnglishCommonWords(): InputStream
}

@Singleton
class AssetLexiconDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) : LexiconDataSource {
    override fun openHinglishLexicon(): InputStream {
        return context.assets.open("transliteration/hinglish_lexicon.tsv")
    }

    override fun openEnglishCommonWords(): InputStream {
        return context.assets.open("transliteration/english_common.txt")
    }
}
