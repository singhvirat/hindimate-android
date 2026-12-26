package com.hindimate.notifications

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast

class CopyTranslationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val text = intent.getStringExtra(EXTRA_TRANSLATED_TEXT)?.takeIf { it.isNotBlank() } ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("HindiMate Translation", text))
        Toast.makeText(context, "Hindi translation copied", Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_TRANSLATED_TEXT = "extra_translated_text"
    }
}
