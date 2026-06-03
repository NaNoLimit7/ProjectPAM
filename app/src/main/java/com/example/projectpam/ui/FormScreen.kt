package com.example.projectpam.ui

import android.widget.Toast
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectpam.data.model.Pelanggan
import com.example.projectpam.data.model.Pet
import com.example.projectpam.viewmodel.PelangganUiState
import com.example.projectpam.viewmodel.PelangganViewModel
import com.example.projectpam.viewmodel.PetUiState
import com.example.projectpam.viewmodel.PetViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    petId: String?,
    petViewModel: PetViewModel,
    pelangganViewModel: PelangganViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val petUiState by petViewModel.uiState.collectAsState()
    val pelangganUiState by pelangganViewModel.uiState.collectAsState()

    var pelangganName by remember { mutableStateOf("") }
    var pelangganPhone by remember { mutableStateOf("") }
    var pelangganAddress by remember { mutableStateOf("") }
    var existingIdPelanggan by remember { mutableStateOf("") }

    var petName by remember { mutableStateOf("") }
    var petDescription by remember { mutableStateOf("") }
    var petCost by remember { mutableStateOf("") }

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var existingImageUrl by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) imageUri = uri }
    )

    LaunchedEffect(petId, petUiState, pelangganUiState) {
        if (petId != null && petUiState is PetUiState.Success) {
            val petList = (petUiState as PetUiState.Success).data
            val petToEdit = petList.find { it.idPet == petId }

            if (petToEdit != null) {
                petName = petToEdit.name
                petDescription = petToEdit.description
                petCost = if (petToEdit.cost % 1 == 0.0) petToEdit.cost.toInt().toString() else petToEdit.cost.toString()
                existingImageUrl = petToEdit.imageUrl
                existingIdPelanggan = petToEdit.idPelanggan

                if (pelangganUiState is PelangganUiState.Success) {
                    val pelangganList = (pelangganUiState as PelangganUiState.Success).data
                    val pelangganToEdit = pelangganList.find { it.idPelanggan == petToEdit.idPelanggan }
                    if (pelangganToEdit != null) {
                        pelangganName = pelangganToEdit.name
                        pelangganPhone = pelangganToEdit.phone
                        pelangganAddress = pelangganToEdit.address
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (petId == null) "Pendaftaran Penitipan" else "Edit Data Penitipan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // --- SECTION PELANGGAN ---
            Text("Informasi Pemilik (Pelanggan)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = pelangganName, onValueChange = { pelangganName = it }, label = { Text("Nama Lengkap") }, leadingIcon = { Icon(Icons.Default.Person, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = pelangganPhone, onValueChange = { pelangganPhone = it }, label = { Text("No Telepon") }, leadingIcon = { Icon(Icons.Default.Phone, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = pelangganAddress, onValueChange = { pelangganAddress = it }, label = { Text("Alamat") }, leadingIcon = { Icon(Icons.Default.Home, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 2)
                }
            }

            // --- SECTION HEWAN ---
            Text("Informasi Hewan Peliharaan", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    Box(modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)).clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, contentAlignment = Alignment.Center) {
                        when {
                            imageUri != null -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(model = imageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    IconButton(onClick = { imageUri = null }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))) { Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = Color.White) }
                                }
                            }
                            existingImageUrl.isNotEmpty() -> AsyncImage(model = existingImageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Default.Image, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)); Spacer(modifier = Modifier.height(6.dp)); Text("Ketuk untuk Upload Foto") }
                        }
                    }

                    OutlinedTextField(value = petName, onValueChange = { petName = it }, label = { Text("Nama Hewan") }, leadingIcon = { Icon(Icons.Default.Pets, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = petCost, onValueChange = { petCost = it }, label = { Text("Biaya Penitipan") }, prefix = { Text("Rp ") }, leadingIcon = { Icon(Icons.Default.Money, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(value = petDescription, onValueChange = { petDescription = it }, label = { Text("Catatan Medis / Deskripsi") }, leadingIcon = { Icon(Icons.Default.Notes, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 3)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- TOMBOL SIMPAN ---
            Button(
                onClick = {
                    if (pelangganName.isBlank() || pelangganPhone.isBlank() || pelangganAddress.isBlank() ||
                        petName.isBlank() || petCost.isBlank() || petDescription.isBlank()
                    ) {
                        Toast.makeText(context, "Mohon isi semua kolom teks!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (petId == null && imageUri == null) {
                        Toast.makeText(context, "Mohon pilih foto hewan peliharaan!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val costValue = petCost.toDoubleOrNull()
                    if (costValue == null) {
                        Toast.makeText(context, "Biaya penitipan harus berupa angka yang valid!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    // === LOGIKA SIMPAN UTAMA ===
                    if (petId == null) {
                        // LOGIKA TAMBAH DATA (INSERT)
                        if (imageUri != null) {
                            val inputStream = context.contentResolver.openInputStream(imageUri!!)
                            val bytes = inputStream?.readBytes()
                            inputStream?.close()

                            if (bytes != null) {
                                val generatedPelangganId = UUID.randomUUID().toString()

                                val pelangganBaru = Pelanggan(
                                    idPelanggan = generatedPelangganId,
                                    name = pelangganName,
                                    phone = pelangganPhone,
                                    address = pelangganAddress
                                )

                                pelangganViewModel.addPelanggan(pelangganBaru)

                                petViewModel.addPet(
                                    name = petName,
                                    description = petDescription,
                                    imageBytes = bytes,
                                    cost = costValue,
                                    idPelanggan = generatedPelangganId
                                )

                                Toast.makeText(context, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        }
                    } else {
                        // LOGIKA EDIT DATA (UPDATE)
                        val updatedPelanggan = Pelanggan(
                            idPelanggan = existingIdPelanggan,
                            name = pelangganName,
                            phone = pelangganPhone,
                            address = pelangganAddress
                        )
                        pelangganViewModel.updatePelanggan(updatedPelanggan)

                        if (imageUri != null) {
                            val inputStream = context.contentResolver.openInputStream(imageUri!!)
                            val bytes = inputStream?.readBytes()
                            inputStream?.close()

                            if (bytes != null) {
                                petViewModel.updatePetWithImage(
                                    petId = petId,
                                    name = petName,
                                    description = petDescription,
                                    cost = costValue,
                                    idPelanggan = existingIdPelanggan,
                                    imageBytes = bytes,
                                    oldImageUrl = existingImageUrl
                                )
                            }
                        } else {
                            val updatedPet = Pet(
                                idPet = petId,
                                name = petName,
                                description = petDescription,
                                imageUrl = existingImageUrl,
                                cost = costValue,
                                idPelanggan = existingIdPelanggan
                            )
                            petViewModel.updatePet(updatedPet)
                        }

                        Toast.makeText(context, "Perubahan berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = if (petId == null) "Konfirmasi Check-In" else "Simpan Perubahan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}