fun releaseNotes(changelog: String, version: String, snapshot: Boolean): String {
    val section = if (snapshot) "Unreleased" else version
    val heading = Regex("^##\\s+\\[${Regex.escape(section)}](?:\\s+.*)?$")
    val notes = changelog.lineSequence()
        .dropWhile { !heading.matches(it) }.drop(1)
        .takeWhile { !it.startsWith("## ") && !it.startsWith("# ") }
        .joinToString("\n").trim()
    if (snapshot) return "> This snapshot build may be unstable.\n\n$notes".trimEnd()
    check(notes.isNotEmpty()) { "Missing release notes for ## [$version] in CHANGELOG.md" }
    return notes
}
