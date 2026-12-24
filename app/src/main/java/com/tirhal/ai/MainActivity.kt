package com.tirhal.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.tirhal.ai.data.local.DatabaseProvider
import com.tirhal.ai.data.local.PassportDataInitializer
import com.tirhal.ai.security.PassportCrypto
import com.tirhal.ai.ui.navigation.MainAppNavigation
import com.tirhal.ai.ui.theme.TirhalAITheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TirhalAITheme {
                var ready by remember { mutableStateOf(false) }
                var failure by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    try {
                        withContext(Dispatchers.IO) {
                            val database = DatabaseProvider.getDatabase(applicationContext)
                            database.openHelper.writableDatabase
                            PassportDataInitializer.migrateLegacyValues(database, PassportCrypto())
                        }
                        ready = true
                    } catch (_: Exception) {
                        // Fail closed: do not expose protected screens or ciphertext on startup errors.
                        failure = true
                    }
                }

                when {
                    ready -> MainAppNavigation()
                    failure -> Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "تعذر فتح البيانات المحمية. لم يتم حذف بياناتك. يرجى التواصل مع مسؤول النظام.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    else -> Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Text("جارٍ تجهيز حماية بيانات المسافرين…")
                    }
                }
            }
        }
    }
}
