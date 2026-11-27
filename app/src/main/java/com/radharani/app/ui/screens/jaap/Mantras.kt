package com.radharani.app.ui.screens.jaap

import androidx.compose.ui.graphics.Color

data class Mantra(
    val id: String,
    /** Short name for the selector chip. */
    val name: String,
    /** Devanagari text shown on the chant button. */
    val devanagari: String,
    /** Roman transliteration for readers who don't read Hindi. */
    val transliteration: String,
    /** A simple, child-friendly meaning. */
    val meaning: String,
    /** Word that floats up on each tap. */
    val floatWord: String,
    /** Background gradient (top → bottom) and accent colour. */
    val gradient: List<Color>,
    val accent: Color,
)

val Mantras = listOf(
    Mantra(
        id = "radhe",
        name = "Radhe Radhe",
        devanagari = "राधे राधे",
        transliteration = "Radhe Radhe",
        meaning = "Calling Shri Radha Rani with love — the sweetest name in Braj.",
        floatWord = "राधे",
        gradient = listOf(Color(0xFF8E1F5B), Color(0xFFD6457F), Color(0xFFF7A1B8)),
        accent = Color(0xFFFFD1DF),
    ),
    Mantra(
        id = "krishnaya",
        name = "Om Krishnaya",
        devanagari = "ॐ कृष्णाय वासुदेवाय\nहरये परमात्मने।\nप्रणतः क्लेशनाशाय\nगोविन्दाय नमो नमः॥",
        transliteration = "Om Krishnaya Vasudevaya Haraye Paramatmane,\nPranatah Kleshanashaya Govindaya Namo Namah",
        meaning = "We bow to Shri Krishna, son of Vasudeva, who takes away the troubles of all who come to Him.",
        floatWord = "ॐ",
        gradient = listOf(Color(0xFF101B4D), Color(0xFF2A3F9E), Color(0xFF5A6FD8)),
        accent = Color(0xFFB9C6FF),
    ),
    Mantra(
        id = "mahamantra",
        name = "Hare Krishna",
        devanagari = "हरे कृष्ण हरे कृष्ण\nकृष्ण कृष्ण हरे हरे।\nहरे राम हरे राम\nराम राम हरे हरे॥",
        transliteration = "Hare Krishna Hare Krishna, Krishna Krishna Hare Hare,\nHare Rama Hare Rama, Rama Rama Hare Hare",
        meaning = "The Maha Mantra — a joyful song of the holy names of Krishna and Rama.",
        floatWord = "हरे",
        gradient = listOf(Color(0xFF7A2E00), Color(0xFFE0701A), Color(0xFFFFC25C)),
        accent = Color(0xFFFFE2B0),
    ),
    Mantra(
        id = "vasudevaya",
        name = "Om Namo Bhagavate",
        devanagari = "ॐ नमो भगवते\nवासुदेवाय",
        transliteration = "Om Namo Bhagavate Vasudevaya",
        meaning = "I bow to Bhagavan Vasudeva — the Lord who lives in every heart.",
        floatWord = "ॐ",
        gradient = listOf(Color(0xFF00403A), Color(0xFF0E9F8E), Color(0xFF6FD6C3)),
        accent = Color(0xFFBDF2E8),
    ),
    Mantra(
        id = "sharanam",
        name = "Shri Krishna Sharanam",
        devanagari = "श्री कृष्णः\nशरणं मम",
        transliteration = "Shri Krishnah Sharanam Mama",
        meaning = "Shri Krishna is my shelter — I am always safe with Him.",
        floatWord = "श्री",
        gradient = listOf(Color(0xFF2E1065), Color(0xFF6D3FD1), Color(0xFFB79CFF)),
        accent = Color(0xFFE4D8FF),
    ),
)
