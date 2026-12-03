package com.example.codebloom

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Cegah double bottom padding pada BottomNavigationView karena root sudah menerapkan insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { view, insets ->
            view.setPadding(0, 0, 0, 0)
            insets
        }

        val navHost =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)

        // Tampilkan Bottom Navigation hanya di 3 tab utama (Beranda, Galeri, Profil)
        val topLevelScreens = setOf(
            R.id.homeFragment,
            R.id.galleryFragment,
            R.id.profileFragment
        )
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val showBottomNav = destination.id in topLevelScreens
            val visibility = if (showBottomNav) View.VISIBLE else View.GONE
            binding.bottomNav.visibility = visibility
            binding.bottomNavDivider.visibility = visibility
        }

        // Auto-Login: jika sesi akun masih aktif (!= -1), langsung lompat ke Beranda
        val session = SessionManager(this)
        if (savedInstanceState == null && session.getActiveUserId() != -1) {
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .build()
            navController.navigate(R.id.homeFragment, null, navOptions)
        }
    }
}
