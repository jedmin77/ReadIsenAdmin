package com.example.readisenadmin

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class ScannerFragment : Fragment() {

    private lateinit var tvBonjour    : TextView
    private lateinit var tvScannerInfo: TextView
    private lateinit var btnScan      : Button

    private val BASE_URL = "https://api-readisen-production.up.railway.app"

    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(requireContext(), "Scan annulé", Toast.LENGTH_SHORT).show()
            tvScannerInfo.text = "Scan annulé. Réessayez."
        } else {
            ajouterLivreAuStock(result.contents.trim())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_scanner, container, false)

        tvBonjour     = view.findViewById(R.id.tvBonjour)
        tvScannerInfo = view.findViewById(R.id.tvScannerInfo)
        btnScan       = view.findViewById(R.id.btnScan)

        btnScan.setOnClickListener { lancerLaCamera() }

        return view
    }

    override fun onResume() {
        super.onResume()
        val prefs    = requireContext().getSharedPreferences("readisen_session", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "") ?: ""
        tvBonjour.text = if (username.isNotEmpty()) "Bonjour, $username " else "Bonjour "
    }

    private fun lancerLaCamera() {
        val options = ScanOptions()
        options.setPrompt("Scannez le code-barres ISBN du livre à ajouter")
        options.setBeepEnabled(false)
        options.setCameraId(0)
        options.setOrientationLocked(false)
        options.setBarcodeImageEnabled(true)
        options.setDesiredBarcodeFormats(ScanOptions.EAN_13, ScanOptions.EAN_8)
        barcodeLauncher.launch(options)
    }


    // AJOUT EN BASE — appel /api/ajouter-livre?isbn=...

    private fun ajouterLivreAuStock(isbn: String) {
        if (isbn.isEmpty()) { tvScannerInfo.text = " ISBN invalide."; return }

        btnScan.isEnabled  = false
        tvScannerInfo.text = " Récupération et ajout du livre..."

        thread {
            try {
                val url  = URL("$BASE_URL/api/ajouter-livre?isbn=$isbn")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod  = "GET"
                conn.connectTimeout = 15000
                conn.readTimeout    = 15000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                conn.connect()

                val code = conn.responseCode
                conn.disconnect()

                activity?.runOnUiThread {
                    btnScan.isEnabled = true
                    when (code) {
                        200 -> {
                            tvScannerInfo.text = "Livre ajouté à la bibliothèque !\nISBN : $isbn"
                            Toast.makeText(requireContext(), "Stock mis à jour !", Toast.LENGTH_LONG).show()
                            jouerSon()
                        }
                        409 -> {
                            tvScannerInfo.text = " Ce livre est déjà dans la bibliothèque.\nISBN : $isbn"
                        }
                        404 -> {
                            tvScannerInfo.text = " Livre introuvable sur Google Books.\nISBN : $isbn"
                        }
                        else -> {
                            tvScannerInfo.text = "Erreur serveur ($code)."
                        }
                    }
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    btnScan.isEnabled  = true
                    tvScannerInfo.text = " Impossible de joindre le serveur.\n${e.message}"
                }
            }
        }
    }

    private fun jouerSon() {
        try {
            val mp = android.media.MediaPlayer.create(requireContext(), R.raw.son_emprunt)
            mp.start()
            mp.setOnCompletionListener { it.release() }
        } catch (e: Exception) { }
    }
}