package com.quirkyalarm.utils

import com.quirkyalarm.BuildConfig
import com.quirkyalarm.utils.QuirkyAlarmConstant.Companion.BUILD_TYPE_RELEASE

/**
 * This is BuildUtils,
 * We have different method to use this build
 */
class BuildUtils {

    companion object {
        fun isReleaseBuild(): Boolean {
            return BuildConfig.BUILD_TYPE.equals(BUILD_TYPE_RELEASE, true)
        }
    }
}