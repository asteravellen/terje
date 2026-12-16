package dev.terje.storage

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Encrypted-at-rest provider credential storage. Never log returned values. */
class SecretStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
    private val preferences = EncryptedSharedPreferences.create(
        context, "terje_secrets", masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    fun put(reference: String, secret: String) {
        require(reference.isNotBlank() && secret.isNotBlank())
        preferences.edit().putString(reference, secret).apply()
    }
    fun get(reference: String): String? = preferences.getString(reference, null)
    fun remove(reference: String) { preferences.edit().remove(reference).apply() }
}
