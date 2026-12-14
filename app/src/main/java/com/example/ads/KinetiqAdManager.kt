package com.example.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.core.content.edit
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Centralized, offline-safe AdMob manager for Kinetiq:
 * - Silent background initialization & ad pre-loading/caching on app start
 * - App Open Ad with 4-hour cooldown, 4-hour cache expiry, skipped during Onboarding & active Live Workout
 * - Workout Finish Interstitial (only for completed workouts >= 2 minutes)
 * - Soft Rewarded Ad (Program Templates, JSON Export, Profile Support) with graceful offline fallback
 */
object KinetiqAdManager {

    private const val PREFS_NAME = "kinetiq_ad_prefs"
    private const val KEY_LAST_APP_OPEN_SHOWN_MS = "last_app_open_shown_ms"

    const val APP_OPEN_COOLDOWN_MS = 4L * 60L * 60L * 1000L
    const val APP_OPEN_CACHE_MAX_AGE_MS = 4L * 60L * 60L * 1000L
    const val MIN_WORKOUT_DURATION_FOR_AD_SECONDS = 120L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private val initialized = AtomicBoolean(false)
    @Volatile private var sdkInitialized = false
    @Volatile private var suppressNextAppOpenFlag = false
    @Volatile private var lastFullScreenDismissMs = 0L

    @Volatile private var appOpenAd: AppOpenAd? = null
    @Volatile private var appOpenLoadedAtMs: Long = 0L
    @Volatile private var isLoadingAppOpen = false
    @Volatile private var isShowingFullScreenAd = false

    @Volatile private var interstitialAd: InterstitialAd? = null
    @Volatile private var isLoadingInterstitial = false

    @Volatile private var rewardedAd: RewardedAd? = null
    @Volatile private var isLoadingRewarded = false

