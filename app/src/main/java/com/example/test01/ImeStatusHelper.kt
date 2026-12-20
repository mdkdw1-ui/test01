package com.example.test01

enum class ImeStatus {
    ACTIVE,
    ENABLED_NOT_SELECTED,
    NOT_ENABLED
}

/**
 * 설정 화면 헤더의 키보드 상태 배지를 계산하는 순수 로직.
 * Android 프레임워크 호출과 분리해 단위 테스트로 검증합니다.
 */
object ImeStatusHelper {

    const val LABEL_ACTIVE = "● 활성화 및 사용 중"
    const val LABEL_ENABLED_NOT_SELECTED = "● 활성화됨 (선택 필요)"
    const val LABEL_NOT_ENABLED = "● 활성화 필요"

    fun canonicalId(id: String?): String? {
        val trimmed = id?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val slash = trimmed.indexOf('/')
        if (slash <= 0 || slash == trimmed.length - 1) return trimmed
        val pkg = trimmed.substring(0, slash)
        val cls = trimmed.substring(slash + 1)
        val fullClass = if (cls.startsWith(".")) pkg + cls else cls
        return "$pkg/$fullClass"
    }

    fun evaluate(
        enabledIds: Collection<String>,
        selectedId: String?,
        serviceId: String
    ): ImeStatus {
        val target = canonicalId(serviceId) ?: return ImeStatus.NOT_ENABLED
        val enabled = enabledIds.any { canonicalId(it) == target }
        if (!enabled) return ImeStatus.NOT_ENABLED
        return if (canonicalId(selectedId) == target) {
            ImeStatus.ACTIVE
        } else {
            ImeStatus.ENABLED_NOT_SELECTED
        }
    }

    fun label(status: ImeStatus): String = when (status) {
        ImeStatus.ACTIVE -> LABEL_ACTIVE
        ImeStatus.ENABLED_NOT_SELECTED -> LABEL_ENABLED_NOT_SELECTED
        ImeStatus.NOT_ENABLED -> LABEL_NOT_ENABLED
    }
}
