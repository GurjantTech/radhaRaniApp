package com.radharani.app.ui.screens.model

data class Items(val etag: String? = "aSbPwk4XotEhmNFlntH4h3pPvy8", val snippet: Snippet?=null)
data class Snippet(
    val channelId: String?="UCL4zZIWzz-Mg15CvCAO1krg",
    val title: String? = "Gopi Kund Mein Kya Chhupa Tha? \uD83D\uDE31 Vrindavan Ka Sabse Bada Rahasya Ep 1 #bhaktistories #cartoon #annie",
    val description: String? = "Join us on an epic journey of spiritual discovery as we unravel the mysteries of Vrindavan in our animated stories series, starting ...",
    val thumbnails: Thumbnails,
    val channelTitle: String,
    val publishTime: String
)

data class Thumbnails(val default: Default, val medium: Medium, val high: High)
data class Default(
    val url: String? = "https://i.ytimg.com/vi/5f7TVNq2bF0/default.jpg",
    val width: Int? = 120,
    val height: Int? = 90
)

data class Medium(
    val url: String? = "https://i.ytimg.com/vi/5f7TVNq2bF0/mqdefault.jpg",
    val width: Int? = 320,
    val height: Int? = 180
)

data class High(
    val url: String? = "https://i.ytimg.com/vi/5f7TVNq2bF0/hqdefault.jpg",
    val width: Int? = 480,
    val height: Int? = 360
)
