package com.nammyantra.app.data

import kotlin.math.*

// ── Machine ──────────────────────────────────────────────────────────────────

enum class MachineType(val label: String, val emoji: String) {
    ALL("All", "🌾"),
    TRACTOR("Tractor", "🚜"),
    TILLER("Tiller", "⚙️"),
    SPRAYER("Sprayer", "💧"),
    HARVESTER("Harvester", "🌾")
}

data class Machine(
    val id: String,
    val emoji: String,
    val name: String,
    val type: MachineType,
    val ownerName: String,
    val ownerPhone: String,
    val hourlyRate: Int,
    val dailyRate: Int,
    val distanceKm: Double,
    val isAvailable: Boolean,
    val condition: String,
    val lastServiceDate: String,
    val village: String,
    val lat: Double,
    val lng: Double,
    val userAdded: Boolean = false
) {
    fun distanceTo(userLat: Double?, userLng: Double?): Double {
        if (userLat == null || userLng == null) return distanceKm
        val R = 6371.0
        val dLat = Math.toRadians(lat - userLat)
        val dLng = Math.toRadians(lng - userLng)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(userLat)) * cos(Math.toRadians(lat)) * sin(dLng / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    fun fmtDistance(userLat: Double?, userLng: Double?): String {
        val d = distanceTo(userLat, userLng)
        return if (d < 1.0) "${(d * 1000).toInt()} m away" else "${"%.1f".format(d)} km away"
    }
}

// ── Booking ───────────────────────────────────────────────────────────────────

enum class BookingStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined")
}

data class Booking(
    val id: String,
    val machineId: String,
    val machineName: String,
    val machineEmoji: String,
    val ownerName: String,
    val ownerPhone: String,
    val hours: Int,
    val days: Int,
    val totalCost: Int,
    val status: BookingStatus,
    val timestamp: Long = System.currentTimeMillis()
)

// ── User ──────────────────────────────────────────────────────────────────────

enum class UserRole(val label: String) {
    FARMER("Farmer (Renter)"),
    OWNER("Machine Owner"),
    BOTH("Both")
}

data class User(
    val username: String,
    val name: String,
    val phone: String,
    val village: String,
    val role: UserRole,
    val passwordHash: Int  // simple hashCode — not production-grade, for demo only
)

// ── Sample Data ───────────────────────────────────────────────────────────────

