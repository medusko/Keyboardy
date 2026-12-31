package com.medusko.keyboardy

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import coil.imageLoader
import coil.request.ImageRequest
import com.medusko.keyboardy.prefs.KeyboardScale
import com.medusko.keyboardy.prefs.KeyboardyPrefs
import com.medusko.keyboardy.theme.ThemeMode
import com.medusko.keyboardy.theme.ThemePalette

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: KeyboardyPrefs

    private lateinit var rootScreenContainer: LinearLayout
    private lateinit var topAppBar: LinearLayout
    private lateinit var topBarDivider: View
    private lateinit var rootScrollView: ScrollView
    private lateinit var mainContentContainer: LinearLayout
    private lateinit var adContainer: FrameLayout

    private lateinit var tvAppTitle: TextView
    private lateinit var statusPillContainer: LinearLayout
    private lateinit var statusPillDot: View
    private lateinit var tvStatusPillText: TextView
    private lateinit var btnAboutInfo: ImageButton
    private lateinit var btnToggleTheme: ImageButton

    private lateinit var tvSectionEnablement: TextView
    private lateinit var tvSectionCustomization: TextView
    private lateinit var tvSectionHelp: TextView

    private lateinit var cardSetup: LinearLayout
    private lateinit var setupHeaderRow: LinearLayout
    private lateinit var tvImeStatus: TextView
    private lateinit var tvSetupChevron: TextView
    private lateinit var setupCollapsibleBody: LinearLayout
    private lateinit var tvSetupDesc: TextView
    private lateinit var btnEnableIme: Button
    private var setupCardManuallyExpanded: Boolean = false

    private lateinit var cardScale: LinearLayout
    private lateinit var tvScaleHeader: TextView
    private lateinit var tvScaleDesc: TextView
    private lateinit var btnScaleCompact: TextView
    private lateinit var btnScaleNormal: TextView
    private lateinit var btnScaleLarge: TextView
    private lateinit var btnScaleXLarge: TextView
    private lateinit var tvBottomClearanceLabel: TextView
    private lateinit var btnClearanceMinus: TextView
    private lateinit var btnClearancePlus: TextView

    private lateinit var cardGridScale: LinearLayout
    private lateinit var tvGridScaleHeader: TextView
    private lateinit var tvGridScaleDesc: TextView
    private lateinit var btnGrid1Col: TextView
    private lateinit var btnGrid2Col: TextView
    private lateinit var btnGrid3Col: TextView
    private lateinit var btnGrid4Col: TextView

    private lateinit var cardSandbox: LinearLayout
    private lateinit var tvSandboxHeader: TextView
    private lateinit var tvSandboxDesc: TextView
    private lateinit var sandboxReceivedContainer: LinearLayout
    private lateinit var ivSandboxReceived: ImageView
    private lateinit var tvSandboxReceivedInfo: TextView
    private lateinit var etChatSandbox: EditText

    private lateinit var cardSettings: LinearLayout
    private lateinit var tvSettingsHeader: TextView
    private lateinit var cbRegularTypingMode: CheckBox
    private lateinit var cbAutoReturn: CheckBox
    private lateinit var cbAutoSwitchRegularTyping: CheckBox
    private lateinit var cbAutoReadChat: CheckBox
    private lateinit var cbNsfwMode: CheckBox
    private lateinit var cbFullScreenMode: CheckBox
    private var isSyncingCheckboxes: Boolean = false

    private lateinit var cardThemeMode: LinearLayout
    private lateinit var tvThemeModeHeader: TextView
    private lateinit var tvThemeModeDesc: TextView
    private lateinit var btnThemeSystem: LinearLayout
    private lateinit var rbThemeSystem: RadioButton
    private lateinit var ivThemeSystem: ImageView
    private lateinit var tvThemeSystemTitle: TextView
    private lateinit var tvThemeSystemDesc: TextView
    private lateinit var btnThemeDark: LinearLayout
    private lateinit var rbThemeDark: RadioButton
    private lateinit var ivThemeDark: ImageView
    private lateinit var tvThemeDarkTitle: TextView
    private lateinit var tvThemeDarkDesc: TextView
    private lateinit var btnThemeOled: LinearLayout
    private lateinit var rbThemeOled: RadioButton
    private lateinit var ivThemeOled: ImageView
    private lateinit var tvThemeOledTitle: TextView
    private lateinit var tvThemeOledDesc: TextView
    private lateinit var btnThemeLight: LinearLayout
    private lateinit var rbThemeLight: RadioButton
    private lateinit var ivThemeLight: ImageView
    private lateinit var tvThemeLightTitle: TextView
    private lateinit var tvThemeLightDesc: TextView

    private lateinit var cardBadges: LinearLayout
    private lateinit var tvBadgesHeader: TextView
    private lateinit var tvBadgesDesc: TextView
    private lateinit var badgeLegendBox: LinearLayout
    private lateinit var tvBadgeLegendBody: TextView

    private lateinit var cardQuota: LinearLayout
    private lateinit var tvQuotaHeader: TextView
    private lateinit var quotaStatsBox: LinearLayout
    private lateinit var tvQuotaStats: TextView
    private lateinit var tvQuotaTierNote: TextView
    private lateinit var tvApiKeySectionTitle: TextView
    private lateinit var btnApiKeyInfo: ImageButton
    private lateinit var etOptionalApiKey: EditText
    private lateinit var btnSaveSettings: Button

    private val prefChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        runOnUiThread {
            updateQuotaStatsUi()
        }
    }

    private val settingsPrefChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        runOnUiThread {
            syncCheckboxesFromPrefs()
            applyThemeAndState()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = KeyboardyPrefs(this)
        prefs.registerPrivateListener(prefChangeListener)
        prefs.registerListener(settingsPrefChangeListener)

        rootScreenContainer = findViewById(R.id.root_screen_container)
        topAppBar = findViewById(R.id.top_app_bar)
        topBarDivider = findViewById(R.id.top_bar_divider)
        rootScrollView = findViewById(R.id.root_scroll_view)
        mainContentContainer = findViewById(R.id.main_content_container)
        adContainer = findViewById(R.id.ad_container)

        tvAppTitle = findViewById(R.id.tv_app_title)
        statusPillContainer = findViewById(R.id.status_pill_container)
        statusPillDot = findViewById(R.id.status_pill_dot)
        tvStatusPillText = findViewById(R.id.tv_status_pill_text)
        btnAboutInfo = findViewById(R.id.btn_about_info)
        btnToggleTheme = findViewById(R.id.btn_toggle_theme)

        tvSectionEnablement = findViewById(R.id.tv_section_enablement)
        tvSectionCustomization = findViewById(R.id.tv_section_customization)
        tvSectionHelp = findViewById(R.id.tv_section_help)

        cardSetup = findViewById(R.id.card_setup)
        setupHeaderRow = findViewById(R.id.setup_header_row)
        tvImeStatus = findViewById(R.id.tv_ime_status)
        tvSetupChevron = findViewById(R.id.tv_setup_chevron)
        setupCollapsibleBody = findViewById(R.id.setup_collapsible_body)
        tvSetupDesc = findViewById(R.id.tv_setup_desc)
        btnEnableIme = findViewById(R.id.btn_enable_ime)

        cardScale = findViewById(R.id.card_scale)
        tvScaleHeader = findViewById(R.id.tv_scale_header)
        tvScaleDesc = findViewById(R.id.tv_scale_desc)
        btnScaleCompact = findViewById(R.id.btn_scale_compact)
        btnScaleNormal = findViewById(R.id.btn_scale_normal)
        btnScaleLarge = findViewById(R.id.btn_scale_large)
        btnScaleXLarge = findViewById(R.id.btn_scale_xlarge)
        tvBottomClearanceLabel = findViewById(R.id.tv_bottom_clearance_label)
        btnClearanceMinus = findViewById(R.id.btn_clearance_minus)
        btnClearancePlus = findViewById(R.id.btn_clearance_plus)

        cardGridScale = findViewById(R.id.card_grid_scale)
        tvGridScaleHeader = findViewById(R.id.tv_grid_scale_header)
        tvGridScaleDesc = findViewById(R.id.tv_grid_scale_desc)
        btnGrid1Col = findViewById(R.id.btn_grid_1col)
        btnGrid2Col = findViewById(R.id.btn_grid_2col)
        btnGrid3Col = findViewById(R.id.btn_grid_3col)
        btnGrid4Col = findViewById(R.id.btn_grid_4col)

        cardSandbox = findViewById(R.id.card_sandbox)
        tvSandboxHeader = findViewById(R.id.tv_sandbox_header)
        tvSandboxDesc = findViewById(R.id.tv_sandbox_desc)
        sandboxReceivedContainer = findViewById(R.id.sandbox_received_container)
        ivSandboxReceived = findViewById(R.id.iv_sandbox_received)
        tvSandboxReceivedInfo = findViewById(R.id.tv_sandbox_received_info)
        etChatSandbox = findViewById(R.id.et_chat_sandbox)

        cardThemeMode = findViewById(R.id.card_theme_mode)
        tvThemeModeHeader = findViewById(R.id.tv_theme_mode_header)
        tvThemeModeDesc = findViewById(R.id.tv_theme_mode_desc)
        btnThemeSystem = findViewById(R.id.btn_theme_system)
        rbThemeSystem = findViewById(R.id.rb_theme_system)
        ivThemeSystem = findViewById(R.id.iv_theme_system)
        tvThemeSystemTitle = findViewById(R.id.tv_theme_system_title)
        tvThemeSystemDesc = findViewById(R.id.tv_theme_system_desc)
        btnThemeDark = findViewById(R.id.btn_theme_dark)
        rbThemeDark = findViewById(R.id.rb_theme_dark)
        ivThemeDark = findViewById(R.id.iv_theme_dark)
        tvThemeDarkTitle = findViewById(R.id.tv_theme_dark_title)
        tvThemeDarkDesc = findViewById(R.id.tv_theme_dark_desc)
        btnThemeOled = findViewById(R.id.btn_theme_oled)
        rbThemeOled = findViewById(R.id.rb_theme_oled)
        ivThemeOled = findViewById(R.id.iv_theme_oled)
        tvThemeOledTitle = findViewById(R.id.tv_theme_oled_title)
        tvThemeOledDesc = findViewById(R.id.tv_theme_oled_desc)
        btnThemeLight = findViewById(R.id.btn_theme_light)
        rbThemeLight = findViewById(R.id.rb_theme_light)
        ivThemeLight = findViewById(R.id.iv_theme_light)
        tvThemeLightTitle = findViewById(R.id.tv_theme_light_title)
        tvThemeLightDesc = findViewById(R.id.tv_theme_light_desc)

        btnThemeSystem.setOnClickListener {
            prefs.themeMode = ThemeMode.SYSTEM
            applyThemeAndState()
        }
        btnThemeDark.setOnClickListener {
            prefs.themeMode = ThemeMode.DARK
            applyThemeAndState()
        }
        btnThemeOled.setOnClickListener {
            prefs.themeMode = ThemeMode.OLED
            applyThemeAndState()
        }
        btnThemeLight.setOnClickListener {
            prefs.themeMode = ThemeMode.LIGHT
            applyThemeAndState()
        }

        cardSettings = findViewById(R.id.card_settings)
        tvSettingsHeader = findViewById(R.id.tv_settings_header)
        cbRegularTypingMode = findViewById(R.id.cb_regular_typing_mode)
        cbAutoReturn = findViewById(R.id.cb_auto_return_gboard)
        cbAutoSwitchRegularTyping = findViewById(R.id.cb_auto_switch_regular_typing)
        cbAutoReadChat = findViewById(R.id.cb_auto_read_chat_text)
        cbNsfwMode = findViewById(R.id.cb_nsfw_mode)
        cbFullScreenMode = findViewById(R.id.cb_full_screen_mode)

        cardBadges = findViewById(R.id.card_badges)
        tvBadgesHeader = findViewById(R.id.tv_badges_header)
        tvBadgesDesc = findViewById(R.id.tv_badges_desc)
        badgeLegendBox = findViewById(R.id.badge_legend_box)
        tvBadgeLegendBody = findViewById(R.id.tv_badge_legend_body)

        cardQuota = findViewById(R.id.card_quota)
        tvQuotaHeader = findViewById(R.id.tv_quota_header)
        quotaStatsBox = findViewById(R.id.quota_stats_box)
        tvQuotaStats = findViewById(R.id.tv_quota_stats)
        tvQuotaTierNote = findViewById(R.id.tv_quota_tier_note)
        tvApiKeySectionTitle = findViewById(R.id.tv_api_key_section_title)
        btnApiKeyInfo = findViewById(R.id.btn_api_key_info)
        etOptionalApiKey = findViewById(R.id.et_optional_api_key)
        btnSaveSettings = findViewById(R.id.btn_save_settings)

        // Apply system bar, display cutout, and IME insets for edge-to-edge display across all Android versions.
        ViewCompat.setOnApplyWindowInsetsListener(rootScreenContainer) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomInset = maxOf(bars.bottom, ime.bottom)

            topAppBar.setPadding(
                bars.left + dpToPx(18),
                bars.top + dpToPx(12),
                bars.right + dpToPx(14),
                dpToPx(12)
            )
            if (adContainer.visibility == View.VISIBLE) {
                mainContentContainer.setPadding(
                    bars.left + dpToPx(18),
                    dpToPx(14),
                    bars.right + dpToPx(18),
                    dpToPx(28)
                )
                adContainer.setPadding(
                    bars.left,
                    0,
                    bars.right,
                    bottomInset
                )
            } else {
                mainContentContainer.setPadding(
                    bars.left + dpToPx(18),
                    dpToPx(14),
                    bars.right + dpToPx(18),
                    bottomInset + dpToPx(28)
                )
                adContainer.setPadding(0, 0, 0, 0)
            }
            insets
        }

        // Load saved preferences
        syncCheckboxesFromPrefs()
        etOptionalApiKey.setText(prefs.optionalApiKey)

        // Info IconButton -> Open Lagatron-style "About Keyboardy" Dialog
        btnAboutInfo.setOnClickListener {
            showAboutKeyboardyDialog()
        }

        // API Key (i) Info IconButton -> Open "Why might someone want to use an API Key?" Popup
        btnApiKeyInfo.setOnClickListener {
            showApiKeyInfoDialog()
        }

        // Theme Cycle IconButton (cycles Dark -> Dark OLED -> Light)
        btnToggleTheme.setOnClickListener {
            prefs.themeMode = prefs.themeMode.nextCycle(prefs.isSystemDarkMode)
            applyThemeAndState()
        }

        // Toggle Auxiliary Keyboard Setup card collapse/expand
        setupHeaderRow.setOnClickListener {
            setupCardManuallyExpanded = setupCollapsibleBody.visibility != View.VISIBLE
            updateImeStatusBanner()
        }

        // Open Android Keyboard Settings
        btnEnableIme.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        // Keyboard Scale Selector Buttons
        val scaleMap = mapOf(
            KeyboardScale.COMPACT to btnScaleCompact,
            KeyboardScale.NORMAL to btnScaleNormal,
            KeyboardScale.LARGE to btnScaleLarge,
            KeyboardScale.XLARGE to btnScaleXLarge
        )
        for ((scaleOption, buttonView) in scaleMap) {
            buttonView.setOnClickListener {
                prefs.keyboardScale = scaleOption
                applyThemeAndState()
            }
        }

        // Bottom Navigation Clearance Stepper (− 4dp / + 4dp)
        btnClearanceMinus.setOnClickListener {
            prefs.bottomNavClearanceDp = (prefs.bottomNavClearanceDp - 4).coerceAtLeast(0)
            applyThemeAndState()
        }
        btnClearancePlus.setOnClickListener {
            prefs.bottomNavClearanceDp = (prefs.bottomNavClearanceDp + 4).coerceAtMost(160)
            applyThemeAndState()
        }

        // Thumbnail Scale & Grid Columns Buttons (1x, 2x, 3x, 4x)
        val gridColMap = mapOf(
            1 to btnGrid1Col,
            2 to btnGrid2Col,
            3 to btnGrid3Col,
            4 to btnGrid4Col
        )
        for ((cols, btnView) in gridColMap) {
            btnView.setOnClickListener {
                prefs.gridColumns = cols
                applyThemeAndState()
            }
        }

        // Configure Live Chat Sandbox EditText to accept rich images & GIFs via CommitContent API!
        ViewCompat.setOnReceiveContentListener(
            etChatSandbox,
            arrayOf("image/*", "image/png", "image/jpeg", "image/gif", "image/webp")
        ) { _, payload ->
            val clip = payload.clip
            if (clip.itemCount > 0) {
                val uri = clip.getItemAt(0).uri
                if (uri != null) {
                    sandboxReceivedContainer.visibility = View.VISIBLE
                    ivSandboxReceived.visibility = View.VISIBLE
                    val mime = contentResolver.getType(uri) ?: "image/*"
                    tvSandboxReceivedInfo.text =
                        "Inserted directly via CommitContent!\nMIME: $mime"
                    val req = ImageRequest.Builder(this)
                        .data(uri)
                        .target(ivSandboxReceived)
                        .build()
                    applicationContext.imageLoader.enqueue(req)
                }
            }
            null
        }

        etChatSandbox.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                val typedText = v.text?.toString()?.trim().orEmpty()
                if (typedText.isNotEmpty()) {
                    sandboxReceivedContainer.visibility = View.VISIBLE
                    ivSandboxReceived.visibility = View.GONE
                    tvSandboxReceivedInfo.text = "Sent via Regular Typing Mode:\n\"$typedText\""
                    etChatSandbox.setText("")
                }
                true
            } else {
                false
            }
        }

        // Save Preferences
        cbRegularTypingMode.setOnCheckedChangeListener { _, isChecked ->
            if (!isSyncingCheckboxes) {
                prefs.isRegularTypingMode = isChecked
            }
        }
        cbAutoReturn.setOnCheckedChangeListener { _, isChecked ->
            if (!isSyncingCheckboxes) {
                prefs.autoReturnToPreviousKeyboard = isChecked
                if (isChecked && cbAutoSwitchRegularTyping.isChecked) {
                    isSyncingCheckboxes = true
                    cbAutoSwitchRegularTyping.isChecked = false
                    isSyncingCheckboxes = false
                    prefs.autoSwitchToRegularTypingAfterInsert = false
                }
            }
        }
        cbAutoSwitchRegularTyping.setOnCheckedChangeListener { _, isChecked ->
            if (!isSyncingCheckboxes) {
                prefs.autoSwitchToRegularTypingAfterInsert = isChecked
                if (isChecked && cbAutoReturn.isChecked) {
                    isSyncingCheckboxes = true
                    cbAutoReturn.isChecked = false
                    isSyncingCheckboxes = false
                    prefs.autoReturnToPreviousKeyboard = false
                }
            }
        }
        cbAutoReadChat.setOnCheckedChangeListener { _, isChecked ->
            if (!isSyncingCheckboxes) {
                prefs.autoReadAndReplaceChatQuery = isChecked
            }
        }
        cbNsfwMode.setOnCheckedChangeListener { _, isChecked ->
            if (!isSyncingCheckboxes) {
                prefs.nsfwModeEnabled = isChecked
            }
        }
        cbFullScreenMode.setOnCheckedChangeListener { _, isChecked ->
            if (!isSyncingCheckboxes) {
                prefs.isFullScreenMode = isChecked
            }
        }
        btnSaveSettings.setOnClickListener {
            prefs.isRegularTypingMode = cbRegularTypingMode.isChecked
            prefs.autoReturnToPreviousKeyboard = cbAutoReturn.isChecked
            prefs.autoSwitchToRegularTypingAfterInsert = cbAutoSwitchRegularTyping.isChecked
            prefs.autoReadAndReplaceChatQuery = cbAutoReadChat.isChecked
            prefs.nsfwModeEnabled = cbNsfwMode.isChecked
            prefs.isFullScreenMode = cbFullScreenMode.isChecked
            prefs.optionalApiKey = etOptionalApiKey.text?.toString().orEmpty()
            updateQuotaStatsUi()
            Toast.makeText(this, "Preferences saved!", Toast.LENGTH_SHORT).show()
        }

        applyThemeAndState()
        setupAds()
    }

    private var adView: com.google.android.gms.ads.AdView? = null

    private fun setupAds() {
        if (!BuildConfig.SHOW_ADS) return
        try {
            val banner = com.google.android.gms.ads.AdView(this).apply {
                setAdSize(com.google.android.gms.ads.AdSize.BANNER)
                // Google's official Test Ad Unit ID for banners
                adUnitId = "ca-app-pub-3940256099942544/6300978111"
            }
            adView = banner
            adContainer.removeAllViews()
            adContainer.addView(banner)
            adContainer.visibility = View.VISIBLE
            ViewCompat.requestApplyInsets(rootScreenContainer)
            val adRequest = com.google.android.gms.ads.AdRequest.Builder().build()
            banner.loadAd(adRequest)
        } catch (e: Exception) {
            android.util.Log.e("Keyboardy", "Failed to load AdView", e)
        }
    }

    private fun syncCheckboxesFromPrefs() {
        isSyncingCheckboxes = true
        cbRegularTypingMode.isChecked = prefs.isRegularTypingMode
        cbAutoReturn.isChecked = prefs.autoReturnToPreviousKeyboard
        cbAutoSwitchRegularTyping.isChecked = prefs.autoSwitchToRegularTypingAfterInsert
        cbAutoReadChat.isChecked = prefs.autoReadAndReplaceChatQuery
        if (!BuildConfig.ENABLE_NSFW) {
            cbNsfwMode.visibility = View.GONE
            prefs.nsfwModeEnabled = false
        } else {
            cbNsfwMode.visibility = View.VISIBLE
            cbNsfwMode.isChecked = prefs.nsfwModeEnabled
        }
        cbFullScreenMode.isChecked = prefs.isFullScreenMode
        isSyncingCheckboxes = false
    }

    override fun onResume() {
        super.onResume()
        adView?.resume()
        syncCheckboxesFromPrefs()
        updateImeStatusBanner()
        updateQuotaStatsUi()
    }

    override fun onPause() {
        super.onPause()
        adView?.pause()
    }

    override fun onDestroy() {
        prefs.unregisterPrivateListener(prefChangeListener)
        prefs.unregisterListener(settingsPrefChangeListener)
        try {
            adView?.destroy()
            adView = null
        } catch (e: Exception) {
            android.util.Log.e("Keyboardy", "Failed to destroy AdView", e)
        }
        super.onDestroy()
    }

    private fun updateQuotaStatsUi() {
        val daySearches = prefs.searchesToday
        val monthSearches = prefs.searchesThisMonth
        val dayInserts = prefs.imagesInsertedToday
        val totalInserts = prefs.imagesInsertedTotal
        val hasApiKey = prefs.optionalApiKey.isNotBlank()

        tvQuotaStats.text =
            "Searches Today: $daySearches   •   This Month: $monthSearches\n" +
                "Images Inserted Today: $dayInserts   •   All-Time: $totalInserts (0 quota used)"

        tvQuotaTierNote.text = if (hasApiKey) {
            val isSerp = prefs.optionalApiKey.length >= 40 && prefs.optionalApiKey.all { it.isLetterOrDigit() }
            if (isSerp) {
                "Active Key: SerpApi ($monthSearches / 100 free monthly searches used) + Free Hybrid Fallback.\n" +
                    "Note: Quotas are counted strictly PER SEARCH QUERY, never per image tapped!"
            } else {
                "Active Key: Brave Search API ($monthSearches / 2,000 free monthly searches used) + Free Hybrid Fallback.\n" +
                    "Note: Quotas are counted strictly PER SEARCH QUERY, never per image tapped!"
            }
        } else {
            "Active Mode: Built-in Free Hybrid (G + ⚡) — Unlimited ($0)\n" +
                "(Benchmark vs. Google Custom Search 100/day free API tier: $daySearches / 100 today)\n" +
                "Note: Quotas are counted strictly PER SEARCH QUERY, never per image tapped! Tapping images/GIFs downloads directly from the host and uses 0 search quota."
        }
    }

    /**
     * Displays the "About Keyboardy" dialog matching the unified Medusko About Dialog layout & typography.
     */
    private fun showAboutKeyboardyDialog() {
        val palette = prefs.activePalette
        val density = resources.displayMetrics.density
        val strokePx = (1f * density).toInt().coerceAtLeast(1)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(20), dpToPx(18), dpToPx(20), dpToPx(18))
            background = palette.createRoundedRect(
                fillColor = palette.surface,
                cornerRadiusPx = 20f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
        }

        // Title Row: Info Icon + "About Keyboardy" + Top-Right Close Button (X)
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(12)
            }
        }
        val infoIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_info)
            setColorFilter(palette.accentBlue)
            layoutParams = LinearLayout.LayoutParams(dpToPx(22), dpToPx(22)).apply {
                marginEnd = dpToPx(8)
            }
        }
        val titleText = TextView(this).apply {
            text = "About Keyboardy"
            setTextColor(palette.textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        val closeTopBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_clear)
            setColorFilter(palette.textSecondary)
            val pad = dpToPx(5)
            setPadding(pad, pad, pad, pad)
            layoutParams = LinearLayout.LayoutParams(dpToPx(28), dpToPx(28))
            val outVal = TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outVal, true)
            setBackgroundResource(outVal.resourceId)
            contentDescription = "Close About Dialog"
            setOnClickListener {
                dialog.dismiss()
            }
        }
        titleRow.addView(infoIcon)
        titleRow.addView(titleText)
        titleRow.addView(closeTopBtn)
        container.addView(titleRow)

        val vName = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: BuildConfig.VERSION_NAME
        } catch (_: Exception) {
            BuildConfig.VERSION_NAME
        }
        val vCode = BuildConfig.VERSION_CODE

        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val isImeEnabled = imm?.enabledInputMethodList?.any { it.packageName == packageName } == true
        val statusColor = if (isImeEnabled) palette.successGreen else Color.parseColor("#FF5252")
        val accentSubtleBg = Color.argb(36, Color.red(palette.accentBlue), Color.green(palette.accentBlue), Color.blue(palette.accentBlue))
        val accentSubtleBorder = Color.argb(96, Color.red(palette.accentBlue), Color.green(palette.accentBlue), Color.blue(palette.accentBlue))

        val scrollArea = ScrollView(this).apply {
            isVerticalScrollBarEnabled = true
            isFillViewport = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val scrollContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        fun createSectionHeader(label: String, topMarginDp: Int = 14): TextView {
            return TextView(this).apply {
                text = label
                setTextColor(palette.accentBlue)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                letterSpacing = 0.07f
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dpToPx(topMarginDp)
                }
            }
        }

        // 1. HERO IDENTITY CARD
        val heroCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(12))
            background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 14f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val heroTopRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val appIconFrame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)).apply {
                marginEnd = dpToPx(12)
            }
            background = palette.createRoundedRect(
                fillColor = Color.parseColor("#101216"),
                cornerRadiusPx = 12f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            clipToOutline = true
        }
        val appIconView = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher_art)
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        appIconFrame.addView(appIconView)
        heroTopRow.addView(appIconFrame)

        val heroTitleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val heroNameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        heroNameRow.addView(TextView(this).apply {
            text = "Keyboardy"
            setTextColor(palette.textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        })
        heroNameRow.addView(TextView(this).apply {
            text = "Android"
            setTextColor(palette.accentBlue)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setPadding(dpToPx(6), dpToPx(2), dpToPx(6), dpToPx(2))
            background = palette.createRoundedRect(
                fillColor = accentSubtleBg,
                cornerRadiusPx = 6f * density
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dpToPx(6)
            }
        })
        heroTitleCol.addView(heroNameRow)
        heroTitleCol.addView(TextView(this).apply {
            text = "Zero-Step Image, GIF, and Offline Typing Keyboard"
            setTextColor(palette.textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(2)
            }
        })
        heroTopRow.addView(heroTitleCol)

        val heroVersionCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dpToPx(8)
            }
        }
        heroVersionCol.addView(TextView(this).apply {
            text = "v$vName"
            setTextColor(palette.accentBlue)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(dpToPx(7), dpToPx(3), dpToPx(7), dpToPx(3))
            background = palette.createRoundedRect(
                fillColor = accentSubtleBg,
                cornerRadiusPx = 6f * density,
                strokeWidthPx = strokePx,
                strokeColor = accentSubtleBorder
            )
        })
        heroVersionCol.addView(TextView(this).apply {
            text = "Build $vCode"
            setTextColor(palette.textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(2)
            }
        })
        heroTopRow.addView(heroVersionCol)
        heroCard.addView(heroTopRow)

        heroCard.addView(View(this).apply {
            setBackgroundColor(palette.border)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, strokePx).apply {
                topMargin = dpToPx(10)
                bottomMargin = dpToPx(9)
            }
        })

        val heroStatusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val statusLeft = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f)
        }
        statusLeft.addView(View(this).apply {
            background = palette.createRoundedRect(fillColor = statusColor, cornerRadiusPx = 10f * density)
            layoutParams = LinearLayout.LayoutParams(dpToPx(7), dpToPx(7)).apply {
                marginEnd = dpToPx(5)
            }
        })
        statusLeft.addView(TextView(this).apply {
            text = if (isImeEnabled) "Keyboard Ready" else "Setup Needed"
            setTextColor(statusColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.DEFAULT_BOLD
        })
        heroStatusRow.addView(statusLeft)

        heroStatusRow.addView(TextView(this).apply {
            text = prefs.engineMode.displayName.substringBefore(" (")
            setTextColor(palette.textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })

        heroStatusRow.addView(TextView(this).apply {
            text = "Grid: ${prefs.gridColumns}x"
            setTextColor(palette.textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f)
        })
        heroCard.addView(heroStatusRow)
        scrollContent.addView(heroCard)

        // 2. ZERO-STEP WORKFLOW & FEATURE HIGHLIGHTS
        scrollContent.addView(createSectionHeader("ZERO-STEP WORKFLOW", topMarginDp = 14))

        val bodyText = TextView(this).apply {
            text = "Keyboardy is a zero-step image, meme, sticker, and animated GIF search keyboard with offline typing, engineered to eliminate manual downloading and file-picking in Slack, Google Messages, WhatsApp, Discord, Signal, and Telegram.\n\nSwitch from your default keyboard with one tap, search across our Hybrid Google WebView and Instant Web engine, tap any image or GIF to commit it directly into chat, and jump back to typing automatically."
            setTextColor(palette.textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setLineSpacing(dpToPx(3).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(6)
            }
        }
        scrollContent.addView(bodyText)

        val featuresBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12))
            background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 12f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(10)
            }
        }

        fun addFeatureItem(title: String, description: String, isFirst: Boolean = false) {
            val itemCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (!isFirst) topMargin = dpToPx(9)
                }
            }
            itemCol.addView(TextView(this).apply {
                text = "• $title"
                setTextColor(palette.textPrimary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                typeface = Typeface.DEFAULT_BOLD
            })
            itemCol.addView(TextView(this).apply {
                text = description
                setTextColor(palette.textSecondary)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                setLineSpacing(dpToPx(2).toFloat(), 1f)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dpToPx(2)
                }
            })
            featuresBox.addView(itemCol)
        }

        addFeatureItem(
            title = "Free Hybrid Search Engine (Zero API Keys)",
            description = "Combines Headless Google Images WebView with Instant Web and Tenor GIF streams, plus optional Brave Search or SerpApi keys.",
            isFirst = true
        )
        addFeatureItem(
            title = "In-Place & Direct Picker Search",
            description = "Type words in any chat box and switch to Keyboardy to replace them with an image, or search directly with the Mini-QWERTY pad."
        )
        addFeatureItem(
            title = "Regular Typing Mode & Offline Suggestions",
            description = "Toggle between Images and Regular Typing with 100% offline local word completions and zero keystroke telemetry."
        )
        addFeatureItem(
            title = "Animated GIF & Cutout Preservation",
            description = "Verifies real magic-byte MIME types, preserves animated GIFs byte-for-byte via CommitContent, and previews transparent cutouts."
        )
        scrollContent.addView(featuresBox)

        // 3. RELEASE NOTES & WHAT'S NEW
        scrollContent.addView(createSectionHeader("RELEASE NOTES & WHAT'S NEW", topMarginDp = 14))

        val whatsNewBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10))
            background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 12f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(6)
            }
        }

        val whatsNewText = TextView(this).apply {
            text = "• v$vName: Full Android 15+ edge-to-edge display support with system bar, cutout, and IME insets\n" +
                   "• R8 DEX code shrinking, obfuscation, and resource optimization for faster startup\n" +
                   "• Pure Black Dark OLED Mode (#000000) alongside Dark Obsidian, Warm Linen, and System themes\n" +
                   "• Regular Typing Mode toggle in keyboard top bar and Settings with offline local word suggestions\n" +
                   "• Hybrid Google WebView and Instant Web engine with scalable 1x to 4x grid columns"
            setTextColor(palette.textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            setLineSpacing(dpToPx(3).toFloat(), 1f)
        }
        whatsNewBox.addView(whatsNewText)
        scrollContent.addView(whatsNewBox)

        // 4. LINKS & RESOURCES
        scrollContent.addView(createSectionHeader("LINKS & RESOURCES", topMarginDp = 14))

        fun createLinkBtn(title: String, url: String, startMarginDp: Int = 0, endMarginDp: Int = 0): TextView {
            return TextView(this).apply {
                text = title
                setTextColor(palette.accentBlue)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(dpToPx(4), dpToPx(7), dpToPx(4), dpToPx(7))
                background = palette.createRoundedRect(
                    fillColor = palette.surfaceVariant,
                    cornerRadiusPx = 8f * density,
                    strokeWidthPx = strokePx,
                    strokeColor = palette.border
                )
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dpToPx(startMarginDp)
                    marginEnd = dpToPx(endMarginDp)
                }
                setOnClickListener {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                    } catch (_: Exception) {}
                }
            }
        }

        val linksRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(6)
            }
        }
        linksRow.addView(createLinkBtn("Changelog", "https://github.com/medusko/Keyboardy/blob/main/CHANGELOG.md", endMarginDp = 3))
        linksRow.addView(createLinkBtn("Releases", "https://github.com/medusko/Keyboardy/releases", startMarginDp = 3, endMarginDp = 3))
        linksRow.addView(createLinkBtn("Source", "https://github.com/medusko/Keyboardy", startMarginDp = 3, endMarginDp = 3))
        linksRow.addView(createLinkBtn("Sponsor", "https://github.com/sponsors/Zlatty", startMarginDp = 3))
        scrollContent.addView(linksRow)

        // Contact & Social Information Card
        val contactCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(12), dpToPx(9), dpToPx(12), dpToPx(9))
            background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 10f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(8)
            }
        }

        fun createContactRow(label: String, value: String, url: String, suffix: String? = null): LinearLayout {
            return LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dpToPx(2)
                    bottomMargin = dpToPx(2)
                }
                addView(TextView(this@MainActivity).apply {
                    text = label
                    setTextColor(palette.textSecondary)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                    typeface = Typeface.DEFAULT_BOLD
                    layoutParams = LinearLayout.LayoutParams(dpToPx(64), ViewGroup.LayoutParams.WRAP_CONTENT)
                })
                addView(TextView(this@MainActivity).apply {
                    text = value
                    setTextColor(palette.accentBlue)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                    typeface = Typeface.DEFAULT_BOLD
                    setOnClickListener {
                        try {
                            startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
                        } catch (_: Exception) {}
                    }
                })
                if (suffix != null) {
                    addView(TextView(this@MainActivity).apply {
                        text = suffix
                        setTextColor(palette.textSecondary)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                    })
                }
            }
        }

        contactCard.addView(createContactRow("Website:", "medusko.com", "https://medusko.com"))
        contactCard.addView(createContactRow("Support:", "support@medusko.com", "mailto:support@medusko.com"))
        contactCard.addView(createContactRow("Privacy:", "medusko.github.io/privacy", "https://medusko.github.io/privacy/#keyboardy"))
        contactCard.addView(createContactRow("Social:", "@meduskodev", "https://twitter.com/meduskodev", " (on Twitter)"))
        scrollContent.addView(contactCard)

        // Trademark & Legal Disclaimer
        val disclaimerText = TextView(this).apply {
            text = "Google, Android, Gboard, Google Messages, and Google Images are trademarks of Google LLC. Tenor is a trademark of Tenor, Inc. / Google LLC. Slack is a trademark of Slack Technologies, LLC / Salesforce, Inc. WhatsApp is a trademark of Meta Platforms, Inc. Discord is a trademark of Discord Inc. Keyboardy is an independent product developed by Medusko and is not affiliated with, endorsed by, or sponsored by Google LLC, Tenor, Slack, Meta, Discord, or any other referenced company. All trademarks and registered trademarks are the property of their respective owners."
            setTextColor(palette.textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            setLineSpacing(dpToPx(2).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(12)
            }
        }
        scrollContent.addView(disclaimerText)

        // Version Footer
        val footerText = TextView(this).apply {
            text = "Keyboardy v$vName (Build $vCode) • Built for Android • Designed & Engineered by Medusko"
            setTextColor(palette.textSecondary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(10)
                bottomMargin = dpToPx(4)
            }
        }
        scrollContent.addView(footerText)

        scrollArea.addView(scrollContent)
        container.addView(scrollArea)

        // Pinned Full-Width Bottom Close Button (Medusko Standard)
        val closeBtn = TextView(this).apply {
            text = "Close"
            setTextColor(palette.accentBlue)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dpToPx(14), dpToPx(10), dpToPx(14), dpToPx(10))
            background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 10f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(10)
            }
            setOnClickListener {
                dialog.dismiss()
            }
        }
        container.addView(closeBtn)

        dialog.setContentView(container)
        dialog.show()
        val width = (resources.displayMetrics.widthPixels * 0.92f).toInt()
        val height = (resources.displayMetrics.heightPixels * 0.86f).toInt()
        dialog.window?.setLayout(width, height)
    }

    /**
     * Displays the (i) popup explaining why someone might want to use an optional Brave or SerpApi key.
     */
    private fun showApiKeyInfoDialog() {
        val palette = prefs.activePalette
        val density = resources.displayMetrics.density
        val strokePx = (1f * density).toInt().coerceAtLeast(1)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(20), dpToPx(18), dpToPx(20), dpToPx(14))
            background = palette.createRoundedRect(
                fillColor = palette.surface,
                cornerRadiusPx = 20f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
        }

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val infoIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_info)
            setColorFilter(palette.accentBlue)
            layoutParams = LinearLayout.LayoutParams(dpToPx(20), dpToPx(20)).apply {
                marginEnd = dpToPx(8)
            }
        }
        val titleText = TextView(this).apply {
            text = "Why might someone want to use an API Key?"
            setTextColor(palette.accentBlue)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        val closeTopBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_clear)
            setColorFilter(palette.textSecondary)
            val pad = dpToPx(5)
            setPadding(pad, pad, pad, pad)
            layoutParams = LinearLayout.LayoutParams(dpToPx(28), dpToPx(28))
            val outVal = TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outVal, true)
            setBackgroundResource(outVal.resourceId)
            contentDescription = "Close API Key Info"
            setOnClickListener {
                dialog.dismiss()
            }
        }
        titleRow.addView(infoIcon)
        titleRow.addView(titleText)
        titleRow.addView(closeTopBtn)
        container.addView(titleRow)

        val bodyText = TextView(this).apply {
            text = "The built-in Hybrid engine is 100% free and unlimited, so most users never need a key. However, if you use a heavy VPN or shared corporate Wi-Fi, Google's public web search can occasionally serve temporary IP CAPTCHAs. Adding a free Brave Search API key (2,000 free searches/month) or SerpApi key (100 free searches/month) bypasses web CAPTCHAs completely and fetches direct JSON in a single call."
            setTextColor(palette.textPrimary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setLineSpacing(dpToPx(3).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(10)
            }
        }
        container.addView(bodyText)

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dpToPx(12)
            }
        }
        val closeBtn = TextView(this).apply {
            text = "Close"
            setTextColor(palette.accentBlue)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dpToPx(14), dpToPx(8), dpToPx(14), dpToPx(8))
            setOnClickListener {
                dialog.dismiss()
            }
        }
        buttonRow.addView(closeBtn)
        container.addView(buttonRow)

        dialog.setContentView(container)
        dialog.show()
        val width = (resources.displayMetrics.widthPixels * 0.88f).toInt()
        dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun applyThemeAndState() {
        val palette = prefs.activePalette
        val isDark = palette.isDark
        val density = resources.displayMetrics.density
        val strokePx = (1f * density).toInt().coerceAtLeast(1)

        // Edge-to-Edge System Bar Contrast (no deprecated setStatusBarColor / setNavigationBarColor calls)
        val barStyle = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }

        rootScreenContainer.setBackgroundColor(palette.background)
        topAppBar.setBackgroundColor(palette.surface)
        topBarDivider.setBackgroundColor(palette.border)
        rootScrollView.setBackgroundColor(palette.background)
        adContainer.setBackgroundColor(palette.background)

        tvAppTitle.setTextColor(palette.textPrimary)

        // Info Icon & Light/Dark/OLED Theme Icon
        btnAboutInfo.setColorFilter(palette.accentBlue)
        btnToggleTheme.setImageResource(
            when {
                palette.isOled -> R.drawable.ic_oled_mode
                isDark -> R.drawable.ic_dark_mode
                else -> R.drawable.ic_light_mode
            }
        )
        btnToggleTheme.setColorFilter(palette.accentBlue)

        // Section Headers (Enablement, Customization, Help)
        for (sec in listOf(tvSectionEnablement, tvSectionCustomization, tvSectionHelp)) {
            sec.setTextColor(palette.accentBlue)
        }

        // Style all Cards
        val cards = listOf(cardSetup, cardScale, cardGridScale, cardSandbox, cardThemeMode, cardSettings, cardBadges, cardQuota)
        for (card in cards) {
            card.background = palette.createRoundedRect(
                fillColor = palette.surface,
                cornerRadiusPx = 16f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
        }

        // Card Headers & Descriptions
        val headers = listOf(
            tvImeStatus,
            tvScaleHeader,
            tvGridScaleHeader,
            tvSandboxHeader,
            tvThemeModeHeader,
            tvSettingsHeader,
            tvBadgesHeader,
            tvQuotaHeader,
            tvApiKeySectionTitle
        )
        for (h in headers) {
            h.setTextColor(palette.accentBlue)
        }
        btnApiKeyInfo.setColorFilter(palette.accentBlue)
        val descriptions = listOf(tvSetupDesc, tvScaleDesc, tvGridScaleDesc, tvSandboxDesc, tvThemeModeDesc, tvBadgesDesc)
        for (d in descriptions) {
            d.setTextColor(palette.textSecondary)
        }
        tvSetupChevron.setTextColor(palette.textSecondary)

        btnEnableIme.backgroundTintList = ColorStateList.valueOf(palette.accentBlue)
        btnEnableIme.setTextColor(Color.WHITE)

        // Scale Option Buttons
        val scaleButtons = mapOf(
            KeyboardScale.COMPACT to btnScaleCompact,
            KeyboardScale.NORMAL to btnScaleNormal,
            KeyboardScale.LARGE to btnScaleLarge,
            KeyboardScale.XLARGE to btnScaleXLarge
        )
        for ((scaleOpt, btn) in scaleButtons) {
            val selected = prefs.keyboardScale == scaleOpt
            btn.background = palette.createRoundedRect(
                fillColor = if (selected) palette.accentBlue else palette.surfaceVariant,
                cornerRadiusPx = 10f * density,
                strokeWidthPx = if (selected) 0 else strokePx,
                strokeColor = palette.border
            )
            btn.setTextColor(if (selected) Color.WHITE else palette.textPrimary)
        }

        // Thumbnail & Grid Column Buttons (1x, 2x, 3x, 4x)
        val gridColButtons = mapOf(
            1 to btnGrid1Col,
            2 to btnGrid2Col,
            3 to btnGrid3Col,
            4 to btnGrid4Col
        )
        for ((cols, btn) in gridColButtons) {
            val selected = prefs.gridColumns == cols
            btn.background = palette.createRoundedRect(
                fillColor = if (selected) palette.accentBlue else palette.surfaceVariant,
                cornerRadiusPx = 10f * density,
                strokeWidthPx = if (selected) 0 else strokePx,
                strokeColor = palette.border
            )
            btn.setTextColor(if (selected) Color.WHITE else palette.textPrimary)
        }

        // Bottom Clearance Stepper
        tvBottomClearanceLabel.text =
            "Bottom Bar Offset: ${prefs.bottomNavClearanceDp}dp"
        tvBottomClearanceLabel.setTextColor(palette.textPrimary)

        for (stepBtn in listOf(btnClearanceMinus, btnClearancePlus)) {
            stepBtn.background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 8f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            stepBtn.setTextColor(palette.textPrimary)
        }

        // Sandbox Input & Preview
        sandboxReceivedContainer.background = palette.createRoundedRect(
            fillColor = palette.surfaceVariant,
            cornerRadiusPx = 10f * density,
            strokeWidthPx = strokePx,
            strokeColor = palette.border
        )
        tvSandboxReceivedInfo.setTextColor(palette.successGreen)

        for (edit in listOf(etChatSandbox, etOptionalApiKey)) {
            edit.background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 10f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
            edit.setTextColor(palette.textPrimary)
            edit.setHintTextColor(palette.textSecondary)
        }

        // Badge Legend Box & Quota Stats Box
        for (innerBox in listOf(badgeLegendBox, quotaStatsBox)) {
            innerBox.background = palette.createRoundedRect(
                fillColor = palette.surfaceVariant,
                cornerRadiusPx = 12f * density,
                strokeWidthPx = strokePx,
                strokeColor = palette.border
            )
        }
        tvBadgeLegendBody.setTextColor(palette.textPrimary)
        tvQuotaStats.setTextColor(palette.textPrimary)
        tvQuotaTierNote.setTextColor(palette.textSecondary)

        // Checkboxes
        for (cb in listOf(cbRegularTypingMode, cbAutoReturn, cbAutoSwitchRegularTyping, cbAutoReadChat, cbNsfwMode, cbFullScreenMode)) {
            cb.setTextColor(palette.textPrimary)
            cb.buttonTintList = ColorStateList.valueOf(palette.accentBlue)
        }

        btnSaveSettings.backgroundTintList = ColorStateList.valueOf(palette.accentBlue)
        btnSaveSettings.setTextColor(Color.WHITE)

        updateThemeModeUi(palette, density, strokePx)
        updateImeStatusBanner()
        updateQuotaStatsUi()
    }

    private fun updateThemeModeUi(palette: ThemePalette, density: Float, strokePx: Int) {
        val currentMode = prefs.themeMode

        val options = listOf(
            Triple(btnThemeSystem, rbThemeSystem, ThemeMode.SYSTEM),
            Triple(btnThemeDark, rbThemeDark, ThemeMode.DARK),
            Triple(btnThemeOled, rbThemeOled, ThemeMode.OLED),
            Triple(btnThemeLight, rbThemeLight, ThemeMode.LIGHT)
        )

        for ((btn, rb, mode) in options) {
            val isSelected = mode == currentMode
            rb.isChecked = isSelected
            rb.buttonTintList = ColorStateList.valueOf(palette.accentBlue)

            btn.background = palette.createRoundedRect(
                fillColor = if (isSelected) palette.surfaceVariant else palette.surface,
                cornerRadiusPx = 10f * density,
                strokeWidthPx = strokePx,
                strokeColor = if (isSelected) palette.accentBlue else palette.border
            )
        }

        ivThemeSystem.setColorFilter(if (currentMode == ThemeMode.SYSTEM) palette.accentBlue else palette.textSecondary)
        ivThemeDark.setColorFilter(if (currentMode == ThemeMode.DARK) palette.accentBlue else palette.textSecondary)
        ivThemeOled.setColorFilter(if (currentMode == ThemeMode.OLED) palette.accentBlue else palette.textSecondary)
        ivThemeLight.setColorFilter(if (currentMode == ThemeMode.LIGHT) palette.accentBlue else palette.textSecondary)

        tvThemeSystemTitle.setTextColor(palette.textPrimary)
        tvThemeDarkTitle.setTextColor(palette.textPrimary)
        tvThemeOledTitle.setTextColor(palette.textPrimary)
        tvThemeLightTitle.setTextColor(palette.textPrimary)

        tvThemeSystemDesc.setTextColor(palette.textSecondary)
        tvThemeDarkDesc.setTextColor(palette.textSecondary)
        tvThemeOledDesc.setTextColor(palette.textSecondary)
        tvThemeLightDesc.setTextColor(palette.textSecondary)
    }

    private fun updateImeStatusBanner() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val isEnabled = imm?.enabledInputMethodList?.any {
            it.packageName == packageName
        } == true

        val palette = prefs.activePalette
        val density = resources.displayMetrics.density
        val strokePx = (1f * density).toInt().coerceAtLeast(1)

        val pillColor = if (isEnabled) palette.successGreen else Color.parseColor("#FF1744")
        val pillBgAlpha = Color.argb(38, Color.red(pillColor), Color.green(pillColor), Color.blue(pillColor))

        val pillHeightPx = dpToPx(26)
        statusPillContainer.layoutParams = (statusPillContainer.layoutParams as ViewGroup.MarginLayoutParams).apply {
            height = pillHeightPx
            marginStart = dpToPx(10)
        }
        statusPillContainer.setPadding(dpToPx(10), 0, dpToPx(10), 0)
        statusPillContainer.background = palette.createRoundedRect(
            fillColor = pillBgAlpha,
            cornerRadiusPx = 20f * density,
            strokeWidthPx = strokePx,
            strokeColor = pillColor
        )
        val dotPx = dpToPx(7)
        statusPillDot.layoutParams = (statusPillDot.layoutParams as ViewGroup.MarginLayoutParams).apply {
            width = dotPx
            height = dotPx
        }
        statusPillDot.background = palette.createRoundedRect(
            fillColor = pillColor,
            cornerRadiusPx = 10f * density
        )
        tvStatusPillText.layoutParams = (tvStatusPillText.layoutParams as ViewGroup.MarginLayoutParams).apply {
            marginStart = dpToPx(6)
        }
        tvStatusPillText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
        tvStatusPillText.letterSpacing = 0.03f
        tvStatusPillText.text = if (isEnabled) "ACTIVE" else "SETUP"
        tvStatusPillText.setTextColor(pillColor)

        val shouldExpand = !isEnabled || setupCardManuallyExpanded
        setupCollapsibleBody.visibility = if (shouldExpand) View.VISIBLE else View.GONE
        tvSetupChevron.text = if (shouldExpand) "▲" else "▼"

        tvImeStatus.text = if (isEnabled) {
            "Auxiliary Keyboard Enabled & Ready"
        } else {
            "Enable Keyboardy in Android Settings (Keep your default keyboard as your main keyboard)"
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
