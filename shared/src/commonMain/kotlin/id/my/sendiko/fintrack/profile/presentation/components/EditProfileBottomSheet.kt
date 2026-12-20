package id.my.sendiko.fintrack.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.change_profile_photo
import fintrack.composeapp.generated.resources.edit_profile
import fintrack.composeapp.generated.resources.email_hint
import fintrack.composeapp.generated.resources.email_label
import fintrack.composeapp.generated.resources.profile_name_hint
import fintrack.composeapp.generated.resources.profile_name_label
import fintrack.composeapp.generated.resources.remove_profile_photo
import fintrack.composeapp.generated.resources.save_changes
import id.my.sendiko.fintrack.core.presentation.buttons.PrimaryButton
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    name: String,
    email: String,
    profilePhotoUrl: String? = null,
    isUploadingPhoto: Boolean = false,
    onChangePhotoClick: () -> Unit = {},
    onRemovePhotoClick: () -> Unit = {},
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = utilityWhite,
        contentColor = secondaryBlue,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.edit_profile),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = utilityBlack,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ProfileAvatar(
                    name = name,
                    profilePhotoUrl = profilePhotoUrl,
                    size = 64.dp,
                    isUploading = isUploadingPhoto,
                    borderColor = secondaryBlue.copy(alpha = 0.2f),
                    backgroundColor = secondaryBlue.copy(alpha = 0.12f),
                    initialsColor = secondaryBlue,
                    onClick = onChangePhotoClick,
                )
                Column {
                    TextButton(
                        enabled = !isUploadingPhoto,
                        onClick = onChangePhotoClick,
                    ) {
                        Text(
                            text = stringResource(Res.string.change_profile_photo),
                            color = primaryOrange,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (!profilePhotoUrl.isNullOrBlank()) {
                        TextButton(
                            enabled = !isUploadingPhoto,
                            onClick = onRemovePhotoClick,
                        ) {
                            Text(
                                text = stringResource(Res.string.remove_profile_photo),
                                color = redError,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.profile_name_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = utilityBlack,
                )
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    onValueChange = onNameChange,
                    hint = stringResource(Res.string.profile_name_hint),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                        )
                    },
                    imeAction = ImeAction.Next,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.email_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = utilityBlack,
                )
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = email,
                    onValueChange = onEmailChange,
                    hint = stringResource(Res.string.email_hint),
                    keyboardType = KeyboardType.Email,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                        )
                    },
                    imeAction = ImeAction.Done,
                    onImeAction = onSaveClick,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            PrimaryButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onSaveClick,
                text = stringResource(Res.string.save_changes),
            )
        }
    }
}
