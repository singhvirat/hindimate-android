package com.hindimate.ime.input

interface InputConnectionBridge {
    fun getTextBeforeCursor(maxChars: Int): String
    fun getSelectedText(): String
    fun setComposingText(text: CharSequence, newCursorPosition: Int = 1): Boolean
    fun commitText(text: CharSequence, newCursorPosition: Int = 1): Boolean
    fun finishComposingText(): Boolean
    fun deleteBackward(count: Int = 1): Boolean
    fun moveCursor(deltaSteps: Int): Boolean
    fun performEditorAction(imeAction: Int): Boolean
    fun sendEnterKey(): Boolean
}
