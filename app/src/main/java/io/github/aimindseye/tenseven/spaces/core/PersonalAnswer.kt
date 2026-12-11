package io.github.aimindseye.tenseven.spaces.core

/**
 * The Work copy's one question to the personal side (which apps it has, for Add work apps) and the checks its answer
 * passes inside Work, without Android, so they are tested.
 */
object PersonalAnswer {
    /** Asked of the personal side through Android's forwarding; the apps come back as the result. */
    const val ACTION_LIST_APPS = "io.github.aimindseye.tenseven.spaces.action.LIST_APPS"
    const val EXTRA_PACKAGES = "io.github.aimindseye.tenseven.spaces.extra.PACKAGES"
    const val EXTRA_LABELS = "io.github.aimindseye.tenseven.spaces.extra.LABELS"
    const val EXTRA_FROM_PLAY = "io.github.aimindseye.tenseven.spaces.extra.FROM_PLAY"

    private const val MAX_APPS = 2000
    private const val MAX_PACKAGE_LENGTH = 255
    private const val MAX_LABEL_LENGTH = 80
    private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

    /** A package name from the other profile; anything that is not one is dropped. */
    fun isPackageName(value: String?): Boolean =
        value != null && value.length <= MAX_PACKAGE_LENGTH && PACKAGE_NAME.matches(value)

    /**
     * The answer, read back inside Work: three lists of the same length, else nothing. Entries that are not package
     * names are dropped and labels are kept short; the package name stands in for a blank label.
     */
    fun read(
        packages: List<String>?,
        labels: List<String>?,
        fromPlay: BooleanArray?,
    ): List<AppChoice> {
        if (packages == null || labels == null || fromPlay == null) return emptyList()
        val sameLength = packages.size == labels.size && packages.size == fromPlay.size
        return if (!sameLength) {
            emptyList()
        } else {
            packages.indices
                .take(MAX_APPS)
                .filter { isPackageName(packages[it]) }
                .map { i ->
                    val label = labels[i].trim().take(MAX_LABEL_LENGTH).ifEmpty { packages[i] }
                    AppChoice(packages[i], label, fromPlay[i])
                }
        }
    }
}
