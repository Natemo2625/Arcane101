package com.example.input

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.hypot

enum class InputSource {
    TOUCH,
    KEYBOARD_MOUSE,
    GAMEPAD
}

sealed interface GameActionEvent {
    data object Interact : GameActionEvent
    data object QuickDuel : GameActionEvent
    data object OpenAstralGate : GameActionEvent
    data object OpenSpellbook : GameActionEvent
    data object OpenSocial : GameActionEvent
    data object ToggleSettings : GameActionEvent

    data class SelectCardSlot(val index: Int) : GameActionEvent
    data class CycleCard(val delta: Int) : GameActionEvent
    data class CycleTarget(val delta: Int) : GameActionEvent
    data object ConfirmCast : GameActionEvent
    data object PassTurn : GameActionEvent
    data object DrawTreasure : GameActionEvent
    data object CancelOrBack : GameActionEvent
}

object GameInputManager {
    private var initialized = false
    private var inputManager: InputManager? = null

    private val _hasGamepadConnected = MutableStateFlow(false)
    val hasGamepadConnected: StateFlow<Boolean> = _hasGamepadConnected.asStateFlow()

    private val _hasKeyboardConnected = MutableStateFlow(false)
    val hasKeyboardConnected: StateFlow<Boolean> = _hasKeyboardConnected.asStateFlow()

    private val _activeInputSource = MutableStateFlow(InputSource.TOUCH)
    val activeInputSource: StateFlow<InputSource> = _activeInputSource.asStateFlow()

