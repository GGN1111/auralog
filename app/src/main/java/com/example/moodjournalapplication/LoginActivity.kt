package com.example.moodjournalapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class LoginActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var message: TextView
    private lateinit var buttons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        message = findViewById(R.id.tvLoginMessage)
        val btnSignIn: Button = findViewById(R.id.btnSignIn)
        val btnCreateAccount: Button = findViewById(R.id.btnCreateAccount)
        val btnForgotPassword: Button = findViewById(R.id.btnForgotPassword)
        buttons = listOf(btnSignIn, btnCreateAccount, btnForgotPassword)

        btnSignIn.setOnClickListener {
            withEmailAndPassword { email, password ->
                run(auth.signInWithEmailAndPassword(email, password)) { openJournal() }
            }
        }
        btnCreateAccount.setOnClickListener {
            withEmailAndPassword { email, password ->
                run(auth.createUserWithEmailAndPassword(email, password)) { openJournal() }
            }
        }
        btnForgotPassword.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if (email.isEmpty()) {
                message.setText(R.string.enter_email)
            } else {
                run(auth.sendPasswordResetEmail(email)) { message.setText(R.string.reset_sent) }
            }
        }
    }

    private fun withEmailAndPassword(action: (String, String) -> Unit) {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()
        if (email.isEmpty() || password.isEmpty()) {
            message.setText(R.string.enter_email_and_password)
        } else {
            action(email, password)
        }
    }

    private fun <T> run(task: Task<T>, onSuccess: () -> Unit) {
        message.text = ""
        buttons.forEach { it.isEnabled = false }
        task.addOnCompleteListener(this) {
            buttons.forEach { button -> button.isEnabled = true }
            if (it.isSuccessful) onSuccess() else message.text = describe(it.exception)
        }
    }

    private fun describe(error: Exception?): String = when (error) {
        // Weak password is a kind of invalid credentials, so it has to be checked first.
        is FirebaseAuthWeakPasswordException -> getString(R.string.weak_password)
        is FirebaseAuthInvalidCredentialsException ->
            if (error.errorCode == "ERROR_INVALID_EMAIL") getString(R.string.invalid_email)
            else getString(R.string.wrong_email_or_password)
        is FirebaseAuthInvalidUserException -> getString(R.string.wrong_email_or_password)
        is FirebaseAuthUserCollisionException -> getString(R.string.email_in_use)
        is FirebaseNetworkException -> getString(R.string.no_connection)
        else -> error?.localizedMessage ?: getString(R.string.sign_in_failed)
    }

    private fun openJournal() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
