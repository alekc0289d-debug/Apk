package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.I18n
import com.example.ui.AuthState
import com.example.ui.components.AuroraBackground
import com.example.ui.components.GlassSurface
import com.example.ui.theme.LocalAppPrefs
import com.example.ui.theme.LocalUchqunColors

@Composable
fun LoginScreen(
    auth: AuthState,
    busy: Boolean,
    error: String?,
    onSendCode: (String) -> Unit,
    onSubmitCode: (String) -> Unit,
    onSubmitPassword: (String) -> Unit,
    onBackToPhone: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onServerUrlSave: (String) -> Unit
) {
    val uc = LocalUchqunColors.current
    val prefs = LocalAppPrefs.current
    val lang = prefs.language

    var phone by remember { mutableStateOf("+998 ") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showServerDialog by remember { mutableStateOf(false) }

    val pulse = rememberInfiniteTransition(label = "sparkPulse")
    val scale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )

    AuroraBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: language selector + server settings
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    I18n.languages.forEach { (key, _) ->
                        val active = lang == key
                        GlassSurface(
                            shape = RoundedCornerShape(999.dp),
                            strong = active,
                            borderColor = if (active) uc.accent else uc.glassRim,
                            onClick = { onLanguageChange(key) },
                            modifier = Modifier.testTag("lang_pill_$key")
                        ) {
                            Text(
                                text = key.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) uc.accent else uc.textMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                IconButton(
                    onClick = { showServerDialog = true },
                    modifier = Modifier.testTag("server_settings_button")
                ) {
                    Icon(Icons.Rounded.Dns, contentDescription = I18n.tr("server_url", lang), tint = uc.textMuted)
                }
            }

            Spacer(Modifier.height(34.dp))

            // Hero Uchqun Spark Badge
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(uc.accent, uc.accentSecondary))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Uchqun",
                    tint = Color.White,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Uchqun",
                style = MaterialTheme.typography.headlineLarge,
                color = uc.textPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = I18n.tr("login_subtitle", lang),
                style = MaterialTheme.typography.bodyMedium,
                color = uc.textMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            GlassSurface(
                strong = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    AnimatedContent(targetState = auth, label = "authStep") { state ->
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            when (state) {
                                AuthState.Checking -> {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(color = uc.accent)
                                            Spacer(Modifier.height(14.dp))
                                            Text(I18n.tr("connecting", lang), color = uc.textMuted)
                                        }
                                    }
                                }
                                AuthState.LoginPhone -> {
                                    Text(
                                        text = I18n.tr("phone_label", lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = uc.textPrimary
                                    )
                                    OutlinedTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        placeholder = { Text(I18n.tr("phone_hint", lang)) },
                                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = uc.accent) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { onSendCode(phone) }),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = uc.accent,
                                            unfocusedBorderColor = uc.hairline
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("phone_input")
                                    )
                                    if (!error.isNullOrBlank()) {
                                        Text(error, color = uc.danger, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = { onSendCode(phone) },
                                        enabled = !busy,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = uc.accent),
                                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("send_code_button")
                                    ) {
                                        if (busy) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text(I18n.tr("continue", lang), style = MaterialTheme.typography.titleSmall, color = Color.White)
                                        }
                                    }
                                }
                                is AuthState.LoginCode -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = onBackToPhone, modifier = Modifier.testTag("back_to_phone_button")) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = I18n.tr("back", lang), tint = uc.textPrimary)
                                        }
                                        Column {
                                            Text(I18n.tr("code_label", lang), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
                                            Text(state.phone, style = MaterialTheme.typography.bodySmall, color = uc.textMuted)
                                        }
                                    }
                                    OutlinedTextField(
                                        value = code,
                                        onValueChange = { if (it.length <= 8) code = it.filter { ch -> ch.isDigit() } },
                                        placeholder = { Text(I18n.tr("code_hint", lang)) },
                                        leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null, tint = uc.accent) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { onSubmitCode(code) }),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = uc.accent,
                                            unfocusedBorderColor = uc.hairline
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("code_input")
                                    )
                                    if (!error.isNullOrBlank()) {
                                        Text(error, color = uc.danger, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = { onSubmitCode(code) },
                                        enabled = !busy && code.length >= 4,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = uc.accent),
                                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_code_button")
                                    ) {
                                        if (busy) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text(I18n.tr("continue", lang), color = Color.White)
                                        }
                                    }
                                }
                                AuthState.LoginPassword -> {
                                    Text(I18n.tr("password_label", lang), style = MaterialTheme.typography.titleMedium, color = uc.textPrimary)
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, tint = uc.accent) },
                                        trailingIcon = {
                                            IconButton(onClick = { showPassword = !showPassword }) {
                                                Icon(
                                                    if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = null,
                                                    tint = uc.textMuted
                                                )
                                            }
                                        },
                                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { onSubmitPassword(password) }),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = uc.accent,
                                            unfocusedBorderColor = uc.hairline
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("password_input")
                                    )
                                    if (!error.isNullOrBlank()) {
                                        Text(error, color = uc.danger, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(
                                        onClick = { onSubmitPassword(password) },
                                        enabled = !busy && password.isNotEmpty(),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = uc.accent),
                                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_password_button")
                                    ) {
                                        if (busy) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                        } else {
                                            Text(I18n.tr("continue", lang), color = Color.White)
                                        }
                                    }
                                }
                                is AuthState.Ready -> Unit
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.widthIn(max = 420.dp).padding(horizontal = 8.dp)
            ) {
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(uc.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = uc.accent, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = I18n.tr("login_note", lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = uc.textMuted
                )
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { showServerDialog = true }) {
                Icon(Icons.Rounded.Dns, contentDescription = null, modifier = Modifier.size(16.dp), tint = uc.accent)
                Spacer(Modifier.width(6.dp))
                Text(prefs.serverUrl, style = MaterialTheme.typography.labelSmall, color = uc.accent)
            }
        }
    }

    if (showServerDialog) {
        var draft by remember { mutableStateOf(prefs.serverUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            title = { Text(I18n.tr("server_url", lang)) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    placeholder = { Text("https://uchqun-telegram.onrender.com") },
                    modifier = Modifier.fillMaxWidth().testTag("server_url_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onServerUrlSave(draft)
                        showServerDialog = false
                    },
                    modifier = Modifier.testTag("server_url_save")
                ) { Text(I18n.tr("save", lang)) }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) { Text(I18n.tr("cancel", lang)) }
            }
        )
    }
}
