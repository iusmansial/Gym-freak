package com.example.ads

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.ui.components.KinetiqSquircleMedium
import com.example.ui.theme.KinetiqThemeExtras
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Editorial, theme-matched AdMob Native Advanced card that blends seamlessly with Kinetiq's
 * Obsidian Volt (Dark) and Alabaster Studio (Light) surfaces.
 *
 * - Collapses completely (0 dp) when offline, while loading, or during an active 24h Ad-Free Pass.
 * - Uses official [NativeAdView] bindings (headline, body, icon, advertiser, CTA, and automatic
 *   AdChoices icon) with an unambiguous "Ad" badge for 100% Google AdMob policy compliance.
 */
@Composable
fun KinetiqNativeAdCard(
    modifier: Modifier = Modifier
) {
    if (!BuildConfig.ADS_ENABLED) return
    val context = LocalContext.current
    val nativeAd by KinetiqAdManager.nativeAdFlow.collectAsStateWithLifecycle()
    val adFreeUntilMs by KinetiqAdManager.adFreeUntilMsFlow.collectAsStateWithLifecycle()

    LaunchedEffect(adFreeUntilMs) {
        if (!KinetiqAdManager.isAdFreePassActiveForTimestamp(adFreeUntilMs)) {
            KinetiqAdManager.preloadNativeAd(context)
        }
    }

    if (KinetiqAdManager.isAdFreePassActiveForTimestamp(adFreeUntilMs)) return
    val ad = nativeAd ?: return

    val extras = KinetiqThemeExtras.colors
    val cardBgArgb = extras.cardSurface.toArgb()
    val elevatedBgArgb = extras.cardSurfaceElevated.toArgb()
    val accentArgb = extras.accent.toArgb()
    val onAccentArgb = extras.onAccent.toArgb()
    val accentContainerArgb = extras.accentContainer.toArgb()
    val inkArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedArgb = extras.textMuted.toArgb()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kinetiq_native_ad_card"),
        shape = KinetiqSquircleMedium,
        color = extras.cardSurface,
        border = BorderStroke(0.5.dp, extras.subtleBorder)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                fun dp(v: Int): Int =
                    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), ctx.resources.displayMetrics).toInt()

                val adView = NativeAdView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                val rootCol = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(14), dp(12), dp(14), dp(14))
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }

                // Top attribution row: "Ad" badge + advertiser name
                val topRow = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                val adBadge = TextView(ctx).apply {
                    id = View.generateViewId()
                    text = "Ad"
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                    setTypeface(typeface, Typeface.BOLD)
                    setPadding(dp(7), dp(2), dp(7), dp(2))
                    tag = "ad_badge"
                }
                val advertiserView = TextView(ctx).apply {
                    id = View.generateViewId()
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    setPadding(dp(8), 0, dp(24), 0)
                    tag = "ad_advertiser"
                }
                topRow.addView(adBadge)
                topRow.addView(advertiserView)

                // Middle row: App Icon + Headline + Body
                val contentRow = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = dp(10)
                    layoutParams = lp
                }
                val iconView = ImageView(ctx).apply {
                    id = View.generateViewId()
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    val lp = LinearLayout.LayoutParams(dp(44), dp(44))
                    lp.marginEnd = dp(12)
                    layoutParams = lp
                    tag = "ad_icon"
                }
                val textCol = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                val headlineView = TextView(ctx).apply {
                    id = View.generateViewId()
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    setTypeface(typeface, Typeface.BOLD)
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    tag = "ad_headline"
                }
                val bodyView = TextView(ctx).apply {
                    id = View.generateViewId()
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = dp(3)
                    layoutParams = lp
                    tag = "ad_body"
                }
                textCol.addView(headlineView)
                textCol.addView(bodyView)
                contentRow.addView(iconView)
                contentRow.addView(textCol)

                // CTA button row
                val ctaButton = Button(ctx).apply {
                    id = View.generateViewId()
                    isAllCaps = false
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                    setTypeface(typeface, Typeface.BOLD)
                    minHeight = dp(40)
                    minimumHeight = dp(40)
                    setPadding(dp(16), dp(8), dp(16), dp(8))
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = dp(12)
                    layoutParams = lp
                    tag = "ad_cta"
                }

                rootCol.addView(topRow)
                rootCol.addView(contentRow)
                rootCol.addView(ctaButton)
                adView.addView(rootCol)

                adView.headlineView = headlineView
                adView.bodyView = bodyView
                adView.iconView = iconView
                adView.advertiserView = advertiserView
                adView.callToActionView = ctaButton
                adView
            },
            update = { adView ->
                val dm = adView.resources.displayMetrics
                fun dpF(v: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, dm)

                adView.setBackgroundColor(cardBgArgb)

                val badge = adView.findViewWithTag<TextView>("ad_badge")
                badge?.apply {
                    setTextColor(accentArgb)
                    background = GradientDrawable().apply {
                        cornerRadius = dpF(6f)
                        setColor(accentContainerArgb)
                    }
                }

                val advertiserTv = adView.advertiserView as? TextView
                val advertiserText = ad.advertiser ?: ad.store ?: "Sponsored"
                advertiserTv?.apply {
                    text = advertiserText
                    setTextColor(mutedArgb)
                    visibility = View.VISIBLE
                }

                val headlineTv = adView.headlineView as? TextView
                headlineTv?.apply {
                    text = ad.headline ?: ""
                    setTextColor(inkArgb)
                }

                val bodyTv = adView.bodyView as? TextView
                if (!ad.body.isNullOrBlank()) {
                    bodyTv?.text = ad.body
                    bodyTv?.setTextColor(mutedArgb)
                    bodyTv?.visibility = View.VISIBLE
                } else {
                    bodyTv?.visibility = View.GONE
                }

                val iconIv = adView.iconView as? ImageView
                val iconDrawable = ad.icon?.drawable
                if (iconDrawable != null) {
                    iconIv?.setImageDrawable(iconDrawable)
                    iconIv?.background = GradientDrawable().apply {
                        cornerRadius = dpF(10f)
                        setColor(elevatedBgArgb)
                    }
                    iconIv?.clipToOutline = true
                    iconIv?.visibility = View.VISIBLE
                } else {
                    iconIv?.visibility = View.GONE
                }

                val ctaBtn = adView.callToActionView as? Button
                if (!ad.callToAction.isNullOrBlank()) {
                    ctaBtn?.text = ad.callToAction
                    ctaBtn?.setTextColor(onAccentArgb)
                    ctaBtn?.background = GradientDrawable().apply {
                        cornerRadius = dpF(12f)
                        setColor(accentArgb)
                    }
                    ctaBtn?.visibility = View.VISIBLE
                } else {
                    ctaBtn?.visibility = View.GONE
                }

                adView.setNativeAd(ad)
            }
        )
    }
}