val SAMPLE_MACHINES: List<Machine> = listOf(
    // Tractors
    Machine("m1","🚜","Mahindra 575 DI",MachineType.TRACTOR,"Ramesh Patil","+919876543210",500,3500,1.2,true,"Good","Apr 2026","Hubli Taluk",15.3647,75.1240),
    Machine("m5","🚜","Sonalika 750 DI",MachineType.TRACTOR,"Meera Joshi","+919876500004",450,3000,6.4,true,"Excellent","May 2026","Raichur Block",16.2120,77.3566),
    Machine("m6","🚜","John Deere 5050 D",MachineType.TRACTOR,"Basavaraj Patil","+919845001001",600,4200,2.8,true,"Excellent","May 2026","Kanakapura",15.4600,75.0200),
    Machine("m7","🚜","TAFE 45 DI",MachineType.TRACTOR,"Shivappa Hosamani","+919845001002",420,2900,4.1,false,"Good","Feb 2026","Gadag Village",15.4175,75.6050),
    Machine("m8","🚜","Eicher 380",MachineType.TRACTOR,"Laxmibai Kulkarni","+919845001003",380,2600,7.5,true,"Fair","Dec 2025","Haveri District",14.8000,75.4100),
    Machine("m9","🚜","New Holland 3630",MachineType.TRACTOR,"Chandrappa Nayak","+919845001004",550,3800,3.3,true,"Good","Mar 2026","Koppal Taluk",15.3600,76.1600),
    Machine("m10","🚜","Kubota MU4501",MachineType.TRACTOR,"Prakash Desai","+919845001005",520,3600,5.9,true,"Excellent","May 2026","Bagalkot Taluk",16.1800,75.6900),
    Machine("m11","🚜","VST Shakti 165 DI",MachineType.TRACTOR,"Annapurna Reddy","+919845001006",350,2400,8.2,false,"Fair","Nov 2025","Bellary Rural",15.1400,76.9200),
    Machine("m12","🚜","Mahindra JIVO 245 DI",MachineType.TRACTOR,"Suresh Kamble","+919845001007",310,2100,1.8,true,"Good","Apr 2026","Chitradurga Block",14.2300,76.4000),
    // Tillers
    Machine("m2","⚙️","Kirloskar Power Tiller",MachineType.TILLER,"Savitabai Kulkarni","+919876500001",300,2100,2.5,false,"Fair","Jan 2026","Gadag Village",15.4175,75.6250),
    Machine("m13","⚙️","VST Shakti MT 171",MachineType.TILLER,"Raju Hosamani","+919845002001",280,1900,3.0,true,"Good","Apr 2026","Davanagere Taluk",14.4680,75.9240),
    Machine("m14","⚙️","Kubota A Series Tiller",MachineType.TILLER,"Geetha Patil","+919845002002",320,2200,4.7,true,"Excellent","May 2026","Tumkur Rural",13.3400,77.1000),
    Machine("m15","⚙️","Yanmar YK 750",MachineType.TILLER,"Mallappa Nayak","+919845002003",260,1800,6.1,false,"Fair","Oct 2025","Hassan District",13.0000,76.1000),
    Machine("m16","⚙️","Honda F220 Power Tiller",MachineType.TILLER,"Sumitra Desai","+919845002004",290,2000,2.2,true,"Good","Mar 2026","Mandya Taluk",12.5220,76.8960),
    Machine("m17","⚙️","Mahindra Oja Tiller",MachineType.TILLER,"Hanumantha Reddy","+919845002005",310,2100,5.5,true,"Excellent","May 2026","Mysuru Rural",12.2958,76.6394),
    Machine("m18","⚙️","Krishi Uday 130 DI",MachineType.TILLER,"Lakshmi Gowda","+919845002006",240,1650,9.0,true,"Fair","Jan 2026","Kolar Block",13.1360,78.1290),
    // Sprayers
    Machine("m3","💧","Boom Sprayer 14ft",MachineType.SPRAYER,"Gopal Nayak","+919876500002",200,1400,3.8,true,"Excellent","May 2026","Haveri District",14.7936,75.3985),
    Machine("m19","💧","Indo Farm Mist Blower",MachineType.SPRAYER,"Nagaraj Patil","+919845003001",180,1200,2.1,true,"Good","Apr 2026","Bidar Village",17.9140,77.5200),
    Machine("m20","💧","Aspee Tractor Sprayer",MachineType.SPRAYER,"Kavitha Joshi","+919845003002",220,1500,4.5,false,"Good","Feb 2026","Shivamogga Taluk",13.9299,75.5681),
    Machine("m21","💧","Excel Power Sprayer 400L",MachineType.SPRAYER,"Thimmappa Naik","+919845003003",250,1700,6.8,true,"Excellent","May 2026","Udupi Village",13.3409,74.7421),
    Machine("m22","💧","Mahendra Orchard Sprayer",MachineType.SPRAYER,"Padmavathi Gowda","+919845003004",190,1300,3.5,true,"Good","Mar 2026","Yadgir District",16.7680,77.1380),
    Machine("m23","💧","Captain Knapsack Sprayer",MachineType.SPRAYER,"Irfan Khan","+919845003005",150,1000,1.5,true,"Fair","Dec 2025","Chikkaballapur",13.4355,77.7315),
    Machine("m24","💧","GreenMax Drone Sprayer",MachineType.SPRAYER,"Priya Shankar","+919845003006",800,5500,7.2,true,"Excellent","May 2026","Bengaluru Rural",13.0827,77.5877),
    // Harvesters
    Machine("m4","🌾","Claas Crop Tiger 30",MachineType.HARVESTER,"Vijay Desai","+919876500003",1200,8000,5.1,true,"Good","Mar 2026","Koppal Taluk",15.3530,76.1549),
    Machine("m25","🌾","Swaraj Harvester 8100",MachineType.HARVESTER,"Manjunath Patil","+919845004001",1100,7500,4.4,true,"Good","Apr 2026","Raichur Block",16.2000,77.3500),
    Machine("m26","🌾","Mahindra Arjun Harvester",MachineType.HARVESTER,"Deepa Kulkarni","+919845004002",1300,9000,8.6,false,"Excellent","May 2026","Bellary Rural",15.1500,76.9300),
)
