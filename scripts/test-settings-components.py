"""Static source checks; not a Compose compile or instrumented interaction test."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / 'app/src/main/java/alsistemas/uaiteclado'

class SettingsComponentsTest(unittest.TestCase):
    def source(self, name):
        return (ROOT / (name + '.kt')).read_text(encoding='utf-8')

    def test_switch_single_action_and_enabled(self):
        source = self.source('SettingsComponents')
        self.assertIn('.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)', source)
        self.assertIn('Switch(checked = checked, onCheckedChange = null, enabled = enabled)', source)
        self.assertIn('prefs.put(key, next)\n        onChanged(next)', source)

    def test_recommended_writing_defaults_match_runtime_and_settings(self):
        service = self.source('UaiImeService')
        frequency = self.source('PersonalFrequencyStore')
        for key in ('AdaptiveTouch.PERSIST', '"voice_punctuation"', '"personal_learning"', 'PersonalFrequencyStore.ENABLED'):
            self.assertIn(f'prefs.bool({key})', service)
            self.assertNotIn(f'prefs.bool({key}, false)', service)
        for key in ('ENABLED', 'LEARN_CONTEXT', 'LEARN_CORRECTIONS'):
            self.assertIn(f'prefs.bool({key})', frequency)
            self.assertNotIn(f'prefs.bool({key}, false)', frequency)
        self.assertNotIn('prefs.bool("personal_learning", false)', self.source('PersonalDictionaryStore'))
        self.assertNotIn('prefs.bool("personal_learning", false)', self.source('PersonalDictionarySettings'))
        profile = self.source('Prefs').split('fun applyWritingDefaults()', 1)[1].split('fun put(', 1)[0]
        for key in ('"suggestions"', '"autocorrect"', '"autocorrect_accents"', '"autocorrect_spelling"', '"smart_punctuation"', '"automatic_prose"', '"double_space_period"', '"capitalization"', '"personal_dictionary"', '"personal_learning"', '"voice_punctuation"', 'TypingTouchPolicy.ADAPTIVE', 'TypingTouchPolicy.FAST', 'TypingTouchPolicy.COMPENSATE', 'AdaptiveTouch.PERSIST', 'PersonalFrequencyStore.ENABLED', 'PersonalFrequencyStore.LEARN_CORRECTIONS', 'PersonalFrequencyStore.LEARN_CONTEXT'):
            self.assertIn(key, profile)
        for key in ('"clipboard_history"', '"personal_addresses"', 'PhraseMemoryStore.ENABLED', 'AppLearning.ENABLED', 'GlideWords.PREF', 'EditHistory.PREF', '"toolbar_ai"'):
            self.assertNotIn(key, profile)
        self.assertIn('putString("autocorrect_level", "balanced")', profile)
        self.assertIn('prefs.applyWritingDefaults(); defaultsRevision++', self.source('SettingsScreens'))
        self.assertIn('key(defaultsRevision)', self.source('SettingsScreens'))
        self.assertIn('prefs.bool(PhraseMemoryStore.ENABLED, false)', service)
        self.assertIn('prefs.bool(AppLearning.ENABLED, false)', self.source('AppLearningStore'))

    def test_radio_single_action(self):
        source = self.source('SettingsComponents')
        self.assertIn('.selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)', source)
        self.assertIn('RadioButton(selected = selected, onClick = null)', source)
        self.assertEqual(self.source('SettingsScreens').count('Modifier.selectableGroup()'), 1)
        self.assertEqual(self.source('GeminiSettings').count('.selectableGroup()'), 2)

    def test_visual_theme_choices(self):
        screen = self.source('SettingsScreens')
        appearance = screen.split('fun AppearanceSettings', 1)[1].split('fun TypingSettings', 1)[0]
        self.assertIn('AppThemeChoiceRow(selected = theme, onSelect = onTheme)', appearance)
        self.assertIn('KeyboardThemeCardGrid(selected = keyboardTheme)', appearance)
        self.assertIn('prefs.put(KeyboardPaletteDefaults.PREF, value)', appearance)
        self.assertNotIn('SettingsRadioRow', appearance)
        components = self.source('SettingsComponents')
        self.assertIn('FilterChip(', components)
        self.assertIn('KeyboardThemeMiniPreview(palette)', components)

    def test_gemini_retains_setting_keys_and_guards(self):
        source = self.source('GeminiSettings')
        for key in ('QuickWritingRules.PREF', 'QuickWritingRules.FLUENCY_PREF', 'GeminiEconomy.REUSE_PREF'):
            self.assertIn('prefs.put(' + key + ', next)', source)
        self.assertIn('enabled = quickCorrection', source)
        self.assertIn('enabled = idle && saved != null && !changed', source)
        self.assertIn('prefs.put(WritingRules.TRANSLATION_SCOPE_PREF, option.name)', source)

    def test_responsive_scroll_and_update_preference(self):
        source = self.source('MainActivity')
        self.assertIn('key(screen) { rememberScrollState() }', source)
        self.assertIn('.consumeWindowInsets(padding).imePadding()', source)
        self.assertIn('.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(screenScroll).padding(horizontal = 12.dp)', source)
        self.assertIn('autoDownload = it; prefs.put("auto_download_updates", it)', source)

    def test_preview_and_header_are_unique(self):
        self.assertIn('fun Preview(prefs:Prefs)', self.source('KeyboardSettingsPreview'))
        self.assertNotIn('fun Preview(prefs:Prefs)', self.source('SettingsComponents'))
        self.assertNotIn('fun SettingsSectionHeader', self.source('SettingsScreens'))
        self.assertIn('fun SettingsSectionHeader', self.source('SettingsComponents'))

    def test_optional_writing_resources_are_lazy(self):
        source = self.source('WritingSession')
        for resource in ('store', 'preferences', 'usage', 'client', 'keyboardPrefs'):
            self.assertIn('private val ' + resource + ' by lazy', source)
        self.assertIn('requestsDelegate = lazy', source)
        self.assertIn('if (requestsDelegate.isInitialized()) requests.clear()', source)
        self.assertIn('if (scopeDelegate.isInitialized()) scope.cancel()', source)
        self.assertIn('if (destroyed) return\n        close(); open = true', source)

    def test_optional_voice_resources_are_lazy(self):
        source = self.source('VoiceInputController')
        self.assertIn('scopeDelegate = lazy', source)
        self.assertIn('if (scopeDelegate.isInitialized()) scope.cancel()', source)
        service = self.source('UaiImeService')
        self.assertIn('if (voicePanelDelegate.isInitialized()) voicePanel.detach()', service)
        self.assertEqual(service.count('voicePanel.detach()'), 1)
        # The panel is also retired when Android creates a replacement root.
        for signature in ('override fun onCreateInputView()', 'override fun onDestroy()', 'private fun renderBoard('):
            body = service.split(signature, 1)[1].split('\n    }', 1)[0]
            self.assertIn('detachVoicePanel()', body)

    def test_unconfirmed_voice_is_literal_and_not_sent_to_ai(self):
        service = self.source('UaiImeService')
        commit = service.split('private suspend fun commitVoice(', 1)[1].split('private fun editorPort()', 1)[0]
        self.assertIn('confirmed && VoiceTextRules.deleteCommand', commit)
        self.assertIn('confirmed && VoiceRevisionRules.eligible', commit)
        self.assertIn('confirmed && chosen == raw', commit)
        controller = self.source('VoiceInputController')
        self.assertIn('complete(result, confirmed = false)', controller)
        self.assertIn('complete(result, confirmed = true)', controller)
        self.assertIn('if (open && ending) { diagnostic(VoiceDiagnosticEvent.STOP_TIMEOUT); finishStopped() }', controller)
        self.assertIn('if (!open || generation != ticket)', controller)

    def test_audio_resources_are_lazy(self):
        source = self.source('KeyboardFeedback')
        self.assertIn('private val audio by lazy', source)
        self.assertIn('private val attributes by lazy', source)
        self.assertIn('if (!prefs.bool("sound", false) || attempted) return', source)

    def test_capture_is_bound_to_visible_editor_session(self):
        service = self.source('UaiImeService')
        capture = service.split('private fun captureKeyboard()', 1)[1].split('private fun historyAllowed()', 1)[0]
        self.assertIn('imeLifecycle.captureSession() ?: run', capture)
        self.assertIn('imeLifecycle.isCaptureSessionCurrent(session)', capture)
        self.assertIn('currentInputConnection === connection', capture)
        self.assertIn('if (captureBusy || !sameSession()) {', capture)
        self.assertIn('diagnostics.captureDiscarded(generation)', capture)
        self.assertIn('return@doOnPreDraw', capture)
        self.assertIn('callbackGate.post {', capture)
        self.assertIn('else if (sameSession()) {', capture)

    def test_pending_capture_is_bounded_and_cancelled_on_lifecycle_changes(self):
        service = self.source('UaiImeService')
        capture = service.split('private fun captureKeyboard()', 1)[1].split('private fun historyAllowed()', 1)[0]
        self.assertIn('captureBusy || pendingCaptureCancel != null', capture)
        self.assertIn('if (!ticket.claim()) return false', capture)
        self.assertIn('mainHandler.removeCallbacks(timeout)', capture)
        self.assertIn('listener?.removeListener()', capture)
        self.assertIn('if (!settle()) return@doOnPreDraw', capture)
        self.assertIn('mainHandler.postDelayed(timeout, CaptureDrawTicket.TIMEOUT_MS)', capture)
        for signature in ('override fun onWindowHidden() {', 'override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {',
                          'override fun onCreateInputView(): View {',
                          'override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {', 'private fun clearInputState() {'):
            body = service.split(signature, 1)[1].split('\n    }', 1)[0]
            self.assertIn('cancelPendingCapture()', body)

    def test_ime_root_creation_does_not_use_unattached_view_handler(self):
        service = self.source('UaiImeService')
        body = service.split('override fun onCreateInputView(): View {', 1)[1].split('\n    }', 1)[0]
        self.assertIn('private val mainHandler = Handler(Looper.getMainLooper())', service)
        self.assertIn('val newRoot = LinearLayout(this)', body)
        self.assertIn('mainHandler.removeCallbacks(renderTask)', body)
        self.assertNotRegex(body, r'\bhandler\s*\.')
        self.assertNotIn('.apply {', body)
        self.assertLess(body.index('mainHandler.removeCallbacks(renderTask)'), body.index('root = newRoot'))
        self.assertLess(body.index('root?.let(::retireBoard)'), body.index('root = newRoot'))
        self.assertLess(body.index('root = newRoot'), body.index('renderForOpening()'))
        self.assertIn('ViewCompat.setOnApplyWindowInsetsListener(newRoot)', body)
        self.assertIn('newRoot.doOnAttach', body)
        self.assertIn('return newRoot', body)

    def test_ime_board_suspension_precedes_teardown_and_render_is_guarded(self):
        service = self.source('UaiImeService')
        hidden = service.split('override fun onWindowHidden() {', 1)[1].split('\n    }', 1)[0]
        self.assertLess(hidden.index('imeLifecycle.windowHidden()'), hidden.index('suspendBoard()'))
        self.assertLess(hidden.index('suspendBoard()'), hidden.index('endVoice()'))
        self.assertNotIn('render()', hidden)
        clear = service.split('private fun clearInputState() {', 1)[1].split('\n    }', 1)[0]
        self.assertLess(clear.index('imeLifecycle.finishInput()'), clear.index('suspendBoard()'))
        suspend = service.split('private fun suspendBoard() {', 1)[1].split('\n    }', 1)[0]
        for statement in ('mainHandler.removeCallbacks(renderTask)', 'renderGate.cancelPending()', 'boardReadyForVisibleWindow = false', 'suggestions.detach()', 'pages.cancelInteractions()'):
            self.assertIn(statement, suspend)
        render = service.split('private fun renderInternal(opening: Boolean) {', 1)[1].split('private fun renderBoard(', 1)[0]
        self.assertIn('renderGate.begin(imeLifecycle.canRender(opening))', render)
        self.assertIn('root === outer && activeInput && !destroyed', render)
        self.assertNotIn('visibility = View.INVISIBLE', render)
        self.assertNotIn('visibility = View.INVISIBLE', suspend)
        self.assertIn('private fun render() = renderInternal(opening = false)', service)
        self.assertIn('private fun renderForOpening() = renderInternal(opening = true)', service)
        opening = service.split('override fun onStartInputView(', 1)[1].split('private fun clearInputState()', 1)[0]
        self.assertLess(opening.index('imeLifecycle.startInputView('), opening.index('renderForOpening()'))
        self.assertIn('if (activeInput && !boardReadyForVisibleWindow) render()', service)
        self.assertIn('renderGate.finish()', render)
        self.assertIn('root?.let(::retireBoard)', service)
        self.assertIn('if (root === view && !destroyed)', service)

    def test_capture_is_not_hidden_by_initial_editor_state(self):
        service = self.source('UaiImeService')
        self.assertIn('onCapture = ::captureKeyboard)', service)
        capture = service.split('private fun captureKeyboard()', 1)[1].split('private fun historyAllowed()', 1)[0]
        self.assertIn('if (!keyboardCaptureAllowed() || !isInputViewShown)', capture)
        self.assertIn('denyCapture("Captura indisponível neste campo.', capture)
        self.assertIn('FLAG_SECURE == 0', service)

    def test_diagnostic_generation_is_bound_to_async_operations(self):
        service = self.source('UaiImeService')
        self.assertIn('val lexiconDiagnosticGeneration = KeyboardDiagnostics.counters.generation()', service)
        self.assertIn('lexiconFailed(lexiconDiagnosticGeneration)', service)
        capture = service.split('private fun captureKeyboard()', 1)[1].split('private fun historyAllowed()', 1)[0]
        self.assertIn('val generation = diagnostics.generation()', capture)
        self.assertIn('diagnostics.captureDenied(generation)', capture)
        self.assertIn('diagnostics.captureFinished(generation, saved != null)', capture)
        self.assertIn('diagnostics.captureFinished(generation, false)', capture)

    def test_voice_diagnostics_are_session_bound_and_timeout_recovers_partial(self):
        controller = self.source('VoiceInputController')
        self.assertIn('diagnosticGeneration = KeyboardDiagnostics.counters.generation()', controller)
        self.assertIn('voiceEvent(diagnosticGeneration, event)', controller)
        self.assertIn('if (!recoverPartial()) fail("Tempo de reconhecimento esgotado.")', controller)
        self.assertIn('if (!confirmed) diagnostic(VoiceDiagnosticEvent.PARTIAL_RECOVERED)', controller)
        self.assertIn('diagnostic(VoiceDiagnosticEvent.RETRY)', controller)
        self.assertIn('s.voiceCount(VoiceDiagnosticEvent.FAILURE)', self.source('DiagnosticSettings'))

    def test_session_expiry_finishes_without_restarting_or_replaying_commands(self):
        controller = self.source('VoiceInputController')
        expiry = controller.split('private fun expireSession()', 1)[1].split('private fun finishStopped()', 1)[0]
        self.assertIn('diagnostic(VoiceDiagnosticEvent.SESSION_TIMEOUT)', expiry)
        self.assertLess(expiry.index('ending = true'), expiry.index('finishStopped()'))
        self.assertIn('handler.removeCallbacks(restart)', expiry)
        self.assertIn('if (processing?.isActive == true) return', expiry)
        self.assertIn('handler.postDelayed(sessionTimeout, VoiceRetryPolicy.SESSION_TIMEOUT_MS)', controller)
        self.assertIn('if (ending) { cancel(); changed(); return }', controller)
        self.assertIn('if (!recoverPartial()) { cancel(); changed() }', controller)
        self.assertIn('s.voiceCount(VoiceDiagnosticEvent.SESSION_TIMEOUT)', self.source('DiagnosticSettings'))

    def test_compact_menu_keeps_capture_and_all_tools_without_scroll(self):
        toolbar = self.source('KeyboardToolbar')
        self.assertNotIn('HorizontalScrollView', toolbar)
        self.assertIn('g.MENU_TOOL_ICON_SIZE', toolbar)
        self.assertIn('g.menuColumns(widthDp', toolbar)
        self.assertIn('menuItems % columns == 0', toolbar)
        self.assertIn('state.menuTools(menuOrder, pins, unpinnedFirst)', toolbar)
        self.assertLess(toolbar.index('ic_toolbar_capture'), toolbar.index('menuTools.forEach(::shortcutItem)'))
        self.assertIn('if (state.showLabels || expanded)', toolbar)

    def test_special_page_uses_existing_touch_and_navigation(self):
        pages = self.source('KeyboardPages')
        self.assertIn('KeyboardLayoutRules.SPECIALS ->', pages)
        self.assertIn('KeyboardLayoutRules.specialRows', pages)
        self.assertIn('KeyboardLayoutRules.symbolPageLabel(page)', pages)
        self.assertIn('KeyboardLayoutRules.symbolPageToggle(page)', pages)
        self.assertIn('if (page == KeyboardLayoutRules.NUMBERS) KeyboardLayoutRules.numericHold', pages)
        self.assertIn('val accents = letter?.let { KeyboardLogic.accents[it] } ?: extraChoices', pages)

    def test_menu_preferences_are_wired_to_render_and_settings(self):
        service = self.source('UaiImeService')
        self.assertIn('menuOrder = ToolPins.decodeMenu(prefs.store.getString(ToolPins.MENU_PREF, null))', service)
        self.assertIn('unpinnedFirst = prefs.bool(ToolPins.MENU_UNPINNED_FIRST_PREF, false)', service)
        settings = self.source('ToolbarPinSettings')
        self.assertIn('prefs.put(ToolPins.MENU_PREF, ToolPins.encodeMenu(next))', settings)
        self.assertIn('prefs.put(ToolPins.MENU_UNPINNED_FIRST_PREF, it)', settings)
        self.assertIn('.remove(ToolPins.MENU_PREF).remove(ToolPins.MENU_UNPINNED_FIRST_PREF)', settings)
        policy = self.source('ImePreferencePolicy')
        self.assertIn('ToolPins.MENU_PREF, ToolPins.MENU_UNPINNED_FIRST_PREF', policy)

    def test_key_labels_share_fit_with_preview(self):
        pages = self.source('KeyboardPages')
        self.assertIn('fitSize: Int = size.toInt()', pages)
        self.assertIn('views.fitKeyLabel(v, fitSize)', pages)
        self.assertIn('fitSize = if (enterKey.action == null) 24 else 13', pages)
        self.assertNotIn('views.fitKeyLabel(this, if (enterKey.action', pages)
        self.assertIn('styling.fitKeyLabel(view, size)', self.source('KeyboardSettingsPreview'))
        self.assertIn('view.maxLines = 1', self.source('KeyboardViews'))

    def test_visual_key_spacing_preserves_hit_cells_and_preview(self):
        pages = self.source('KeyboardPages')
        self.assertIn('val mx = dp(KeyboardGeometry.KEY_MARGIN_X)', pages)
        self.assertIn('val my = dp(KeyboardGeometry.KEY_MARGIN_Y)', pages)
        self.assertIn('KeyboardGeometry.cellWidthBase(mx)', pages)
        self.assertIn('KeyboardGeometry.cellHeight(heightPx, my)', pages)
        self.assertIn('v.setPadding(insetX, insetY, insetX, insetY)', pages)
        self.assertIn('val insetX = dp(prefs.keyInsetX())', pages)
        self.assertIn('val insetY = dp(prefs.keyInsetY())', pages)
        self.assertIn('views.enterBackground(insetX, insetY) else views.keyCellBackground(special, insetX, insetY)', pages)
        views = self.source('KeyboardViews')
        self.assertIn('keyBackground(special), insetX, insetY, insetX, insetY)', views)
        self.assertIn('}, insetX, insetY, insetX, insetY)', views)
        preview = self.source('KeyboardSettingsPreview')
        self.assertIn('g.KEY_INSET_X_PREF -> insetX = prefs.keyInsetX()', preview)
        self.assertIn('g.KEY_INSET_Y_PREF -> insetY = prefs.keyInsetY()', preview)
        self.assertIn('modifier.height(g.cellHeight(height, g.KEY_MARGIN_Y).dp).padding(horizontal = insetX.dp, vertical = insetY.dp)', preview)
        prefs = self.source('Prefs')
        self.assertIn('.remove(KeyboardGeometry.KEY_INSET_X_PREF).remove(KeyboardGeometry.KEY_INSET_Y_PREF)', prefs)
        settings = self.source('SettingsScreens')
        for axis in ('X', 'Y'):
            self.assertIn('prefs.put(KeyboardGeometry.KEY_INSET_' + axis + '_PREF, next)', settings)
        policy = self.source('ImePreferencePolicy')
        self.assertIn('key == KeyboardGeometry.KEY_INSET_X_PREF || key == KeyboardGeometry.KEY_INSET_Y_PREF', policy)

    def test_choice_popups_use_bounded_scroll(self):
        pages = self.source('KeyboardPages')
        self.assertIn('KeyboardGeometry.popupWidth(desiredWidth, available)', pages)
        self.assertIn('PopupWindow(scroll, width, -2, true)', pages)
        self.assertIn('panel.parent === popup?.contentView', pages)

    def test_emoji_grid_uses_responsive_rows_and_font_padding(self):
        panel = self.source('EmojiPanel')
        self.assertIn('EmojiLayoutRules.textRows(textItems, widthDp)', panel)
        self.assertIn('EmojiLayoutRules.emojiColumns(widthDp)', panel)
        self.assertIn('includeFontPadding = true', panel)
        self.assertIn('setAutoSizeTextTypeUniformWithConfiguration(7, size', panel)

    def test_general_settings_routes_separately_from_appearance(self):
        service = self.source('UaiImeService')
        main = self.source('MainActivity')
        self.assertIn('private fun openSettings() = openSettingsScreen("open_settings")', service)
        self.assertIn('onSettings = ::openSettings', service)
        self.assertIn('::emojiAllowed, ::openSettings, ::moveCursor', service)
        self.assertIn('onCustomize = { openAppearance() }', service)
        self.assertIn('Intent.FLAG_ACTIVITY_SINGLE_TOP', service)
        self.assertIn('intent.getBooleanExtra("open_settings", false) -> "Ajustes"', main)
        self.assertIn('override fun onNewIntent(intent: Intent)', main)
        self.assertIn('LaunchedEffect(navigation) { screen = navigation.screen }', main)

    def test_emoji_header_capture_reuses_protected_snapshot(self):
        panel = self.source('EmojiPanel')
        controller = self.source('ImeEmojiController')
        service = self.source('UaiImeService')
        self.assertIn('Capturar painel de emojis e emoticons', panel)
        self.assertIn('popup?.dismiss(); popup = null; capture()', panel)
        self.assertIn('personal, insert, erase, { if (generation == panelGeneration) close() }, capture)', controller)
        self.assertIn('::erase, ::closeEmojiPanel, ::captureKeyboard', service)
        self.assertIn('page == KeyboardLayoutRules.EMOJI && outer.isLaidOut && !outer.isLayoutRequested', service)
        self.assertIn('if (settle()) performCapture()', service)
        self.assertIn('if (captureBusy || !sameSession())', service)

    def test_emoji_catalog_navigation_and_recycled_rows(self):
        panel = self.source('EmojiPanel')
        self.assertIn('private var tab = EmojiLayoutRules.defaultTab', panel)
        self.assertIn('EmojiLayoutRules.categories(personal())', panel)
        self.assertIn('tab == "Todos" -> EmojiCatalog.all.map', panel)
        self.assertIn('val list = ListView(context)', panel)
        self.assertIn('convertView as? LinearLayout', panel)
        self.assertIn('label.cancelPendingInputEvents()', panel)
        self.assertNotIn('HorizontalScrollView', panel)

    def test_emoji_cells_reflow_on_measured_width(self):
        panel = self.source('EmojiPanel')
        self.assertIn('body.width / context.resources.displayMetrics.density', panel)
        self.assertIn('body.addOnLayoutChangeListener', panel)
        self.assertIn('refreshResults(true)', panel)
        self.assertIn('maxLines = if (text) 2 else 1', panel)
        self.assertIn('if (text) EmojiLayoutRules.TEXT_FACE_HEIGHT else EmojiLayoutRules.GLYPH_HEIGHT', panel)

    def test_emoji_exit_is_explicit_and_independent_of_insertion(self):
        panel = self.source('EmojiPanel')
        service = self.source('UaiImeService')
        self.assertIn('exit = true) { close() }', panel)
        self.assertIn('isAttachedToWindow && (exit || allowed())', panel)
        self.assertIn('private fun closeEmojiPanel()', service)
        close = service.split('private fun closeEmojiPanel()', 1)[1].split('private fun updateEmojiQuick', 1)[0]
        self.assertIn('switchPage(KeyboardLayoutRules.LETTERS)', close)
        self.assertNotIn('emojiAllowed()', close)
        board = service.split('private fun renderBoard(', 1)[1].split('private fun oneHandBoard(', 1)[0]
        self.assertLess(board.index('emojiTools.render(base,'), board.index('renderTools(base)'))
        self.assertIn('EmojiLayoutRules.panelHeight(height,', board)
        self.assertIn('Fechar busca e voltar às categorias', panel)

if __name__ == '__main__':
    unittest.main()
