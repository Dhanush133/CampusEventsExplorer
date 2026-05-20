package com.campusevents.explorer

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class required for Hilt dependency injection.
 * The @HiltAndroidApp annotation triggers Hilt's code generation
 * and sets up the application-level dependency container.
 */
@HiltAndroidApp
class CampusEventsApp : Application()
