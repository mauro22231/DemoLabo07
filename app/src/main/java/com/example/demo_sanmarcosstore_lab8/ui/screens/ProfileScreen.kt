package com.example.demo_sanmarcosstore_lab8.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.demo_sanmarcosstore_lab8.DemoDataApp
import com.example.demo_sanmarcosstore_lab8.data.local.entity.AudioEntity
import com.example.demo_sanmarcosstore_lab8.data.local.entity.GpsGoogleEntity
import com.example.demo_sanmarcosstore_lab8.data.local.entity.GpsSensorsEntity
import com.example.demo_sanmarcosstore_lab8.data.local.entity.MediaEntity
import com.example.demo_sanmarcosstore_lab8.data.local.entity.MediaType
import com.example.demo_sanmarcosstore_lab8.ui.viewmodel.SessionViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class RecordsSource {
    LOCAL,
    REMOTE,
    ALL
}

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    username: String? = null
) {
    val app =
        LocalContext.current.applicationContext as DemoDataApp

    val sessionVm: SessionViewModel = viewModel(
        factory = SessionViewModel.Factory(
            app.sessionManager
        )
    )

    var viewState by remember {
        mutableStateOf<ProfileViewState>(
            ProfileViewState.Menu
        )
    }

    when (viewState) {
        ProfileViewState.Menu -> {
            ProfileMenu(
                username = username,
                onLogout = onLogout,
                onNavigateToProfile = {
                    viewState =
                        ProfileViewState.MyProfile
                },
                onNavigateToLocal = {
                    viewState =
                        ProfileViewState.LocalRecords
                },
                onNavigateToAll = {
                    viewState =
                        ProfileViewState.AllRecords
                },
                onNavigateToSync = {
                    viewState =
                        ProfileViewState.Sync
                },
                onNavigateToNotifications = {
                    viewState =
                        ProfileViewState.Notifications
                }
            )
        }

        ProfileViewState.MyProfile -> {
            MyProfileScreen(
                username = username,
                sessionVm = sessionVm,
                onBack = {
                    viewState =
                        ProfileViewState.Menu
                }
            )
        }

        ProfileViewState.LocalRecords -> {
            RecordsExplorerScreen(
                title = "Registros locales",
                allowedSource = RecordsSource.LOCAL,
                onBack = {
                    viewState =
                        ProfileViewState.Menu
                }
            )
        }

        ProfileViewState.AllRecords -> {
            RecordsExplorerScreen(
                title = "Todos los registros",
                allowedSource = RecordsSource.ALL,
                onBack = {
                    viewState =
                        ProfileViewState.Menu
                }
            )
        }

        ProfileViewState.Sync -> {
            NestedScreen(
                title = "Sincronización",
                onBack = {
                    viewState =
                        ProfileViewState.Menu
                }
            ) {
                SyncScreen()
            }
        }

        ProfileViewState.Notifications -> {
            NestedScreen(
                title = "Notificaciones",
                onBack = {
                    viewState =
                        ProfileViewState.Menu
                }
            ) {
                NotificationsScreen()
            }
        }
    }
}

private sealed class ProfileViewState {
    object Menu : ProfileViewState()
    object MyProfile : ProfileViewState()
    object LocalRecords : ProfileViewState()
    object AllRecords : ProfileViewState()
    object Sync : ProfileViewState()
    object Notifications : ProfileViewState()
}

