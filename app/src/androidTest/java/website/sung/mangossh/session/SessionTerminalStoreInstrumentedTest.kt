package website.sung.mangossh.session

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.Base64
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import website.sung.mangossh.domain.TerminalAppearance
import website.sung.mangossh.domain.TerminalBehavior
import website.sung.mangossh.domain.TerminalThemeId

@RunWith(AndroidJUnit4::class)
class SessionTerminalStoreInstrumentedTest {
    @Test
    fun applyingThemeKeepsTheActiveEmulatorInstance() {
        val store = SessionTerminalStore(
            onKeyboardInput = { _, _ -> },
            onResize = { _, _, _ -> },
            appearanceProvider = { TerminalAppearance() },
            behaviorProvider = { TerminalBehavior() },
        )
        val sessionId = "theme-test"

        store.create(sessionId)
        val active = checkNotNull(store.terminalFor(sessionId))
        store.applyAppearance(TerminalAppearance(theme = TerminalThemeId.DRACULA))

        assertSame(active, store.terminalFor(sessionId))
        store.remove(sessionId)
    }

    /** The setting is read for every request, so it also covers sessions that are already open. */
    @Test
    fun remoteClipboardWritesFollowTheCurrentSetting() = runBlocking<Unit> {
        var behavior = TerminalBehavior(allowRemoteClipboard = false)
        val store = SessionTerminalStore(
            onKeyboardInput = { _, _ -> },
            onResize = { _, _, _ -> },
            appearanceProvider = { TerminalAppearance() },
            behaviorProvider = { behavior },
        )
        val sessionId = "clipboard-test"
        store.create(sessionId)
        val copies = Channel<String>(Channel.UNLIMITED)
        val collector = launch(Dispatchers.Default, start = CoroutineStart.UNDISPATCHED) {
            store.clipboardCopies.collect { copies.send(it.text) }
        }
        try {
            fun copy(text: String) = checkNotNull(store.terminalFor(sessionId)).writeInput(
                "\u001b]52;c;${Base64.getEncoder().encodeToString(text.toByteArray())}\u0007".toByteArray())
            copy("blocked")
            assertNull(withTimeoutOrNull(1_000) { copies.receive() })
            behavior = TerminalBehavior()
            copy("allowed")
            assertEquals("allowed", withTimeout(5_000) { copies.receive() })
        } finally {
            collector.cancel()
            store.remove(sessionId)
        }
    }
}
