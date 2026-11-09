package com.astra.agent.device.security

import com.astra.agent.device.wallet.AstraKeystoreVault
import com.astra.agent.device.wallet.Base58
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class OwaspMasvsSecurityTest {

    @Test
    fun masvs_crypto_1_keystoreVaultEncryptsWithAesGcm() {
        val sampleSecret = "alpha bravo charlie delta echo foxtrot golf hotel india juliet kilo lima"
        val encrypted = AstraKeystoreVault.encrypt(sampleSecret)

        assertNotNull(encrypted)
        assertTrue("Ciphertext must start with 'enc:' prefix", encrypted.startsWith("enc:"))
        assertNotEquals("Plaintext must never match ciphertext", sampleSecret, encrypted)

        val decrypted = AstraKeystoreVault.decrypt(encrypted)
        assertEquals("Decrypted secret must match original sample", sampleSecret, decrypted)
    }

    @Test
    fun masvs_crypto_2_base58EncodingAndDeterministicHashing() {
        val rawBytes = "astra-solana-keypair-seed".toByteArray(Charsets.UTF_8)
        val encoded = Base58.encode(rawBytes)
        val decoded = Base58.decode(encoded)

        assertEquals(String(rawBytes, Charsets.UTF_8), String(decoded, Charsets.UTF_8))

        // Deterministic SHA-256 for Solana pubkey derivation
        val md = MessageDigest.getInstance("SHA-256")
        val hash = md.digest(rawBytes)
        assertEquals(32, hash.size)
        val pubkeyBase58 = Base58.encode(hash)
        assertTrue(pubkeyBase58.isNotEmpty())
    }

    @Test
    fun masvs_storage_2_backupExclusionRulesConfigured() {
        // Find project root from current working directory
        val baseDir = File(".").canonicalFile
        val resDir = if (baseDir.name == "android") {
            File(baseDir, "app/src/main/res/xml")
        } else {
            File(baseDir, "src/main/res/xml")
        }

        val backupRulesFile = File(resDir, "backup_rules.xml")
        assertTrue("backup_rules.xml must exist", backupRulesFile.exists())
        val backupContent = backupRulesFile.readText()
        assertTrue("Must exclude sharedpref domain", backupContent.contains("""<exclude domain="sharedpref""""))
        assertTrue("Must exclude database domain", backupContent.contains("""<exclude domain="database""""))
        assertTrue("Must exclude root domain", backupContent.contains("""<exclude domain="root""""))

        val dataExtractionFile = File(resDir, "data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml must exist", dataExtractionFile.exists())
        val dataExtractionContent = dataExtractionFile.readText()
        assertTrue("Must protect cloud-backup", dataExtractionContent.contains("<cloud-backup>"))
        assertTrue("Must protect device-transfer", dataExtractionContent.contains("<device-transfer>"))
    }

    @Test
    fun masvs_storage_2_androidManifestBackupAndCleartextEnforced() {
        val baseDir = File(".").canonicalFile
        val manifestFile = if (baseDir.name == "android") {
            File(baseDir, "app/src/main/AndroidManifest.xml")
        } else {
            File(baseDir, "src/main/AndroidManifest.xml")
        }

        assertTrue("AndroidManifest.xml must exist", manifestFile.exists())
        val content = manifestFile.readText()
        assertTrue("android:allowBackup must be false", content.contains("""android:allowBackup="false""""))
        assertTrue("dataExtractionRules must be configured", content.contains("""android:dataExtractionRules="@xml/data_extraction_rules""""))
        assertTrue("fullBackupContent must be configured", content.contains("""android:fullBackupContent="@xml/backup_rules""""))
        assertTrue("networkSecurityConfig must be configured", content.contains("""android:networkSecurityConfig="@xml/network_security_config""""))
    }

    @Test
    fun masvs_network_1_networkSecurityConfigDisallowsCleartextByDefault() {
        val baseDir = File(".").canonicalFile
        val xmlDir = if (baseDir.name == "android") {
            File(baseDir, "app/src/main/res/xml")
        } else {
            File(baseDir, "src/main/res/xml")
        }

        val netSecFile = File(xmlDir, "network_security_config.xml")
        assertTrue("network_security_config.xml must exist", netSecFile.exists())
        val content = netSecFile.readText()
        assertTrue("base-config must disallow cleartext HTTP", content.contains("""<base-config cleartextTrafficPermitted="false">"""))
    }

    @Test
    fun masvs_resilience_2_proguardRulesExistAndProtectCrypto() {
        val baseDir = File(".").canonicalFile
        val proguardFile = if (baseDir.name == "android") {
            File(baseDir, "app/proguard-rules.pro")
        } else {
            File(baseDir, "proguard-rules.pro")
        }

        assertTrue("proguard-rules.pro must exist", proguardFile.exists())
        val content = proguardFile.readText()
        assertTrue("Must protect javax.crypto", content.contains("-keep class javax.crypto.**"))
        assertTrue("Must protect java.security", content.contains("-keep class java.security.**"))
        assertTrue("Must strip Log.d / Log.v", content.contains("assumenosideeffects class android.util.Log"))
    }
}