@Composable
private fun ProfileMenu(
    username: String?,
    onLogout: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToLocal: () -> Unit,
    onNavigateToAll: () -> Unit,
    onNavigateToSync: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    var mostrarConfirmacion by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(
                rememberScrollState()
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = username ?: "Usuario",
            style =
                MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        MenuOption(
            icon = Icons.Default.Person,
            title = "Mi Perfil",
            subtitle =
                "Metadatos y configuración de tema",
            onClick = onNavigateToProfile
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        MenuOption(
            icon = Icons.Default.History,
            title = "Registros locales",
            subtitle =
                "Datos almacenados en este dispositivo",
            onClick = onNavigateToLocal
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        MenuOption(
            icon = Icons.AutoMirrored.Filled.List,
            title = "Todos los registros",
            subtitle =
                "Explorador local + nube (API)",
            onClick = onNavigateToAll
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        MenuOption(
            icon = Icons.Default.CloudSync,
            title = "Sincronización",
            subtitle =
                "Subir registros al servidor remoto",
            onClick = onNavigateToSync
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        MenuOption(
            icon = Icons.Default.Notifications,
            title = "Notificaciones",
            subtitle =
                "Programar y gestionar notificaciones",
            onClick = onNavigateToNotifications
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        Button(
            onClick = {
                mostrarConfirmacion = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                    MaterialTheme.colorScheme.error
            )
        ) {
            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.Logout,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.size(8.dp)
            )

            Text("Cerrar sesión")
        }
    }

    if (mostrarConfirmacion) {
        LogoutDialog(
            onConfirm = onLogout,
            onDismiss = {
                mostrarConfirmacion = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordsExplorerScreen(
    title: String,
    allowedSource: RecordsSource,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val app =
        context.applicationContext as DemoDataApp

    val googlePoints by
    app.gpsRepository.googlePoints
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val sensorsPoints by
    app.gpsRepository.sensorsPoints
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val allMedia by
    app.mediaRepository.allMedia
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    val allAudios by
    app.audioRepository.allAudios
        .collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    val tabs = listOf(
        "Todos",
        "GNSS",
        "Fotos",
        "Videos",
        "Audios"
    )

    var sourceFilter by remember {
        mutableStateOf(
            if (allowedSource == RecordsSource.ALL) {
                RecordsSource.ALL
            } else {
                RecordsSource.LOCAL
            }
        )
    }

    var detailItem by remember {
        mutableStateOf<ActivityItem?>(null)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style =
                    MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = onBack
            ) {
                Text("Cerrar")
            }
        }

        if (allowedSource == RecordsSource.ALL) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
            ) {
                SegmentedButton(
                    selected =
                        sourceFilter == RecordsSource.ALL,
                    onClick = {
                        sourceFilter = RecordsSource.ALL
                    },
                    shape =
                        SegmentedButtonDefaults.itemShape(
                            index = 0,
                            count = 3
                        ),
                    icon = {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                ) {
                    Text(
                        text = "Todo",
                        style =
                            MaterialTheme.typography.labelSmall
                    )
                }

                SegmentedButton(
                    selected =
                        sourceFilter == RecordsSource.LOCAL,
                    onClick = {
                        sourceFilter = RecordsSource.LOCAL
                    },
                    shape =
                        SegmentedButtonDefaults.itemShape(
                            index = 1,
                            count = 3
                        ),
                    icon = {
                        Icon(
                            imageVector =
                                Icons.Default.Storage,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                ) {
                    Text(
                        text = "Local",
                        style =
                            MaterialTheme.typography.labelSmall
                    )
                }

                SegmentedButton(
                    selected =
                        sourceFilter == RecordsSource.REMOTE,
                    onClick = {
                        sourceFilter = RecordsSource.REMOTE
                    },
                    shape =
                        SegmentedButtonDefaults.itemShape(
                            index = 2,
                            count = 3
                        ),
                    icon = {
                        Icon(
                            imageVector =
                                Icons.Default.Cloud,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                ) {
                    Text(
                        text = "Nube",
                        style =
                            MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        selectedTab = index
                    },
                    text = {
                        Text(tab)
                    }
                )
            }
        }

        val filteredItems = remember(
            selectedTab,
            sourceFilter,
            googlePoints,
            sensorsPoints,
            allMedia,
            allAudios
        ) {
            val localItems =
                mutableListOf<ActivityItem>().apply {
                    addAll(
                        googlePoints.map {
                            ActivityItem.GpsGoogle(
                                data = it,
                                isRemote = false
                            )
                        }
                    )

                    addAll(
                        sensorsPoints.map {
                            ActivityItem.GpsSensors(
                                data = it,
                                isRemote = false
                            )
                        }
                    )

                    addAll(
                        allMedia.map {
                            ActivityItem.Media(
                                data = it,
                                isRemote = false
                            )
                        }
                    )

                    addAll(
                        allAudios.map {
                            ActivityItem.Audio(
                                data = it,
                                isRemote = false
                            )
                        }
                    )
                }

            val remoteItems =
                if (
                    sourceFilter !=
                    RecordsSource.LOCAL
                ) {
                    listOf(
                        ActivityItem.GpsGoogle(
                            data = GpsGoogleEntity(
                                id = 999L,
                                latitude = -12.0463,
                                longitude = -77.0427,
                                accuracy = 5f,
                                timestamp =
                                    System.currentTimeMillis() -
                                            86_400_000L
                            ),
                            isRemote = true
                        ),
                        ActivityItem.Media(
                            data = MediaEntity(
                                id = 888L,
                                filePath = "",
                                type = MediaType.PHOTO.name,
                                sizeBytes = 1024L,
                                timestamp =
                                    System.currentTimeMillis() -
                                            43_200_000L
                            ),
                            isRemote = true
                        )
                    )
                } else {
                    emptyList()
                }

            val combined = when (sourceFilter) {
                RecordsSource.LOCAL ->
                    localItems

                RecordsSource.REMOTE ->
                    remoteItems

                RecordsSource.ALL ->
                    localItems + remoteItems
            }

            val filtered = when (selectedTab) {
                0 -> combined

                1 -> combined.filter {
                    it is ActivityItem.GpsGoogle ||
                            it is ActivityItem.GpsSensors
                }

                2 -> combined.filter {
                    it is ActivityItem.Media &&
                            it.label == MediaType.PHOTO.name
                }

                3 -> combined.filter {
                    it is ActivityItem.Media &&
                            it.label == MediaType.VIDEO.name
                }

                4 -> combined.filter {
                    it is ActivityItem.Audio
                }

                else -> combined
            }

            filtered.sortedByDescending {
                it.timestamp
            }
        }

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text =
                        "No hay registros para este filtro.",
                    color =
                        MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                items(filteredItems) { item ->
                    ActivityRow(
                        item = item,
                        onClick = {
                            detailItem = item
                        }
                    )
                }
            }
        }
    }

    detailItem?.let { item ->
        ActivityDetailDialog(
            item = item,
            onDismiss = {
                detailItem = null
            }
        )
    }
}

@Composable
private fun NestedScreen(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 4.dp
            ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack
            ) {
                Text("← Volver")
            }

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium
            )
        }

        HorizontalDivider()

        content()
    }
}

@Composable
private fun MenuOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                    MaterialTheme.colorScheme.primary
            )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = subtitle,
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector =
                    Icons.Default.ChevronRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun MyProfileScreen(
    username: String?,
    sessionVm: SessionViewModel,
    onBack: () -> Unit
) {
    val isDarkModePref by
    sessionVm.isDarkMode
        .collectAsStateWithLifecycle()

    val isDark =
        isDarkModePref ?: isSystemInDarkTheme()

    val context = LocalContext.current

    val androidId =
        android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.ANDROID_ID
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(
                rememberScrollState()
            )
    ) {
        Text(
            text = "Mi Perfil",
            style =
                MaterialTheme.typography.headlineSmall
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        ProfileMetadataItem(
            label = "Username",
            value = username ?: "N/A"
        )

        ProfileMetadataItem(
            label = "Rol",
            value = "Administrador / Operador"
        )

        ProfileMetadataItem(
            label = "Directorio Local",
            value = context.filesDir.absolutePath
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment =
                Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Icon(
                    imageVector =
                        Icons.Default.DarkMode,
                    contentDescription = null,
                    tint =
                        MaterialTheme.colorScheme.primary
                )

                Spacer(
                    modifier = Modifier.width(16.dp)
                )

                Column {
                    Text(
                        text = "Modo Noche",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text =
                            if (isDarkModePref == null) {
                                "Siguiendo al sistema"
                            } else if (isDark) {
                                "Activado"
                            } else {
                                "Desactivado"
                            },
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Switch(
                checked = isDark,
                onCheckedChange = {
                    sessionVm.setDarkMode(it)
                }
            )
        }

        HorizontalDivider()

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        ProfileMetadataItem(
            label = "Dispositivo",
            value =
                "${android.os.Build.MANUFACTURER} " +
                        android.os.Build.MODEL
        )

        ProfileMetadataItem(
            label = "Android Version",
            value =
                android.os.Build.VERSION.RELEASE
        )

        ProfileMetadataItem(
            label = "API Level",
            value =
                android.os.Build.VERSION.SDK_INT
                    .toString()
        )

        ProfileMetadataItem(
            label = "Android ID",
            value = androidId ?: "N/A"
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun ProfileMetadataItem(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier.padding(
            vertical = 8.dp
        )
    ) {
        Text(
            text = label,
            style =
                MaterialTheme.typography.labelMedium,
            color =
                MaterialTheme.colorScheme.primary
        )

        Text(
            text = value,
            style =
                MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider(
            modifier = Modifier.padding(
                top = 8.dp
            )
        )
    }
}

sealed class ActivityItem {

    abstract val timestamp: Long
    abstract val label: String
    abstract val icon: ImageVector
    abstract val isRemote: Boolean

    data class GpsGoogle(
        val data: GpsGoogleEntity,
        override val isRemote: Boolean
    ) : ActivityItem() {

        override val timestamp =
            data.timestamp

        override val label =
            "GNSS Google"

        override val icon =
            Icons.Default.LocationOn
    }

    data class GpsSensors(
        val data: GpsSensorsEntity,
        override val isRemote: Boolean
    ) : ActivityItem() {

        override val timestamp =
            data.timestamp

        override val label =
            "GNSS Sensor"

        override val icon =
            Icons.Default.LocationOn
    }

    data class Media(
        val data: MediaEntity,
        override val isRemote: Boolean
    ) : ActivityItem() {

        override val timestamp =
            data.timestamp

        override val label =
            data.type

        override val icon =
            if (
                data.type ==
                MediaType.PHOTO.name
            ) {
                Icons.Default.PhotoCamera
            } else {
                Icons.Default.Videocam
            }
    }

    data class Audio(
        val data: AudioEntity,
        override val isRemote: Boolean
    ) : ActivityItem() {

        override val timestamp =
            data.timestamp

        override val label =
            "Audio"

        override val icon =
            Icons.Default.AudioFile
    }
}

@Composable
private fun ActivityRow(
    item: ActivityItem,
    onClick: () -> Unit
) {
    val dateFormat = remember {
        SimpleDateFormat(
            "dd/MM HH:mm:ss",
            Locale.getDefault()
        )
    }

    val isNoSignal =
        item is ActivityItem.GpsSensors &&
                item.data.latitude == null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = when {
                    isNoSignal ->
                        MaterialTheme.colorScheme.error

                    item.isRemote ->
                        MaterialTheme.colorScheme.tertiary

                    else ->
                        MaterialTheme.colorScheme.primary
                }
            )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        text =
                            if (isNoSignal) {
                                "${item.label} (Sin señal)"
                            } else {
                                item.label
                            },
                        style =
                            MaterialTheme.typography.titleSmall,
                        color =
                            if (isNoSignal) {
                                MaterialTheme.colorScheme.error
                            } else {
                                Color.Unspecified
                            }
                    )

                    if (item.isRemote) {
                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = "Cloud",
                                    style =
                                        MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier =
                                Modifier.height(24.dp)
                        )
                    }
                }

                Text(
                    text = dateFormat.format(
                        Date(item.timestamp)
                    ),
                    style =
                        MaterialTheme.typography.bodySmall
                )
            }

            Icon(
                imageVector =
                    Icons.Default.ChevronRight,
                contentDescription = null
            )
        }
    }
}

