package de.topfsecret.app.sharing

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes

/**
 * Nearby device transport for Topf Secret recipe sharing.
 *
 * The UI must request the platform permissions before starting advertising or discovery.
 * Incoming connections are deliberately NOT accepted automatically: the UI must show the
 * endpoint name and authentication token and call acceptConnection only after user approval.
 * This class transports opaque recipe-package bytes; validation and database import belong
 * to the recipe-sharing layer, not to the transport.
 */
class NearbyRecipeSharing(
    context: Context,
    private val listener: Listener
) {
    interface Listener {
        fun onEndpointFound(endpointId: String, endpointName: String)
        fun onEndpointLost(endpointId: String)
        fun onConnectionRequested(endpointId: String, endpointName: String, authenticationToken: String)
        fun onConnectionResult(endpointId: String, statusCode: Int)
        fun onDisconnected(endpointId: String)
        fun onBytesReceived(endpointId: String, bytes: ByteArray)
        fun onTransferProgress(endpointId: String, payloadId: Long, bytesTransferred: Long, totalBytes: Long, status: Int)
        fun onFailure(message: String)
    }

    private val client: ConnectionsClient = Nearby.getConnectionsClient(context.applicationContext)
    private val serviceId = context.packageName + ".recipe-share"
    private val strategy = Strategy.P2P_POINT_TO_POINT
    private val pendingPayloads = mutableMapOf<Long, ByteArray>()

    private val lifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            listener.onConnectionRequested(endpointId, info.endpointName, info.authenticationToken)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            listener.onConnectionResult(endpointId, result.status.statusCode)
        }

        override fun onDisconnected(endpointId: String) {
            listener.onDisconnected(endpointId)
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                payload.asBytes()?.let { listener.onBytesReceived(endpointId, it) }
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            listener.onTransferProgress(
                endpointId,
                update.payloadId,
                update.bytesTransferred,
                update.totalBytes,
                update.status
            )
            if (update.status == PayloadTransferUpdate.Status.SUCCESS) {
                pendingPayloads.remove(update.payloadId)
            } else if (update.status == PayloadTransferUpdate.Status.FAILURE) {
                pendingPayloads.remove(update.payloadId)
            }
        }
    }

    fun startVisibility(deviceName: String) {
        client.startAdvertising(
            deviceName.take(32),
            serviceId,
            lifecycleCallback,
            AdvertisingOptions.Builder().setStrategy(strategy).build()
        ).addOnFailureListener { listener.onFailure(it.localizedMessage ?: "Sichtbarkeit konnte nicht gestartet werden.") }
    }

    fun findNearbyDevices() {
        client.startDiscovery(
            serviceId,
            object : com.google.android.gms.nearby.connection.EndpointDiscoveryCallback() {
                override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
                    listener.onEndpointFound(endpointId, info.endpointName)
                }

                override fun onEndpointLost(endpointId: String) {
                    listener.onEndpointLost(endpointId)
                }
            },
            DiscoveryOptions.Builder().setStrategy(strategy).build()
        ).addOnFailureListener { listener.onFailure(it.localizedMessage ?: "Gerätesuche konnte nicht gestartet werden.") }
    }

    fun requestConnection(deviceName: String, endpointId: String) {
        client.requestConnection(deviceName.take(32), endpointId, lifecycleCallback)
            .addOnFailureListener { listener.onFailure(it.localizedMessage ?: "Verbindungsanfrage fehlgeschlagen.") }
    }

    fun acceptConnection(endpointId: String) {
        client.acceptConnection(endpointId, payloadCallback)
            .addOnFailureListener { listener.onFailure(it.localizedMessage ?: "Verbindung konnte nicht angenommen werden.") }
    }

    fun rejectConnection(endpointId: String) {
        client.rejectConnection(endpointId)
            .addOnFailureListener { listener.onFailure(it.localizedMessage ?: "Anfrage konnte nicht abgelehnt werden.") }
    }

    fun sendRecipePackage(endpointId: String, packageBytes: ByteArray) {
        require(packageBytes.isNotEmpty()) { "Das Rezeptpaket ist leer." }
        require(packageBytes.size <= MAX_RECIPE_PACKAGE_BYTES) { "Das Rezeptpaket ist größer als 20 MB." }
        val payload = Payload.fromBytes(packageBytes)
        pendingPayloads[payload.id] = packageBytes
        client.sendPayload(endpointId, payload)
            .addOnFailureListener {
                pendingPayloads.remove(payload.id)
                listener.onFailure(it.localizedMessage ?: "Rezept konnte nicht übertragen werden.")
            }
    }

    fun stopAll() {
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
        pendingPayloads.clear()
    }

    companion object {
        const val MAX_RECIPE_PACKAGE_BYTES = 20 * 1024 * 1024
    }
}
