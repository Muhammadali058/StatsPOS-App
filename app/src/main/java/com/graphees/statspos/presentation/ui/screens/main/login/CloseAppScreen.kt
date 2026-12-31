package com.graphees.statspos.presentation.ui.screens.main.login

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.graphees.statspos.presentation.ui.components.others.AppCircularProgressIndicator
import com.graphees.statspos.presentation.ui.components.others.AppText
import com.graphees.statspos.presentation.viewmodels.main.LocalDataViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

// How long the message stays on the screen before the app restarts
private const val RESTART_DELAY = 2000L

// Shown when the server address changes, such as after the client selects or changes the branch.
// The app connects to the server address only once, when it starts.
// So it must restart to connect to the address of the selected branch.
@Composable
fun CloseAppScreen() {
    val context = LocalContext.current
    val localDataViewModel = hiltViewModel<LocalDataViewModel>()

    // Do not go back while the app is about to restart
    BackHandler { }

    LaunchedEffect(Unit) {
        // Give the client time to read the message
        delay(RESTART_DELAY.milliseconds)

        // The selected branch must be saved before the app closes
        localDataViewModel.waitUntilSaved()

        restartApp(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppCircularProgressIndicator()
        Spacer(Modifier.height(24.dp))
        AppText(
            text = "Setting up the app, please wait...\nIt will restart automatically.",
            style = TextStyle(
                textAlign = TextAlign.Center,
            )
        )
    }
}

// Open the app again from the start, then end the old process.
// Ending the process removes the old server connection.
private fun restartApp(context: Context) {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)

    if (launchIntent != null) {
        val restartIntent = Intent.makeRestartActivityTask(launchIntent.component)
        restartIntent.setPackage(context.packageName)
        context.startActivity(restartIntent)
    }

    Runtime.getRuntime().exit(0)
}
