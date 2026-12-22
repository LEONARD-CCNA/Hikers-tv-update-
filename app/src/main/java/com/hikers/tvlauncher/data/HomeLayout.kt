package com.hikers.tvlauncher.data

/**
 * The rules for what goes where on the home screen, kept free of Android so they can be tested on a plain JVM.
 */
object HomeLayout {

    /** Pins an app at the end of the row, or unpins it. */
    fun togglePin(pinned: List<String>, packageName: String): List<String> =
        if (packageName in pinned) pinned - packageName else pinned + packageName

    /** Moves a pinned app one place left (-1) or right (+1), stopping at the ends of the row. */
    fun move(pinned: List<String>, packageName: String, by: Int): List<String> {
        val from = pinned.indexOf(packageName)
        if (from < 0) return pinned
        val to = (from + by).coerceIn(pinned.indices)
        if (to == from) return pinned
        return pinned.toMutableList().apply { add(to, removeAt(from)) }
    }

    /**
     * Moves among the pinned apps that are on screen. An app that has been uninstalled keeps its place in the saved
     * list, in case it comes back, but nobody can see it, so a move has to step over it.
     */
    fun moveVisible(pinned: List<String>, installed: Set<String>, packageName: String, by: Int): List<String> {
        val visible = pinned.filter { it in installed }
        val moved = move(visible, packageName, by).iterator()
        return pinned.map { if (it in installed) moved.next() else it }
    }

    fun toggleHidden(hidden: Set<String>, packageName: String): Set<String> =
        if (packageName in hidden) hidden - packageName else hidden + packageName

    /** Milliseconds until the clock shows a new minute, so it's never up to a quarter of a minute behind. */
    fun untilNextMinute(nowMs: Long): Long = 60_000L - Math.floorMod(nowMs, 60_000L)
}
