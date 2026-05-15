package com.nammyantra.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "namma_yantra")

class AppRepository(private val context: Context) {

    companion object {
        private val KEY_USERS      = stringPreferencesKey("users")
        private val KEY_CURRENT    = stringPreferencesKey("current_user")
        private val KEY_BOOKINGS   = stringPreferencesKey("bookings")
        private val KEY_MY_MACHINES = stringPreferencesKey("my_machines")
    }

    // ── Users ─────────────────────────────────────────────────────────────────

    private fun usersFromJson(json: String): Map<String, User> {
        if (json.isEmpty()) return emptyMap()
        val obj = JSONObject(json)
        val map = mutableMapOf<String, User>()
        obj.keys().forEach { k ->
            val u = obj.getJSONObject(k)
            map[k] = User(
                username = u.getString("username"),
                name = u.getString("name"),
                phone = u.getString("phone"),
                village = u.getString("village"),
                role = UserRole.valueOf(u.getString("role")),
                passwordHash = u.getInt("passwordHash")
            )
        }
        return map
    }

    private fun usersToJson(users: Map<String, User>): String {
        val obj = JSONObject()
        users.forEach { (k, u) ->
            obj.put(k, JSONObject().apply {
                put("username", u.username)
                put("name", u.name)
                put("phone", u.phone)
                put("village", u.village)
                put("role", u.role.name)
                put("passwordHash", u.passwordHash)
            })
        }
        return obj.toString()
    }

    suspend fun getUsers(): Map<String, User> {
        var result = emptyMap<String, User>()
        context.dataStore.data.map { it[KEY_USERS] ?: "" }.collect {
            result = usersFromJson(it)
            return@collect
        }
        return result
    }

    suspend fun saveUser(user: User) {
        val users = getUsers().toMutableMap()
        users[user.username] = user
        context.dataStore.edit { it[KEY_USERS] = usersToJson(users) }
    }

    val currentUsernameFlow: Flow<String?> = context.dataStore.data.map {
        it[KEY_CURRENT]?.takeIf { s -> s.isNotEmpty() }
    }

    suspend fun setCurrentUser(username: String?) {
        context.dataStore.edit { it[KEY_CURRENT] = username ?: "" }
    }

    // ── Bookings ──────────────────────────────────────────────────────────────

    private fun bookingFromJson(j: JSONObject) = Booking(
        id = j.getString("id"),
        machineId = j.getString("machineId"),
        machineName = j.getString("machineName"),
        machineEmoji = j.getString("machineEmoji"),
        ownerName = j.getString("ownerName"),
        ownerPhone = j.getString("ownerPhone"),
        hours = j.getInt("hours"),
        days = j.getInt("days"),
        totalCost = j.getInt("totalCost"),
        status = BookingStatus.valueOf(j.getString("status")),
        timestamp = j.getLong("timestamp")
    )

    private fun bookingToJson(b: Booking) = JSONObject().apply {
        put("id", b.id)
        put("machineId", b.machineId)
        put("machineName", b.machineName)
        put("machineEmoji", b.machineEmoji)
        put("ownerName", b.ownerName)
        put("ownerPhone", b.ownerPhone)
        put("hours", b.hours)
        put("days", b.days)
        put("totalCost", b.totalCost)
        put("status", b.status.name)
        put("timestamp", b.timestamp)
    }

    val bookingsFlow: Flow<List<Booking>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_BOOKINGS] ?: "[]"
        val arr = JSONArray(json)
        (0 until arr.length()).map { bookingFromJson(arr.getJSONObject(it)) }
    }

    suspend fun addBooking(booking: Booking) {
        context.dataStore.edit { prefs ->
            val existing = JSONArray(prefs[KEY_BOOKINGS] ?: "[]")
            val arr = JSONArray()
            arr.put(bookingToJson(booking))
            for (i in 0 until existing.length()) arr.put(existing.get(i))
            prefs[KEY_BOOKINGS] = arr.toString()
        }
    }

    // ── User-added machines ───────────────────────────────────────────────────

    private fun machineFromJson(j: JSONObject) = Machine(
        id = j.getString("id"),
        emoji = j.getString("emoji"),
        name = j.getString("name"),
        type = MachineType.valueOf(j.getString("type")),
        ownerName = j.getString("ownerName"),
        ownerPhone = j.getString("ownerPhone"),
        hourlyRate = j.getInt("hourlyRate"),
        dailyRate = j.getInt("dailyRate"),
        distanceKm = j.getDouble("distanceKm"),
        isAvailable = j.getBoolean("isAvailable"),
        condition = j.getString("condition"),
        lastServiceDate = j.getString("lastServiceDate"),
        village = j.getString("village"),
        lat = j.getDouble("lat"),
        lng = j.getDouble("lng"),
        userAdded = true
    )

    private fun machineToJson(m: Machine) = JSONObject().apply {
        put("id", m.id)
        put("emoji", m.emoji)
        put("name", m.name)
        put("type", m.type.name)
        put("ownerName", m.ownerName)
        put("ownerPhone", m.ownerPhone)
        put("hourlyRate", m.hourlyRate)
        put("dailyRate", m.dailyRate)
        put("distanceKm", m.distanceKm)
        put("isAvailable", m.isAvailable)
        put("condition", m.condition)
        put("lastServiceDate", m.lastServiceDate)
        put("village", m.village)
        put("lat", m.lat)
        put("lng", m.lng)
    }

    val userMachinesFlow: Flow<List<Machine>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_MY_MACHINES] ?: "[]"
        val arr = JSONArray(json)
        (0 until arr.length()).map { machineFromJson(arr.getJSONObject(it)) }
    }

    suspend fun addMachine(machine: Machine) {
        context.dataStore.edit { prefs ->
            val existing = JSONArray(prefs[KEY_MY_MACHINES] ?: "[]")
            val arr = JSONArray()
            arr.put(machineToJson(machine))
            for (i in 0 until existing.length()) arr.put(existing.get(i))
            prefs[KEY_MY_MACHINES] = arr.toString()
        }
    }

    suspend fun clearUserData() {
        context.dataStore.edit { prefs ->
            prefs[KEY_BOOKINGS] = "[]"
            prefs[KEY_MY_MACHINES] = "[]"
        }
    }
}
