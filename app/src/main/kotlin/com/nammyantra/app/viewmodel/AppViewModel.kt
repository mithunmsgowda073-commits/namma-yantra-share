package com.nammyantra.app.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nammyantra.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppUiState(
    val currentUser: User? = null,
    val machines: List<Machine> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val userMachines: List<Machine> = emptyList(),
    val userLat: Double? = null,
    val userLng: Double? = null,
    val locationLabel: String = "Locating…",
    val searchQuery: String = "",
    val activeFilter: MachineType = MachineType.ALL,
    val toastMessage: String? = null,
    val isLoading: Boolean = false
) {
    val filteredMachines: List<Machine>
        get() {
            val all = machines
            val q = searchQuery.trim().lowercase()
            return all
                .filter { m ->
                    (activeFilter == MachineType.ALL || m.type == activeFilter) &&
                    (q.isEmpty() || m.name.lowercase().contains(q) ||
                            m.village.lowercase().contains(q) ||
                            m.ownerName.lowercase().contains(q))
                }
                .sortedBy { it.distanceTo(userLat, userLng) }
        }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppRepository(application)
    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        // Observe current user
        viewModelScope.launch {
            repo.currentUsernameFlow.collect { username ->
                if (username != null) {
                    val users = repo.getUsers()
                    val user = users[username]
                    _state.update { it.copy(currentUser = user) }
                    if (user != null) loadUserData()
                } else {
                    _state.update { it.copy(currentUser = null, bookings = emptyList(), userMachines = emptyList()) }
                }
            }
        }
        // Observe bookings
        viewModelScope.launch {
            repo.bookingsFlow.collect { bookings ->
                _state.update { it.copy(bookings = bookings) }
            }
        }
        // Observe user machines
        viewModelScope.launch {
            repo.userMachinesFlow.collect { myMachines ->
                _state.update { s ->
                    val combined = myMachines + SAMPLE_MACHINES
                    s.copy(userMachines = myMachines, machines = combined)
                }
            }
        }
        // Initial machine load
        _state.update { it.copy(machines = SAMPLE_MACHINES) }
    }

    private suspend fun loadUserData() {
        // Data is loaded reactively via flows; nothing extra needed here
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    fun signIn(username: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            val users = repo.getUsers()
            val user = users[username.lowercase().trim()]
            when {
                user == null -> onError("Username not found")
                user.passwordHash != password.hashCode() -> onError("Incorrect password")
                else -> {
                    repo.setCurrentUser(user.username)
                    showToast("👋 Welcome back, ${user.name}!")
                }
            }
        }
    }

    fun signUp(
        name: String, username: String, phone: String,
        village: String, role: UserRole, password: String, confirm: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            when {
                name.isBlank() -> onError("Name required")
                username.isBlank() -> onError("Username required")
                phone.isBlank() -> onError("Phone required")
                password.length < 4 -> onError("Password must be ≥ 4 characters")
                password != confirm -> onError("Passwords don't match")
                else -> {
                    val users = repo.getUsers()
                    if (users.containsKey(username.lowercase().trim())) {
                        onError("Username already taken")
                        return@launch
                    }
                    val user = User(
                        username = username.lowercase().trim(),
                        name = name.trim(),
                        phone = phone.trim(),
                        village = village.trim().ifEmpty { "Karnataka" },
                        role = role,
                        passwordHash = password.hashCode()
                    )
                    repo.saveUser(user)
                    repo.setCurrentUser(user.username)
                    showToast("✅ Welcome, ${user.name}!")
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.setCurrentUser(null)
            repo.clearUserData()
        }
    }

    // ── Location ──────────────────────────────────────────────────────────────

    fun onLocationUpdate(location: Location, placeLabel: String) {
        _state.update {
            it.copy(userLat = location.latitude, userLng = location.longitude, locationLabel = placeLabel)
        }
    }

    fun onLocationDenied() {
        _state.update { it.copy(locationLabel = "Location unavailable") }
    }

    // ── Search & filter ───────────────────────────────────────────────────────

    fun setSearch(q: String) = _state.update { it.copy(searchQuery = q) }
    fun setFilter(f: MachineType) = _state.update { it.copy(activeFilter = f) }

    // ── Booking ───────────────────────────────────────────────────────────────

    fun book(machine: Machine, hours: Int, days: Int) {
        viewModelScope.launch {
            val cost = hours * machine.hourlyRate + days * machine.dailyRate
            val booking = Booking(
                id = "b${System.currentTimeMillis()}",
                machineId = machine.id,
                machineName = machine.name,
                machineEmoji = machine.emoji,
                ownerName = machine.ownerName,
                ownerPhone = machine.ownerPhone,
                hours = hours,
                days = days,
                totalCost = cost,
                status = BookingStatus.PENDING
            )
            repo.addBooking(booking)
            showToast("✅ Request sent to ${machine.ownerName}!")
        }
    }

    // ── Add Machine ───────────────────────────────────────────────────────────

    fun addMachine(
        name: String, type: MachineType, hourlyRate: String,
        dailyRate: String, village: String, condition: String,
        onError: (String) -> Unit
    ) {
        val user = _state.value.currentUser ?: return
        if (name.isBlank()) { onError("Machine name required"); return }
        val hr = hourlyRate.toIntOrNull() ?: run { onError("Invalid hourly rate"); return }
        val dr = dailyRate.toIntOrNull() ?: run { onError("Invalid daily rate"); return }
        viewModelScope.launch {
            val machine = Machine(
                id = "u${System.currentTimeMillis()}",
                emoji = type.emoji,
                name = name.trim(),
                type = type,
                ownerName = user.name,
                ownerPhone = user.phone,
                hourlyRate = hr,
                dailyRate = dr,
                distanceKm = 0.0,
                isAvailable = true,
                condition = condition,
                lastServiceDate = "May 2026",
                village = village.trim().ifEmpty { user.village },
                lat = _state.value.userLat ?: 15.3647,
                lng = _state.value.userLng ?: 75.1240,
                userAdded = true
            )
            repo.addMachine(machine)
            showToast("✅ Machine listed!")
        }
    }

    // ── Toast ─────────────────────────────────────────────────────────────────

    fun showToast(msg: String) {
        _state.update { it.copy(toastMessage = msg) }
    }

    fun clearToast() {
        _state.update { it.copy(toastMessage = null) }
    }
}
