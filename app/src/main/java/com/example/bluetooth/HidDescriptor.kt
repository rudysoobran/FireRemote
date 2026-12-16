package com.example.bluetooth

import com.example.model.RemoteAction

/**
 * Composite Bluetooth HID Descriptor combining:
 * - Report ID 1: Standard Keyboard (8 bytes: modifier, reserved, 6 keycodes)
 * - Report ID 2: Consumer Control (2 bytes: 16-bit consumer usage code)
 *
 * Compatible with Amazon Fire TV Stick 4K (2nd Gen) & Fire OS Bluetooth HID input.
 */
object HidDescriptor {

    const val REPORT_ID_KEYBOARD: Int = 1
    const val REPORT_ID_CONSUMER: Int = 2

    val DESCRIPTOR: ByteArray = byteArrayOf(
        // Report ID 1: Keyboard
        0x05.toByte(), 0x01.toByte(), // Usage Page (Generic Desktop)
        0x09.toByte(), 0x06.toByte(), // Usage (Keyboard)
        0xA1.toByte(), 0x01.toByte(), // Collection (Application)
        0x85.toByte(), 0x01.toByte(), //   Report ID (1)
        0x05.toByte(), 0x07.toByte(), //   Usage Page (Keyboard/Keypad)
        0x19.toByte(), 0xE0.toByte(), //   Usage Minimum (Left Control)
        0x29.toByte(), 0xE7.toByte(), //   Usage Maximum (Right GUI)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x01.toByte(), //   Logical Maximum (1)
        0x75.toByte(), 0x01.toByte(), //   Report Size (1)
        0x95.toByte(), 0x08.toByte(), //   Report Count (8)
        0x81.toByte(), 0x02.toByte(), //   Input (Data, Var, Abs)
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x81.toByte(), 0x01.toByte(), //   Input (Const, Array, Abs)
        0x95.toByte(), 0x06.toByte(), //   Report Count (6)
        0x75.toByte(), 0x08.toByte(), //   Report Size (8)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x25.toByte(), 0x65.toByte(), //   Logical Maximum (101)
        0x05.toByte(), 0x07.toByte(), //   Usage Page (Keyboard/Keypad)
        0x19.toByte(), 0x00.toByte(), //   Usage Minimum (0)
        0x29.toByte(), 0x65.toByte(), //   Usage Maximum (101)
        0x81.toByte(), 0x00.toByte(), //   Input (Data, Array, Abs)
        0xC0.toByte(),                // End Collection

        // Report ID 2: Consumer Control
        0x05.toByte(), 0x0C.toByte(), // Usage Page (Consumer)
        0x09.toByte(), 0x01.toByte(), // Usage (Consumer Control)
        0xA1.toByte(), 0x01.toByte(), // Collection (Application)
        0x85.toByte(), 0x02.toByte(), //   Report ID (2)
        0x19.toByte(), 0x00.toByte(), //   Usage Minimum (0)
        0x2A.toByte(), 0xFF.toByte(), 0x03.toByte(), // Usage Maximum (0x03FF)
        0x15.toByte(), 0x00.toByte(), //   Logical Minimum (0)
        0x26.toByte(), 0xFF.toByte(), 0x03.toByte(), // Logical Maximum (0x03FF)
        0x95.toByte(), 0x01.toByte(), //   Report Count (1)
        0x75.toByte(), 0x10.toByte(), //   Report Size (16)
        0x81.toByte(), 0x00.toByte(), //   Input (Data, Array, Abs)
        0xC0.toByte(),                // End Collection
    )

    sealed interface HidPayload {
        data class Keyboard(val modifier: Byte, val keyCode: Byte) : HidPayload
        data class Consumer(val usageCode: Int) : HidPayload
    }