@Composable
private fun ActivityDetailDialog(
    item: ActivityItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val dateFormat = remember {
        SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = item.label +
                        if (item.isRemote) {
                            " (Nube)"
                        } else {
                            " (Local)"
                        }
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                )
            ) {
                Text(
                    text =
                        "Fecha: ${
                            dateFormat.format(
                                Date(item.timestamp)
                            )
                        }"
                )

                Text(
                    text =
                        "Origen: ${
                            if (item.isRemote) {
                                "Servidor externo"
                            } else {
                                "Memoria del dispositivo"
                            }
                        }"
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                when (item) {
                    is ActivityItem.GpsGoogle -> {
                        if (item.data.latitude != null) {
                            Text(
                                "Lat: ${item.data.latitude}"
                            )

                            Text(
                                "Lon: ${item.data.longitude}"
                            )

                            Text(
                                "Accuracy: ±${item.data.accuracy}m"
                            )

                            item.data.speed?.let {
                                Text(
                                    "Velocidad: $it m/s"
                                )
                            }
                        } else {
                            Text(
                                text = "Estado: SIN SEÑAL",
                                color =
                                    MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    is ActivityItem.GpsSensors -> {
                        if (item.data.latitude != null) {
                            Text(
                                "Lat: ${item.data.latitude}"
                            )

                            Text(
                                "Lon: ${item.data.longitude}"
                            )

                            item.data.altitude?.let {
                                Text(
                                    "Altitud: ${it}m"
                                )
                            }

                            item.data.satellites?.let {
                                Text(
                                    "Satélites: $it"
                                )
                            }
                        } else {
                            Text(
                                text = "Estado: SIN SEÑAL",
                                color =
                                    MaterialTheme.colorScheme.error
                            )
                        }

                        Text(
                            "Provider: ${item.data.provider}"
                        )
                    }

                    is ActivityItem.Media -> {
                        Text(
                            text =
                                "Tamaño: " +
                                        "${item.data.sizeBytes / 1024} KB"
                        )

                        if (!item.isRemote) {
                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            AsyncImage(
                                model =
                                    File(item.data.filePath),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentScale =
                                    ContentScale.Crop
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Button(
                                onClick = {
                                    openFile(
                                        context = context,
                                        path =
                                            item.data.filePath,
                                        mimeType =
                                            if (
                                                item.data.type ==
                                                MediaType.PHOTO.name
                                            ) {
                                                "image/*"
                                            } else {
                                                "video/*"
                                            }
                                    )
                                }
                            ) {
                                Text(
                                    text =
                                        if (
                                            item.data.type ==
                                            MediaType.PHOTO.name
                                        ) {
                                            "Ver Foto"
                                        } else {
                                            "Reproducir Video"
                                        }
                                )
                            }
                        } else {
                            Text(
                                text =
                                    "Archivo alojado en la nube. " +
                                            "Pendiente integración CDN.",
                                style =
                                    MaterialTheme.typography.bodySmall,
                                color =
                                    MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    is ActivityItem.Audio -> {
                        Text(
                            text =
                                "Duración: " +
                                        "${item.data.durationMs / 1000}s"
                        )

                        Text(
                            text =
                                "Tamaño: " +
                                        "${item.data.sizeBytes / 1024} KB"
                        )

                        if (!item.isRemote) {
                            Button(
                                onClick = {
                                    openFile(
                                        context = context,
                                        path =
                                            item.data.filePath,
                                        mimeType = "audio/*"
                                    )
                                },
                                modifier =
                                    Modifier.padding(top = 16.dp)
                            ) {
                                Text("Reproducir Audio")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cerrar")
            }
        }
    )
}

private fun openFile(
    context: android.content.Context,
    path: String,
    mimeType: String
) {
    try {
        val uri =
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                File(path)
            )

        val intent =
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(
                    uri,
                    mimeType
                )

                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

        context.startActivity(intent)

    } catch (_: Exception) {
    }
}

@Composable
private fun LogoutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "¿Confirmar cierre de sesión?"
            )
        },
        text = {
            Text(
                "Volverás a la pantalla de login. " +
                        "Tus datos locales se conservan."
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = "Sí, cerrar sesión",
                    color =
                        MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}