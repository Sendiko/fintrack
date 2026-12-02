package id.my.sendiko.fintrack.transaction.form.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.inflow_amount
import fintrack.composeapp.generated.resources.outflow_amount
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType.EXPENSE
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType.INCOME
import org.jetbrains.compose.resources.stringResource

private val quickExpenseOptions = listOf(
    10_000.0 to "+Rp10k",
    25_000.0 to "+Rp25k",
    50_000.0 to "+Rp50k",
)

private val quickIncomeOptions = listOf(
    100_000.0 to "+Rp100k",
    500_000.0 to "+Rp500k",
    1_000_000.0 to "+Rp1000k",
)

@Composable
fun TransactionAmountCard(
    modifier: Modifier = Modifier,
    type: TransactionType,
    amount: Double,
    onAmountChange: (Double) -> Unit,
) {
    val accentColor = when (type) {
        INCOME -> greenApproved
        EXPENSE -> redError
    }
    val tonedDownColor = accentColor.copy(alpha = 0.14f)
    val badgeText = when (type) {
        INCOME -> stringResource(Res.string.inflow_amount)
        EXPENSE -> stringResource(Res.string.outflow_amount)
    }
    val badgeIcon = when (type) {
        INCOME -> Icons.Rounded.ArrowDownward
        EXPENSE -> Icons.Rounded.ArrowUpward
    }

    val amountText = if (amount <= 0.0) "" else amount.toLong().toString()
    val amountTextStyle = MaterialTheme.typography.displaySmall.copy(
        fontSize = 38.sp,
        fontWeight = FontWeight.ExtraBold,
        color = utilityBlack,
        textAlign = TextAlign.Center,
    )
    val rupiahTransformation = remember { RupiahVisualTransformation() }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
        ),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Canvas(
                modifier = Modifier.matchParentSize(),
            ) {
                drawCircle(
                    color = tonedDownColor,
                    radius = 58.dp.toPx(),
                    center = Offset(x = size.width * 0.94f, y = size.height * 0.10f),
                )
                drawCircle(
                    color = tonedDownColor,
                    radius = 36.dp.toPx(),
                    center = Offset(x = size.width * 0.05f, y = size.height * 0.94f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = tonedDownColor,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = badgeText,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                            ),
                            color = accentColor,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                BasicTextField(
                    value = amountText,
                    onValueChange = { newValue ->
                        val digits = newValue.filter { it.isDigit() }.take(13)
                        onAmountChange(digits.toDoubleOrNull() ?: 0.0)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = amountTextStyle,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                    ),
                    cursorBrush = SolidColor(accentColor),
                    visualTransformation = rupiahTransformation,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    when (type) {
                        INCOME -> {
                            quickIncomeOptions.forEach { (increment, label) ->
                                Surface(
                                    onClick = { onAmountChange(amount + increment) },
                                    shape = CircleShape,
                                    color = surface,
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = icon,
                                        ),
                                    )
                                }
                            }
                        }

                        EXPENSE -> {
                            quickExpenseOptions.forEach { (increment, label) ->
                                Surface(
                                    onClick = { onAmountChange(amount + increment) },
                                    shape = CircleShape,
                                    color = surface,
                                ) {
                                    Text(
                                        text = label,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = icon,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private class RupiahVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            val zeroFormatted = 0.0.toRupiah()
            val zeroLength = zeroFormatted.length
            val offsetMapping = object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = zeroLength
                override fun transformedToOriginal(offset: Int): Int = 0
            }
            return TransformedText(AnnotatedString(zeroFormatted), offsetMapping)
        }

        val formatted = (original.toDoubleOrNull() ?: 0.0).toRupiah()
        val prefixLength = 2 // "Rp"
        val origToTrans = IntArray(original.length + 1)
        val transToOrig = IntArray(formatted.length + 1)

        var origIndex = 0
        for (transIndex in formatted.indices) {
            transToOrig[transIndex] = origIndex
            if ((transIndex >= prefixLength) && formatted[transIndex].isDigit() && (origIndex < original.length)) {
                origToTrans[origIndex] = transIndex
                origIndex++
            }
        }
        origToTrans[original.length] = formatted.length
        transToOrig[formatted.length] = original.length

        val formattedLength = formatted.length
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, original.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrig[offset.coerceIn(0, formattedLength)]
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Preview
@Composable
private fun TransactionAmountCardExpensePreview() {
    FinTrackTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            TransactionAmountCard(
                type = EXPENSE,
                amount = 15_000.0,
            ) {}
        }
    }
}

@Preview
@Composable
private fun TransactionAmountCardIncomePreview() {
    FinTrackTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            TransactionAmountCard(
                type = INCOME,
                amount = 1_500_000.0,
            ) {}
        }
    }
}
