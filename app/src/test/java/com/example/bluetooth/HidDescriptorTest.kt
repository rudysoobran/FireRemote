package com.example.bluetooth

import com.example.model.RemoteAction
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HidDescriptorTest {

    @Test
    fun descriptor_isNonEmptyAndHasValidStartEnd() {
        assertTrue(HidDescriptor.DESCRIPTOR.isNotEmpty())
        assertEquals(0x05.toByte(), HidDescriptor.DESCRIPTOR.first())
        assertEquals(0xC0.toByte(), HidDescriptor.DESCRIPTOR.last())
    }

    @Test
    fun allRemoteActions_mapToValidHidPayloads() {
        RemoteAction.entries.forEach { action ->
            val payload = HidDescriptor.mapAction(action)
            when (payload) {
                is HidDescriptor.HidPayload.Keyboard -> {
                    val report = HidDescriptor.keyboardReport(payload.modifier, payload.keyCode)
                    assertEquals(8, report.size)
                    assertTrue(payload.keyCode.toInt() != 0)
                }

                is HidDescriptor.HidPayload.Consumer -> {
                    val report = HidDescriptor.consumerReport(payload.usageCode)
                    assertEquals(2, report.size)
                    assertTrue(payload.usageCode in 1..0x03FF)
                }
            }
        }
    }

    @Test
    fun dpadAndSelect_mapToExpectedKeyboardCodes() {
        val up = HidDescriptor.mapAction(RemoteAction.DPAD_UP) as HidDescriptor.HidPayload.Keyboard
        val select = HidDescriptor.mapAction(RemoteAction.SELECT) as HidDescriptor.HidPayload.Keyboard

        assertEquals(HidDescriptor.KEY_UP, up.keyCode)
        assertEquals(HidDescriptor.KEY_ENTER, select.keyCode)
        assertArrayEquals(ByteArray(8), HidDescriptor.KEYBOARD_RELEASE_REPORT)
    }

    @Test
    fun consumerReport_encodesLittleEndian16BitUsage() {
        val back = HidDescriptor.consumerReport(HidDescriptor.CONSUMER_AC_BACK)
        assertArrayEquals(byteArrayOf(0x24.toByte(), 0x02.toByte()), back)
    }

    @Test
    fun charMapping_supportsLowercaseUppercaseDigitsAndPunctuation() {
        val a = HidDescriptor.mapCharToHid('a')
        val capA = HidDescriptor.mapCharToHid('A')
        val space = HidDescriptor.mapCharToHid(' ')
        val at = HidDescriptor.mapCharToHid('@')

        assertNotNull(a)
        assertNotNull(capA)
        assertNotNull(space)
        assertNotNull(at)

        assertEquals(HidDescriptor.MOD_NONE, a?.first)
        assertEquals(HidDescriptor.MOD_LEFT_SHIFT, capA?.first)
        assertEquals(a?.second, capA?.second)
        assertEquals(HidDescriptor.KEY_SPACE, space?.second)
        assertEquals(HidDescriptor.MOD_LEFT_SHIFT, at?.first)
    }
}
