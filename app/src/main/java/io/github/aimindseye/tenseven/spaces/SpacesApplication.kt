package io.github.aimindseye.tenseven.spaces

import android.app.Application
import io.github.aimindseye.tenseven.spaces.core.SpacesText

/** Binds the app's text to the string resources once per process, so the phone's language is used. */
class SpacesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SpacesText.t.bindTo(this)
    }
}