    fun initialize(context: Context) {
        if (!BuildConfig.ADS_ENABLED) return
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    sdkInitialized = true
                    mainHandler.post { preloadAll(appContext) }
                }
            }.onFailure {
                initialized.set(false)
            }
        }
    }

    fun suppressNextAppOpen() {
        suppressNextAppOpenFlag = true
    }

    fun preloadAll(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized) return
        val appContext = context.applicationContext
        preloadAppOpenAd(appContext)
        preloadInterstitialAd(appContext)
        preloadRewardedAd(appContext)
    }

    fun isOnline(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching false
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)

    fun isRewardedAdReady(): Boolean = BuildConfig.ADS_ENABLED && rewardedAd != null

    fun canShowAppOpenAd(
        hasCompletedOnboarding: Boolean,
        isWorkoutActive: Boolean,
        lastShownMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!BuildConfig.ADS_ENABLED) return false
        if (!hasCompletedOnboarding || isWorkoutActive) return false
        if (lastShownMillis > 0L && (nowMillis - lastShownMillis) < APP_OPEN_COOLDOWN_MS) return false
        return true
    }

    fun isWorkoutEligibleForInterstitial(durationSeconds: Long): Boolean {
        return BuildConfig.ADS_ENABLED && durationSeconds >= MIN_WORKOUT_DURATION_FOR_AD_SECONDS
    }

    private fun isAppOpenCacheValid(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val ad = appOpenAd ?: return false
        if (appOpenLoadedAtMs <= 0L) return false
        val fresh = (nowMillis - appOpenLoadedAtMs) < APP_OPEN_CACHE_MAX_AGE_MS
        if (!fresh) {
            appOpenAd = null
        }
        return fresh && ad != null
    }

    fun preloadAppOpenAd(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized || isLoadingAppOpen || isAppOpenCacheValid()) return
        val appContext = context.applicationContext
        if (!isOnline(appContext)) return
        isLoadingAppOpen = true
        runCatching {
            AppOpenAd.load(
                appContext,
                BuildConfig.AD_UNIT_APP_OPEN,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        appOpenAd = ad
                        appOpenLoadedAtMs = System.currentTimeMillis()
                        isLoadingAppOpen = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingAppOpen = false
                    }
                }
            )
        }.onFailure {
            isLoadingAppOpen = false
        }
    }

    fun showAppOpenAdIfAvailable(
        activity: Activity,
        hasCompletedOnboarding: Boolean,
        isWorkoutActive: Boolean
    ): Boolean {
        if (suppressNextAppOpenFlag) {
            suppressNextAppOpenFlag = false
            return false
        }
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized || isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) {
            return false
        }
        if (lastFullScreenDismissMs > 0L && (System.currentTimeMillis() - lastFullScreenDismissMs) < 4_000L) {
            return false
        }
        val appContext = activity.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastShown = prefs.getLong(KEY_LAST_APP_OPEN_SHOWN_MS, 0L)
        val now = System.currentTimeMillis()
        if (!canShowAppOpenAd(hasCompletedOnboarding, isWorkoutActive, lastShown, now)) {
            return false
        }
        if (!isAppOpenCacheValid(now)) {
            preloadAppOpenAd(appContext)
            return false
        }
        val ad = appOpenAd ?: return false
        appOpenAd = null
        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                prefs.edit { putLong(KEY_LAST_APP_OPEN_SHOWN_MS, System.currentTimeMillis()) }
            }

            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                preloadAppOpenAd(appContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                preloadAppOpenAd(appContext)
            }
        }
        return runCatching {
            ad.show(activity)
            true
        }.getOrElse {
            isShowingFullScreenAd = false
            preloadAppOpenAd(appContext)
            false
        }
    }

    fun preloadInterstitialAd(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized || isLoadingInterstitial || interstitialAd != null) return
        val appContext = context.applicationContext
        if (!isOnline(appContext)) return
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                appContext,
                BuildConfig.AD_UNIT_INTERSTITIAL,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
        }
    }

    fun showWorkoutFinishInterstitialIfReady(
        activity: Activity,
        workoutDurationSeconds: Long,
        onDone: () -> Unit = {}
    ) {
        val appContext = activity.applicationContext
        if (!isWorkoutEligibleForInterstitial(workoutDurationSeconds) ||
            isShowingFullScreenAd ||
            activity.isFinishing ||
            activity.isDestroyed
        ) {
            onDone()
            preloadInterstitialAd(appContext)
            return
        }
        val ad = interstitialAd
        if (ad == null) {
            onDone()
            preloadInterstitialAd(appContext)
            return
        }
        interstitialAd = null
        isShowingFullScreenAd = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                lastFullScreenDismissMs = System.currentTimeMillis()
                preloadInterstitialAd(appContext)
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                lastFullScreenDismissMs = System.currentTimeMillis()
                preloadInterstitialAd(appContext)
                onDone()
            }
        }
        runCatching {
            ad.show(activity)
        }.onFailure {
            isShowingFullScreenAd = false
            preloadInterstitialAd(appContext)
            onDone()
        }
    }

    fun preloadRewardedAd(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized || isLoadingRewarded || rewardedAd != null) return
        val appContext = context.applicationContext
        if (!isOnline(appContext)) return
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                appContext,
                BuildConfig.AD_UNIT_REWARDED,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoadingRewarded = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
        }
    }

    /**
     * Shows a cached Rewarded Ad if available. Always invokes [onComplete] with `true` if
     * the user earned the reward or `false` if unavailable/dismissed early so callers can
     * apply a graceful offline fallback without ever blocking the user.
     */
    fun showRewardedAd(
        activity: Activity,
        onComplete: (earnedReward: Boolean) -> Unit
    ) {
        val appContext = activity.applicationContext
        if (!BuildConfig.ADS_ENABLED || isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) {
            onComplete(false)
            return
        }
        val ad = rewardedAd
        if (ad == null) {
            preloadRewardedAd(appContext)
            onComplete(false)
            return
        }
        rewardedAd = null
        isShowingFullScreenAd = true
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                isShowingFullScreenAd = false
                lastFullScreenDismissMs = System.currentTimeMillis()
                preloadRewardedAd(appContext)
                onComplete(earned)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                lastFullScreenDismissMs = System.currentTimeMillis()
                preloadRewardedAd(appContext)
                onComplete(false)
            }
        }
        runCatching {
            ad.show(activity) {
                earned = true
            }
        }.onFailure {
            isShowingFullScreenAd = false
            preloadRewardedAd(appContext)
            onComplete(false)
        }
    }
}
