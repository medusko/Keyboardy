package com.medusko.keyboardy.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo

/**
 * Enforces privacy boundaries for host editors so Keyboardy never leaks passwords,
 * sensitive fields, or incognito sessions into search queries, history, or usage counters.
 */
object ImePrivacyPolicy {

    private val SAFE_TEXT_VARIATIONS = setOf(
        InputType.TYPE_TEXT_VARIATION_NORMAL,
        InputType.TYPE_TEXT_VARIATION_EMAIL_SUBJECT,
        InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE,
        InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE,
        InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT,
        InputType.TYPE_TEXT_VARIATION_FILTER
    )

    private val SENSITIVE_HINT_WORD_REGEX = Regex(
        """\b(password|passcode|pin|otp|cvv|cvc|secret|passphrase)\b"""
    )

    private val SENSITIVE_HINT_PHRASES = listOf(
        "one-time",
        "one time code",
        "verification code",
        "security code",
        "api key",
        "credit card",
        "card number"
    )

    fun isNoPersonalizedLearning(imeOptions: Int): Boolean {
        return (imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
    }

    fun isNoPersonalizedLearning(info: EditorInfo?): Boolean {
        return info != null && isNoPersonalizedLearning(info.imeOptions)
    }

    fun isSensitiveInputType(inputType: Int): Boolean {
        if (inputType == InputType.TYPE_NULL) return true
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        if (inputClass != InputType.TYPE_CLASS_TEXT) {
            return true
        }
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return variation !in SAFE_TEXT_VARIATIONS
    }

    fun hasSensitiveHint(hintText: CharSequence?): Boolean {
        val hint = hintText?.toString()?.trim()?.lowercase().orEmpty()
        if (hint.isEmpty()) return false
        if (SENSITIVE_HINT_WORD_REGEX.containsMatchIn(hint)) return true
        return SENSITIVE_HINT_PHRASES.any { hint.contains(it) }
    }

    fun shouldAllowAutoRead(
        inputType: Int,
        imeOptions: Int,
        hintText: CharSequence? = null
    ): Boolean {
        if (isNoPersonalizedLearning(imeOptions)) return false
        if (isSensitiveInputType(inputType)) return false
        if (hasSensitiveHint(hintText)) return false
        return true
    }

    fun shouldAllowAutoRead(
        info: EditorInfo?,
        selfPackageName: String? = null,
        forbiddenFieldId: Int = 0
    ): Boolean {
        if (info == null) return false
        if (selfPackageName != null &&
            forbiddenFieldId != 0 &&
            info.packageName == selfPackageName &&
            info.fieldId == forbiddenFieldId
        ) {
            return false
        }
        return shouldAllowAutoRead(info.inputType, info.imeOptions, info.hintText)
    }

    data class EnterKeySpec(
        val label: String,
        val editorActionId: Int?,
        val insertNewline: Boolean
    )

    private val NON_SUGGEST_VARIATIONS = setOf(
        InputType.TYPE_TEXT_VARIATION_PASSWORD,
        InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
        InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
        InputType.TYPE_TEXT_VARIATION_URI,
        InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
        InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
    )

    /**
     * Determines whether offline word suggestions should be displayed in Regular Typing Mode.
     * Blocks passwords, PINs, URIs, emails, explicit no-suggestions flags, and credential hints.
     */
    fun shouldShowTypingSuggestions(
        inputType: Int,
        hintText: CharSequence? = null
    ): Boolean {
        if (inputType == InputType.TYPE_NULL) return false
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        if (inputClass != InputType.TYPE_CLASS_TEXT) return false
        if ((inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0) return false
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        if (variation in NON_SUGGEST_VARIATIONS) return false
        if (hasSensitiveHint(hintText)) return false
        return true
    }

    fun shouldShowTypingSuggestions(info: EditorInfo?): Boolean {
        if (info == null) return false
        return shouldShowTypingSuggestions(info.inputType, info.hintText)
    }

    /**
     * Resolves the bottom-right Enter / IME action key appearance and behavior for Regular Typing Mode.
     */
    fun resolveEnterAction(
        inputType: Int,
        imeOptions: Int,
        customActionLabel: CharSequence? = null
    ): EnterKeySpec {
        val isMultiLine = (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (isMultiLine && noEnterAction) {
            return EnterKeySpec(label = "↵", editorActionId = null, insertNewline = true)
        }

        val action = imeOptions and EditorInfo.IME_MASK_ACTION
        val custom = customActionLabel?.toString()?.trim().orEmpty()
        if (custom.isNotEmpty() && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            return EnterKeySpec(label = custom.take(8), editorActionId = action, insertNewline = false)
        }

        return when (action) {
            EditorInfo.IME_ACTION_SEND -> EnterKeySpec("Send", EditorInfo.IME_ACTION_SEND, false)
            EditorInfo.IME_ACTION_SEARCH -> EnterKeySpec("Search", EditorInfo.IME_ACTION_SEARCH, false)
            EditorInfo.IME_ACTION_GO -> EnterKeySpec("Go", EditorInfo.IME_ACTION_GO, false)
            EditorInfo.IME_ACTION_NEXT -> EnterKeySpec("Next", EditorInfo.IME_ACTION_NEXT, false)
            EditorInfo.IME_ACTION_DONE -> EnterKeySpec("Done", EditorInfo.IME_ACTION_DONE, false)
            else -> EnterKeySpec("↵", null, insertNewline = isMultiLine)
        }
    }

    fun resolveEnterAction(info: EditorInfo?): EnterKeySpec {
        if (info == null) {
            return EnterKeySpec("↵", null, insertNewline = false)
        }
        return resolveEnterAction(info.inputType, info.imeOptions, info.actionLabel)
    }
}
