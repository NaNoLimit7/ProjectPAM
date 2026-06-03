package com.example.projectpam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projectpam.viewmodel.PelangganUiState
import com.example.projectpam.viewmodel.PelangganViewModel
import com.example.projectpam.viewmodel.PetUiState
import com.example.projectpam.viewmodel.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    petId: String,
    petViewModel: PetViewModel,
    pelangganViewModel: PelangganViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val petUiState by petViewModel.uiState.collectAsState()
    val pelangganUiState by pelangganViewModel.uiState.collectAsState()

    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Penitipan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu Opsi")
                    }

                    if (petUiState is PetUiState.Success) {
                        val petList = (petUiState as PetUiState.Success).data
                        val pet = petList.find { it.idPet == petId }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit Data") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToEdit(petId)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showMenu = false
                                    if (pet != null) {
                                        petViewModel.deletePetComplete(pet)

                                        onNavigateBack()
                                    }
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            when (petUiState) {
                is PetUiState.Success -> {
                    val petList = (petUiState as PetUiState.Success).data
                    val pet = petList.find { it.idPet == petId }

                    if (pet != null) {
                        val pelanggan = if (pelangganUiState is PelangganUiState.Success) {
                            (pelangganUiState as PelangganUiState.Success).data.find { it.idPelanggan == pet.idPelanggan }
                        } else null

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            // 1. FOTO HERO IMAGE
                            AsyncImage(
                                model = pet.imageUrl,
                                contentDescription = "Foto ${pet.name}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            )

                            Column(modifier = Modifier.padding(16.dp)) {

                                // 2. KARTU INFO HEWAN
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = pet.name,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))

                                        Text(text = "Biaya Penitipan / Hari", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                        Text(text = "Rp ${pet.cost.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Text(text = "Catatan Kondisi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                        Text(text = pet.description, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // 3. KARTU INFO PEMILIK (PELANGGAN)
                                Text(
                                    text = "Informasi Pemilik",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        if (pelanggan != null) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(text = pelanggan.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(text = pelanggan.phone, style = MaterialTheme.typography.bodyLarge)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(text = pelanggan.address, style = MaterialTheme.typography.bodyLarge)
                                            }
                                        } else {
                                            Text("Sedang memuat data pemilik...", color = MaterialTheme.colorScheme.outline)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text("Data hewan tidak ditemukan.", modifier = Modifier.align(Alignment.Center))
                    }
                }
                is PetUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is PetUiState.Error -> Text("Gagal memuat detail.", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}