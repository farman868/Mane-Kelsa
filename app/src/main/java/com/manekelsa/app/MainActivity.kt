package com.manekelsa.app

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.manekelsa.app.data.model.UserRole
import com.manekelsa.app.ui.screens.HomeScreen
import com.manekelsa.app.ui.theme.CharcoalBackground
import com.manekelsa.app.ui.theme.CharcoalSurface
import com.manekelsa.app.ui.theme.CrispBorder
import com.manekelsa.app.ui.theme.ManeKelsaTheme
import com.manekelsa.app.ui.theme.SignalAmber
import com.manekelsa.app.ui.theme.SoftGray
import com.manekelsa.app.viewmodel.WorkerViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
        val lang = prefs.getString(KEY_LANG, "en") ?: "en"
        applyLocale(this, lang, restart = false)

        setContent {
            ManeKelsaTheme {
                val viewModel: WorkerViewModel = viewModel()
                ManeKelsaApp(viewModel = viewModel, savedLang = lang)
            }
        }
    }

    @Composable
    private fun ManeKelsaApp(viewModel: WorkerViewModel, savedLang: String) {
        val context = LocalContext.current
        var userRoleKey by rememberSaveable { mutableStateOf("") }
        val activeRole = UserRole.fromKey(userRoleKey)

        Crossfade(
            targetState = activeRole,
            animationSpec = tween(450),
            label = "roleCrossfade"
        ) { role ->
            if (role == null) {
                RoleSelectionScreen(
                    currentLocale = savedLang,
                    onLanguageChange = { newLocale ->
                        applyLocale(context, newLocale, restart = true)
                    },
                    onRoleSelected = { selectedRole ->
                        userRoleKey = selectedRole.key
                    }
                )
            } else {
                HomeScreen(
                    viewModel = viewModel,
                    userRole = role,
                    currentLocale = savedLang,
                    onLanguageChange = { newLocale ->
                        applyLocale(context, newLocale, restart = true)
                    },
                    onSwitchRole = { userRoleKey = "" }
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RoleSelectionScreen(
        currentLocale: String,
        onLanguageChange: (String) -> Unit,
        onRoleSelected: (UserRole) -> Unit
    ) {
        Scaffold(
            containerColor = CharcoalBackground,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    actions = {
                        TextButton(
                            onClick = { onLanguageChange(if (currentLocale == "en") "kn" else "en") }
                        ) {
                            Text(
                                text = if (currentLocale == "en") "ಕನ್ನಡ" else "EN",
                                color = SignalAmber,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CharcoalSurface,
                        titleContentColor = SignalAmber
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CharcoalBackground)
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(110.dp),
                    shape = CircleShape,
                    color = CharcoalSurface,
                    border = BorderStroke(2.dp, SignalAmber)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Engineering,
                        contentDescription = null,
                        tint = SignalAmber,
                        modifier = Modifier.padding(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.welcome_msg),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_tagline),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SignalAmber,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.choose_role_msg),
                    fontSize = 15.sp,
                    color = SoftGray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(36.dp))

                RoleCard(
                    title = stringResource(R.string.role_worker),
                    subtitle = stringResource(R.string.worker_subtitle),
                    icon = Icons.Filled.Person,
                    onClick = { onRoleSelected(UserRole.WORKER) }
                )

                Spacer(modifier = Modifier.height(14.dp))

                RoleCard(
                    title = stringResource(R.string.role_admin),
                    subtitle = stringResource(R.string.admin_subtitle),
                    icon = Icons.Filled.AdminPanelSettings,
                    onClick = { onRoleSelected(UserRole.ADMIN) }
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun RoleCard(
        title: String,
        subtitle: String,
        icon: ImageVector,
        onClick: () -> Unit
    ) {
        Card(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
            border = BorderStroke(1.dp, CrispBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SignalAmber.copy(alpha = 0.16f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = SignalAmber,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = SignalAmber,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = SoftGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun applyLocale(context: Context, lang: String, restart: Boolean) {
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        context.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, lang)
            .apply()

        context.resources.updateConfiguration(config, context.resources.displayMetrics)

        if (restart && context is Activity) {
            context.recreate()
        }
    }

    companion object {
        private const val PREFS_SETTINGS = "Settings"
        private const val KEY_LANG = "My_Lang"
    }
}
