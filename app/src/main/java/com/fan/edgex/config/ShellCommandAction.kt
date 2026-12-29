package com.fan.edgex.config

/**
 * Encodes and parses `shell:` action strings.
 *
 * Wire format: `shell:<flags>:<command>`
 * - Default (`showToast = true`): `shell:true:<command>` or `shell:false:<command>`
 * - Silent (`showToast = false`): `shell:true,silent:<command>` or `shell:false,silent:<command>`
 *
 * Keeping all flags before the single `:` delimiter preserves backward compatibility
 * with legacy `shell:<runAsRoot>:<command>` configs and prevents any ambiguity when
 * `<command>` itself contains colons.
 */
data class ShellCommandAction(
    val command: String,
    val runAsRoot: Boolean = false,
    val showToast: Boolean = true,
) {
    fun encode(): String {
        val flags = if (showToast) {
            runAsRoot.toString()
        } else {
            "$runAsRoot,$FLAG_SILENT"
        }
        return "$PREFIX$flags:$command"
    }

    companion object {
        const val PREFIX = "shell:"
        private const val FLAG_SILENT = "silent"

        fun isShellAction(action: String): Boolean = action.startsWith(PREFIX)

        fun parse(action: String): ShellCommandAction? {
            if (!isShellAction(action)) return null
            val parts = action.removePrefix(PREFIX).split(":", limit = 2)
            if (parts.size != 2) return null
            val flags = parts[0].split(",")
            val runAsRoot = when (flags.firstOrNull()) {
                "true" -> true
                "false" -> false
                else -> return null
            }
            val showToast = FLAG_SILENT !in flags.drop(1)
            return ShellCommandAction(
                command = parts[1],
                runAsRoot = runAsRoot,
                showToast = showToast,
            )
        }
    }
}
