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

    /** Each app's files, one line per file, so one that did not come from the Play Store can be copied into Work. */
    const val EXTRA_APKS = "io.github.aimindseye.tenseven.spaces.extra.APKS"
    private const val MAX_PATH_LENGTH = 512
    private const val MAX_APKS = 64

    private const val MAX_APPS = 2000
    private const val MAX_PACKAGE_LENGTH = 255
    private const val MAX_LABEL_LENGTH = 80
    private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

    /** An app file's path as Android gives it: absolute, an .apk, and never climbing out of its folder. */
    fun isApkPath(value: String): Boolean =
        value.length <= MAX_PATH_LENGTH && value.startsWith("/") && value.endsWith(".apk") && ".." !in value

    /** One app's files for [EXTRA_APKS]: the paths, a line each. */
    fun joinApks(paths: List<String>): String = paths.joinToString("\n")

    /** A package name from the other profile; anything that is not one is dropped. */
    fun isPackageName(value: String?): Boolean =
        value != null && value.length <= MAX_PACKAGE_LENGTH && PACKAGE_NAME.matches(value)

    /**
     * The answer, read back inside Work: four lists of the same length, else nothing. Entries that are not package
     * names are dropped and labels are kept short; the package name stands in for a blank label.
     */
    fun read(
        packages: List<String>?,
        labels: List<String>?,
        fromPlay: BooleanArray?,
        apks: List<String>?,
    ): List<AppChoice> {
        val sizes = listOf(packages?.size, labels?.size, fromPlay?.size, apks?.size)
        val whole = null !in sizes && sizes.distinct().size == 1
        val names = packages.orEmpty()
        return names.indices
            .filter { whole }
            .take(MAX_APPS)
            .filter { isPackageName(names[it]) }
            .map { i ->
                val label =
                    labels
                        .orEmpty()[i]
                        .trim()
                        .take(MAX_LABEL_LENGTH)
                        .ifEmpty { names[i] }
                val files =
                    apks
                        .orEmpty()[i]
                        .split('\n')
                        .filter(::isApkPath)
                        .take(MAX_APKS)
                AppChoice(names[i], label, fromPlay?.get(i) == true, files)
            }
    }
}
