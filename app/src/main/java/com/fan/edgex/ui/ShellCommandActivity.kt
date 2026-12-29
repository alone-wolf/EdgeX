package com.fan.edgex.ui

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fan.edgex.R
import com.fan.edgex.config.ShellCommandAction
import com.fan.edgex.config.getConfigString
import com.fan.edgex.config.putConfigsSync

/**
 * Activity for configuring a shell command action.
 * User can enter a shell command and optionally choose to run as root (su).
 */
@Deprecated("Use Compose ShellCommandSheet instead")
class ShellCommandActivity : AppCompatActivity() {

    private lateinit var editCommand: EditText
    private lateinit var checkRunAsRoot: CheckBox
    private lateinit var checkShowToast: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shell_command)
        ThemeManager.applyToActivity(this)

        // Header Insets
        findViewById<View>(R.id.header_container).setOnApplyWindowInsetsListener { view, insets ->
            view.setPadding(view.paddingLeft, insets.getInsets(android.view.WindowInsets.Type.statusBars()).top, view.paddingRight, view.paddingBottom)
            insets
        }
        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }

        editCommand = findViewById(R.id.edit_command)
        checkRunAsRoot = findViewById(R.id.check_run_as_root)
        checkShowToast = findViewById(R.id.check_show_toast)

        val prefKey = intent.getStringExtra("pref_key") ?: "unknown"

        // Load existing config if editing
        val existingAction = getConfigString(prefKey)
        if (existingAction.startsWith("shell:")) {
            parseAndFillExisting(existingAction)
        }

        findViewById<View>(R.id.btn_save).setOnClickListener {
            saveCommand(prefKey)
        }
    }

    private fun parseAndFillExisting(action: String) {
        val parsed = ShellCommandAction.parse(action) ?: return
        checkRunAsRoot.isChecked = parsed.runAsRoot
        checkShowToast.isChecked = parsed.showToast
        editCommand.setText(parsed.command)
    }

    private fun saveCommand(prefKey: String) {
        val command = editCommand.text.toString().trim()
        if (command.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_shell_command_empty), Toast.LENGTH_SHORT).show()
            return
        }

        // Warn if user typed 'su' explicitly when runAsRoot is already checked
        if (checkRunAsRoot.isChecked && containsSuCommand(command)) {
            Toast.makeText(this, getString(R.string.toast_shell_su_warning), Toast.LENGTH_LONG).show()
        }

        val encoded = ShellCommandAction(
            command = command,
            runAsRoot = checkRunAsRoot.isChecked,
            showToast = checkShowToast.isChecked,
        ).encode()
        putConfigsSync(
            prefKey to encoded,
            "${prefKey}_label" to command,
            "${prefKey}_title" to command,
        )

        Toast.makeText(this, getString(R.string.toast_shell_command_saved), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun containsSuCommand(command: String): Boolean {
        val lines = command.split("\n", "\r\n", "\r")
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed == "su" || trimmed.startsWith("su ")) {
                return true
            }
        }
        return false
    }
}
