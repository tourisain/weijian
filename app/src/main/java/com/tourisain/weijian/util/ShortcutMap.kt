package com.tourisain.weijian.util

/**
 * 快捷键映射表：动作 ↔ 键位。
 *
 * 参照 Obsidian API 的 `Hotkey{modifiers,key}` 与 `Keymap`（调研见方案文档 §2.9）：
 * 把散落的 `isCtrlPressed && key == Key.X` 收敛成一张**可查询、可打印、可单测**的表。
 *
 * 纯 Kotlin（不依赖 Android），便于 JVM 单元测试覆盖。
 */
object ShortcutMap {

    /** 可被快捷键触发的动作 */
    enum class Action {
        BOLD,
        ITALIC,
        UNDERLINE,
        SAVE,
        UNDO,
        REDO,
        SEARCH,
        COMMAND_PALETTE,
        NEW_NOTE
    }

    /** 修饰键语义：mac 用 ⌘（Meta），其它平台用 Ctrl */
    enum class Modifier {
        CTRL,
        META,
        SHIFT,
        ALT
    }

    /** 一个快捷键绑定 */
    data class Shortcut(
        val key: String,
        val modifiers: Set<Modifier>
    ) {
        /** 人类可读形式，如 "⌘B" / "Ctrl+B" */
        fun label(mac: Boolean): String {
            val parts = mutableListOf<String>()
            // 绑定里同时登记了 CTRL 与 META（两种设备都能触发），显示时按平台只呈现主修饰键
            if (mac) {
                if (Modifier.META in modifiers) parts += "⌘"
                if (Modifier.SHIFT in modifiers) parts += "⇧"
                if (Modifier.ALT in modifiers) parts += "⌥"
                // mac 记法不带分隔符：⌘B
                return parts.joinToString("") + key.uppercase()
            }
            if (Modifier.CTRL in modifiers) parts += "Ctrl"
            if (Modifier.SHIFT in modifiers) parts += "Shift"
            if (Modifier.ALT in modifiers) parts += "Alt"
            parts += key.uppercase()
            return parts.joinToString("+")
        }
    }

    /**
     * 默认绑定。
     *
     * mac 的 ⌘ 与其它平台的 Ctrl 是同一语义位，故两个都登记：
     * 运行时按平台挑一个（[modifierFor]）。
     */
    val defaults: Map<Action, Shortcut> = mapOf(
        Action.BOLD to Shortcut("B", setOf(Modifier.CTRL, Modifier.META)),
        Action.ITALIC to Shortcut("I", setOf(Modifier.CTRL, Modifier.META)),
        Action.UNDERLINE to Shortcut("U", setOf(Modifier.CTRL, Modifier.META)),
        Action.SAVE to Shortcut("S", setOf(Modifier.CTRL, Modifier.META)),
        Action.UNDO to Shortcut("Z", setOf(Modifier.CTRL, Modifier.META)),
        Action.REDO to Shortcut("Y", setOf(Modifier.CTRL, Modifier.META)),
        Action.SEARCH to Shortcut("F", setOf(Modifier.CTRL, Modifier.META)),
        Action.COMMAND_PALETTE to Shortcut("K", setOf(Modifier.CTRL, Modifier.META)),
        Action.NEW_NOTE to Shortcut("N", setOf(Modifier.CTRL, Modifier.META))
    )

    /** 平台决定主修饰键：mac 是 Meta（⌘），其它是 Ctrl */
    fun primaryModifier(mac: Boolean): Modifier =
        if (mac) Modifier.META else Modifier.CTRL

    /**
     * 判断一次按键是否命中某个动作。
     *
     * @param pressed 按下的修饰键集合
     * @param mac 是否 mac 平台
     */
    fun matches(
        action: Action,
        key: String,
        pressed: Set<Modifier>,
        mac: Boolean
    ): Boolean {
        val binding = defaults[action] ?: return false
        if (!binding.key.equals(key, ignoreCase = true)) return false
        // 主修饰键必须按下；额外的 Shift/Alt 不影响命中
        return primaryModifier(mac) in pressed
    }

    /**
     * 这个快捷键此刻是否应该**让位**给当前输入。
     *
     * 两类情况：
     * 1. 输入法正在组合（拼音还没上屏）：一律让位 —— 否则程序化改写会把候选区抹掉
     * 2. 焦点在可编辑区域：撤销 / 重做让位给输入框自己的撤销
     *    （编辑器是所见即所得，Ctrl+B 仍然该加粗；命令面板也始终可用）
     */
    fun shouldYield(
        action: Action,
        isComposing: Boolean,
        hasFocusedTextField: Boolean
    ): Boolean {
        if (isComposing) return true
        if (!hasFocusedTextField) return false
        return action == Action.UNDO || action == Action.REDO
    }

    /**
     * Android 上的宽松判定：Ctrl 或 Meta 任一按下即算主修饰键。
     *
     * Android 外接键盘既有 Ctrl 键也有 Meta 键，两种设备上都该能触发，
     * 所以编辑器里用这个而不是按平台挑一个。
     */
    fun matchesAndroid(
        action: Action,
        key: String,
        pressed: Set<Modifier>
    ): Boolean {
        val binding = defaults[action] ?: return false
        if (!binding.key.equals(key, ignoreCase = true)) return false
        return Modifier.CTRL in pressed || Modifier.META in pressed
    }

    /** 查某个动作在当前平台的显示文本 */
    fun label(action: Action, mac: Boolean): String =
        defaults[action]?.label(mac) ?: ""

    /**
     * Android `KeyEvent.keyCode` → 键名（只认 A-Z 与常用符号）。
     *
     * keyCode 的数值来自 `android.view.KeyEvent`（A=29 … Z=54），这里写成字面量表，
     * 免得 `util` 层依赖 Android SDK（保持纯 Kotlin、可在 JVM 上测）。
     */
    fun keyNameFromCode(code: Long): String? = when (code) {
        29L -> "A"; 30L -> "B"; 31L -> "C"; 32L -> "D"; 33L -> "E"
        34L -> "F"; 35L -> "G"; 36L -> "H"; 37L -> "I"; 38L -> "J"
        39L -> "K"; 40L -> "L"; 41L -> "M"; 42L -> "N"; 43L -> "O"
        44L -> "P"; 45L -> "Q"; 46L -> "R"; 47L -> "S"; 48L -> "T"
        49L -> "U"; 50L -> "V"; 51L -> "W"; 52L -> "X"; 53L -> "Y"; 54L -> "Z"
        else -> null
    }
}
