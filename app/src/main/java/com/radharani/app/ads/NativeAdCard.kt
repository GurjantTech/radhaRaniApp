package com.radharani.app.ads

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.radharani.app.ui.screens.components.ShortsRingBrush
import com.radharani.app.ui.screens.components.shimmerBrush

/**
 * Medium / Small: generic cards (Settings, Jaap, Mantra info, exit dialog).
 * Short: tall 9:16 tile matching the Shorts cards.
 * Video: card matching the story (VideoCard) cards.
 */
enum class NativeAdStyle { Medium, Small, Short, Video }

/**
 * A native ad styled like the app's cards, with a "Sponsored" label and an "Ad" badge.
 * Renders nothing until an ad is loaded, so there's never an empty gap.
 */
@Composable
fun NativeAdCard(
    placement: String,
    modifier: Modifier = Modifier,
    style: NativeAdStyle = NativeAdStyle.Medium,
) {
    val context = LocalContext.current
    val canRequest = AdsManager.canRequestAds
    LaunchedEffect(placement, canRequest) {
        if (canRequest) NativeAds.preload(context, placement)
    }
    val ad = NativeAds.get(placement) ?: return
    val palette = rememberPalette()

    Column(modifier.fillMaxWidth()) {
        Text(
            "Sponsored",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            AndroidView(
                factory = { ctx -> NativeAdLayout(ctx, style, palette) },
                update = { it.bind(ad) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Ad slot that sits *inside* a list of Shorts or story cards and looks like them.
 * Shows a soft placeholder of the same size while loading. The caller should skip the
 * slot when [NativeAds.isUnavailable] is true, so failed ads leave no gap.
 */
@Composable
fun InlineNativeAd(
    placement: String,
    style: NativeAdStyle,
    modifier: Modifier = Modifier,
) {
    require(style == NativeAdStyle.Short || style == NativeAdStyle.Video)
    val context = LocalContext.current
    val canRequest = AdsManager.canRequestAds
    LaunchedEffect(placement, canRequest) {
        if (canRequest) NativeAds.preload(context, placement, portrait = style == NativeAdStyle.Short)
    }
    val ad = NativeAds.get(placement)
    val palette = rememberPalette()

    if (style == NativeAdStyle.Short) {
        // Same frame as ShortCard: gradient ring, 22dp corners, 9:16 content.
        val outer = RoundedCornerShape(22.dp)
        Box(
            modifier
                .shadow(6.dp, outer)
                .background(ShortsRingBrush, outer)
                .padding(2.5.dp)
                .clip(RoundedCornerShape(20.dp))
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
        ) {
            if (ad == null) {
                Box(Modifier.fillMaxSize().background(shimmerBrush()))
            } else {
                AndroidView(
                    factory = { ctx -> NativeAdLayout(ctx, style, palette) },
                    update = { it.bind(ad) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    } else {
        // Same frame as VideoCard: large rounded surface with soft shadow.
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            if (ad == null) {
                Column {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(shimmerBrush()))
                    Box(Modifier.fillMaxWidth().height(96.dp))
                }
            } else {
                AndroidView(
                    factory = { ctx -> NativeAdLayout(ctx, style, palette) },
                    update = { it.bind(ad) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun rememberPalette(): AdPalette {
    val colors = MaterialTheme.colorScheme
    return AdPalette(
        text = colors.onSurface.toArgb(),
        muted = colors.onSurfaceVariant.toArgb(),
        cta = colors.primary.toArgb(),
        onCta = colors.onPrimary.toArgb(),
        badge = colors.secondary.toArgb(),
        onBadge = colors.onSecondary.toArgb(),
        placeholder = colors.surfaceContainerHigh.toArgb(),
        tileTop = Color(0xFF1B2A6B).toArgb(),
        tileBottom = Color(0xFF3A2A8E).toArgb(),
    )
}

private data class AdPalette(
    val text: Int, val muted: Int, val cta: Int, val onCta: Int,
    val badge: Int, val onBadge: Int, val placeholder: Int,
    val tileTop: Int, val tileBottom: Int,
)

/** Programmatic NativeAdView layouts (no XML needed). */
@SuppressLint("ViewConstructor")
private class NativeAdLayout(
    context: Context,
    private val style: NativeAdStyle,
    private val palette: AdPalette,
) : FrameLayout(context) {

    private val adView = NativeAdView(context)
    private val icon = ImageView(context)
    private val headline = TextView(context)
    private val advertiser = TextView(context)
    private val body = TextView(context)
    private val cta = TextView(context)
    private val media: MediaView? = if (style != NativeAdStyle.Small) MediaView(context) else null
    private var boundAd: NativeAd? = null

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun dpf(v: Float) = v * resources.displayMetrics.density

    private fun rounded(view: View, radiusDp: Int) {
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) =
                outline.setRoundRect(0, 0, v.width, v.height, dp(radiusDp).toFloat())
        }
        view.clipToOutline = true
    }

    private fun badge(): TextView = TextView(context).apply {
        text = "Ad"
        textSize = 10f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(palette.onBadge)
        setPadding(dp(6), dp(1), dp(6), dp(1))
        background = GradientDrawable().apply { cornerRadius = dpf(4f); setColor(palette.badge) }
    }

    private fun styleCta(textSizeSp: Float, vPad: Int, hPad: Int) = cta.apply {
        textSize = textSizeSp
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(palette.onCta)
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        setPadding(dp(hPad), dp(vPad), dp(hPad), dp(vPad))
        background = GradientDrawable().apply { cornerRadius = dpf(50f); setColor(palette.cta) }
    }

    private fun metaRow(textColor: Int): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(badge())
        advertiser.setTextColor(textColor)
        addView(advertiser, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { marginStart = dp(6) })
    }

    init {
        icon.scaleType = ImageView.ScaleType.CENTER_CROP
        icon.setBackgroundColor(palette.placeholder)
        headline.apply {
            setTypeface(typeface, Typeface.BOLD)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        advertiser.apply {
            textSize = 12f
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        body.apply {
            textSize = 13f
            setTextColor(palette.muted)
            ellipsize = TextUtils.TruncateAt.END
        }

        val root: View = when (style) {
            NativeAdStyle.Medium -> buildMedium()
            NativeAdStyle.Small -> buildSmall()
            NativeAdStyle.Short -> buildShort()
            NativeAdStyle.Video -> buildVideo()
        }
        val fill = style == NativeAdStyle.Short
        adView.addView(root, LayoutParams(MATCH_PARENT, if (fill) MATCH_PARENT else WRAP_CONTENT))
        addView(adView, LayoutParams(MATCH_PARENT, if (fill) MATCH_PARENT else WRAP_CONTENT))

        // Register only the asset views this layout actually contains: an asset view that
        // isn't inside the NativeAdView is flagged as "advertiser assets outside native ad view".
        adView.headlineView = headline.takeIf { it.parent != null }
        adView.bodyView = body.takeIf { it.parent != null }
        adView.iconView = icon.takeIf { it.parent != null }
        adView.advertiserView = advertiser.takeIf { it.parent != null }
        adView.callToActionView = cta.takeIf { it.parent != null }
        media?.let {
            it.setImageScaleType(ImageView.ScaleType.CENTER_CROP)
            adView.mediaView = it
        }
    }

    // ── Generic card with large media (Mantra info, exit dialog) ──
    private fun buildMedium(): View {
        headline.textSize = 15f
        headline.setTextColor(palette.text)
        body.maxLines = 2
        rounded(icon, 10)
        styleCta(14f, 10, 16)
        val textCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(headline)
            addView(metaRow(palette.muted), LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(4) })
        }
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(icon, LinearLayout.LayoutParams(dp(44), dp(44)))
                addView(textCol, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
            })
            addView(body, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(10) })
            addView(AspectFrame(context, 16, 9).apply {
                rounded(this, 14)
                setBackgroundColor(palette.placeholder)
                addView(media, LayoutParams(MATCH_PARENT, MATCH_PARENT))
            }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(12) })
            addView(cta, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(12) })
        }
    }

    // ── Compact row (Settings, Jaap) ──
    private fun buildSmall(): View {
        headline.textSize = 15f
        headline.setTextColor(palette.text)
        body.maxLines = 1
        rounded(icon, 10)
        styleCta(14f, 10, 16)
        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(headline)
            addView(metaRow(palette.muted), LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(4) })
            addView(body, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(2) })
        }
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(col, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply { marginStart = dp(12); marginEnd = dp(10) })
            addView(cta, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
        }
    }

    // ── Tall tile matching the Shorts cards: media on top, text + button below (never over the media) ──
    private fun buildShort(): View {
        val white = 0xFFFFFFFF.toInt()
        headline.textSize = 13f
        headline.setTextColor(white)
        styleCta(12f, 7, 10)
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(palette.tileTop, palette.tileBottom)
            )
            addView(FrameLayout(context).apply {
                setBackgroundColor(palette.placeholder)
                addView(media, LayoutParams(MATCH_PARENT, MATCH_PARENT))
            }, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(8), dp(10), dp(10))
                addView(metaRow(0xCCFFFFFF.toInt()))
                addView(headline, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(4) })
                addView(cta, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(8) })
            }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }
    }

    // ── Card matching the story cards: 16:9 media, then title, advertiser and button ──
    private fun buildVideo(): View {
        headline.textSize = 16f
        headline.setTextColor(palette.text)
        body.maxLines = 1
        rounded(icon, 8)
        styleCta(13f, 8, 14)
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(AspectFrame(context, 16, 9).apply {
                setBackgroundColor(palette.placeholder)
                addView(media, LayoutParams(MATCH_PARENT, MATCH_PARENT))
            }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
                addView(headline)
                addView(body, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(4) })
                addView(LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    addView(icon, LinearLayout.LayoutParams(dp(28), dp(28)))
                    addView(metaRow(palette.muted), LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply {
                        marginStart = dp(8); marginEnd = dp(10)
                    })
                    addView(cta, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
                }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = dp(10) })
            }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }
    }

    fun bind(ad: NativeAd) {
        if (boundAd === ad) return
        boundAd = ad
        headline.text = ad.headline
        body.text = ad.body
        body.visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
        advertiser.text = ad.advertiser ?: ad.store ?: "Sponsored"
        cta.text = ad.callToAction ?: "Open"
        cta.visibility = if (ad.callToAction == null) View.GONE else View.VISIBLE
        val drawable = ad.icon?.drawable
        icon.setImageDrawable(drawable)
        icon.visibility = if (drawable == null) View.GONE else View.VISIBLE
        media?.mediaContent = ad.mediaContent
        adView.setNativeAd(ad)
    }
}

/** Keeps a child at a fixed aspect ratio (media is always above AdMob's 120dp minimum). */
private class AspectFrame(context: Context, private val w: Int, private val h: Int) : FrameLayout(context) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(width * h / w, MeasureSpec.EXACTLY)
        )
    }
}
