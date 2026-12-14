package com.example.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.edit
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Pro-level, offline-safe, Play-policy-compliant AdMob manager for Kinetiq:
 * - Google UMP Consent SDK (GDPR / EEA / UK high-eCPM compliance + Settings Privacy Options)
 * - Exponential backoff auto-retry (15s -> 45s -> 120s) + NetworkCallback reconnect pre-warming
 * - App Open Ad: 90-min show cooldown, 4-hour Google cache expiry, skipped during Onboarding,
 *   active Live Workout, pickers, rotation, and 24-hour Ad-Free Pass
 * - Transition & Workout-Finish Interstitials: 3-min global cooldown, max 6/day cap, 60s grace
 *   after App Open Ad, never during Live Workout
 * - High-eCPM Rewarded Ads: instant show or on-demand load-and-show (6s timeout) + 24h Ad-Free Pass
 * - Native Advanced Ad cache: single subtle card for Home/Recipes that collapses cleanly when offline
 */
object KinetiqAdManager {

    private const val TAG = "KinetiqAds"
    private const val PREFS_NAME = "kinetiq_ad_prefs"
    private const val KEY_LAST_APP_OPEN_SHOWN_MS = "last_app_open_shown_ms"
    private const val KEY_LAST_INTERSTITIAL_SHOWN_MS = "last_interstitial_shown_ms"
    private const val KEY_INTERSTITIAL_COUNT_DAY = "interstitial_count_day"
    private const val KEY_INTERSTITIAL_COUNT_TODAY = "interstitial_count_today"
    private const val KEY_AD_FREE_UNTIL_MS = "ad_free_until_ms"

    const val APP_OPEN_COOLDOWN_MS = 90L * 60L * 1000L
    const val APP_OPEN_CACHE_MAX_AGE_MS = 4L * 60L * 60L * 1000L
    const val MIN_WORKOUT_DURATION_FOR_AD_SECONDS = 90L
    const val INTERSTITIAL_COOLDOWN_MS = 3L * 60L * 1000L
    const val INTERSTITIAL_DAILY_CAP = 6
    const val INTERSTITIAL_AFTER_APP_OPEN_GRACE_MS = 60L * 1000L
    const val AD_FREE_PASS_DURATION_MS = 24L * 60L * 60L * 1000L

    private val RETRY_DELAYS_MS = longArrayOf(15_000L, 45_000L, 120_000L)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private val sdkInitStarted = AtomicBoolean(false)
    private val networkCallbackRegistered = AtomicBoolean(false)

    @Volatile private var sdkInitialized = false
    @Volatile private var suppressNextAppOpenFlag = false
    @Volatile private var lastFullScreenDismissMs = 0L

    @Volatile private var appOpenAd: AppOpenAd? = null
    @Volatile private var appOpenLoadedAtMs: Long = 0L
    @Volatile private var isLoadingAppOpen = false
    @Volatile private var appOpenRetryAttempt = 0
    @Volatile private var isShowingFullScreenAd = false

    @Volatile private var interstitialAd: InterstitialAd? = null
    @Volatile private var isLoadingInterstitial = false
    @Volatile private var interstitialRetryAttempt = 0

    @Volatile private var rewardedAd: RewardedAd? = null
    @Volatile private var isLoadingRewarded = false
    @Volatile private var rewardedRetryAttempt = 0

    @Volatile private var isLoadingNative = false
    @Volatile private var nativeRetryAttempt = 0

    private val _nativeAdFlow = MutableStateFlow<NativeAd?>(null)
    val nativeAdFlow: StateFlow<NativeAd?> = _nativeAdFlow.asStateFlow()

