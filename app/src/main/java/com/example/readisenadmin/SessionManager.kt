package com.example.readisenadmin

import android.content.Context
import java.util.Properties

object SessionManager {
    var username: String = ""
    var email: String = ""
    var estConnecte: Boolean = false


    fun verifierAdmin(context: Context, username: String, password: String): Boolean {
        return try {
            val props = Properties()
            val inputStream = context.resources.openRawResource(
                context.resources.getIdentifier("admins", "raw", context.packageName)
            )
            props.load(inputStream)
            inputStream.close()


            var index = 1
            var trouve = false
            while (true) {
                val user = props.getProperty("admin$index.user") ?: break
                val pass = props.getProperty("admin$index.pass") ?: break
                if (user == username && pass == password) {
                    trouve = true
                    break
                }
                index++
            }
            trouve
        } catch (e: Exception) {
            false
        }
    }

    fun connecter(username: String, email: String) {
        this.username    = username
        this.email       = email
        this.estConnecte = true
    }

    fun deconnecter() {
        username    = ""
        email       = ""
        estConnecte = false
    }
}