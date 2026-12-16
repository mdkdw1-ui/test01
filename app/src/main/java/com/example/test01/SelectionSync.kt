package com.example.test01

/** onUpdateSelection 결과에 따라 조합 상태를 어떻게 할지 */
enum class SelectionAction {
    /** 조합 중이 아니거나 할 일 없음 */
    NONE,

    /** 방금 넣은 조합 글자의 되울림: 추적 중인 조합 영역을 그대로 둔다 */
    ECHO_KEEP,

    /** 되울림이지만 조합 영역의 시작/끝을 새로 알게 됨 */
    ECHO_LEARN,

    /** 사용자가 커서를 옮겼고 편집기에는 조합 영역이 남아 있음: 여기서 조합을 확정 */
    FINISH_COMMIT,

    /** 편집기가 이미 조합 영역을 해제했고 커서도 옮겨짐: 로컬 상태만 비움 */
    CLEAR_ONLY
}

/**
 * onUpdateSelection 콜백이 "우리가 방금 넣은 조합 글자의 되울림"인지
 * "사용자가 커서를 옮긴 것"인지 판정합니다.
 *
 * 예전에는 마지막 키 입력 후 350ms 안이면 되울림으로 보고 그 뒤에는
 * 무조건 커서 이동으로 처리했습니다. 그런데 편집기에 따라 selection 콜백이
 * 늦게 오거나 candidates(-1)를 알려주지 않으면, 되울림이 350ms를 넘겨
 * 도착할 때마다 조합을 확정해 버려서 "ㅈㅓㅇ리"처럼 자모가 끊어졌습니다.
 * 지금은 시간이 아니라 커서 위치와 조합 영역으로 판정합니다.
 *
 * 판정에서 확실하지 않은 경우에는 조합을 깨지 않는 쪽(ECHO_KEEP)을
 * 고릅니다. 조합을 잘못 확정하면 글자가 낱자로 끊기고, 반대로 조금 더
 * 조합을 유지하는 것은 다음 키에서 바로 정리되기 때문입니다.
 */
object SelectionSync {
    fun decide(
        composingLength: Int,
        composingStart: Int,
        composingEnd: Int,
        oldSelStart: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
        prevComposingLength: Int,
        textBeforeCursor: String?,
        composingText: String
    ): SelectionAction {
        if (composingLength <= 0 || composingText.isEmpty()) return SelectionAction.NONE
        val collapsed = newSelStart == newSelEnd
        val hasCandidateRange = candidatesStart >= 0 && candidatesEnd > candidatesStart

        if (hasCandidateRange) {
            if (collapsed && newSelStart == candidatesEnd) {
                // 커서가 편집기가 알려준 조합 영역 끝에 있으면 되울림(또는
                // 조합 영역 끝을 누른 것)이라 조합을 건드리지 않습니다.
                // 길이가 다르면 우리가 받기 전의 옛 되울림이므로 위치도 덮어쓰지 않습니다.
                return if (candidatesEnd - candidatesStart == composingLength) {
                    SelectionAction.ECHO_LEARN
                } else {
                    SelectionAction.ECHO_KEEP
                }
            }
            // 조합 영역은 남아 있는데 커서가 그 끝이 아니면 실제로 커서를 옮긴 것입니다.
            return SelectionAction.FINISH_COMMIT
        }

        // 편집기가 조합 영역(candidates)을 알려주지 않는 경우.
        val trackedEnd = if (composingStart >= 0) composingStart + composingLength else composingEnd
        if (collapsed && trackedEnd >= 0 && newSelStart == trackedEnd) {
            return if (composingStart >= 0) SelectionAction.ECHO_KEEP
            else SelectionAction.ECHO_LEARN
        }
        if (textBeforeCursor != null) {
            // 커서 바로 앞 글자가 지금 조합 중인 글자와 같으면 커서는 조합 글자 끝에 있습니다.
            if (textBeforeCursor == composingText) return SelectionAction.ECHO_LEARN
            // 커서 앞 글자를 읽을 수 있는데 조합 글자가 아니면 편집기가 이미 조합을
            // 끝내고 커서를 옮긴 것입니다.
            return SelectionAction.CLEAR_ONLY
        }
        // 커서 앞 글자를 물어볼 수 없는 편집기: 이번 조작으로 글자가 늘어난 만큼
        // 커서가 움직였는지로 되울림을 추정합니다.
        val delta = composingLength - prevComposingLength
        if (newSelStart == oldSelStart + delta) {
            return if (trackedEnd >= 0 && newSelStart == trackedEnd) {
                SelectionAction.ECHO_KEEP
            } else {
                SelectionAction.ECHO_LEARN
            }
        }
        if (newSelStart != oldSelStart) {
            // 커서가 우리 예상과 다르게 움직였습니다. 조합 글자가 남아 있지 않다고 봅니다.
            return SelectionAction.CLEAR_ONLY
        }
        // 아무 근거도 없으면 조합을 유지합니다. (잘못 확정해 자모를 끊는 것보다 안전)
        return SelectionAction.ECHO_KEEP
    }
}
