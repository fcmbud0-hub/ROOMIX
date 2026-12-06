package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RoomProjectEntity
import com.example.data.local.RoomixDatabase
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.ProjectRepository
import com.example.engine.Room3DController
import com.example.model.FloorMaterial
import com.example.model.FurnitureItem
import com.example.model.FurnitureType
import com.example.model.MeasureUnit
import com.example.model.PerformanceQuality
import com.example.model.RoomDesignState
import com.example.model.RoomLighting
import com.example.model.RoomSizePreset
import com.example.model.RoomTemplate
import com.example.util.ExportHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

class RoomixViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RoomixDatabase.getInstance(application)
    private val projectRepo = ProjectRepository(database.roomProjectDao())
    private val prefsRepo = AppPreferencesRepository(application)

    val room3DController = Room3DController()

    val projects: StateFlow<List<RoomProjectEntity>> = projectRepo.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    private val _activeProjectId = MutableStateFlow<String?>(null)
    val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

    private val _activeProjectName = MutableStateFlow("New Studio Room")
    val activeProjectName: StateFlow<String> = _activeProjectName.asStateFlow()

    private val _designState = MutableStateFlow(RoomDesignState())
    val designState: StateFlow<RoomDesignState> = _designState.asStateFlow()

    private val _selectedFurnitureId = MutableStateFlow<String?>(null)
    val selectedFurnitureId: StateFlow<String?> = _selectedFurnitureId.asStateFlow()

    private val _hasUnsavedChanges = MutableStateFlow(false)
    val hasUnsavedChanges: StateFlow<Boolean> = _hasUnsavedChanges.asStateFlow()

    private val _isEngineLoading = MutableStateFlow(true)
    val isEngineLoading: StateFlow<Boolean> = _isEngineLoading.asStateFlow()

    private val _engineError = MutableStateFlow<String?>(null)
    val engineError: StateFlow<String?> = _engineError.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private val _exportedBitmap = MutableStateFlow<Bitmap?>(null)
    val exportedBitmap: StateFlow<Bitmap?> = _exportedBitmap.asStateFlow()

    private val _isCapturingExport = MutableStateFlow(false)
    val isCapturingExport: StateFlow<Boolean> = _isCapturingExport.asStateFlow()

    private val undoStack = ArrayDeque<RoomDesignState>()
    private val redoStack = ArrayDeque<RoomDesignState>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    val sceneJson: StateFlow<String> = _designState
        .combine(preferences) { state, _ -> projectRepo.encodeState(state) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, projectRepo.encodeState(RoomDesignState()))

    private var autoSaveJob: Job? = null
    private var pendingNavigateToExport: (() -> Unit)? = null

    init {
        viewModelScope.launch {
            projectRepo.seedStarterProjectsIfEmpty()
        }
    }

    fun clearToast() {
        _statusToast.value = null
    }

    fun showToast(message: String) {
        _statusToast.value = message
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(false)
        }
    }

    fun setPerformanceQuality(quality: PerformanceQuality) {
        viewModelScope.launch { prefsRepo.setPerformanceQuality(quality) }
    }

    fun setShowGrid(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowGrid(show) }
    }

    fun setSnapToGrid(snap: Boolean) {
        viewModelScope.launch { prefsRepo.setSnapToGrid(snap) }
    }

    fun setMeasureUnit(unit: MeasureUnit) {
        viewModelScope.launch { prefsRepo.setMeasureUnit(unit) }
    }

    fun setAutoSave(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoSave(enabled) }
    }

    // ---- Project Lifecycle ----
    fun createProjectFromPreset(
        name: String,
        preset: RoomSizePreset,
        onCreated: () -> Unit
    ) {
        viewModelScope.launch {
            val initial = RoomDesignState(
                widthMeters = preset.widthMeters,
                depthMeters = preset.depthMeters,
                heightMeters = preset.heightMeters
            )
            val entity = projectRepo.createProject(
                name = name,
                presetLabel = "${preset.widthMeters} × ${preset.depthMeters} m · ${preset.label}",
                initialState = initial
            )
            loadEntityIntoEditor(entity)
            onCreated()
        }
    }

    fun createProjectFromTemplate(template: RoomTemplate, onCreated: () -> Unit) {
        viewModelScope.launch {
            val entity = projectRepo.createProject(
                name = template.name,
                presetLabel = template.subtitle,
                initialState = template.state
            )
            loadEntityIntoEditor(entity)
            onCreated()
        }
    }

    fun openProject(projectId: String, onLoaded: () -> Unit) {
        viewModelScope.launch {
            val entity = projectRepo.getProject(projectId)
            if (entity != null) {
                loadEntityIntoEditor(entity)
                onLoaded()
            } else {
                _statusToast.value = "Project not found."
            }
        }
    }

    fun ensureActiveProjectLoaded(onReady: () -> Unit = {}) {
        if (_activeProjectId.value != null) {
            onReady()
            return
        }
        viewModelScope.launch {
            val first = projects.value.firstOrNull()
            if (first != null) {
                loadEntityIntoEditor(first)
            } else {
                val created = projectRepo.createProject(
                    name = "My First 3D Room",
                    presetLabel = "5.0 × 4.5 m · Modern Bedroom",
                    initialState = RoomDesignState()
                )
                loadEntityIntoEditor(created)
            }
            onReady()
        }
    }

    private fun loadEntityIntoEditor(entity: RoomProjectEntity) {
        _activeProjectId.value = entity.id
        _activeProjectName.value = entity.name
        _designState.value = projectRepo.decodeState(entity.sceneJson)
        _selectedFurnitureId.value = null
        undoStack.clear()
        redoStack.clear()
        updateHistoryFlags()
        _hasUnsavedChanges.value = false
    }

    fun saveCurrentProject(showFeedback: Boolean = true) {
        val projectId = _activeProjectId.value
        viewModelScope.launch {
            if (projectId == null) {
                val created = projectRepo.createProject(
                    name = _activeProjectName.value,
                    presetLabel = "${_designState.value.widthMeters} × ${_designState.value.depthMeters} m",
                    initialState = _designState.value
                )
                _activeProjectId.value = created.id
            } else {
                projectRepo.saveProjectState(
                    projectId = projectId,
                    name = _activeProjectName.value,
                    state = _designState.value
                )
            }
            _hasUnsavedChanges.value = false
            if (showFeedback) {
                _statusToast.value = "Project saved locally"
            }
        }
    }

    fun renameProject(projectId: String, newName: String) {
        viewModelScope.launch {
            projectRepo.renameProject(projectId, newName)
            if (_activeProjectId.value == projectId) {
                _activeProjectName.value = newName.trim()
            }
            _statusToast.value = "Project renamed"
        }
    }

    fun duplicateProject(projectId: String) {
        viewModelScope.launch {
            projectRepo.duplicateProject(projectId)
            _statusToast.value = "Project duplicated"
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            projectRepo.deleteProject(projectId)
            if (_activeProjectId.value == projectId) {
                _activeProjectId.value = null
            }
            _statusToast.value = "Project deleted"
        }
    }

    // ---- State Mutation with Undo/Redo & AutoSave ----
    private fun mutateState(recordUndo: Boolean = true, transform: (RoomDesignState) -> RoomDesignState) {
        val current = _designState.value
        val next = transform(current)
        if (next == current) return
        if (recordUndo) {
            undoStack.addLast(current)
            if (undoStack.size > 30) undoStack.removeFirst()
            redoStack.clear()
            updateHistoryFlags()
        }
        _designState.value = next
        _hasUnsavedChanges.value = true
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        if (!preferences.value.autoSave || _activeProjectId.value == null) return
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(750)
            saveCurrentProject(showFeedback = false)
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_designState.value)
        _designState.value = prev
        updateHistoryFlags()
        _hasUnsavedChanges.value = true
        scheduleAutoSave()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_designState.value)
        _designState.value = next
        updateHistoryFlags()
        _hasUnsavedChanges.value = true
        scheduleAutoSave()
    }

    private fun updateHistoryFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    // ---- WebGL Callbacks ----
    fun onEngineReady() {
        _isEngineLoading.value = false
        _engineError.value = null
    }

    fun onEngineError(message: String) {
        _isEngineLoading.value = false
        _isCapturingExport.value = false
        _engineError.value = message
        _statusToast.value = message
    }

    fun onFurnitureSelected(id: String) {
        _selectedFurnitureId.value = id.ifBlank { null }
    }

    fun onFurnitureMovedFrom3D(id: String, x: Float, z: Float) {
        mutateState(recordUndo = true) { state ->
            state.copy(
                furniture = state.furniture.map {
                    if (it.id == id) it.copy(x = x, z = z) else it
                }
            )
        }
    }

    // ---- Furniture Operations ----
    fun addFurniture(type: FurnitureType, colorHex: String = type.defaultColorHex) {
        val state = _designState.value
        // Slight offset stagger so multiple added items don't overlap identically
        val count = state.furniture.size
        val offset = ((count % 5) - 2) * 0.25f
        val maxX = (state.widthMeters * 0.5f - 0.5f).coerceAtLeast(0.5f)
        val maxZ = (state.depthMeters * 0.5f - 0.5f).coerceAtLeast(0.5f)

        val newItem = FurnitureItem(
            id = UUID.randomUUID().toString(),
            type = type.name,
            name = type.displayName,
            x = offset.coerceIn(-maxX, maxX),
            z = (offset * 0.5f).coerceIn(-maxZ, maxZ),
            rotationY = 0f,
            scale = 1.0f,
            colorHex = colorHex
        )
        mutateState { s -> s.copy(furniture = s.furniture + newItem) }
        _selectedFurnitureId.value = newItem.id
        _statusToast.value = "${type.displayName} added to room"
    }

    fun rotateSelectedFurniture(deltaDeg: Float) {
        val id = _selectedFurnitureId.value ?: return
        mutateState { state ->
            state.copy(
                furniture = state.furniture.map { item ->
                    if (item.id == id) {
                        val nextRot = ((item.rotationY + deltaDeg) % 360f + 360f) % 360f
                        item.copy(rotationY = nextRot)
                    } else item
                }
            )
        }
    }

    fun setSelectedFurnitureRotation(deg: Float) {
        val id = _selectedFurnitureId.value ?: return
        mutateState(recordUndo = false) { state ->
            state.copy(
                furniture = state.furniture.map {
                    if (it.id == id) it.copy(rotationY = deg) else it
                }
            )
        }
    }

    fun setSelectedFurnitureScale(scale: Float) {
        val id = _selectedFurnitureId.value ?: return
        val clamped = scale.coerceIn(0.5f, 1.8f)
        mutateState(recordUndo = false) { state ->
            state.copy(
                furniture = state.furniture.map {
                    if (it.id == id) it.copy(scale = clamped) else it
                }
            )
        }
    }

    fun setSelectedFurnitureColor(colorHex: String) {
        val id = _selectedFurnitureId.value ?: return
        mutateState { state ->
            state.copy(
                furniture = state.furniture.map {
                    if (it.id == id) it.copy(colorHex = colorHex) else it
                }
            )
        }
    }

    fun nudgeSelectedFurniture(dx: Float, dz: Float) {
        val id = _selectedFurnitureId.value ?: return
        mutateState { state ->
            val maxX = state.widthMeters * 0.5f - 0.15f
            val maxZ = state.depthMeters * 0.5f - 0.15f
            state.copy(
                furniture = state.furniture.map {
                    if (it.id == id) {
                        it.copy(
                            x = (it.x + dx).coerceIn(-maxX, maxX),
                            z = (it.z + dz).coerceIn(-maxZ, maxZ)
                        )
                    } else it
                }
            )
        }
    }

    fun deleteSelectedFurniture() {
        val id = _selectedFurnitureId.value ?: return
        mutateState { state ->
            state.copy(furniture = state.furniture.filterNot { it.id == id })
        }
        _selectedFurnitureId.value = null
        _statusToast.value = "Object removed"
    }

    // ---- Room Size, Ceiling, Materials & Lighting ----
    fun updateRoomDimensions(width: Float, depth: Float, height: Float) {
        val w = ((width * 10).roundToInt() / 10f).coerceIn(2.8f, 9.0f)
        val d = ((depth * 10).roundToInt() / 10f).coerceIn(2.8f, 9.0f)
        val h = ((height * 10).roundToInt() / 10f).coerceIn(2.2f, 4.2f)
        mutateState(recordUndo = false) { state ->
            val maxX = w * 0.5f - 0.15f
            val maxZ = d * 0.5f - 0.15f
            state.copy(
                widthMeters = w,
                depthMeters = d,
                heightMeters = h,
                furniture = state.furniture.map {
                    it.copy(
                        x = it.x.coerceIn(-maxX, maxX),
                        z = it.z.coerceIn(-maxZ, maxZ)
                    )
                }
            )
        }
    }

    fun toggleCeiling() {
        mutateState { it.copy(showCeiling = !it.showCeiling) }
    }

    fun setWallColor(hex: String) {
        mutateState { it.copy(wallColorHex = hex) }
    }

    fun setCeilingColor(hex: String) {
        mutateState { it.copy(ceilingColorHex = hex) }
    }

    fun setFloorMaterial(material: FloorMaterial) {
        mutateState {
            it.copy(
                floorMaterialId = material.id,
                floorColorHex = material.defaultColorHex
            )
        }
    }

    fun setFloorCustomColor(hex: String) {
        mutateState { it.copy(floorColorHex = hex) }
    }

    fun updateLighting(transform: (RoomLighting) -> RoomLighting) {
        mutateState(recordUndo = false) { state ->
            state.copy(lighting = transform(state.lighting))
        }
    }

    fun toggleDayNightMode() {
        mutateState { state ->
            val nextDay = !state.lighting.isDayMode
            state.copy(
                lighting = state.lighting.copy(
                    isDayMode = nextDay,
                    ambientIntensity = if (nextDay) 0.78f else 0.52f,
                    ambientColorHex = if (nextDay) "#F4F6FF" else "#C9B8FF"
                )
            )
        }
    }

    // ---- Export & Screenshot ----
    fun requestExportCapture(onCapturedNavigate: () -> Unit) {
        if (!room3DController.isReady) {
            _statusToast.value = "3D Engine is still initializing..."
            return
        }
        _isCapturingExport.value = true
        pendingNavigateToExport = onCapturedNavigate
        room3DController.captureScreenshot()
    }

    fun onScreenshotCaptured(dataUrl: String) {
        viewModelScope.launch {
            val bitmap = ExportHelper.decodeDataUrlToBitmap(dataUrl)
            _isCapturingExport.value = false
            if (bitmap != null) {
                _exportedBitmap.value = bitmap
                // Also save lightweight thumbnail into current project
                val pid = _activeProjectId.value
                if (pid != null) {
                    val thumb = ExportHelper.encodeThumbnailBase64(bitmap)
                    if (thumb != null) {
                        projectRepo.saveProjectState(pid, _activeProjectName.value, _designState.value, thumb)
                    }
                }
                pendingNavigateToExport?.invoke()
                pendingNavigateToExport = null
            } else {
                _statusToast.value = "Could not decode 3D snapshot."
            }
        }
    }

    fun saveExportedPng(onResult: (String) -> Unit) {
        val bmp = _exportedBitmap.value ?: run {
            onResult("No snapshot available to save.")
            return
        }
        viewModelScope.launch {
            val res = ExportHelper.saveBitmapAsPng(
                context = getApplication(),
                bitmap = bmp,
                projectName = _activeProjectName.value
            )
            res.onSuccess { msg -> onResult(msg) }
                .onFailure { err -> onResult("Save failed: ${err.localizedMessage ?: "Unknown error"}") }
        }
    }

    fun shareExportedPng(onError: (String) -> Unit) {
        val bmp = _exportedBitmap.value ?: run {
            onError("No snapshot available to share.")
            return
        }
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val res = ExportHelper.createShareUri(ctx, bmp, _activeProjectName.value)
            res.onSuccess { uri ->
                ExportHelper.launchShareIntent(ctx, uri, _activeProjectName.value)
            }.onFailure { err ->
                onError("Share failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }
}
