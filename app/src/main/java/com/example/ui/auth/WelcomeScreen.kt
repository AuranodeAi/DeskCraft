package com.example.ui.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.BudgetWiseRepository
import com.example.ui.components.AnimatedDeskCraftIcon
import com.example.ui.components.VoiceInputIconButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    repository: BudgetWiseRepository? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberCredentials by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successNotification by remember { mutableStateOf<String?>(null) }
    var isDefaultCreds by remember { mutableStateOf(false) }
    var lockoutSeconds by remember { mutableLongStateOf(0L) }
    var showChangeCredentialsDialog by remember { mutableStateOf(false) }

    // Load encrypted remembered credentials and lockout status cleanly
    LaunchedEffect(repository) {
        if (repository != null) {
            lockoutSeconds = repository.getRemainingLockoutSeconds()
            isDefaultCreds = repository.isUsingDefaultCredentials()
            val remembered = repository.isRememberCredentials()
            rememberCredentials = remembered
            if (remembered) {
                val savedU = repository.getSavedUsername()
                val savedP = repository.getSavedPassword()
                if (savedU.isNotBlank()) username = savedU
                if (savedP.isNotBlank()) password = savedP
            }
        }
    }

    // Countdown timer during brute-force cooldown
    LaunchedEffect(lockoutSeconds) {
        if (lockoutSeconds > 0L) {
            delay(1000L)
            lockoutSeconds = (lockoutSeconds - 1L).coerceAtLeast(0L)
        }
    }

    fun performLogin() {
        keyboardController?.hide()
        if (lockoutSeconds > 0L) {
            errorMessage = "Too many failed attempts. Please wait ${lockoutSeconds}s before trying again."
            return
        }
        val inputUser = username.trim()
        val inputPass = password.trim()
        if (inputUser.isEmpty() || inputPass.isEmpty()) {
            errorMessage = "Please enter both username and password."
            return
        }

        coroutineScope.launch {
            val verified = if (repository != null) {
                repository.verifyCredentials(inputUser, inputPass)
            } else {
                inputUser == "111" && inputPass == "111"
            }

            if (verified) {
                errorMessage = null
                repository?.setRememberCredentials(rememberCredentials, inputUser, inputPass)
                onLoginSuccess()
            } else {
                val remaining = repository?.getRemainingLockoutSeconds() ?: 0L
                lockoutSeconds = remaining
                errorMessage = if (remaining > 0L) {
                    "Too many failed login attempts. Vault locked for ${remaining}s."
                } else {
                    "Invalid username or password. Please verify your credentials."
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NavyPrimary,
                        NavySurface,
                        NavyDark
                    )
                )
            )
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            AnimatedDeskCraftIcon(
                size = 112.dp,
                showAura = true,
                interactive = true
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "DeskCraft",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = "ENCRYPTED PERSONAL FINANCE & PRODUCTIVITY VAULT",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGoldLight,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                ChampagneGold.copy(alpha = 0.5f),
                                Color.Transparent,
                                ChampagneGold.copy(alpha = 0.3f)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NavySurface.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Sign In to DeskCraft",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Your budget, investments, tasks, and PNR records are internally encrypted with AES-256-GCM.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                    )

                    AnimatedVisibility(
                        visible = successNotification != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPaid.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, EmeraldPaid.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPaid, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = successNotification ?: "",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Username Input (with Voice Input option)
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            errorMessage = null
                            successNotification = null
                        },
                        label = { Text("Username") },
                        placeholder = { Text("Enter username") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = ChampagneGold)
                        },
                        trailingIcon = {
                            VoiceInputIconButton(
                                prompt = "Speak your username",
                                onResult = { spoken ->
                                    username = spoken.replace(" ", "")
                                    errorMessage = null
                                },
                                testTagName = "voice_username_button"
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Password Input (no voice mic on password for audio privacy)
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                            successNotification = null
                        },
                        label = { Text("Password") },
                        placeholder = { Text("Enter password") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = ChampagneGoldLight
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { performLogin() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { rememberCredentials = !rememberCredentials }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberCredentials,
                            onCheckedChange = { rememberCredentials = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = ChampagneGold,
                                checkmarkColor = NavyDark,
                                uncheckedColor = Color.White.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("remember_credentials_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Remember credentials (Keystore encrypted)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    AnimatedVisibility(
                        visible = errorMessage != null || lockoutSeconds > 0L,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = if (lockoutSeconds > 0L) {
                                    "Vault temporarily locked due to failed attempts. Try again in ${lockoutSeconds}s."
                                } else {
                                    errorMessage ?: ""
                                },
                                color = CrimsonUnpaid,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { performLogin() },
                        enabled = lockoutSeconds == 0L,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = NavyDark
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_button")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lockoutSeconds > 0L) "Locked (${lockoutSeconds}s)" else "Unlock DeskCraft Vault",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showChangeCredentialsDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("change_credentials_button"),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGoldLight)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Change Username & Password",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Show first-run default helper ONLY before user sets a custom password
                    if (isDefaultCreds) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = {
                                username = "111"
                                password = "111"
                                performLogin()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_fill_demo_button")
                        ) {
                            Text(
                                text = "First-Run Sign In (Default) • Set a custom password in Settings",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = EmeraldPaid,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AES-256 Keystore Encrypted • PBKDF2 Auth • Anti-Capture Active",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // Verified Change Credentials Dialog (Requires current password verification!)
    if (showChangeCredentialsDialog) {
        var currentPasswordInput by remember { mutableStateOf("") }
        var newUsernameInput by remember { mutableStateOf("") }
        var newPasswordInput by remember { mutableStateOf("") }
        var confirmPasswordInput by remember { mutableStateOf("") }
        var dialogError by remember { mutableStateOf<String?>(null) }
        var showPassFields by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showChangeCredentialsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Update Vault Credentials", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Verify your current password before setting a new username and password. Passwords are salted and hashed with PBKDF2-HMAC-SHA256.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )

                    OutlinedTextField(
                        value = currentPasswordInput,
                        onValueChange = {
                            currentPasswordInput = it
                            dialogError = null
                        },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = if (showPassFields) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_current_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = newUsernameInput,
                        onValueChange = {
                            newUsernameInput = it
                            dialogError = null
                        },
                        label = { Text("New Username") },
                        singleLine = true,
                        trailingIcon = {
                            VoiceInputIconButton(
                                prompt = "Speak new username",
                                onResult = { spoken -> newUsernameInput = spoken.replace(" ", "") },
                                testTagName = "voice_new_username_button"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_new_username"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = newPasswordInput,
                        onValueChange = {
                            newPasswordInput = it
                            dialogError = null
                        },
                        label = { Text("New Password (min 4 chars)") },
                        singleLine = true,
                        visualTransformation = if (showPassFields) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassFields = !showPassFields }) {
                                Icon(
                                    imageVector = if (showPassFields) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = ChampagneGoldLight
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_new_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = confirmPasswordInput,
                        onValueChange = {
                            confirmPasswordInput = it
                            dialogError = null
                        },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = if (showPassFields) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_confirm_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    if (dialogError != null) {
                        Text(
                            text = dialogError ?: "",
                            color = CrimsonUnpaid,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanCurrent = currentPasswordInput.trim()
                        val cleanUser = newUsernameInput.trim()
                        val cleanPass = newPasswordInput.trim()

                        if (cleanCurrent.isBlank()) {
                            dialogError = "Please enter your current password to verify."
                            return@Button
                        }
                        if (cleanUser.isBlank()) {
                            dialogError = "New username cannot be empty."
                            return@Button
                        }
                        if (cleanPass.length < 4) {
                            dialogError = "Password must be at least 4 characters."
                            return@Button
                        }
                        if (cleanPass != confirmPasswordInput.trim()) {
                            dialogError = "Passwords do not match."
                            return@Button
                        }

                        coroutineScope.launch {
                            val currentValid = repository?.verifyCurrentPasswordOnly(cleanCurrent) ?: false
                            if (!currentValid) {
                                dialogError = "Current password is incorrect."
                                return@launch
                            }
                            repository?.updateAuthCredentials(cleanUser, cleanPass)
                            isDefaultCreds = repository?.isUsingDefaultCredentials() ?: false
                            username = cleanUser
                            password = ""
                            showChangeCredentialsDialog = false
                            successNotification = "Vault credentials updated and salted-hashed securely!"
                            Toast.makeText(context, "Credentials securely updated", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                    modifier = Modifier.testTag("save_stored_credentials_button")
                ) {
                    Text("Update Securely", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeCredentialsDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }
}
