package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Test

class SelectionSyncTest {

    private fun decide(
        len: Int,
        start: Int,
        end: Int,
        oldSel: Int,
        newSel: Int,
        newSelEnd: Int = newSel,
        candStart: Int,
        candEnd: Int,
        prevLen: Int = len,
        before: String? = null,
        text: String = "가".repeat(len)
    ) = SelectionSync.decide(
        composingLength = len,
        composingStart = start,
        composingEnd = end,
        oldSelStart = oldSel,
        newSelStart = newSel,
        newSelEnd = newSelEnd,
        candidatesStart = candStart,
        candidatesEnd = candEnd,
        prevComposingLength = prevLen,
        textBeforeCursor = before,
        composingText = text
    )

    @Test
    fun nothingWhenNotComposing() {
        assertEquals(
            SelectionAction.NONE,
            decide(0, -1, -1, 5, 5, candStart = -1, candEnd = -1, text = "")
        )
    }

    @Test
    fun echoWithCandidatesIsIgnoredRegardlessOfDelay() {
        // 350ms 같은 시간 기준을 없앴으므로 늦게 와도 되울림이면 조합을 유지합니다.
        assertEquals(
            SelectionAction.ECHO_LEARN,
            decide(2, 5, 7, 5, 7, candStart = 5, candEnd = 7, prevLen = 1)
        )
    }

    @Test
    fun lateEchoWithoutCandidatesKeepsComposing() {
        // 편집기가 candidates를 -1로 주는 경우: 커서가 추적 중인 조합 글자 끝이면 되울림
        assertEquals(
            SelectionAction.ECHO_KEEP,
            decide(2, 5, 7, 6, 7, candStart = -1, candEnd = -1, prevLen = 1)
        )
        // 아직 조합 영역 시작을 모를 때(첫 글자): 커서가 조합 글자 끝에 있음을 확인
        assertEquals(
            SelectionAction.ECHO_LEARN,
            decide(1, -1, -1, 5, 6, candStart = -1, candEnd = -1, prevLen = 0, before = "가")
        )
        // 커서 앞 글자를 물어볼 수 없으면 늘어난 길이만큼 커서가 움직였는지로 판단
        assertEquals(
            SelectionAction.ECHO_LEARN,
            decide(1, -1, -1, 5, 6, candStart = -1, candEnd = -1, prevLen = 0, before = null)
        )
    }

    @Test
    fun staleEchoDoesNotOverwriteTrackedRange() {
        // 우리 조합은 길이 2인데 예전 길이 1 시절의 되울림이 늦게 도착
        assertEquals(
            SelectionAction.ECHO_KEEP,
            decide(2, 5, 7, 5, 6, candStart = 5, candEnd = 6, prevLen = 1)
        )
    }

    @Test
    fun realCursorMoveInsideWordFinishesComposing() {
        assertEquals(
            SelectionAction.FINISH_COMMIT,
            decide(2, 5, 7, 7, 6, candStart = 5, candEnd = 7, prevLen = 1)
        )
        assertEquals(
            SelectionAction.FINISH_COMMIT,
            decide(2, 5, 7, 7, 5, newSelEnd = 7, candStart = 5, candEnd = 7, prevLen = 1)
        )
    }

    @Test
    fun editorLostComposingAndCursorMovedClearsLocally() {
        assertEquals(
            SelectionAction.CLEAR_ONLY,
            decide(2, 5, 7, 7, 12, candStart = -1, candEnd = -1, prevLen = 1, before = "다른글")
        )
        // 커서 앞 글자를 읽을 수 없어도 커서가 예상과 다르게 움직였으면 확정된 것으로 봅니다.
        assertEquals(
            SelectionAction.CLEAR_ONLY,
            decide(2, 5, 7, 7, 20, candStart = -1, candEnd = -1, prevLen = 1, before = null)
        )
    }

    @Test
    fun unreadableTextWithoutCursorMoveKeepsComposing() {
        // 커서 앞 글자를 못 읽고 커서도 그대로면, 확정하면 자모가 끊길 수 있으므로
        // 조합을 유지합니다.
        assertEquals(
            SelectionAction.ECHO_LEARN,
            decide(2, -1, -1, 7, 7, candStart = -1, candEnd = -1, prevLen = 2, before = null)
        )
    }

    @Test
    fun cursorStillAtEndAfterEditorLostComposingIsEcho() {
        assertEquals(
            SelectionAction.ECHO_LEARN,
            decide(2, -1, -1, 7, 7, candStart = -1, candEnd = -1, prevLen = 1, before = "가가")
        )
    }
}
