package com.dheeraj.ustassignment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.navigation.findNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

// If launched via OAuth redirect, forward URI to LoginFragment
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            handleOAuthRedirect(intent.data!!)
        }
    }

    private fun handleOAuthRedirect(uri: Uri) {
        val navController = findNavController(R.id.nav_host_fragment)
        // Use FragmentResult or a shared ViewModel; here, fragment result:
        navController.currentBackStackEntry
            ?.savedStateHandle
            ?.set("oauth_redirect_uri", uri.toString())
    }
}
