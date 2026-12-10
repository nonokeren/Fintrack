package com.pam.fintrack.data.local

import android.content.Context

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("fintrack_prefs", Context.MODE_PRIVATE)

    var awalPeriode: Int
        get() = prefs.getInt("awal_periode", 1)
        set(value) = prefs.edit().putInt("awal_periode", value).apply()

    var ingatkanPersen: Int
        get() = prefs.getInt("ingatkan_persen", 80)
        set(value) = prefs.edit().putInt("ingatkan_persen", value).apply()

    val threshold: Float get() = ingatkanPersen / 100f

    fun uangBulanIni(period: String): Long? =
        prefs.getLong("uang_$period", -1L).takeIf { it >= 0 }

    fun simpanUangBulanIni(period: String, value: Long) =
        prefs.edit().putLong("uang_$period", value).apply()

    var notifTerlewat: Boolean
        get() = prefs.getBoolean("notif_terlewat", true)
        set(value) = prefs.edit().putBoolean("notif_terlewat", value).apply()

    var notifHampirHabis: Boolean
        get() = prefs.getBoolean("notif_hampir_habis", true)
        set(value) = prefs.edit().putBoolean("notif_hampir_habis", value).apply()

    var pengingatMencatat: Boolean
        get() = prefs.getBoolean("pengingat_mencatat", false)
        set(value) = prefs.edit().putBoolean("pengingat_mencatat", value).apply()

    var sembunyikanNominal: Boolean
        get() = prefs.getBoolean("sembunyikan_nominal", true)
        set(value) = prefs.edit().putBoolean("sembunyikan_nominal", value).apply()

    var goyangCatat: Boolean
        get() = prefs.getBoolean("goyang_catat", true)
        set(value) = prefs.edit().putBoolean("goyang_catat", value).apply()

    var simpanLokasi: Boolean
        get() = prefs.getBoolean("simpan_lokasi", false)
        set(value) = prefs.edit().putBoolean("simpan_lokasi", value).apply()
}
