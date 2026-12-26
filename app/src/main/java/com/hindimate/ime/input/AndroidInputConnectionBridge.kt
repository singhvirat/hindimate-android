package com.hindimate.ime.input

import android.view.KeyEvent
import android.view.inputmethod.InputConnection

class AndroidInputConnectionBridge(
    private val connectionProvider: () -> InputConnection?
) : InputConnectionBridge {

    override fun getTextBeforeCursor(maxChars: Int): String {
        val ic = connectionProvider() ?: return ""
        return runCatching {
            ic.getTextBeforeCursor(maxChars, 0)?.toString().orEmpty()
        }.getOrDefault("")
    }

    override fun getSelectedText(): String {
        val ic = connectionProvider() ?: return ""
        return runCatching {
            ic.getSelectedText(0)?.toString().orEmpty()
        }.getOrDefault("")
    }

    override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean {
        val ic = connectionProvider() ?: return false
        return runCatching {
            ic.beginBatchEdit()
            val ok = ic.setComposingText(text, newCursorPosition)
            ic.endBatchEdit()
            ok
        }.getOrDefault(false)
    }

    override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
        val ic = connectionProvider() ?: return false
        return runCatching {
            ic.beginBatchEdit()
            val ok = ic.commitText(text, newCursorPosition)
            ic.endBatchEdit()
            ok
        }.getOrDefault(false)
    }

    override fun finishComposingText(): Boolean {
        val ic = connectionProvider() ?: return false
        return runCatching { ic.finishComposingText() }.getOrDefault(false)
    }

    override fun deleteBackward(count: Int): Boolean {
        val ic = connectionProvider() ?: return false
        return runCatching {
            ic.beginBatchEdit()
            val selected = ic.getSelectedText(0)
            val ok = if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingTextInCodePoints(count, 0)
            }
            ic.endBatchEdit()
            ok
        }.getOrDefault(false)
    }

    override fun moveCursor(deltaSteps: Int): Boolean {
        if (deltaSteps == 0) return false
        val ic = connectionProvider() ?: return false
        val keyCode = if (deltaSteps < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        val repeat = kotlin.math.abs(deltaSteps)
        return runCatching {
            repeat(repeat) {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            }
            true
        }.getOrDefault(false)
    }

    override fun performEditorAction(imeAction: Int): Boolean {
        val ic = connectionProvider() ?: return false
        return runCatching { ic.performEditorAction(imeAction) }.getOrDefault(false)
    }

    override fun sendEnterKey(): Boolean {
        val ic = connectionProvider() ?: return false
        return runCatching {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            true
        }.getOrDefault(false)
    }
}
