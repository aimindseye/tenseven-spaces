package io.github.aimindseye.tenseven.spaces.core

/** Which colours TenSeven Spaces uses. Both follow the phone's light or dark setting. */
enum class Appearance(
    val key: String,
    val detailKey: String,
) {
    /** TenSeven's black with the blue accent, as in the other TenSeven apps. The default. */
    TenSeven("appearance_tenseven", "appearance_tenseven_detail"),

    /** The phone's own colours (Material You, from the wallpaper). */
    Phone("appearance_phone", "appearance_phone_detail"),
    ;

    companion object {
        /** A stored or forwarded name; anything unknown is the default, TenSeven. */
        fun byName(name: String?): Appearance = entries.firstOrNull { it.name == name } ?: TenSeven
    }
}