    // Standard USB HID Keyboard Keycodes
    const val KEY_ENTER: Byte = 0x28
    const val KEY_ESCAPE: Byte = 0x29
    const val KEY_BACKSPACE: Byte = 0x2A
    const val KEY_TAB: Byte = 0x2B
    const val KEY_SPACE: Byte = 0x2C
    const val KEY_RIGHT: Byte = 0x4F
    const val KEY_LEFT: Byte = 0x50
    const val KEY_DOWN: Byte = 0x51
    const val KEY_UP: Byte = 0x52
    const val KEY_APPLICATION_MENU: Byte = 0x65

    // Modifiers
    const val MOD_NONE: Byte = 0x00
    const val MOD_LEFT_SHIFT: Byte = 0x02
    const val MOD_LEFT_ALT: Byte = 0x04

    // Consumer Control Usage Codes (0x0C)
    const val CONSUMER_POWER: Int = 0x0030
    const val CONSUMER_MENU: Int = 0x0040
    const val CONSUMER_MEDIA_GUIDE: Int = 0x008D
    const val CONSUMER_CHANNEL_UP: Int = 0x009C
    const val CONSUMER_CHANNEL_DOWN: Int = 0x009D
    const val CONSUMER_FAST_FORWARD: Int = 0x00B3
    const val CONSUMER_REWIND: Int = 0x00B4
    const val CONSUMER_PLAY_PAUSE: Int = 0x00CD
    const val CONSUMER_VOICE_COMMAND: Int = 0x00CF
    const val CONSUMER_MUTE: Int = 0x00E2
    const val CONSUMER_VOLUME_UP: Int = 0x00E9
    const val CONSUMER_VOLUME_DOWN: Int = 0x00EA
    const val CONSUMER_CONTROL_PANEL: Int = 0x019F
    const val CONSUMER_AC_SEARCH: Int = 0x0221
    const val CONSUMER_AC_HOME: Int = 0x0223
    const val CONSUMER_AC_BACK: Int = 0x0224

    fun mapAction(action: RemoteAction): HidPayload = when (action) {
        RemoteAction.POWER -> HidPayload.Consumer(CONSUMER_POWER)
        RemoteAction.VOICE_SEARCH -> HidPayload.Consumer(CONSUMER_VOICE_COMMAND)
        RemoteAction.TV_GUIDE -> HidPayload.Consumer(CONSUMER_MEDIA_GUIDE)
        RemoteAction.DPAD_UP -> HidPayload.Keyboard(MOD_NONE, KEY_UP)
        RemoteAction.DPAD_DOWN -> HidPayload.Keyboard(MOD_NONE, KEY_DOWN)
        RemoteAction.DPAD_LEFT -> HidPayload.Keyboard(MOD_NONE, KEY_LEFT)
        RemoteAction.DPAD_RIGHT -> HidPayload.Keyboard(MOD_NONE, KEY_RIGHT)
        RemoteAction.SELECT -> HidPayload.Keyboard(MOD_NONE, KEY_ENTER)
        RemoteAction.BACK -> HidPayload.Consumer(CONSUMER_AC_BACK)
        RemoteAction.HOME -> HidPayload.Consumer(CONSUMER_AC_HOME)
        RemoteAction.MENU -> HidPayload.Keyboard(MOD_NONE, KEY_APPLICATION_MENU)
        RemoteAction.REWIND -> HidPayload.Consumer(CONSUMER_REWIND)
        RemoteAction.PLAY_PAUSE -> HidPayload.Consumer(CONSUMER_PLAY_PAUSE)
        RemoteAction.FAST_FORWARD -> HidPayload.Consumer(CONSUMER_FAST_FORWARD)
        RemoteAction.VOLUME_UP -> HidPayload.Consumer(CONSUMER_VOLUME_UP)
        RemoteAction.VOLUME_DOWN -> HidPayload.Consumer(CONSUMER_VOLUME_DOWN)
        RemoteAction.MUTE -> HidPayload.Consumer(CONSUMER_MUTE)
        RemoteAction.CHANNEL_UP -> HidPayload.Consumer(CONSUMER_CHANNEL_UP)
        RemoteAction.CHANNEL_DOWN -> HidPayload.Consumer(CONSUMER_CHANNEL_DOWN)
        RemoteAction.SETTINGS -> HidPayload.Consumer(CONSUMER_CONTROL_PANEL)
        RemoteAction.RECENTS -> HidPayload.Keyboard(MOD_LEFT_ALT, KEY_TAB)
        RemoteAction.SEARCH -> HidPayload.Consumer(CONSUMER_AC_SEARCH)
    }