    private val _actions = MutableSharedFlow<GameActionEvent>(
        replay = 0,
        extraBufferCapacity = 24,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val actions: SharedFlow<GameActionEvent> = _actions.asSharedFlow()

    private val heldKeys = mutableSetOf<Int>()

    @Volatile var kbdMoveX: Float = 0f
        private set
    @Volatile var kbdMoveY: Float = 0f
        private set
    @Volatile var kbdLookYaw: Float = 0f
        private set

    @Volatile var padMoveX: Float = 0f
        private set
    @Volatile var padMoveY: Float = 0f
        private set
    @Volatile var padLookX: Float = 0f
        private set
    @Volatile var padLookY: Float = 0f
        private set

    private var hatX: Float = 0f
    private var hatY: Float = 0f

    private val deviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshConnectedDevices()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshConnectedDevices()
        override fun onInputDeviceChanged(deviceId: Int) = refreshConnectedDevices()
    }

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val mgr = context.applicationContext.getSystemService(Context.INPUT_SERVICE) as? InputManager
        inputManager = mgr
        refreshConnectedDevices()
        mgr?.registerInputDeviceListener(deviceListener, null)
    }

    fun refreshConnectedDevices() {
        val mgr = inputManager ?: return
        var gamepadFound = false
        var keyboardFound = false
        for (id in mgr.inputDeviceIds) {
            val dev = mgr.getInputDevice(id) ?: continue
            if (dev.isVirtual) continue
            val sources = dev.sources
            if ((sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            ) {
                gamepadFound = true
            }
            if ((sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
                dev.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC
            ) {
                keyboardFound = true
            }
        }
        _hasGamepadConnected.value = gamepadFound
        _hasKeyboardConnected.value = keyboardFound
    }

    fun inputProfileSummary(): String = when {
        _hasGamepadConnected.value && _hasKeyboardConnected.value -> "Controller & Keyboard Ready"
        _hasGamepadConnected.value -> "Game Controller Connected"
        _hasKeyboardConnected.value -> "Keyboard & Mouse Ready"
        else -> "Touchscreen (Connect Keyboard/Mouse or Controller)"
    }

    fun markTouchActive() {
        if (_activeInputSource.value != InputSource.TOUCH) {
            _activeInputSource.value = InputSource.TOUCH
        }
    }

    fun markKeyboardMouseActive() {
        if (_activeInputSource.value != InputSource.KEYBOARD_MOUSE) {
            _activeInputSource.value = InputSource.KEYBOARD_MOUSE
        }
    }

    fun markGamepadActive() {
        if (_activeInputSource.value != InputSource.GAMEPAD) {
            _activeInputSource.value = InputSource.GAMEPAD
        }
    }

    fun emitAction(event: GameActionEvent) {
        _actions.tryEmit(event)
    }

    fun clearHeldKeys() {
        synchronized(heldKeys) {
            heldKeys.clear()
            kbdMoveX = 0f
            kbdMoveY = 0f
            kbdLookYaw = 0f
        }
    }

    fun onKeyboardMovementKey(keyCode: Int, isDown: Boolean): Boolean {
        val isMoveOrLook = when (keyCode) {
            KeyEvent.KEYCODE_W,
            KeyEvent.KEYCODE_S,
            KeyEvent.KEYCODE_A,
            KeyEvent.KEYCODE_D,
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_Q,
            KeyEvent.KEYCODE_E -> true
            else -> false
        }
        if (!isMoveOrLook) return false

        markKeyboardMouseActive()
        synchronized(heldKeys) {
            if (isDown) heldKeys.add(keyCode) else heldKeys.remove(keyCode)
            var mx = 0f
            var my = 0f
            var ly = 0f
            if (heldKeys.contains(KeyEvent.KEYCODE_D) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_RIGHT)) mx += 1f
            if (heldKeys.contains(KeyEvent.KEYCODE_A) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_LEFT)) mx -= 1f
            if (heldKeys.contains(KeyEvent.KEYCODE_W) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_UP)) my -= 1f
            if (heldKeys.contains(KeyEvent.KEYCODE_S) || heldKeys.contains(KeyEvent.KEYCODE_DPAD_DOWN)) my += 1f
            if (heldKeys.contains(KeyEvent.KEYCODE_E)) ly += 1f
            if (heldKeys.contains(KeyEvent.KEYCODE_Q)) ly -= 1f

            val len = hypot(mx, my)
            if (len > 1f) {
                mx /= len
                my /= len
            }
            kbdMoveX = mx
            kbdMoveY = my
            kbdLookYaw = ly
        }
        return true
    }

    fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val src = event.source
        val isJoystick = (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        if (!isJoystick) return false

        val device = event.device
        val rawLX = centeredAxis(event, device, MotionEvent.AXIS_X)
        val rawLY = centeredAxis(event, device, MotionEvent.AXIS_Y)
        val (lx, ly) = applyRadialDeadzone(rawLX, rawLY, 0.16f)

        val rawHatX = centeredAxis(event, device, MotionEvent.AXIS_HAT_X)
        val rawHatY = centeredAxis(event, device, MotionEvent.AXIS_HAT_Y)
        hatX = if (abs(rawHatX) > 0.3f) rawHatX else 0f
        hatY = if (abs(rawHatY) > 0.3f) rawHatY else 0f

        val rawRX = centeredAxis(event, device, MotionEvent.AXIS_Z)
            .let { if (abs(it) < 0.05f) centeredAxis(event, device, MotionEvent.AXIS_RX) else it }
        val rawRY = centeredAxis(event, device, MotionEvent.AXIS_RZ)
            .let { if (abs(it) < 0.05f) centeredAxis(event, device, MotionEvent.AXIS_RY) else it }
        val (rx, ry) = applyRadialDeadzone(rawRX, rawRY, 0.18f)

        // Android Y axis is negative up, matching WorldGameState (-moveInputY = forward)
        padMoveX = (if (abs(lx) > 0.01f) lx else hatX).coerceIn(-1f, 1f)
        padMoveY = (if (abs(ly) > 0.01f) ly else hatY).coerceIn(-1f, 1f)
        padLookX = rx
        padLookY = ry

        if (abs(padMoveX) > 0.01f || abs(padMoveY) > 0.01f ||
            abs(padLookX) > 0.01f || abs(padLookY) > 0.01f
        ) {
            markGamepadActive()
        }
        return true
    }

    fun handleGamepadKeyEvent(event: KeyEvent): Boolean {
        val src = event.source
        val isGamepad = (src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        if (!isGamepad) return false

        markGamepadActive()
        if (event.action != KeyEvent.ACTION_DOWN) {
            return isRecognizedGamepadButton(event.keyCode)
        }
        if (event.repeatCount > 0) return isRecognizedGamepadButton(event.keyCode)

        return when (event.keyCode) {
            KeyEvent.KEYCODE_BUTTON_A -> {
                emitAction(GameActionEvent.Interact)
                emitAction(GameActionEvent.ConfirmCast)
                true
            }
            KeyEvent.KEYCODE_BUTTON_B -> {
                emitAction(GameActionEvent.CancelOrBack)
                true
            }
            KeyEvent.KEYCODE_BUTTON_X -> {
                emitAction(GameActionEvent.QuickDuel)
                emitAction(GameActionEvent.DrawTreasure)
                true
            }
            KeyEvent.KEYCODE_BUTTON_Y -> {
                emitAction(GameActionEvent.OpenSpellbook)
                emitAction(GameActionEvent.PassTurn)
                true
            }
            KeyEvent.KEYCODE_BUTTON_L1 -> {
                emitAction(GameActionEvent.CycleCard(-1))
                true
            }
            KeyEvent.KEYCODE_BUTTON_R1 -> {
                emitAction(GameActionEvent.CycleCard(1))
                true
            }
            KeyEvent.KEYCODE_BUTTON_L2 -> {
                emitAction(GameActionEvent.CycleTarget(-1))
                true
            }
            KeyEvent.KEYCODE_BUTTON_R2 -> {
                emitAction(GameActionEvent.CycleTarget(1))
                true
            }
            KeyEvent.KEYCODE_BUTTON_START -> {
                emitAction(GameActionEvent.ToggleSettings)
                true
            }
            KeyEvent.KEYCODE_BUTTON_SELECT -> {
                emitAction(GameActionEvent.OpenAstralGate)
                true
            }
            else -> false
        }
    }

    private fun isRecognizedGamepadButton(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_A,
        KeyEvent.KEYCODE_BUTTON_B,
        KeyEvent.KEYCODE_BUTTON_X,
        KeyEvent.KEYCODE_BUTTON_Y,
        KeyEvent.KEYCODE_BUTTON_L1,
        KeyEvent.KEYCODE_BUTTON_R1,
        KeyEvent.KEYCODE_BUTTON_L2,
        KeyEvent.KEYCODE_BUTTON_R2,
        KeyEvent.KEYCODE_BUTTON_START,
        KeyEvent.KEYCODE_BUTTON_SELECT -> true
        else -> false
    }

    private fun centeredAxis(event: MotionEvent, device: InputDevice?, axis: Int): Float {
        val value = event.getAxisValue(axis)
        val flat = device?.getMotionRange(axis, event.source)?.flat ?: 0.05f
        return if (abs(value) > flat) value else 0f
    }

    fun applyRadialDeadzone(x: Float, y: Float, deadzone: Float = 0.16f): Pair<Float, Float> {
        val mag = hypot(x, y)
        if (mag <= deadzone || mag <= 1e-5f) return 0f to 0f
        val scaled = ((mag - deadzone) / (1f - deadzone)).coerceIn(0f, 1f)
        val factor = scaled / mag
        return (x * factor) to (y * factor)
    }

    fun combineDirectionalAxes(
        touchX: Float,
        touchY: Float,
        kbdX: Float,
        kbdY: Float,
        padX: Float,
        padY: Float
    ): Pair<Float, Float> {
        val x = when {
            abs(touchX) > 0.02f -> touchX
            abs(padX) > 0.02f -> padX
            else -> kbdX
        }.coerceIn(-1f, 1f)
        val y = when {
            abs(touchY) > 0.02f -> touchY
            abs(padY) > 0.02f -> padY
            else -> kbdY
        }.coerceIn(-1f, 1f)
        return x to y
    }
}
