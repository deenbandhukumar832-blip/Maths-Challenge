package com.example.domain

/** Compact bilingual helper for instant English / Hindi switching. */
fun bi(lang: String, en: String, hi: String): String = if (lang == "hi") hi else en

object BoardCatalog {
    val boards = listOf("CBSE", "ICSE", "State Board", "General")
}
