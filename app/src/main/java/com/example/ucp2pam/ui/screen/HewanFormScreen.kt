package com.example.ucp2pam.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.ucp2pam.R
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanViewModel: HewanViewModel,
    hewanId: Int?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditMode = hewanId != null
    val uiState by hewanViewModel.uiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Tersedia") }

    var expandedJenis by remember { mutableStateOf(false) }
    val daftarJenisHewan = listOf("Sapi", "Kambing", "Domba", "Ayam", "Bebek", "Kerbau")

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= Calendar.getInstance().get(Calendar.YEAR)
            }
        }
    )

    val snackbarHostState = remember { SnackbarHostState() }

    // Jika mode edit, load data hewan berdasarkan id
    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            hewanViewModel.getHewanById(hewanId)
        }
    }

    // Isikan data ke form saat selectedHewan tersedia
    LaunchedEffect(uiState.selectedHewan) {
        if (isEditMode) {
            uiState.selectedHewan?.let { hewan ->
                if (hewan.id == hewanId) {
                    nama = hewan.nama
                    jenis = hewan.jenis
                    tanggalLahir = hewan.tanggalLahir ?: ""
                    harga = hewan.harga.toString()
                    status = hewan.status
                }
            }
        }
    }

    // Navigasi kembali jika operasi sukses
    LaunchedEffect(uiState.isOperationSuccess) {
        if (uiState.isOperationSuccess) {
            hewanViewModel.resetOperationState()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error)
            hewanViewModel.clearError()
        }
    }

    if (showDeleteDialog && hewanId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = stringResource(id = R.string.confirm_delete_title)) },
            text = { Text(text = stringResource(id = R.string.confirm_delete_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        hewanViewModel.deleteHewan(hewanId)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(id = R.string.btn_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = stringResource(id = R.string.btn_cancel))
                }
            }
        )
    }

    if (showDatePickerDialog) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = sdf.format(Date(millis))
                        }
                        showDatePickerDialog = false
                    }
                ) {
                    Text(text = "OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text(text = stringResource(id = R.string.btn_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) {
                            stringResource(id = R.string.title_edit_hewan)
                        } else {
                            stringResource(id = R.string.title_add_hewan)
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    if (isEditMode && hewanId != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(id = R.string.btn_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(id = R.dimen.padding_medium))
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(text = stringResource(id = R.string.label_nama_hewan)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_medium)))

            ExposedDropdownMenuBox(
                expanded = expandedJenis,
                onExpandedChange = { expandedJenis = !expandedJenis },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = jenis,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(text = stringResource(id = R.string.label_jenis_hewan)) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJenis)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedJenis,
                    onDismissRequest = { expandedJenis = false }
                ) {
                    daftarJenisHewan.forEach { pilihan ->
                        DropdownMenuItem(
                            text = { Text(text = pilihan) },
                            onClick = {
                                jenis = pilihan
                                expandedJenis = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_medium)))

            Box {
                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(text = stringResource(id = R.string.label_tanggal_lahir)) },
                    trailingIcon = {
                        IconButton(onClick = { showDatePickerDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePickerDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_medium)))

            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it.filter { char -> char.isDigit() } },
                label = { Text(text = stringResource(id = R.string.label_harga)) },
                prefix = { Text(text = "Rp ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_medium)))

            Text(
                text = stringResource(id = R.string.label_status),
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_small)))

            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = status.equals("Tersedia", ignoreCase = true),
                    onClick = { status = "Tersedia" },
                    label = { Text(text = "Tersedia") }
                )
                Spacer(modifier = Modifier.width(dimensionResource(id = R.dimen.spacing_medium)))
                FilterChip(
                    selected = status.equals("Terjual", ignoreCase = true),
                    onClick = { status = "Terjual" },
                    label = { Text(text = "Terjual") }
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_large)))

            Button(
                onClick = {
                    val hargaInt = harga.toIntOrNull() ?: 0
                    if (isEditMode && hewanId != null) {
                        hewanViewModel.updateHewan(
                            id = hewanId,
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir.ifBlank { null },
                            harga = hargaInt,
                            status = status
                        )
                    } else {
                        hewanViewModel.addHewan(
                            nama = nama,
                            jenis = jenis,
                            tanggalLahir = tanggalLahir.ifBlank { null },
                            harga = hargaInt,
                            status = status
                        )
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(id = R.dimen.button_height))
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = dimensionResource(id = R.dimen.padding_extra_small)
                    )
                } else {
                    Text(text = stringResource(id = R.string.btn_save))
                }
            }

            if (isEditMode && hewanId != null) {
                Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_medium)))

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(id = R.dimen.button_height))
                ) {
                    Text(text = stringResource(id = R.string.btn_delete))
                }
            }
        }
    }
}