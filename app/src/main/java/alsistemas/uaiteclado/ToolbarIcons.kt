package alsistemas.uaiteclado

internal fun KeyboardToolbarState.Tool.iconResource(): Int = when (this) {
    KeyboardToolbarState.Tool.CORRECT -> R.drawable.ic_toolbar_correct
    KeyboardToolbarState.Tool.IMPROVE -> R.drawable.ic_toolbar_improve
    KeyboardToolbarState.Tool.TRANSLATE -> R.drawable.ic_toolbar_translate
    KeyboardToolbarState.Tool.SETTINGS -> R.drawable.ic_toolbar_settings
    KeyboardToolbarState.Tool.EMOJI -> R.drawable.ic_toolbar_emoji
    KeyboardToolbarState.Tool.CLIPBOARD -> R.drawable.ic_clipboard
    KeyboardToolbarState.Tool.VOICE -> R.drawable.ic_toolbar_voice
    KeyboardToolbarState.Tool.UNDO -> R.drawable.ic_toolbar_undo
    KeyboardToolbarState.Tool.REDO -> R.drawable.ic_toolbar_redo
    KeyboardToolbarState.Tool.PASTE -> R.drawable.ic_clip_paste
}