    fun keyboardReport(modifier: Byte, keyCode: Byte): ByteArray = byteArrayOf(
        modifier,
        0x00,
        keyCode,
        0x00,
        0x00,
        0x00,
        0x00,
        0x00,
    )

    val KEYBOARD_RELEASE_REPORT: ByteArray = ByteArray(8)

    fun consumerReport(usageCode: Int): ByteArray = byteArrayOf(
        (usageCode and 0xFF).toByte(),
        ((usageCode shr 8) and 0xFF).toByte(),
    )

    val CONSUMER_RELEASE_REPORT: ByteArray = ByteArray(2)

    fun mapCharToHid(ch: Char): Pair<Byte, Byte>? = when (ch) {
        in 'a'..'z' -> MOD_NONE to (0x04 + (ch - 'a')).toByte()
        in 'A'..'Z' -> MOD_LEFT_SHIFT to (0x04 + (ch - 'A')).toByte()
        '1' -> MOD_NONE to 0x1E
        '2' -> MOD_NONE to 0x1F
        '3' -> MOD_NONE to 0x20
        '4' -> MOD_NONE to 0x21
        '5' -> MOD_NONE to 0x22
        '6' -> MOD_NONE to 0x23
        '7' -> MOD_NONE to 0x24
        '8' -> MOD_NONE to 0x25
        '9' -> MOD_NONE to 0x26
        '0' -> MOD_NONE to 0x27
        '!' -> MOD_LEFT_SHIFT to 0x1E
        '@' -> MOD_LEFT_SHIFT to 0x1F
        '#' -> MOD_LEFT_SHIFT to 0x20
        '$' -> MOD_LEFT_SHIFT to 0x21
        '%' -> MOD_LEFT_SHIFT to 0x22
        '^' -> MOD_LEFT_SHIFT to 0x23
        '&' -> MOD_LEFT_SHIFT to 0x24
        '*' -> MOD_LEFT_SHIFT to 0x25
        '(' -> MOD_LEFT_SHIFT to 0x26
        ')' -> MOD_LEFT_SHIFT to 0x27
        '\n' -> MOD_NONE to KEY_ENTER
        ' ' -> MOD_NONE to KEY_SPACE
        '-' -> MOD_NONE to 0x2D
        '_' -> MOD_LEFT_SHIFT to 0x2D
        '=' -> MOD_NONE to 0x2E
        '+' -> MOD_LEFT_SHIFT to 0x2E
        '[' -> MOD_NONE to 0x2F
        '{' -> MOD_LEFT_SHIFT to 0x2F
        ']' -> MOD_NONE to 0x30
        '}' -> MOD_LEFT_SHIFT to 0x30
        '\\' -> MOD_NONE to 0x31
        '|' -> MOD_LEFT_SHIFT to 0x31
        ';' -> MOD_NONE to 0x33
        ':' -> MOD_LEFT_SHIFT to 0x33
        '\'' -> MOD_NONE to 0x34
        '"' -> MOD_LEFT_SHIFT to 0x34
        ',' -> MOD_NONE to 0x36
        '<' -> MOD_LEFT_SHIFT to 0x36
        '.' -> MOD_NONE to 0x37
        '>' -> MOD_LEFT_SHIFT to 0x37
        '/' -> MOD_NONE to 0x38
        '?' -> MOD_LEFT_SHIFT to 0x38
        else -> null
    }
}
