package com.example.readisenadmin

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // On récupère notre barre de menu en bas
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        //  Vérification de la session
        val prefs = getSharedPreferences("readisen_session", Context.MODE_PRIVATE)
        val dejaConnecte = prefs.getBoolean("connecte", false)

        if (savedInstanceState == null) {
            if (dejaConnecte) {
                remplacerFragment(CatalogueFragment())
                bottomNavigation.selectedItemId = R.id.nav_catalogue
            } else {
                remplacerFragment(CompteFragment())
                bottomNavigation.selectedItemId = R.id.nav_compte
            }
        }


        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_scanner -> {
                    remplacerFragment(ScannerFragment())
                    true
                }
                R.id.nav_catalogue -> {
                    remplacerFragment(CatalogueFragment())
                    true
                }
                R.id.nav_emprunts -> {
                    remplacerFragment(EmpruntsFragment())
                    true
                }
                R.id.nav_compte -> {
                    remplacerFragment(CompteFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun remplacerFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }
}