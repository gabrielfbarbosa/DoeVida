package br.com.doevida.ui.registration

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.doevida.R
import br.com.doevida.data.local.Donation
import br.com.doevida.domain.model.BloodType
import br.com.doevida.domain.model.Sex
import br.com.doevida.ui.theme.DoeVidaTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun RegistrationRoute(
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // Resultado ignorado de propósito: a notificação é um extra — negar a
    // permissão não impede o registro da doação.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}

    RegistrationScreen(
        uiState = uiState,
        onDonorNameChange = viewModel::onDonorNameChange,
        onSexSelect = viewModel::onSexSelect,
        onBloodTypeSelect = viewModel::onBloodTypeSelect,
        onDonationDateSelect = viewModel::onDonationDateSelect,
        onSaveClick = {
            // Pedido contextual (Android 13+): a permissão é solicitada no momento
            // em que o lembrete passa a existir, não na abertura do app.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            viewModel.onSaveClick()
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegistrationScreen(
    uiState: RegistrationUiState,
    onDonorNameChange: (String) -> Unit,
    onSexSelect: (Sex) -> Unit,
    onBloodTypeSelect: (BloodType) -> Unit,
    onDonationDateSelect: (LocalDate) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.eligibility?.let { eligibility ->
            EligibilityCard(eligibility = eligibility, dateFormatter = dateFormatter)
        }

        OutlinedTextField(
            value = uiState.donorName,
            onValueChange = onDonorNameChange,
            label = { Text(stringResource(R.string.donor_name_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.sex_label),
            style = MaterialTheme.typography.titleSmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Sex.entries.forEach { sex ->
                FilterChip(
                    selected = uiState.sex == sex,
                    onClick = { onSexSelect(sex) },
                    label = { Text(stringResource(sex.labelRes())) },
                )
            }
        }

        Text(
            text = stringResource(R.string.blood_type_label),
            style = MaterialTheme.typography.titleSmall,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BloodType.entries.forEach { bloodType ->
                FilterChip(
                    selected = uiState.bloodType == bloodType,
                    onClick = { onBloodTypeSelect(bloodType) },
                    label = { Text(bloodType.label) },
                )
            }
        }

        Text(
            text = stringResource(R.string.donation_date_label),
            style = MaterialTheme.typography.titleSmall,
        )
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = uiState.donationDate?.format(dateFormatter)
                    ?: stringResource(R.string.donation_date_placeholder),
            )
        }

        Button(
            onClick = onSaveClick,
            enabled = uiState.isFormValid && !uiState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.save_donation))
        }

        HorizontalDivider()

        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.titleMedium,
        )
        if (uiState.donations.isEmpty()) {
            Text(
                text = stringResource(R.string.history_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(uiState.donations, key = { it.id }) { donation ->
                    DonationItem(donation = donation, dateFormatter = dateFormatter)
                }
            }
        }
    }

    if (showDatePicker) {
        DonationDatePickerDialog(
            onConfirm = { date ->
                onDonationDateSelect(date)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

private fun Sex.labelRes(): Int = when (this) {
    Sex.MALE -> R.string.sex_male
    Sex.FEMALE -> R.string.sex_female
}

@Composable
private fun EligibilityCard(
    eligibility: EligibilityUiModel,
    dateFormatter: DateTimeFormatter,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (eligibility.isEligible) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(
                    if (eligibility.isEligible) {
                        R.string.eligibility_ready_title
                    } else {
                        R.string.eligibility_waiting_title
                    },
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (eligibility.isEligible) {
                    stringResource(R.string.eligibility_ready_message, eligibility.donorName)
                } else {
                    stringResource(
                        R.string.eligibility_waiting_message,
                        eligibility.donorName,
                        eligibility.eligibleFrom.format(dateFormatter),
                        eligibility.daysUntilEligible,
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun DonationItem(
    donation: Donation,
    dateFormatter: DateTimeFormatter,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = donation.donorName,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.donated_on,
                        donation.donationDate.format(dateFormatter),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = donation.bloodType.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DonationDatePickerDialog(
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // O DatePicker devolve millis à meia-noite UTC; converter com o fuso
                        // do aparelho deslocaria a data em ±1 dia perto da virada.
                        onConfirm(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                },
                enabled = datePickerState.selectedDateMillis != null,
            ) {
                Text(stringResource(R.string.date_picker_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.date_picker_cancel))
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationScreenPreview() {
    DoeVidaTheme {
        RegistrationScreen(
            uiState = RegistrationUiState(
                donorName = "Gabriel Barbosa",
                sex = Sex.MALE,
                bloodType = BloodType.O_NEGATIVE,
                donationDate = LocalDate.of(2026, 5, 2),
                donations = listOf(
                    Donation(
                        id = 1,
                        donorName = "Gabriel Barbosa",
                        sex = Sex.MALE,
                        bloodType = BloodType.O_NEGATIVE,
                        donationDate = LocalDate.of(2026, 5, 2),
                    ),
                    Donation(
                        id = 2,
                        donorName = "Ana Souza",
                        sex = Sex.FEMALE,
                        bloodType = BloodType.A_POSITIVE,
                        donationDate = LocalDate.of(2026, 3, 14),
                    ),
                ),
                eligibility = EligibilityUiModel(
                    donorName = "Gabriel Barbosa",
                    isEligible = false,
                    eligibleFrom = LocalDate.of(2026, 7, 1),
                    daysUntilEligible = 56,
                ),
            ),
            onDonorNameChange = {},
            onSexSelect = {},
            onBloodTypeSelect = {},
            onDonationDateSelect = {},
            onSaveClick = {},
        )
    }
}
