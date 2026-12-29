package com.fan.edgex.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellCommandActionTest {

    @Test
    fun parseLegacyActionsDefaultToShowingToast() {
        val rootAction = ShellCommandAction.parse("shell:true:reboot")
        assertEquals(ShellCommandAction("reboot", runAsRoot = true, showToast = true), rootAction)

        val nonRootAction = ShellCommandAction.parse("shell:false:echo hello")
        assertEquals(ShellCommandAction("echo hello", runAsRoot = false, showToast = true), nonRootAction)
    }

    @Test
    fun encodeDefaultFormatMatchesLegacyWireFormat() {
        assertEquals(
            "shell:true:reboot",
            ShellCommandAction("reboot", runAsRoot = true, showToast = true).encode(),
        )
        assertEquals(
            "shell:false:echo hi",
            ShellCommandAction("echo hi", runAsRoot = false, showToast = true).encode(),
        )
    }

    @Test
    fun encodeAndParseSilentActionsRoundTrip() {
        val silentRoot = ShellCommandAction("svc wifi disable", runAsRoot = true, showToast = false)
        val encodedRoot = silentRoot.encode()
        assertEquals("shell:true,silent:svc wifi disable", encodedRoot)
        assertEquals(silentRoot, ShellCommandAction.parse(encodedRoot))

        val silentNormal = ShellCommandAction("echo ok", runAsRoot = false, showToast = false)
        val encodedNormal = silentNormal.encode()
        assertEquals("shell:false,silent:echo ok", encodedNormal)
        assertEquals(silentNormal, ShellCommandAction.parse(encodedNormal))
    }

    @Test
    fun preservesColonsMultilineAndBooleanPrefixesInCommand() {
        val complexCmd = "false:echo \"a:b:c\"\nPATH=/bin:/usr/bin true:run"
        val silent = ShellCommandAction(complexCmd, runAsRoot = true, showToast = false)
        val parsed = ShellCommandAction.parse(silent.encode())

        assertEquals(silent, parsed)
        assertTrue(parsed!!.runAsRoot)
        assertFalse(parsed.showToast)
        assertEquals(complexCmd, parsed.command)
    }

    @Test
    fun parseRejectsInvalidFormats() {
        assertNull(ShellCommandAction.parse("back"))
        assertNull(ShellCommandAction.parse("shell:"))
        assertNull(ShellCommandAction.parse("shell:true"))
        assertNull(ShellCommandAction.parse("shell:invalid:echo hi"))
    }
}
