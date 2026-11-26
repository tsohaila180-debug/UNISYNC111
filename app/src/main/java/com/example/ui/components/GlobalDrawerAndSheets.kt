package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.SupportedLanguages
import com.example.model.AuthSession
import com.example.model.UserRole
import com.example.ui.theme.InstructorPrimary
import com.example.ui.theme.StudentPrimary

@Composable
fun UniSyncDrawerContent(
    strings: AppStrings,
    currentLanguage: AppLanguage,
    role: UserRole,
    isDarkMode: Boolean,
    authSession: AuthSession,
    onOpenAccountSettings: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenSupport: () -> Unit,
    onRoleChange: (UserRole) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onBackToEntry: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(310.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (role == UserRole.STUDENT) Icons.Default.School else Icons.Default.Person,
                            contentDescription = strings.accountAndSettings,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Column {
                        Text(
                            text = authSession.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (authSession.isEntraConnected) strings.connected else strings.guestMode,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                if (authSession.email.isNotBlank()) {
                    Text(
                        text = authSession.email,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Account & Settings lives inside the global side drawer (☰)
        NavigationDrawerItem(
            label = { Text(strings.accountAndSettings) },
            selected = false,
            onClick = {
                onCloseDrawer()
                onOpenAccountSettings()
            },
            icon = { Icon(Icons.Default.Settings, contentDescription = strings.accountAndSettings) },
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .testTag("drawer_account_settings")
        )

        NavigationDrawerItem(
            label = { Text("${strings.language}: ${currentLanguage.nativeName}") },
            selected = false,
            onClick = {
                onCloseDrawer()
                onOpenLanguagePicker()
            },
            icon = { Icon(Icons.Default.Language, contentDescription = strings.language) },
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .testTag("drawer_language")
        )

        NavigationDrawerItem(
            label = { Text(strings.support) },
            selected = false,
            onClick = {
                onCloseDrawer()
                onOpenSupport()
            },
            icon = { Icon(Icons.Default.SupportAgent, contentDescription = strings.support) },
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .testTag("drawer_support")
        )

        NavigationDrawerItem(
            label = { Text(strings.backToEntry) },
            selected = false,
            onClick = {
                onCloseDrawer()
                onBackToEntry()
            },
            icon = { Icon(Icons.Default.Home, contentDescription = strings.backToEntry) },
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .testTag("drawer_back_entry")
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.selectRole,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onRoleChange(UserRole.STUDENT) },
                    label = { Text(strings.studentMode) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(StudentPrimary)
                        )
                    },
                    modifier = Modifier.testTag("drawer_role_student")
                )
                AssistChip(
                    onClick = { onRoleChange(UserRole.INSTRUCTOR) },
                    label = { Text(strings.instructorMode) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(InstructorPrimary)
                        )
                    },
                    modifier = Modifier.testTag("drawer_role_instructor")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.DarkMode, contentDescription = strings.darkMode)
                    Text(strings.darkMode, style = MaterialTheme.typography.bodyMedium)
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onToggleDarkMode,
                    modifier = Modifier.testTag("drawer_dark_mode_switch")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    strings: AppStrings,
    selectedCode: String,
    onSelectLanguage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = strings.chooseLanguageTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(SupportedLanguages.all, key = { it.code }) { lang ->
                    val isSelected = lang.code == selectedCode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectLanguage(lang.code)
                                onDismiss()
                            }
                            .testTag("lang_item_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${lang.englishName} (${lang.code.uppercase()})" + if (lang.isRtl) " • RTL" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportSheet(
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SupportAgent,
                    contentDescription = strings.support,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.support,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = strings.supportBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Microsoft Entra ID",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Client ID: ${AuthSession.ENTRA_CLIENT_ID}\nRedirect: unisync://auth/callback",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("support_close_button")
            ) {
                Text(strings.close)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsSheet(
    strings: AppStrings,
    role: UserRole,
    isDarkMode: Boolean,
    authSession: AuthSession,
    onRoleChange: (UserRole) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSignInEntra: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = strings.accountAndSettings,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = strings.accountAndSettings,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Entra ID",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = authSession.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = if (authSession.email.isNotBlank()) authSession.email else strings.entraSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onRoleChange(UserRole.STUDENT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_role_student")
                ) {
                    Text(strings.studentMode)
                }
                OutlinedButton(
                    onClick = { onRoleChange(UserRole.INSTRUCTOR) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_role_instructor")
                ) {
                    Text(strings.instructorMode)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(strings.darkMode, style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = onToggleDarkMode,
                    modifier = Modifier.testTag("settings_dark_mode_switch")
                )
            }

            if (authSession.isSignedIn) {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.signOut)
                }
            } else {
                Button(
                    onClick = onSignInEntra,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_entra_signin_button")
                ) {
                    Text(strings.signInEntra)
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(strings.close)
            }
        }
    }
}
