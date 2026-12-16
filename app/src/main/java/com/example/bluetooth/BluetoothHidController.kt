package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.model.BluetoothConnectionState
import com.example.model.BluetoothDeviceUi
import com.example.model.BluetoothDiscoverabilityUi
import com.example.model.RemoteAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.Executors

class BluetoothHidController(
    private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val hidMutex = Mutex()
    private val callbackExecutor = Executors.newSingleThreadExecutor()

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter? = bluetoothManager?.adapter

    private var hidProxy: BluetoothHidDevice? = null
    private var activeDevice: BluetoothDevice? = null
    private var appRegistered = false
    private var isReceiverRegistered = false
    private var reconnectAddress: String? = null
    private var pendingBondConnectAddress: String? = null
    private var discoverableTimerJob: Job? = null

    private val _connectionState = MutableStateFlow<BluetoothConnectionState>(
        BluetoothConnectionState.InitializingHid
    )
    val connectionState: StateFlow<BluetoothConnectionState> = _connectionState.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<BluetoothDeviceUi>>(emptyList())
    val pairedDevices: StateFlow<List<BluetoothDeviceUi>> = _pairedDevices.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<BluetoothDeviceUi>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothDeviceUi>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _discoverability = MutableStateFlow(BluetoothDiscoverabilityUi())
    val discoverability: StateFlow<BluetoothDiscoverabilityUi> = _discoverability.asStateFlow()

    private val discoveredByAddress = LinkedHashMap<String, BluetoothDevice>()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    if (state == BluetoothAdapter.STATE_ON) {
                        refreshAndRegisterHid()
                    } else if (state == BluetoothAdapter.STATE_OFF || state == BluetoothAdapter.STATE_TURNING_OFF) {
                        activeDevice = null
                        appRegistered = false
                        pendingBondConnectAddress = null
                        _isScanning.value = false
                        stopDiscoverableCountdown()
                        _discoverability.value = _discoverability.value.copy(
                            isDiscoverable = false,
                            secondsRemaining = 0,
                            isHidRegistered = false,
                        )
                        _connectionState.value = BluetoothConnectionState.BluetoothDisabled
                    }
                }

                BluetoothAdapter.ACTION_SCAN_MODE_CHANGED -> {
                    val scanMode = intent.getIntExtra(
                        BluetoothAdapter.EXTRA_SCAN_MODE,
                        BluetoothAdapter.SCAN_MODE_NONE,
                    )
                    updateScanMode(scanMode)
                }

                BluetoothDevice.ACTION_FOUND -> {
                    val found = extractDevice(intent)
                    if (found != null) {
                        discoveredByAddress[found.address] = found
                        publishDiscovered()
                    }
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _isScanning.value = false
                }

                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    val device = extractDevice(intent)
                    val bondState = intent.getIntExtra(
                        BluetoothDevice.EXTRA_BOND_STATE,
                        BluetoothDevice.BOND_NONE,
                    )
                    refreshPairedDevices()
                    publishDiscovered()

                    if (device != null && bondState == BluetoothDevice.BOND_BONDED) {
                        val shouldConnect = device.address == pendingBondConnectAddress ||
                            (_discoverability.value.isDiscoverable && activeDevice == null)
                        if (shouldConnect) {
                            pendingBondConnectAddress = null
                            scope.launch {
                                delay(450L)
                                if (activeDevice == null) {
                                    connectToBondedDevice(device)
                                }
                            }
                        }
                    } else if (device != null && bondState == BluetoothDevice.BOND_NONE) {
                        if (device.address == pendingBondConnectAddress) {
                            pendingBondConnectAddress = null
                            if (activeDevice == null) {
                                _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                            }
                        }
                    }
                }
            }
        }
    }

    private fun extractDevice(intent: Intent): BluetoothDevice? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }

    fun requiredBluetoothPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }

    fun hasBluetoothPermissions(): Boolean =
        requiredBluetoothPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }

    fun initialize(autoConnectAddress: String? = null) {
        reconnectAddress = autoConnectAddress
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothAdapter.ACTION_SCAN_MODE_CHANGED)
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(receiver, filter)
            }
            isReceiverRegistered = true
        }
        refreshAndRegisterHid()
    }

    @SuppressLint("MissingPermission")
    fun refreshDiscoverabilityStatus() {
        val btAdapter = adapter ?: return
        if (!hasBluetoothPermissions()) return
        try {
            val localName = btAdapter.name?.takeIf { it.isNotBlank() } ?: "Android Phone"
            _discoverability.value = _discoverability.value.copy(
                localDeviceName = localName,
                isHidRegistered = appRegistered,
            )
            updateScanMode(btAdapter.scanMode)
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    private fun updateScanMode(scanMode: Int) {
        val discoverable = scanMode == BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE
        if (discoverable) {
            if (!_discoverability.value.isDiscoverable) {
                startDiscoverableCountdown(120)
            }
        } else {
            stopDiscoverableCountdown()
            _discoverability.value = _discoverability.value.copy(
                isDiscoverable = false,
                secondsRemaining = 0,
            )
        }
    }

    private fun startDiscoverableCountdown(durationSeconds: Int) {
        discoverableTimerJob?.cancel()
        _discoverability.value = _discoverability.value.copy(
            isDiscoverable = true,
            secondsRemaining = durationSeconds,
        )
        discoverableTimerJob = scope.launch {
            var remaining = durationSeconds
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                _discoverability.value = _discoverability.value.copy(
                    isDiscoverable = remaining > 0,
                    secondsRemaining = remaining,
                )
            }
        }
    }

    private fun stopDiscoverableCountdown() {
        discoverableTimerJob?.cancel()
        discoverableTimerJob = null
    }

    fun onDiscoverableGranted(durationSeconds: Int = 120) {
        if (durationSeconds > 0) {
            refreshAndRegisterHid()
            startDiscoverableCountdown(durationSeconds)
        }
        refreshDiscoverabilityStatus()
    }

    @SuppressLint("MissingPermission")
    fun refreshAndRegisterHid() {
        val btAdapter = adapter
        if (btAdapter == null) {
            _connectionState.value = BluetoothConnectionState.Unsupported
            return
        }
        if (!hasBluetoothPermissions()) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
            return
        }
        if (!btAdapter.isEnabled) {
            _connectionState.value = BluetoothConnectionState.BluetoothDisabled
            return
        }

        refreshPairedDevices()
        refreshDiscoverabilityStatus()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            _connectionState.value = BluetoothConnectionState.Error(
                "Bluetooth HID device profile requires Android 9 or higher."
            )
            return
        }

        if (hidProxy != null && appRegistered) {
            val current = activeDevice
            _connectionState.value = if (current != null) {
                BluetoothConnectionState.Connected(readDeviceName(current), current.address)
            } else {
                BluetoothConnectionState.ReadyDisconnected
            }
            return
        }

        _connectionState.value = BluetoothConnectionState.InitializingHid
        bindHidProfile(btAdapter)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun bindHidProfile(btAdapter: BluetoothAdapter) {
        try {
            val existing = hidProxy
            if (existing != null) {
                registerHidApplication(existing)
                return
            }
            btAdapter.getProfileProxy(
                context,
                object : BluetoothProfile.ServiceListener {
                    override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
                        if (profile == BluetoothProfile.HID_DEVICE && proxy is BluetoothHidDevice) {
                            hidProxy = proxy
                            registerHidApplication(proxy)
                        }
                    }

                    override fun onServiceDisconnected(profile: Int) {
                        if (profile == BluetoothProfile.HID_DEVICE) {
                            hidProxy = null
                            appRegistered = false
                            activeDevice = null
                            _discoverability.value = _discoverability.value.copy(isHidRegistered = false)
                            _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                        }
                    }
                },
                BluetoothProfile.HID_DEVICE,
            )
        } catch (_: SecurityException) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun registerHidApplication(hid: BluetoothHidDevice) {
        if (!hasBluetoothPermissions()) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
            return
        }
        try {
            val sdp = BluetoothHidDeviceAppSdpSettings(
                "Ember Firestick Remote",
                "4K Stick Bluetooth HID Remote",
                "Ember",
                BluetoothHidDevice.SUBCLASS1_KEYBOARD,
                HidDescriptor.DESCRIPTOR,
            )
            val callback = object : BluetoothHidDevice.Callback() {
                override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                    appRegistered = registered
                    _discoverability.value = _discoverability.value.copy(isHidRegistered = registered)
                    if (!registered) {
                        activeDevice = null
                        _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                        return
                    }
                    val existingConnected = pluggedDevice?.takeIf {
                        try {
                            hid.getConnectionState(it) == BluetoothProfile.STATE_CONNECTED
                        } catch (_: SecurityException) {
                            false
                        }
                    } ?: try {
                        hid.connectedDevices.firstOrNull()
                    } catch (_: SecurityException) {
                        null
                    }

                    if (existingConnected != null) {
                        activeDevice = existingConnected
                        _connectionState.value = BluetoothConnectionState.Connected(
                            readDeviceName(existingConnected),
                            existingConnected.address,
                        )
                        refreshPairedDevices()
                        return
                    }

                    _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                    val targetAddr = reconnectAddress
                    if (!targetAddr.isNullOrBlank()) {
                        reconnectAddress = null
                        connectToAddress(targetAddr)
                    }
                }

                override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
                    when (state) {
                        BluetoothProfile.STATE_CONNECTED -> {
                            activeDevice = device
                            pendingBondConnectAddress = null
                            if (device != null) {
                                _connectionState.value = BluetoothConnectionState.Connected(
                                    readDeviceName(device),
                                    device.address,
                                )
                            }
                            refreshPairedDevices()
                            publishDiscovered()
                        }

                        BluetoothProfile.STATE_CONNECTING -> {
                            if (device != null) {
                                _connectionState.value = BluetoothConnectionState.Connecting(
                                    readDeviceName(device),
                                    device.address,
                                )
                            }
                        }

                        BluetoothProfile.STATE_DISCONNECTED -> {
                            if (activeDevice?.address == device?.address) {
                                activeDevice = null
                            }
                            _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                            refreshPairedDevices()
                            publishDiscovered()
                        }
                    }
                }

                override fun onGetReport(
                    device: BluetoothDevice?,
                    type: Byte,
                    id: Byte,
                    bufferSize: Int,
                ) {
                    if (device == null || !hasBluetoothPermissions()) return
                    try {
                        if (type == BluetoothHidDevice.REPORT_TYPE_INPUT) {
                            when (id.toInt()) {
                                HidDescriptor.REPORT_ID_KEYBOARD -> {
                                    hid.replyReport(device, type, id, HidDescriptor.KEYBOARD_RELEASE_REPORT)
                                }

                                HidDescriptor.REPORT_ID_CONSUMER -> {
                                    hid.replyReport(device, type, id, HidDescriptor.CONSUMER_RELEASE_REPORT)
                                }

                                else -> {
                                    hid.reportError(device, BluetoothHidDevice.ERROR_RSP_INVALID_RPT_ID)
                                }
                            }
                        } else {
                            hid.reportError(device, BluetoothHidDevice.ERROR_RSP_UNSUPPORTED_REQ)
                        }
                    } catch (_: SecurityException) {
                        // Ignored
                    }
                }

                override fun onSetReport(
                    device: BluetoothDevice?,
                    type: Byte,
                    id: Byte,
                    data: ByteArray?,
                ) {
                    if (device == null || !hasBluetoothPermissions()) return
                    try {
                        hid.reportError(device, BluetoothHidDevice.ERROR_RSP_SUCCESS)
                    } catch (_: SecurityException) {
                        // Ignored
                    }
                }

                override fun onSetProtocol(device: BluetoothDevice?, protocol: Byte) {
                    // Accepted by HID device profile
                }

                override fun onVirtualCableUnplug(device: BluetoothDevice?) {
                    if (activeDevice?.address == device?.address) {
                        activeDevice = null
                    }
                    _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                    refreshPairedDevices()
                    publishDiscovered()
                }
            }
            if (!hid.registerApp(sdp, null, null, callbackExecutor, callback)) {
                _connectionState.value = BluetoothConnectionState.Error(
                    "Unable to register Bluetooth HID profile."
                )
            }
        } catch (_: SecurityException) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        val btAdapter = adapter ?: return
        if (!hasBluetoothPermissions()) return
        try {
            val activeAddr = activeDevice?.address
            _pairedDevices.value = btAdapter.bondedDevices.orEmpty().map { dev ->
                val label = readDeviceName(dev)
                BluetoothDeviceUi(
                    name = label,
                    address = dev.address,
                    isBonded = true,
                    isLikelyFireTv = looksLikeStreamingStick(label),
                    isConnected = dev.address == activeAddr,
                )
            }.sortedWith(
                compareByDescending<BluetoothDeviceUi> { it.isConnected }
                    .thenByDescending { it.isLikelyFireTv }
                    .thenBy { it.name.lowercase() }
            )
        } catch (_: SecurityException) {
            _pairedDevices.value = emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery() {
        val btAdapter = adapter ?: return
        if (!hasBluetoothPermissions() || !btAdapter.isEnabled) return
        try {
            discoveredByAddress.clear()
            _discoveredDevices.value = emptyList()
            if (btAdapter.isDiscovering) {
                btAdapter.cancelDiscovery()
            }
            _isScanning.value = btAdapter.startDiscovery()
        } catch (_: SecurityException) {
            _isScanning.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun stopDiscovery() {
        val btAdapter = adapter ?: return
        if (!hasBluetoothPermissions()) return
        try {
            if (btAdapter.isDiscovering) {
                btAdapter.cancelDiscovery()
            }
        } catch (_: SecurityException) {
            // Ignored
        } finally {
            _isScanning.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToAddress(address: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val btAdapter = adapter ?: return
        if (hidProxy == null || !appRegistered) {
            reconnectAddress = address
            refreshAndRegisterHid()
            return
        }
        if (!hasBluetoothPermissions()) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
            return
        }
        stopDiscovery()
        try {
            val remote = btAdapter.getRemoteDevice(address)
            if (remote.bondState != BluetoothDevice.BOND_BONDED) {
                pendingBondConnectAddress = remote.address
                _connectionState.value = BluetoothConnectionState.Connecting(
                    readDeviceName(remote),
                    remote.address,
                )
                val bondedStarted = remote.createBond()
                if (!bondedStarted) {
                    pendingBondConnectAddress = null
                    _connectionState.value = BluetoothConnectionState.ReadyDisconnected
                }
                return
            }
            connectToBondedDevice(remote)
        } catch (_: SecurityException) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
        } catch (_: IllegalArgumentException) {
            _connectionState.value = BluetoothConnectionState.Error("Invalid Bluetooth address.")
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private fun connectToBondedDevice(remote: BluetoothDevice) {
        val hid = hidProxy ?: return
        if (!hasBluetoothPermissions()) return
        try {
            _connectionState.value = BluetoothConnectionState.Connecting(
                readDeviceName(remote),
                remote.address,
            )
            if (!hid.connect(remote)) {
                _connectionState.value = BluetoothConnectionState.ReadyDisconnected
            }
        } catch (_: SecurityException) {
            _connectionState.value = BluetoothConnectionState.PermissionsRequired
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val hid = hidProxy ?: return
        val target = activeDevice ?: return
        if (!hasBluetoothPermissions()) return
        try {
            hid.disconnect(target)
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    fun sendRemoteAction(action: RemoteAction): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val device = activeDevice ?: return false
        val hid = hidProxy ?: return false
        if (!hasBluetoothPermissions()) return false

        val payload = HidDescriptor.mapAction(action)
        scope.launch {
            hidMutex.withLock {
                transmitPayload(hid, device, payload)
            }
        }
        return true
    }

    fun sendBackspace(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val device = activeDevice ?: return false
        val hid = hidProxy ?: return false
        if (!hasBluetoothPermissions()) return false

        scope.launch {
            hidMutex.withLock {
                transmitKeyboardKey(hid, device, HidDescriptor.MOD_NONE, HidDescriptor.KEY_BACKSPACE, 32L, 18L)
            }
        }
        return true
    }

    fun sendText(text: String, pressEnterAfter: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val device = activeDevice ?: return false
        val hid = hidProxy ?: return false
        if (!hasBluetoothPermissions() || text.isEmpty()) return false

        scope.launch {
            hidMutex.withLock {
                for (ch in text) {
                    val mapped = HidDescriptor.mapCharToHid(ch) ?: continue
                    transmitKeyboardKey(hid, device, mapped.first, mapped.second, 14L, 16L)
                }
                if (pressEnterAfter) {
                    delay(40L)
                    transmitKeyboardKey(hid, device, HidDescriptor.MOD_NONE, HidDescriptor.KEY_ENTER, 30L, 20L)
                }
            }
        }
        return true
    }

    fun sendSearchAndText(query: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val device = activeDevice ?: return false
        val hid = hidProxy ?: return false
        if (!hasBluetoothPermissions() || query.isBlank()) return false

        scope.launch {
            hidMutex.withLock {
                transmitPayload(hid, device, HidDescriptor.HidPayload.Consumer(HidDescriptor.CONSUMER_AC_SEARCH))
                delay(420L)
                for (ch in query.trim()) {
                    val mapped = HidDescriptor.mapCharToHid(ch) ?: continue
                    transmitKeyboardKey(hid, device, mapped.first, mapped.second, 14L, 16L)
                }
                delay(50L)
                transmitKeyboardKey(hid, device, HidDescriptor.MOD_NONE, HidDescriptor.KEY_ENTER, 30L, 20L)
            }
        }
        return true
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private suspend fun transmitPayload(
        hid: BluetoothHidDevice,
        device: BluetoothDevice,
        payload: HidDescriptor.HidPayload,
    ) {
        when (payload) {
            is HidDescriptor.HidPayload.Keyboard -> {
                transmitKeyboardKey(hid, device, payload.modifier, payload.keyCode, 32L, 18L)
            }

            is HidDescriptor.HidPayload.Consumer -> {
                try {
                    hid.sendReport(
                        device,
                        HidDescriptor.REPORT_ID_CONSUMER,
                        HidDescriptor.consumerReport(payload.usageCode),
                    )
                    delay(35L)
                    hid.sendReport(
                        device,
                        HidDescriptor.REPORT_ID_CONSUMER,
                        HidDescriptor.CONSUMER_RELEASE_REPORT,
                    )
                    delay(18L)
                } catch (_: SecurityException) {
                    // Ignored
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    @SuppressLint("MissingPermission")
    private suspend fun transmitKeyboardKey(
        hid: BluetoothHidDevice,
        device: BluetoothDevice,
        modifier: Byte,
        keyCode: Byte,
        holdMs: Long,
        gapMs: Long,
    ) {
        try {
            hid.sendReport(
                device,
                HidDescriptor.REPORT_ID_KEYBOARD,
                HidDescriptor.keyboardReport(modifier, keyCode),
            )
            delay(holdMs)
            hid.sendReport(
                device,
                HidDescriptor.REPORT_ID_KEYBOARD,
                HidDescriptor.KEYBOARD_RELEASE_REPORT,
            )
            delay(gapMs)
        } catch (_: SecurityException) {
            // Ignored
        }
    }

    @SuppressLint("MissingPermission")
    private fun publishDiscovered() {
        val activeAddr = activeDevice?.address
        val bondedSet = try {
            adapter?.bondedDevices.orEmpty().map { it.address }.toSet()
        } catch (_: SecurityException) {
            emptySet()
        }
        _discoveredDevices.value = discoveredByAddress.values
            .filter { it.address !in bondedSet }
            .map { dev ->
                val label = readDeviceName(dev)
                BluetoothDeviceUi(
                    name = label,
                    address = dev.address,
                    isBonded = false,
                    isLikelyFireTv = looksLikeStreamingStick(label),
                    isConnected = dev.address == activeAddr,
                )
            }
            .sortedWith(
                compareByDescending<BluetoothDeviceUi> { it.isLikelyFireTv }
                    .thenBy { it.name.lowercase() }
            )
    }

    @SuppressLint("MissingPermission")
    private fun readDeviceName(device: BluetoothDevice): String {
        val raw = try {
            device.name
        } catch (_: SecurityException) {
            null
        }
        return raw?.takeIf { it.isNotBlank() } ?: "Bluetooth Device (${device.address.takeLast(5)})"
    }

    private fun looksLikeStreamingStick(name: String): Boolean {
        val lower = name.lowercase()
        return lower.contains("fire") ||
            lower.contains("aft") ||
            lower.contains("amazon") ||
            lower.contains("stick") ||
            lower.contains("tv")
    }

    @SuppressLint("MissingPermission")
    fun release() {
        stopDiscovery()
        stopDiscoverableCountdown()
        if (isReceiverRegistered) {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Already unregistered
            }
            isReceiverRegistered = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val hid = hidProxy
                if (hid != null && appRegistered && hasBluetoothPermissions()) {
                    hid.unregisterApp()
                }
                if (hid != null) {
                    adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hid)
                }
            } catch (_: SecurityException) {
                // Ignored
            }
        }
        hidProxy = null
        appRegistered = false
        activeDevice = null
        scope.cancel()
        callbackExecutor.shutdownNow()
    }
}
