package dev.terje.linux

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.terje.core.model.EngineState
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AppLinuxEnvironmentTest {
    @Test fun reportsMissingRootfsForFreshAppStorage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        File(context.filesDir, "terje/linux/rootfs").deleteRecursively()
        assertTrue(AppLinuxEnvironment(context).state() is EngineState.Missing)
    }
}
