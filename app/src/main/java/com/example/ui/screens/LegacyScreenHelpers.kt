package com.example.ui.screens

import com.example.core.common.DateUtils

/** Strangler Fig helper retaining legacy package-level `formatElapsed` for Stages 3–4 screens. */
internal fun formatElapsed(seconds: Long): String = DateUtils.formatDurationMmSs(seconds)
