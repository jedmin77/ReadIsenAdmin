package com.example.readisenadmin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class CompteFragment : Fragment() {

    private lateinit var layoutFormulaire : LinearLayout
    private lateinit var layoutProfil     : LinearLayout
    private lateinit var etUsername       : EditText
    private lateinit var etPassword       : EditText
    private lateinit var btnAction        : Button
    private lateinit var tvBonjourProfil  : TextView
    private lateinit var btnDeconnexion   : Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_compte, container, false)

        layoutFormulaire = view.findViewById(R.id.layoutFormulaire)
        layoutProfil     = view.findViewById(R.id.layoutProfil)
        etUsername       = view.findViewById(R.id.etUsername)
        etPassword       = view.findViewById(R.id.etPassword)
        btnAction        = view.findViewById(R.id.btnAction)
        tvBonjourProfil  = view.findViewById(R.id.tvBonjourProfil)
        btnDeconnexion   = view.findViewById(R.id.btnDeconnexion)

        // Vérifier session existante
        val prefs    = requireContext().getSharedPreferences("readisen_session", Context.MODE_PRIVATE)
        val connecte = prefs.getBoolean("connecte", false)
        if (connecte) {
            afficherProfil()
        } else {
            afficherFormulaire()
        }

        btnAction.setOnClickListener      { seConnecter() }
        btnDeconnexion.setOnClickListener { seDeconnecter() }

        return view
    }


    private fun seConnecter() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            toast("Veuillez remplir les champs"); return
        }

        if (SessionManager.verifierAdmin(requireContext(), username, password)) {
            sauvegarderSession(username)
            SessionManager.connecter(username, "")
            toast(" Accès administrateur accordé")
            afficherProfil()
        } else {
            toast(" Identifiants administrateur incorrects")
            etPassword.text.clear()
        }
    }

    // AFFICHAGE

    private fun afficherProfil() {
        layoutFormulaire.visibility = View.GONE
        layoutProfil.visibility     = View.VISIBLE
        tvBonjourProfil.text        = " Panneau Administrateur"
    }

    private fun afficherFormulaire() {
        layoutFormulaire.visibility = View.VISIBLE
        layoutProfil.visibility     = View.GONE
        etUsername.text.clear()
        etPassword.text.clear()
    }


    private fun seDeconnecter() {
        requireContext().getSharedPreferences("readisen_session", Context.MODE_PRIVATE)
            .edit().clear().apply()
        SessionManager.deconnecter()
        toast("Déconnecté")
        afficherFormulaire()
    }


    private fun sauvegarderSession(username: String) {
        requireContext().getSharedPreferences("readisen_session", Context.MODE_PRIVATE)
            .edit()
            .putString("username", username)
            .putBoolean("connecte", true)
            .apply()
    }

    private fun toast(msg: String) {
        if (isAdded) Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
    }
}