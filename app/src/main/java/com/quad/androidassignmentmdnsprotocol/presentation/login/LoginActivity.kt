package com.quad.androidassignmentmdnsprotocol.presentation.login

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.quad.androidassignmentmdnsprotocol.R
import android.content.Intent
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.SignInButton
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.quad.androidassignmentmdnsprotocol.helper.GoogleAuthManager
import com.quad.androidassignmentmdnsprotocol.presentation.main.HomeActivity
import com.quad.androidassignmentmdnsprotocol.utils.AuthResult
import com.quad.androidassignmentmdnsprotocol.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var btnGoogleSignIn: SignInButton
    private lateinit var btnEmailSignIn: Button
    private lateinit var progressBar: ProgressBar

    private val vm: LoginViewModel by viewModels()
    private lateinit var googleAuthManager: GoogleAuthManager

    private val launcher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(it.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val token = account.idToken
                vm.onGoogleLoginSuccess(token!!)
                updateUI(account)
            } catch (e: ApiException) {
                Log.w(TAG, "signInResult:failed code=" + e.statusCode)
                showLoading(false)
                updateUI(null)
                Toast.makeText(this, "Google sign-in failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

    companion object {
        private const val TAG = "LoginActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        observeAuthState()
        vm.performSilentAuth()
        initViews()
        configureGoogleSignIn()
        setupClickListeners()

        googleAuthManager = GoogleAuthManager(this)

        val account = googleAuthManager.getSignedInAccount()
        vm.authState.observe(this) { state ->
            when (state) {
                is AuthResult.Authenticated -> updateUI(account)
                is AuthResult.LoggedOut -> { /* login UI */ }
            }
        }
    }


    private fun observeAuthState() {
        vm.authState.observe(this) { state ->
            when (state) {
                is AuthResult.Authenticated -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }

                is AuthResult.LoggedOut -> {
                    if (state.reason == "NO_NETWORK") {
                        Toast.makeText(
                            this,
                            "Network unavailable!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    // Stay on Login screen
                }
            }
        }
    }

    private fun initViews() {
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn)
        btnEmailSignIn = findViewById(R.id.btnEmailSignIn)
        progressBar = findViewById(R.id.progressBar)
        btnGoogleSignIn.setSize(SignInButton.SIZE_WIDE)
    }

    private fun configureGoogleSignIn() {
        // Configure Google Sign-In options
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            // Add this if you need ID token for backend authentication
            // .requestIdToken(getString(R.string.default_web_client_id))
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupClickListeners() {
        btnGoogleSignIn.setOnClickListener {
            signInWithGoogle()
        }

        btnEmailSignIn.setOnClickListener {
            // Implement email/password OAuth or other authentication
            Toast.makeText(this, "Email sign-in coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun signInWithGoogle() {
        showLoading(true)
        launcher.launch(googleAuthManager.getSignInIntent())
    }


    private fun updateUI(account: GoogleSignInAccount?) {
        showLoading(false)

        if (account != null) {
            Toast.makeText(this, "Welcome, HOME!", Toast.LENGTH_LONG).show()
            // Navigate to home activity
            val intent = Intent(this, HomeActivity::class.java).apply {
            }
            startActivity(intent)
            finish()
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnGoogleSignIn.isEnabled = !show
        btnEmailSignIn.isEnabled = !show
    }

    override fun onStart() {
        super.onStart()
        // Check if user is already signed in
        val account = GoogleSignIn.getLastSignedInAccount(this)
        if (account != null) {
            updateUI(account)
        }
    }
}