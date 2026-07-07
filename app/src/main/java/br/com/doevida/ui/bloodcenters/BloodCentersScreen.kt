package br.com.doevida.ui.bloodcenters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.doevida.R
import br.com.doevida.domain.model.BloodCenter
import br.com.doevida.domain.model.BrazilianState
import br.com.doevida.ui.theme.DoeVidaTheme

@Composable
fun BloodCentersRoute(
    modifier: Modifier = Modifier,
    viewModel: BloodCentersViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BloodCentersScreen(
        uiState = uiState,
        onStateSelect = viewModel::onStateSelect,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

@Composable
fun BloodCentersScreen(
    uiState: BloodCentersUiState,
    onStateSelect: (BrazilianState) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.blood_centers_state_label),
            style = MaterialTheme.typography.titleSmall,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BrazilianState.entries) { state ->
                FilterChip(
                    selected = uiState.selectedState == state,
                    onClick = { onStateSelect(state) },
                    label = { Text(state.name) },
                )
            }
        }

        when {
            uiState.isLoading -> CenteredBox { CircularProgressIndicator() }

            uiState.hasError -> CenteredBox {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.blood_centers_error),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.blood_centers_retry))
                    }
                }
            }

            !uiState.hasSearched -> CenteredBox {
                Text(
                    text = stringResource(R.string.blood_centers_select_state),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            uiState.bloodCenters.isEmpty() -> CenteredBox {
                Text(
                    text = stringResource(R.string.blood_centers_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.bloodCenters, key = { it.cnesCode }) { center ->
                    BloodCenterItem(center = center)
                }
            }
        }
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun BloodCenterItem(
    center: BloodCenter,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = center.name,
                style = MaterialTheme.typography.titleMedium,
            )
            val addressLine = listOfNotNull(
                center.address.takeIf { it.isNotBlank() },
                center.neighborhood,
            ).joinToString(" — ")
            if (addressLine.isNotBlank()) {
                Text(
                    text = addressLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            center.phone?.let { phone ->
                Text(
                    text = stringResource(R.string.blood_centers_phone, phone),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            center.openingHours?.let { hours ->
                Text(
                    text = hours,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BloodCentersScreenPreview() {
    DoeVidaTheme {
        BloodCentersScreen(
            uiState = BloodCentersUiState(
                selectedState = BrazilianState.SP,
                hasSearched = true,
                bloodCenters = listOf(
                    BloodCenter(
                        cnesCode = 9978550,
                        name = "HEMOCENTRO SAO LUCAS",
                        address = "RUA ITATIARA, 153",
                        neighborhood = "HIGIENOPOLIS",
                        phone = "36606000",
                        openingHours = "ATENDIMENTO CONTINUO DE 24 HORAS/DIA",
                        latitude = -23.5454637,
                        longitude = -46.6635157,
                    ),
                ),
            ),
            onStateSelect = {},
            onRetry = {},
        )
    }
}
