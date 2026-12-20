package id.my.sendiko.fintrack.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.connected_accounts_section
import fintrack.composeapp.generated.resources.google_account_linked
import fintrack.composeapp.generated.resources.google_account_not_linked
import fintrack.composeapp.generated.resources.google_account_title
import fintrack.composeapp.generated.resources.google_link_action
import fintrack.composeapp.generated.resources.google_set_password_hint
import fintrack.composeapp.generated.resources.google_unlink_action
import fintrack.composeapp.generated.resources.set_password_action
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConnectedAccountsSection(
    firebaseLinked: Boolean,
    hasPassword: Boolean,
    linkedProviders: List<String>,
    isBusy: Boolean,
    onLinkGoogleClick: () -> Unit,
    onUnlinkGoogleClick: () -> Unit,
    onSetPasswordClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val googleLinked = firebaseLinked && linkedProviders.any { it.equals("google.com", ignoreCase = true) }
    val showLinkedState = googleLinked || firebaseLinked

    ProfileSectionCard(
        modifier = modifier,
        title = stringResource(Res.string.connected_accounts_section),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF4285F4).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "G",
                        color = Color(0xFF4285F4),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.google_account_title),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = utilityBlack,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (showLinkedState) greenApproved else icon.copy(alpha = 0.4f)),
                        )
                        Text(
                            text = if (showLinkedState) {
                                stringResource(Res.string.google_account_linked)
                            } else {
                                stringResource(Res.string.google_account_not_linked)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (showLinkedState) greenApproved else icon,
                        )
                    }
                }

                if (showLinkedState) {
                    TextButton(
                        enabled = !isBusy && hasPassword,
                        onClick = onUnlinkGoogleClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = redError,
                            disabledContentColor = icon.copy(alpha = 0.4f),
                        ),
                    ) {
                        Text(
                            text = stringResource(Res.string.google_unlink_action),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    TextButton(
                        enabled = !isBusy,
                        onClick = onLinkGoogleClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = primaryOrange,
                        ),
                    ) {
                        Text(
                            text = stringResource(Res.string.google_link_action),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (showLinkedState && !hasPassword) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(secondaryBlue.copy(alpha = 0.06f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(Res.string.google_set_password_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryBlue,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onSetPasswordClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.set_password_action),
                            color = primaryOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}
