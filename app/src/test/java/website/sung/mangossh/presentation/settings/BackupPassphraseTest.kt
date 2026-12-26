package website.sung.mangossh.presentation.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupPassphraseTest {
    @Test
    fun newBackupsNeedALongConfirmedPassphrase() {
        val long = "x".repeat(MIN_NEW_BACKUP_PASSPHRASE_LENGTH)
        assertTrue(acceptsBackupPassphrase(long, long, creating = true))
        assertFalse(acceptsBackupPassphrase(long, long + "y", creating = true))
        assertFalse(acceptsBackupPassphrase(long.drop(1), long.drop(1), creating = true))
    }

    @Test
    fun olderBackupsOpenWithAnyPassphrase() {
        assertTrue(acceptsBackupPassphrase("x", "", creating = false))
        assertFalse(acceptsBackupPassphrase("", "", creating = false))
    }
}
