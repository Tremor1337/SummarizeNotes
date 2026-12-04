package com.example.summarizenotes3

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import com.example.summarizenotes3.ListFragment.OnNoteAction
import com.example.summarizenotes3.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), OnNoteAction {

    private lateinit var b: ActivityMainBinding
    private var accessibleChecked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        accessibleChecked = savedInstanceState?.getBoolean(KEY_A11Y, false) ?: false

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ListFragment())
                .commitNow()
        }

        addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: android.view.MenuInflater) {
                menu.add(0, MENU_A11Y_ID, 0, "Accessible Summary Mode")
                    .setCheckable(true)
                    .setChecked(accessibleChecked)
                menu.add(0, MENU_BIN_ID, 1, "Recycle Bin")
                menu.add(0, MENU_SETTINGS_ID, 2, "Settings")
            }
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    MENU_A11Y_ID -> {
                        val newVal = !menuItem.isChecked
                        menuItem.isChecked = newVal
                        accessibleChecked = newVal
                        (supportFragmentManager.findFragmentById(R.id.fragmentContainer) as? ListFragment)
                            ?.onAccessibleToggled(accessibleChecked)
                        (supportFragmentManager.findFragmentById(R.id.fragmentContainer) as? EditFragment)
                            ?.onAccessibleToggled(accessibleChecked)
                        true
                    }
                    MENU_BIN_ID -> {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, BinFragment())
                            .addToBackStack("bin")
                            .commit()
                        true
                    }
                    MENU_SETTINGS_ID -> {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, SettingsFragment())
                            .addToBackStack("settings")
                            .commit()
                        true
                    }
                    else -> false
                }
            }
        }, this, Lifecycle.State.RESUMED)

        onBackPressedDispatcher.addCallback(this) {
            val fm = supportFragmentManager
            if (fm.backStackEntryCount > 0) fm.popBackStack() else finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(KEY_A11Y, accessibleChecked)
        super.onSaveInstanceState(outState)
    }

    override fun onCreateNewNote() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, EditFragment.newInstance(null))
            .addToBackStack("edit")
            .commit()
    }

    override fun onEditNote(id: Long) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, EditFragment.newInstance(id))
            .addToBackStack("edit")
            .commit()
    }

    companion object {
        private const val MENU_A11Y_ID = 1
        private const val MENU_BIN_ID = 2
        private const val MENU_SETTINGS_ID = 3
        private const val KEY_A11Y = "accessibleChecked"
    }
}
