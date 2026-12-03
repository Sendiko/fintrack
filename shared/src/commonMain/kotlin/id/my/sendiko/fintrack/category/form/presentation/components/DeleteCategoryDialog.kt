package id.my.sendiko.fintrack.category.form.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.cancel
import fintrack.composeapp.generated.resources.confirm
import fintrack.composeapp.generated.resources.delete_category_body
import fintrack.composeapp.generated.resources.delete_category_headline
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        content = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.delete_category_headline),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(Res.string.delete_category_body),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            shape = RoundedCornerShape(
                                topEnd = 4.dp,
                                topStart = 8.dp,
                                bottomEnd = 4.dp,
                                bottomStart = 8.dp,
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = secondaryBlue,
                            ),
                            border = BorderStroke(1.dp, secondaryBlue),
                            onClick = onDismiss,
                            modifier = Modifier.weight(2f),
                        ) {
                            Text(stringResource(Res.string.cancel))
                        }
                        Spacer(Modifier.width(2.dp))
                        Button(
                            modifier = Modifier.weight(3f),
                            shape = RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 8.dp,
                                bottomStart = 4.dp,
                                bottomEnd = 8.dp,
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = redError,
                                contentColor = utilityWhite,
                            ),
                            onClick = onConfirm,
                        ) {
                            Text(stringResource(Res.string.confirm))
                        }
                    }
                }
            }
        },
    )
}