    private val _adFreeUntilMsFlow = MutableStateFlow(0L)
    val adFreeUntilMsFlow: StateFlow<Long> = _adFreeUntilMsFlow.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    /**
     * Entry point from MainActivity.onCreate: runs Google UMP Consent check (GDPR / EEA / UK)
     * and initializes MobileAds as soon as consent allows ad requests.
     */
    fun initializeWithConsent(activity: Activity) {
        if (!BuildConfig.ADS_ENABLED) return
        val appContext = activity.applicationContext
        syncAdFreePassFromPrefs(appContext)
        registerNetworkReconnectPreloader(appContext)

        runCatching {
            val consentInfo = UserMessagingPlatform.getConsentInformation(appContext)
            if (consentInfo.canRequestAds()) {
                startMobileAdsSdk(appContext)
            }
            val params = ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()
            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    _isPrivacyOptionsRequired.value =
                        consentInfo.privacyOptionsRequirementStatus ==
                            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    if (!activity.isFinishing && !activity.isDestroyed) {
                        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                            _isPrivacyOptionsRequired.value =
                                consentInfo.privacyOptionsRequirementStatus ==
                                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                            if (consentInfo.canRequestAds()) {
                                startMobileAdsSdk(appContext)
                            }
                        }
                    } else if (consentInfo.canRequestAds()) {
                        startMobileAdsSdk(appContext)
                    }
                },
                {
                    // Offline or UMP error — proceed cleanly if prior consent allows ads
                    if (consentInfo.canRequestAds()) {
                        startMobileAdsSdk(appContext)
                    }
                }
            )
        }.onFailure {
            // Fallback for environments where UMP is unavailable
            startMobileAdsSdk(appContext)
        }
    }

    /** Backwards-compatible non-Activity initializer. */
    fun initialize(context: Context) {
        if (!BuildConfig.ADS_ENABLED) return
        val appContext = context.applicationContext
        syncAdFreePassFromPrefs(appContext)
        registerNetworkReconnectPreloader(appContext)
        startMobileAdsSdk(appContext)
    }

    fun showPrivacyOptionsForm(activity: Activity, onDismissed: () -> Unit = {}) {
        if (activity.isFinishing || activity.isDestroyed) {
            onDismissed()
            return
        }
        suppressNextAppOpen()
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) {
                val consentInfo = UserMessagingPlatform.getConsentInformation(activity.applicationContext)
                _isPrivacyOptionsRequired.value =
                    consentInfo.privacyOptionsRequirementStatus ==
                        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                if (consentInfo.canRequestAds()) {
                    startMobileAdsSdk(activity.applicationContext)
                }
                onDismissed()
            }
        }.onFailure {
            onDismissed()
        }
    }

    private fun startMobileAdsSdk(appContext: Context) {
        if (!BuildConfig.ADS_ENABLED) return
        if (!sdkInitStarted.compareAndSet(false, true)) {
            if (sdkInitialized) {
                mainHandler.post { preloadAll(appContext) }
            }
            return
        }
        scope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    sdkInitialized = true
                    mainHandler.post { preloadAll(appContext) }
                }
            }.onFailure {
                sdkInitStarted.set(false)
            }
        }
    }

    private fun registerNetworkReconnectPreloader(appContext: Context) {
        if (!networkCallbackRegistered.compareAndSet(false, true)) return
        runCatching {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@runCatching
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    appOpenRetryAttempt = 0
                    interstitialRetryAttempt = 0
                    rewardedRetryAttempt = 0
                    nativeRetryAttempt = 0
                    if (sdkInitialized) {
                        mainHandler.post { preloadAll(appContext) }
                    }
                }
            })
        }
    }

    fun syncAdFreePassFromPrefs(context: Context) {
        val until = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getLong(KEY_AD_FREE_UNTIL_MS, 0L)
        _adFreeUntilMsFlow.value = until
    }

    fun isAdFreePassActive(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val until = _adFreeUntilMsFlow.value.takeIf { it > 0L }
            ?: context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_AD_FREE_UNTIL_MS, 0L)
        return isAdFreePassActiveForTimestamp(until, nowMillis)
    }

    fun isAdFreePassActiveForTimestamp(
        adFreeUntilMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean = adFreeUntilMillis > nowMillis

    fun grantAdFreePass(
        context: Context,
        durationMillis: Long = AD_FREE_PASS_DURATION_MS,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val base = maxOf(nowMillis, _adFreeUntilMsFlow.value)
        val newUntil = base + durationMillis
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit { putLong(KEY_AD_FREE_UNTIL_MS, newUntil) }
        _adFreeUntilMsFlow.value = newUntil
        // Clear displayed native ad immediately so user sees ad-free UI right away
        val oldNative = _nativeAdFlow.value
        _nativeAdFlow.value = null
        mainHandler.post { runCatching { oldNative?.destroy() } }
        return newUntil
    }

    fun suppressNextAppOpen() {
        suppressNextAppOpenFlag = true
    }

    fun preloadAll(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized) return
        val appContext = context.applicationContext
        syncAdFreePassFromPrefs(appContext)
        preloadRewardedAd(appContext)
        if (!isAdFreePassActive(appContext)) {
            preloadAppOpenAd(appContext)
            preloadInterstitialAd(appContext)
            preloadNativeAd(appContext)
        }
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
        nowMillis: Long = System.currentTimeMillis(),
        adFreeUntilMillis: Long = 0L
    ): Boolean {
        if (!BuildConfig.ADS_ENABLED) return false
        if (!hasCompletedOnboarding || isWorkoutActive) return false
        if (isAdFreePassActiveForTimestamp(adFreeUntilMillis, nowMillis)) return false
        if (lastShownMillis > 0L && (nowMillis - lastShownMillis) < APP_OPEN_COOLDOWN_MS) return false
        return true
    }

    fun isWorkoutEligibleForInterstitial(durationSeconds: Long): Boolean {
        return BuildConfig.ADS_ENABLED && durationSeconds >= MIN_WORKOUT_DURATION_FOR_AD_SECONDS
    }

    fun canShowTransitionInterstitial(
        lastInterstitialMillis: Long,
        lastAppOpenMillis: Long,
        shownTodayCount: Int,
        adFreeUntilMillis: Long = 0L,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!BuildConfig.ADS_ENABLED) return false
        if (isAdFreePassActiveForTimestamp(adFreeUntilMillis, nowMillis)) return false
        if (shownTodayCount >= INTERSTITIAL_DAILY_CAP) return false
        if (lastInterstitialMillis > 0L && (nowMillis - lastInterstitialMillis) < INTERSTITIAL_COOLDOWN_MS) return false
        if (lastAppOpenMillis > 0L && (nowMillis - lastAppOpenMillis) < INTERSTITIAL_AFTER_APP_OPEN_GRACE_MS) return false
        return true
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

    private fun scheduleRetry(attemptIndex: Int, block: () -> Unit) {
        if (attemptIndex < 0 || attemptIndex >= RETRY_DELAYS_MS.size) return
        mainHandler.postDelayed(block, RETRY_DELAYS_MS[attemptIndex])
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun getInterstitialCountToday(prefs: android.content.SharedPreferences): Int {
        val savedDay = prefs.getString(KEY_INTERSTITIAL_COUNT_DAY, null)
        return if (savedDay == todayKey()) prefs.getInt(KEY_INTERSTITIAL_COUNT_TODAY, 0) else 0
    }

    private fun recordInterstitialShown(prefs: android.content.SharedPreferences) {
        val today = todayKey()
        val count = getInterstitialCountToday(prefs) + 1
        prefs.edit {
            putLong(KEY_LAST_INTERSTITIAL_SHOWN_MS, System.currentTimeMillis())
            putString(KEY_INTERSTITIAL_COUNT_DAY, today)
            putInt(KEY_INTERSTITIAL_COUNT_TODAY, count)
        }
    }

    fun preloadAppOpenAd(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized || isLoadingAppOpen || isAppOpenCacheValid()) return
        val appContext = context.applicationContext
        if (isAdFreePassActive(appContext) || !isOnline(appContext)) return
        isLoadingAppOpen = true
        runCatching {
            AppOpenAd.load(
                appContext,
                BuildConfig.AD_UNIT_APP_OPEN,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        ad.setOnPaidEventListener { value ->
                            Log.d(TAG, "AppOpen paid=${value.valueMicros} ${value.currencyCode}")
                        }
                        appOpenAd = ad
                        appOpenLoadedAtMs = System.currentTimeMillis()
                        appOpenRetryAttempt = 0
                        isLoadingAppOpen = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingAppOpen = false
                        val attempt = appOpenRetryAttempt++
                        scheduleRetry(attempt) { preloadAppOpenAd(appContext) }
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
        val adFreeUntil = prefs.getLong(KEY_AD_FREE_UNTIL_MS, 0L)
        val now = System.currentTimeMillis()
        if (!canShowAppOpenAd(hasCompletedOnboarding, isWorkoutActive, lastShown, now, adFreeUntil)) {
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
                lastFullScreenDismissMs = System.currentTimeMillis()
                preloadAppOpenAd(appContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                isShowingFullScreenAd = false
                lastFullScreenDismissMs = System.currentTimeMillis()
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
        if (isAdFreePassActive(appContext) || !isOnline(appContext)) return
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                appContext,
                BuildConfig.AD_UNIT_INTERSTITIAL,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        ad.setOnPaidEventListener { value ->
                            Log.d(TAG, "Interstitial paid=${value.valueMicros} ${value.currencyCode}")
                        }
                        interstitialAd = ad
                        interstitialRetryAttempt = 0
                        isLoadingInterstitial = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingInterstitial = false
                        val attempt = interstitialRetryAttempt++
                        scheduleRetry(attempt) { preloadInterstitialAd(appContext) }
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
        if (!isWorkoutEligibleForInterstitial(workoutDurationSeconds) || isAdFreePassActive(appContext)) {
            onDone()
            preloadInterstitialAd(appContext)
            return
        }
        showCachedInterstitialInternal(activity, bypassCooldown = true, onDone = onDone)
    }

    /**
     * Natural post-action interstitial (e.g., after saving a Body Progress check-in or logging a Diet Day).
     * Strictly governed by 3-min global cooldown, 6/day cap, 60s grace after App Open Ad, and 24h Ad-Free Pass.
     */
    fun showTransitionInterstitialIfReady(
        activity: Activity,
        onDone: () -> Unit = {}
    ) {
        showCachedInterstitialInternal(activity, bypassCooldown = false, onDone = onDone)
    }

    private fun showCachedInterstitialInternal(
        activity: Activity,
        bypassCooldown: Boolean,
        onDone: () -> Unit
    ) {
        val appContext = activity.applicationContext
        if (!BuildConfig.ADS_ENABLED ||
            !sdkInitialized ||
            isShowingFullScreenAd ||
            activity.isFinishing ||
            activity.isDestroyed
        ) {
            onDone()
            preloadInterstitialAd(appContext)
            return
        }
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val adFreeUntil = prefs.getLong(KEY_AD_FREE_UNTIL_MS, 0L)
        val now = System.currentTimeMillis()
        if (isAdFreePassActiveForTimestamp(adFreeUntil, now)) {
            onDone()
            return
        }
        if (!bypassCooldown) {
            val lastInterstitial = prefs.getLong(KEY_LAST_INTERSTITIAL_SHOWN_MS, 0L)
            val lastAppOpen = prefs.getLong(KEY_LAST_APP_OPEN_SHOWN_MS, 0L)
            val countToday = getInterstitialCountToday(prefs)
            if (!canShowTransitionInterstitial(lastInterstitial, lastAppOpen, countToday, adFreeUntil, now)) {
                onDone()
                preloadInterstitialAd(appContext)
                return
            }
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
            override fun onAdShowedFullScreenContent() {
                recordInterstitialShown(prefs)
            }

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
                        ad.setOnPaidEventListener { value ->
                            Log.d(TAG, "Rewarded paid=${value.valueMicros} ${value.currencyCode}")
                        }
                        rewardedAd = ad
                        rewardedRetryAttempt = 0
                        isLoadingRewarded = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        val attempt = rewardedRetryAttempt++
                        scheduleRetry(attempt) { preloadRewardedAd(appContext) }
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
        }
    }

    /**
     * Shows a cached Rewarded Ad immediately, OR loads one on-demand (up to 6s timeout)
     * when the user explicitly opts in (e.g. "Unlock 24h Ad-Free Pass").
     */
    fun loadAndShowRewardedAd(
        activity: Activity,
        timeoutMs: Long = 6_000L,
        onComplete: (earnedReward: Boolean) -> Unit
    ) {
        val appContext = activity.applicationContext
        if (!BuildConfig.ADS_ENABLED || isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) {
            onComplete(false)
            return
        }
        if (rewardedAd != null) {
            showRewardedAd(activity, onComplete)
            return
        }
        if (!isOnline(appContext)) {
            onComplete(false)
            return
        }
        if (!sdkInitialized) {
            startMobileAdsSdk(appContext)
            onComplete(false)
            return
        }
        val completed = AtomicBoolean(false)
        val timeoutRunnable = Runnable {
            if (completed.compareAndSet(false, true)) {
                onComplete(false)
            }
        }
        mainHandler.postDelayed(timeoutRunnable, timeoutMs)
        runCatching {
            RewardedAd.load(
                appContext,
                BuildConfig.AD_UNIT_REWARDED,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        mainHandler.removeCallbacks(timeoutRunnable)
                        ad.setOnPaidEventListener { value ->
                            Log.d(TAG, "Rewarded(OnDemand) paid=${value.valueMicros} ${value.currencyCode}")
                        }
                        if (!completed.compareAndSet(false, true)) {
                            // Timed out already — cache for next user tap
                            if (rewardedAd == null) rewardedAd = ad
                            return
                        }
                        rewardedAd = ad
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            showRewardedAd(activity, onComplete)
                        } else {
                            onComplete(false)
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        mainHandler.removeCallbacks(timeoutRunnable)
                        if (completed.compareAndSet(false, true)) {
                            onComplete(false)
                        }
                    }
                }
            )
        }.onFailure {
            mainHandler.removeCallbacks(timeoutRunnable)
            if (completed.compareAndSet(false, true)) {
                onComplete(false)
            }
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

    fun preloadNativeAd(context: Context) {
        if (!BuildConfig.ADS_ENABLED || !sdkInitialized || isLoadingNative || _nativeAdFlow.value != null) return
        val appContext = context.applicationContext
        if (isAdFreePassActive(appContext) || !isOnline(appContext)) return
        isLoadingNative = true
        runCatching {
            val videoOptions = VideoOptions.Builder()
                .setStartMuted(true)
                .build()
            val nativeOptions = NativeAdOptions.Builder()
                .setVideoOptions(videoOptions)
                .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                .build()
            val loader = AdLoader.Builder(appContext, BuildConfig.AD_UNIT_NATIVE)
                .forNativeAd { ad ->
                    ad.setOnPaidEventListener { value ->
                        Log.d(TAG, "Native paid=${value.valueMicros} ${value.currencyCode}")
                    }
                    val prev = _nativeAdFlow.value
                    _nativeAdFlow.value = ad
                    if (prev != null && prev !== ad) {
                        mainHandler.post { runCatching { prev.destroy() } }
                    }
                    nativeRetryAttempt = 0
                    isLoadingNative = false
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingNative = false
                        val attempt = nativeRetryAttempt++
                        scheduleRetry(attempt) { preloadNativeAd(appContext) }
                    }
                })
                .withNativeAdOptions(nativeOptions)
                .build()
            loader.loadAd(AdRequest.Builder().build())
        }.onFailure {
            isLoadingNative = false
        }
    }
}
