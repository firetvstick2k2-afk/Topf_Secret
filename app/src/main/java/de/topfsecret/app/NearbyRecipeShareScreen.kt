package de.topfsecret.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.topfsecret.app.data.local.RecipeBackup
import de.topfsecret.app.data.local.RecipeDao
import de.topfsecret.app.sharing.NearbyRecipeSharing
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun NearbyRecipeShareScreen(
    context: Context,
    recipeDao: RecipeDao,
    recipeId: Long,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val endpoints = remember { mutableStateMapOf<String, String>() }
    var status by remember { mutableStateOf("Wähle, ob dieses Handy ein Rezept senden oder empfangen soll.") }
    var pendingEndpointId by remember { mutableStateOf<String?>(null) }
    var pendingEndpointName by remember { mutableStateOf("") }
    var authenticationToken by remember { mutableStateOf("") }
    var connectedEndpointId by remember { mutableStateOf<String?>(null) }
    var receivedPackage by remember { mutableStateOf<File?>(null) }
    var busy by remember { mutableStateOf(false) }
    var permissionMode by remember { mutableStateOf("") }
    var advertising by remember { mutableStateOf(false) }
    var discovering by remember { mutableStateOf(false) }

    val sharing = remember(context) {
        NearbyRecipeSharing(context.applicationContext, object : NearbyRecipeSharing.Listener {
            override fun onEndpointFound(endpointId: String, endpointName: String) {
                endpoints[endpointId] = endpointName
                status = "Gerät gefunden: $endpointName"
            }

            override fun onEndpointLost(endpointId: String) {
                endpoints.remove(endpointId)
            }

            override fun onConnectionRequested(endpointId: String, endpointName: String, token: String) {
                pendingEndpointId = endpointId
                pendingEndpointName = endpointName
                authenticationToken = token
            }

            override fun onConnectionResult(endpointId: String, statusCode: Int) {
                if (statusCode == ConnectionsStatusCodes.STATUS_OK) {
                    connectedEndpointId = endpointId
                    pendingEndpointId = null
                    status = "Verbunden. Der Sicherheitscode wurde bestätigt."
                } else {
                    connectedEndpointId = null
                    status = "Verbindung fehlgeschlagen (Code $statusCode). Bitte erneut versuchen."
                }
            }

            override fun onDisconnected(endpointId: String) {
                if (connectedEndpointId == endpointId) connectedEndpointId = null
                status = "Verbindung beendet."
            }

            override fun onBytesReceived(endpointId: String, bytes: ByteArray) {
                if (bytes.isEmpty() || bytes.size > NearbyRecipeSharing.MAX_RECIPE_PACKAGE_BYTES) {
                    status = "Das empfangene Rezeptpaket ist leer oder zu groß und wurde abgewiesen."
                    return
                }
                scope.launch {
                    val file = withContext(Dispatchers.IO) {
                        File(context.cacheDir, "incoming-recipe-${System.currentTimeMillis()}.zip").apply {
                            writeBytes(bytes)
                        }
                    }
                    receivedPackage = file
                    status = "Rezeptpaket empfangen. Prüfe es vor dem Import."
                }
            }

            override fun onTransferProgress(endpointId: String, payloadId: Long, bytesTransferred: Long, totalBytes: Long, transferStatus: Int) {
                if (totalBytes > 0) {
                    status = "Übertragung: ${(bytesTransferred * 100 / totalBytes).toInt()} %"
                }
            }

            override fun onFailure(message: String) {
                status = message
            }
        })
    }

    DisposableEffect(sharing) {
        onDispose { sharing.stopAll() }
    }

    fun requiredPermissions(): Array<String> = when {
        Build.VERSION.SDK_INT >= 33 -> arrayOf(
            Manifest.permission.NEARBY_WIFI_DEVICES,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        )
        Build.VERSION.SDK_INT >= 31 -> arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        )
        Build.VERSION.SDK_INT >= 29 -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        else -> arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    fun startRequestedMode() {
        when (permissionMode) {
            "send" -> {
                sharing.startVisibility(Build.MODEL.ifBlank { "Topf Secret" })
                advertising = true
                status = "Dieses Handy ist sichtbar. Warte auf eine Verbindungsanfrage …"
            }
            "receive" -> {
                sharing.findNearbyDevices()
                discovering = true
                status = "Suche nach Topf-Secret-Geräten in der Nähe …"
            }
        }
        permissionMode = ""
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) {
            startRequestedMode()
        } else {
            permissionMode = ""
            status = "Die benötigten Berechtigungen wurden nicht vollständig erteilt. Nearby kann so nicht starten."
        }
    }

    fun begin(mode: String) {
        permissionMode = mode
        val missing = requiredPermissions().filter {
            context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        if (missing.isEmpty()) startRequestedMode() else permissionLauncher.launch(missing)
    }

    fun stopSession() {
        sharing.stopAll()
        advertising = false
        discovering = false
        connectedEndpointId = null
        pendingEndpointId = null
        endpoints.clear()
        status = "Nearby-Sitzung beendet."
    }

    fun sendRecipe() {
        val endpointId = connectedEndpointId ?: return
        scope.launch {
            busy = true
            status = "Das ausgewählte Rezept wird vorbereitet …"
            val file = File(context.cacheDir, "outgoing-recipe-${System.currentTimeMillis()}.zip")
            try {
                withContext(Dispatchers.IO) {
                    RecipeBackup.exportRecipe(context, Uri.fromFile(file), recipeDao, recipeId)
                }
                val bytes = withContext(Dispatchers.IO) { file.readBytes() }
                require(bytes.isNotEmpty()) { "Das Rezeptpaket ist leer." }
                require(bytes.size <= NearbyRecipeSharing.MAX_RECIPE_PACKAGE_BYTES) {
                    "Das Rezeptpaket ist größer als 20 MB. Bitte verkleinere das Rezeptbild."
                }
                sharing.sendRecipePackage(endpointId, bytes)
                status = "Rezept wird an das verbundene Gerät gesendet …"
            } catch (error: Exception) {
                status = "Senden fehlgeschlagen: ${error.localizedMessage ?: "Unbekannter Fehler"}"
            } finally {
                file.delete()
                busy = false
            }
        }
    }

    fun importReceivedRecipe() {
        val file = receivedPackage ?: return
        scope.launch {
            busy = true
            status = "Rezept wird geprüft und übernommen …"
            try {
                val count = withContext(Dispatchers.IO) {
                    RecipeBackup.import(context, Uri.fromFile(file), recipeDao)
                }
                status = if (count > 0) {
                    "Fertig! Das Rezept wurde übernommen."
                } else {
                    "Das Rezept war bereits vorhanden. Es wurde nichts überschrieben."
                }
                file.delete()
                receivedPackage = null
            } catch (error: Exception) {
                status = "Import abgelehnt: ${error.localizedMessage ?: "Ungültiges Rezeptpaket"}"
            } finally {
                busy = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.Top
    ) {
        TextButton(onClick = onBack) { Text("← Zurück zum Rezept") }
        Text("REZEPT TEILEN", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        Text("Direkt von Handy zu Handy", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Es wird nur das gerade geöffnete Rezept übertragen – einschließlich Rezeptart, Zutaten, Zubereitung, gegebenenfalls Nährwertdaten und vorhandenem Rezeptbild. Kein Cloudkonto und kein kompletter Kochbuch-Export.")
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                Text("Rezept senden", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("Auf diesem Handy sichtbar werden. Das andere Gerät kann anschließend eine Verbindung anfragen.")
                Spacer(Modifier.height(10.dp))
                Button(onClick = { begin("send") }, enabled = !busy && !advertising, modifier = Modifier.fillMaxWidth()) {
                    Text("Dieses Handy sichtbar machen")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                Text("Rezept empfangen", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("Nach einem anderen Topf-Secret-Handy in der Nähe suchen.")
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { begin("receive") }, enabled = !busy && !discovering, modifier = Modifier.fillMaxWidth()) {
                    Text("Geräte in der Nähe suchen")
                }
                endpoints.forEach { (endpointId, name) ->
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            sharing.requestConnection(Build.MODEL.ifBlank { "Topf Secret" }, endpointId)
                            status = "Verbindungsanfrage an $name gesendet …"
                        },
                        enabled = connectedEndpointId == null && pendingEndpointId == null && !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Mit $name verbinden") }
                }
            }
        }
        if (connectedEndpointId != null) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = { sendRecipe() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Dieses Rezept jetzt senden")
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(14.dp)) {
                Text("Status", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(status)
                if (advertising || discovering || connectedEndpointId != null) {
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { stopSession() }) { Text("Nearby beenden") }
                }
            }
        }
        if (busy) {
            Spacer(Modifier.height(10.dp))
            Text("Bitte warten …")
        }
    }

    if (pendingEndpointId != null) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Verbindung bestätigen") },
            text = {
                Column {
                    Text("$pendingEndpointName möchte eine Verbindung herstellen.")
                    Spacer(Modifier.height(10.dp))
                    Text("Vergleicht auf beiden Handys diesen Sicherheitscode:")
                    Spacer(Modifier.height(6.dp))
                    Text(authenticationToken, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text("Nur fortfahren, wenn der Code auf beiden Geräten identisch ist und ihr euch gegenseitig erkennt.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingEndpointId?.let { sharing.acceptConnection(it) }
                    status = "Verbindung wird aufgebaut …"
                }) { Text("Code stimmt – verbinden") }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingEndpointId?.let { sharing.rejectConnection(it) }
                    pendingEndpointId = null
                    status = "Verbindungsanfrage abgelehnt."
                }) { Text("Ablehnen") }
            }
        )
    } else if (receivedPackage != null) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Rezept empfangen") },
            text = { Text("Das Rezeptpaket wurde empfangen. Es wird vor dem Import auf Format, Dateipfade und Größe geprüft. Bestehende Rezepte werden nicht überschrieben.") },
            confirmButton = {
                TextButton(onClick = { importReceivedRecipe() }, enabled = !busy) { Text("Prüfen und übernehmen") }
            },
            dismissButton = {
                TextButton(onClick = {
                    receivedPackage?.delete()
                    receivedPackage = null
                    status = "Empfangenes Rezept verworfen."
                }) { Text("Verwerfen") }
            }
        )
    }
}
