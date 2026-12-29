package com.tirhal.ai.data.settings.domain

/**
 * The ownership boundary of a setting.
 * Device-scoped values are local to one installation and must not sync as user preferences.
 */
enum class SettingScope {
    GLOBAL,
    ORGANIZATION,
    BRANCH,
    USER,
    DEVICE
}

enum class SettingDataType {
    BOOLEAN,
    INTEGER,
    DECIMAL,
    STRING,
    ENUM,
    COLOR
}
