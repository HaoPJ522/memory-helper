package com.haojp.memoryhelper

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.haojp.memoryhelper.ui.EditItemDialog
import com.haojp.memoryhelper.ui.ListFragment
import com.haojp.memoryhelper.ui.Refreshable
import com.haojp.memoryhelper.ui.StatsFragment
import com.haojp.memoryhelper.ui.TodayFragment

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNav)
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            EditItemDialog.newInstance(null).show(supportFragmentManager, "edit")
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_today -> switchTo(TodayFragment())
                R.id.nav_list -> switchTo(ListFragment())
                R.id.nav_stats -> switchTo(StatsFragment())
            }
            true
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_today
        }
    }

    private fun switchTo(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.container, fragment)
            .commit()
    }

    /** 弹窗保存 / 删除后刷新当前页面 */
    fun refreshCurrent() {
        val frag = supportFragmentManager.findFragmentById(R.id.container)
        (frag as? Refreshable)?.refresh()
    }
}
