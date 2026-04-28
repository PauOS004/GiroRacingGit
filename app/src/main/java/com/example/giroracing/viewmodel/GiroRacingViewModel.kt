package com.example.giroracing.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.giroracing.data.ConnectivityObserver
import com.example.giroracing.data.ConnectivityStatus
import com.example.giroracing.data.FirestoreRepository
import com.example.giroracing.data.UserPreferencesRepository
import com.example.giroracing.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

data class Obstacle(val xOffset: Float, var y: Float, val color: Color)

enum class CarModel {
    F1, SEDAN
}

class GiroRacingViewModel(
    private val repository: UserPreferencesRepository,
    private val firestoreRepository: FirestoreRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    var carXOffsetPx by mutableFloatStateOf(0f)
        private set

    var roadOffset by mutableFloatStateOf(0f)
        private set

    var isGameOver by mutableStateOf(false)
        private set

    var score by mutableLongStateOf(0L)
        private set

    var currentSpeed by mutableFloatStateOf(0f)
        private set

    var isAccelerating by mutableStateOf(false)
        private set
    var isBraking by mutableStateOf(false)
        private set

    var carColor by mutableStateOf(Color(0xFFE10600))
        private set

    var carModel by mutableStateOf(CarModel.F1)
        private set

    var isNewHighScore by mutableStateOf(false)
        private set

    var connectivityStatus by mutableStateOf(ConnectivityStatus.AVAILABLE)
        private set

    var userProfile by mutableStateOf<User?>(null)
        private set

    var accelerometerSensitivity by mutableFloatStateOf(18f)
        private set

    var vibrationEnabled by mutableStateOf(true)
        private set

    var autoSyncScores by mutableStateOf(true)
        private set

    var wifiOnly by mutableStateOf(false)
        private set

    var notificationsEnabled by mutableStateOf(true)
        private set

    val obstacles = mutableStateListOf<Obstacle>()

    private val maxSpeed = 50f
    private val accelerationRate = 0.35f
    private val decelerationRate = 0.05f
    private val brakeForce = 0.8f

    private var lastSpawnTime = 0L

    init {
        viewModelScope.launch {
            repository.carColor.collectLatest { carColor = it }
        }
        viewModelScope.launch {
            repository.carModel.collectLatest { carModel = it }
        }
        viewModelScope.launch {
            repository.accelerometerSensitivity.collectLatest { accelerometerSensitivity = it }
        }
        viewModelScope.launch {
            repository.vibrationEnabled.collectLatest { vibrationEnabled = it }
        }
        viewModelScope.launch {
            repository.autoSyncScores.collectLatest { autoSyncScores = it }
        }
        viewModelScope.launch {
            repository.wifiOnly.collectLatest { wifiOnly = it }
        }
        viewModelScope.launch {
            repository.notificationsEnabled.collectLatest { notificationsEnabled = it }
        }
        viewModelScope.launch {
            connectivityObserver.observe().collectLatest { connectivityStatus = it }
        }
    }

    fun loadUserProfile() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            userProfile = firestoreRepository.getUser(uid)
        }
    }

    fun initializeUserInFirestore(uid: String, email: String, displayName: String) {
        viewModelScope.launch {
            val existing = firestoreRepository.getUser(uid)
            if (existing == null) {
                val token = try {
                    FirebaseMessaging.getInstance().token.await()
                } catch (_: Exception) { "" }

                firestoreRepository.createOrUpdateUser(
                    User(
                        uid = uid,
                        email = email,
                        displayName = displayName,
                        fcmToken = token
                    )
                )
            } else {
                try {
                    val token = FirebaseMessaging.getInstance().token.await()
                    if (token != existing.fcmToken) {
                        firestoreRepository.updateFcmToken(uid, token)
                    }
                } catch (_: Exception) {}
            }
            loadUserProfile()
        }
    }

    fun updateOffset(tiltX: Float) {
        if (isGameOver) return
        val sensitivity = if (currentSpeed > 0) accelerometerSensitivity else 0f
        carXOffsetPx -= (tiltX * sensitivity)
    }

    fun limitOffset(minX: Float, maxX: Float) {
        carXOffsetPx = carXOffsetPx.coerceIn(minX, maxX)
    }

    fun updateAcceleration(active: Boolean) {
        isAccelerating = active
    }

    fun updateBraking(active: Boolean) {
        isBraking = active
    }

    fun setCarSkin(color: Color, model: CarModel) {
        carColor = color
        carModel = model
        viewModelScope.launch {
            repository.saveCarSkin(color, model)
        }
    }

    fun resetGame() {
        carXOffsetPx = 0f
        obstacles.clear()
        isGameOver = false
        isNewHighScore = false
        score = 0
        currentSpeed = 0f
        isAccelerating = false
        isBraking = false
        lastSpawnTime = System.currentTimeMillis()
    }

    fun onGameOver() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val displayName = FirebaseAuth.getInstance().currentUser?.displayName ?: "Player"

        val canSync = autoSyncScores && when {
            wifiOnly -> connectivityObserver.isOnWifi()
            else -> connectivityStatus == ConnectivityStatus.AVAILABLE
        }

        if (canSync) {
            viewModelScope.launch {
                try {
                    isNewHighScore = firestoreRepository.submitScore(
                        uid = uid,
                        displayName = displayName,
                        score = score,
                        carModel = carModel.name
                    )
                    loadUserProfile()
                } catch (_: Exception) {}
            }
        }
    }

    fun updateGame(
        canvasHeight: Float,
        roadWidth: Float,
        carWidth: Float,
        carHeight: Float,
        carY: Float,
        centerX: Float
    ) {
        if (isGameOver) return

        if (isBraking) {
            currentSpeed = (currentSpeed - brakeForce).coerceAtLeast(0f)
        } else if (isAccelerating) {
            currentSpeed = (currentSpeed + accelerationRate).coerceAtMost(maxSpeed)
        } else {
            currentSpeed = (currentSpeed - decelerationRate).coerceAtLeast(0f)
        }

        score += (currentSpeed * currentSpeed / 50f).toLong()
        roadOffset = (roadOffset + currentSpeed) % 100f

        val iterator = obstacles.iterator()
        while (iterator.hasNext()) {
            val obstacle = iterator.next()
            obstacle.y += currentSpeed

            val currentCarX = centerX + carXOffsetPx
            val obstacleX = centerX + obstacle.xOffset

            if (checkCollision(
                    currentCarX, carY, carWidth, carHeight,
                    obstacleX, obstacle.y, carWidth * 0.8f, carHeight * 0.8f
                )
            ) {
                isGameOver = true
                onGameOver()
            }

            if (obstacle.y > canvasHeight) {
                iterator.remove()
            }
        }

        val currentTime = System.currentTimeMillis()
        if (currentSpeed > 5f) {
            val spawnInterval = (1500 * (15f / currentSpeed)).toLong().coerceAtLeast(350L)
            if (currentTime - lastSpawnTime > spawnInterval && obstacles.size < 8) {
                val margin = 20f
                val roadLeft = -roadWidth / 2 + margin
                val roadRight = roadWidth / 2 - carWidth - margin
                val randomX = Random.nextFloat() * (roadRight - roadLeft) + roadLeft

                obstacles.add(
                    Obstacle(
                        randomX,
                        -carHeight - 100f,
                        Color(Random.nextFloat(), Random.nextFloat(), Random.nextFloat(), 1f)
                    )
                )
                lastSpawnTime = currentTime
            }
        }
    }

    private fun checkCollision(
        px: Float, py: Float, pw: Float, ph: Float,
        ox: Float, oy: Float, ow: Float, oh: Float
    ): Boolean {
        val pLeft = px + pw * 0.15f
        val pRight = px + pw * 0.85f
        val pTop = py + ph * 0.05f
        val pBottom = py + ph * 0.95f

        val oLeft = ox
        val oRight = ox + ow
        val oTop = oy
        val oBottom = oy + oh

        return pLeft < oRight && pRight > oLeft && pTop < oBottom && pBottom > oTop
    }

    fun saveSensitivity(value: Float) {
        viewModelScope.launch { repository.saveAccelerometerSensitivity(value) }
    }

    fun saveVibration(enabled: Boolean) {
        viewModelScope.launch { repository.saveVibrationEnabled(enabled) }
    }

    fun saveAutoSync(enabled: Boolean) {
        viewModelScope.launch { repository.saveAutoSyncScores(enabled) }
    }

    fun saveWifiOnly(enabled: Boolean) {
        viewModelScope.launch { repository.saveWifiOnly(enabled) }
    }

    fun saveNotifications(enabled: Boolean) {
        viewModelScope.launch { repository.saveNotificationsEnabled(enabled) }
    }
}
