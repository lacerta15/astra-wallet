package com.astra.agent.core.crypto

import com.astra.agent.device.wallet.Base58

/**
 * Validator ketat untuk membedakan Contract Address (CA) Solana (Base58)
 * dari alamat EVM (Ethereum/BSC/Arbitrum/Base) dan format invalid lainnya.
 * 
 * Solana Mint / Public Key:
 * - Menggunakan alfabet Base58 (1-9, A-H, J-N, P-Z, a-k, m-z)
 * - TIDAK MENGANDUNG angka 0, huruf besar O, huruf besar I, atau huruf kecil l
 * - Menghasilkan tepat 32 bytes saat didekode
 * - Panjang string representasi Base58: 32 sampai 44 karakter
 *
 * EVM Address:
 * - Dimulai dengan "0x" atau "0X"
 * - Panjang 42 karakter (atau 40 hex char)
 */
object SolanaAddressValidator {

    private val BASE58_REGEX = Regex("^[1-9A-HJ-NP-Za-km-z]{32,44}$")
    private val HEX_40_REGEX = Regex("^[0-9a-fA-F]{40}$")

    /**
     * Memeriksa apakah input adalah alamat EVM (Ethereum, BSC, Arbitrum, Base, dll.)
     */
    fun isEvmAddress(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.startsWith("0x", ignoreCase = true)) {
            return true
        }
        if (trimmed.length == 40 && trimmed.matches(HEX_40_REGEX)) {
            return true
        }
        return false
    }

    /**
     * Memeriksa apakah input adalah Solana Public Key / Mint Address yang sah (32 bytes Ed25519)
     */
    fun isValidSolanaAddress(raw: String): Boolean {
        val trimmed = raw.trim()
        if (isEvmAddress(trimmed)) return false
        if (trimmed.length < 32 || trimmed.length > 44) return false
        if (!trimmed.matches(BASE58_REGEX)) return false

        return try {
            val decoded = Base58.decode(trimmed)
            decoded.size == 32
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Menghasilkan pesan error deskriptif dalam Bahasa Indonesia jika alamat tidak valid
     */
    fun getAddressValidationError(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null

        if (isEvmAddress(trimmed)) {
            return "Alamat EVM (0x...) terdeteksi! ASTRA fokus khusus pada ekosistem Solana. CA selain Solana tidak ditemukan."
        }

        if (trimmed.length < 32 || trimmed.length > 44) {
            return "Panjang CA tidak valid (${trimmed.length} karakter). Alamat Solana harus 32–44 karakter Base58."
        }

        if (!trimmed.matches(BASE58_REGEX)) {
            val invalidChars = trimmed.filter { it in "0OIl" || !it.isLetterOrDigit() }.toSet().joinToString(", ")
            return "Karakter tidak valid untuk Solana: [$invalidChars]. Alamat Solana Base58 tidak menggunakan 0, O, I, atau l."
        }

        return try {
            val decoded = Base58.decode(trimmed)
            if (decoded.size != 32) {
                "Ukuran byte Solana tidak valid (${decoded.size} bytes, harus 32 bytes)."
            } else {
                null
            }
        } catch (e: Exception) {
            "Gagal mendekode Base58: ${e.message}"
        }
    }
}
