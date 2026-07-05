package com.herbalkitchen.cabinets.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.herbalkitchen.cabinets.R
import com.herbalkitchen.cabinets.model.Herb
import com.herbalkitchen.cabinets.model.NetworkArticle
import com.herbalkitchen.cabinets.model.Recipe
import com.herbalkitchen.cabinets.model.ScanHistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class HerbalViewModel : ViewModel() {
    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _verificationCode = MutableStateFlow("")
    val verificationCode: StateFlow<String> = _verificationCode.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private val _simulatedOtp = MutableStateFlow<String?>(null)
    val simulatedOtp: StateFlow<String?> = _simulatedOtp.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _selectedTab = MutableStateFlow("home")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    private val _selectedScanId = MutableStateFlow("Red dates")
    val selectedScanId: StateFlow<String> = _selectedScanId.asStateFlow()

    private val _imageQuality = MutableStateFlow("Good")
    val imageQuality: StateFlow<String> = _imageQuality.asStateFlow()

    private val _scanState = MutableStateFlow("viewfinder")
    val scanState: StateFlow<String> = _scanState.asStateFlow()

    private val _scanCaptureBitmap = MutableStateFlow<Bitmap?>(null)
    val scanCaptureBitmap: StateFlow<Bitmap?> = _scanCaptureBitmap.asStateFlow()

    private val _scanCaptureRes = MutableStateFlow(R.drawable.p2_image_scan_candidate_photo)
    val scanCaptureRes: StateFlow<Int> = _scanCaptureRes.asStateFlow()

    private val _scanHistory = MutableStateFlow(
        listOf(
            ScanHistoryEntry("hist_1", "Red dates", "2026-06-29 11:20", 94, R.drawable.p2_image_option_red_date, gramsAdded = 90),
            ScanHistoryEntry("hist_2", "Goji berries", "2026-06-28 15:45", 91, R.drawable.p2_image_option_goji, gramsAdded = 60),
            ScanHistoryEntry("hist_3", "Longan", "2026-06-27 09:12", 88, R.drawable.p2_image_option_longan, gramsAdded = 50)
        )
    )
    val scanHistory: StateFlow<List<ScanHistoryEntry>> = _scanHistory.asStateFlow()

    private val _cabinetHerbs = MutableStateFlow(
        listOf(
            Herb("red_dates", "Red dates", 90, R.drawable.p3_image_ingredient_red_date),
            Herb("goji", "Goji berries", 60, R.drawable.p3_image_ingredient_goji),
            Herb("longan", "Longan", 10, R.drawable.p3_image_ingredient_longan),
            Herb("yam", "Chinese yam", 30, R.drawable.p3_image_ingredient_yam),
            Herb("astragalus", "Astragalus", 60, R.drawable.p3_image_ingredient_astragalus),
            Herb("orange_peel", "Dried peel", 30, R.drawable.p3_image_ingredient_peel)
        )
    )
    val cabinetHerbs: StateFlow<List<Herb>> = _cabinetHerbs.asStateFlow()

    private val _recipes = MutableStateFlow(
        listOf(
            Recipe(
                id = "tea_1",
                name = "Red Date Goji Tea",
                description = "A gentle daily tea with naturally sweet dried fruit notes.",
                ingredients = listOf("Red dates", "Goji berries", "Longan"),
                customizable = true,
                optionalAddons = listOf("Chinese yam", "Astragalus", "Dried peel"),
                imageResId = R.drawable.p3_image_soup_red_date_tea
            ),
            Recipe(
                id = "soup_1",
                name = "Longan Yam Soup",
                description = "A simple pantry soup pairing longan, yam, and goji berries.",
                ingredients = listOf("Longan", "Chinese yam", "Goji berries"),
                imageResId = R.drawable.p3_image_soup_longan_soup
            )
        )
    )
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    val networkArticles = listOf(
        NetworkArticle(
            id = "net_1",
            title = "Pear Soup Pairing",
            source = "Kitchen Notes",
            description = "A light soup idea for pairing dried herbs with pear.",
            articleContent = "Pear soup works well with red dates and a small amount of goji berries. Keep the simmer gentle and taste before adding extra sweetness.",
            imageResId = R.drawable.p4_image_card_pear_soup
        ),
        NetworkArticle(
            id = "net_2",
            title = "Astragalus Broth",
            source = "Herbal Guide",
            description = "A mild broth format for astragalus and pantry roots.",
            articleContent = "Astragalus is often used in slow simmered broths. Pair it with yam and dried peel for a clean, balanced base.",
            imageResId = R.drawable.p4_image_card_bei_qi_soup
        ),
        NetworkArticle(
            id = "net_3",
            title = "Longan Tea",
            source = "Recipe Book",
            description = "A cozy drink using longan, red dates, and goji berries.",
            articleContent = "Longan tea is quick to prepare: rinse the ingredients, simmer briefly, and let the fruit steep before serving.",
            imageResId = R.drawable.p4_image_card_longan_tea_partial
        )
    )

    fun updatePhoneNumber(num: String) {
        _phoneNumber.value = num.filter(Char::isDigit).take(8)
        _loginError.value = null
    }

    fun updateVerificationCode(code: String) {
        _verificationCode.value = code.filter(Char::isDigit).take(4)
        _loginError.value = null
    }

    fun sendOtp() {
        if (_phoneNumber.value.length >= 8) {
            _otpSent.value = true
            _simulatedOtp.value = (1000..9999).random().toString()
            _loginError.value = null
        } else {
            _loginError.value = "Enter an 8 digit Hong Kong phone number."
        }
    }

    fun verifyOtp() {
        val expected = _simulatedOtp.value
        if (_verificationCode.value == expected || _verificationCode.value == "1234") {
            _isLoggedIn.value = true
            _selectedTab.value = "home"
            _loginError.value = null
        } else {
            _loginError.value = "Incorrect code. Try ${expected ?: "1234"}."
        }
    }

    fun selectTab(tab: String) {
        _selectedTab.value = tab
        if (tab == "scan") {
            _scanState.value = "viewfinder"
        }
    }

    fun setScanState(state: String) {
        _scanState.value = state
    }

    fun setScanCaptureBitmap(bitmap: Bitmap?) {
        _scanCaptureBitmap.value = bitmap
    }

    fun selectScanHerb(herbName: String) {
        _selectedScanId.value = herbName
    }

    fun addScannedHerbToCabinet() {
        val selected = _selectedScanId.value
        val herbId = when (selected) {
            "Goji berries" -> "goji"
            "Longan" -> "longan"
            else -> "red_dates"
        }
        addHerbQuantity(herbId, 90)

        val imageRes = when (selected) {
            "Goji berries" -> R.drawable.p2_image_option_goji
            "Longan" -> R.drawable.p2_image_option_longan
            else -> R.drawable.p2_image_option_red_date
        }
        _scanHistory.update { current ->
            listOf(
                ScanHistoryEntry(
                    id = "hist_${UUID.randomUUID()}",
                    name = selected,
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()),
                    confidence = if (selected == "Red dates") 91 else 86,
                    imageResId = if (_scanCaptureBitmap.value == null) imageRes else null,
                    bitmap = _scanCaptureBitmap.value,
                    gramsAdded = 90
                )
            ) + current
        }
        _selectedTab.value = "cabinet"
    }

    fun addHerbQuantity(id: String, grams: Int) {
        _cabinetHerbs.update { herbs ->
            herbs.map { herb ->
                if (herb.id == id) herb.copy(quantityGrams = (herb.quantityGrams + grams).coerceAtLeast(0)) else herb
            }
        }
    }

    fun addCustomHerb(name: String, grams: Int) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || grams <= 0) return
        _cabinetHerbs.update { herbs ->
            val existing = herbs.find { it.name.equals(cleanName, ignoreCase = true) }
            if (existing == null) {
                herbs + Herb("custom_${cleanName.hashCode()}", cleanName, grams)
            } else {
                herbs.map { herb ->
                    if (herb.id == existing.id) herb.copy(quantityGrams = herb.quantityGrams + grams) else herb
                }
            }
        }
    }

    fun toggleRecipeAddon(recipeId: String, addonName: String) {
        _recipes.update { recipes ->
            recipes.map { recipe ->
                if (recipe.id != recipeId) {
                    recipe
                } else if (recipe.activeAddons.contains(addonName)) {
                    recipe.copy(activeAddons = recipe.activeAddons - addonName)
                } else {
                    recipe.copy(activeAddons = recipe.activeAddons + addonName)
                }
            }
        }
    }

    fun logOut() {
        _isLoggedIn.value = false
        _otpSent.value = false
        _simulatedOtp.value = null
        _verificationCode.value = ""
        _phoneNumber.value = ""
    }
}
