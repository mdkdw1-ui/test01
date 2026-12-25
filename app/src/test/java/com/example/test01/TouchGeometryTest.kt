package com.example.test01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 터치 좌표 기반 이웃 키 후보(자음·모음) 계산을 검증합니다.
 * 좌표는 KeyGeometry의 한글 8칸 좌표계입니다.
 * 윗줄 y=1(ㅂ..ㅔ), 가운뎃줄 y=2(ㅁ..ㅣ), 아랫줄 y=3(ㅋ..⌫)
 */
class TouchGeometryTest {

    @Test
    fun neighborsReturnsAdjacentConsonantsAndVowels() {
        // ㄱ은 왼쪽 ㄷ, 오른쪽 ㅅ, 아래 ㄹ, 대각선 아래 ㅇ·ㅎ과 맞닿아 있습니다.
        val near = KeyGeometry.neighbors("ㄱ", 0.1f)
        assertTrue(near.containsAll(listOf("ㄷ", "ㅅ", "ㄹ", "ㅇ", "ㅎ")))
        assertFalse(near.contains("ㄱ"))
        assertFalse(near.contains("ㅂ"))
        // 맞닿은 키가 가까운 순서이고 가장 가까운 두 키는 좌우 ㄷ·ㅅ입니다.
        assertEquals(listOf("ㄷ", "ㅅ"), near.take(2))

        // 자음끼리 붙은 쌍들: ㄱ/ㅅ, ㄷ/ㅇ, ㅂ/ㅁ, ㄴ/ㅇ/ㅁ, ㅋ/ㅌ
        assertTrue(KeyGeometry.neighbors("ㄱ", 0.1f).contains("ㅅ"))
        assertTrue(KeyGeometry.neighbors("ㅅ", 0.1f).contains("ㄱ"))
        assertTrue(KeyGeometry.neighbors("ㄷ", 0.1f).contains("ㅇ"))
        assertTrue(KeyGeometry.neighbors("ㅇ", 0.1f).contains("ㄷ"))
        assertTrue(KeyGeometry.neighbors("ㅂ", 0.1f).contains("ㅁ"))
        assertTrue(KeyGeometry.neighbors("ㅁ", 0.1f).contains("ㅂ"))
        assertTrue(KeyGeometry.neighbors("ㄴ", 0.1f).containsAll(listOf("ㅇ", "ㅁ")))
        assertTrue(KeyGeometry.neighbors("ㅋ", 0.1f).contains("ㅌ"))
        assertTrue(KeyGeometry.neighbors("ㅌ", 0.1f).contains("ㅋ"))

        // 모음끼리 붙은 쌍: ㅓ/ㅏ, ㅔ/ㅐ, ㅡ/ㅜ
        assertTrue(KeyGeometry.neighbors("ㅓ", 0.1f).contains("ㅏ"))
        assertTrue(KeyGeometry.neighbors("ㅔ", 0.1f).contains("ㅐ"))
        assertTrue(KeyGeometry.neighbors("ㅡ", 0.1f).contains("ㅜ"))

        // maxDistance를 벗어난 키는 나오지 않습니다.
        assertFalse(KeyGeometry.neighbors("ㄱ", 0.1f).contains("ㅋ"))
    }

    @Test
    fun neighborsCanIncludeSpecialKeysWhenAsked() {
        // ㅡ 오른쪽에 붙은 ⌫은 낱자만 보면 빠지고, 전체 키로 보면 들어옵니다.
        val jamoOnly = KeyGeometry.neighbors("ㅡ", 0.1f)
        assertFalse(jamoOnly.contains("⌫"))
        assertTrue(KeyGeometry.neighbors("ㅡ", 0.1f, jamoOnly = false).contains("⌫"))
        // 쌍자음(시프트)도 실제 키 위치(ㄱ) 기준으로 이웃을 찾습니다.
        assertTrue(KeyGeometry.neighbors("ㄲ", 0.1f).contains("ㅅ"))
    }

    @Test
    fun pointDistanceMeasuresGapFromTouchPoint() {
        val rect = KeyGeometry.koreanKeys.getValue("ㄱ")
        assertEquals(0f, KeyGeometry.pointDistance(rect, 3.5f, 1.5f), 0.0001f)
        assertEquals(0.25f, KeyGeometry.pointDistance(rect, 2.75f, 1.5f), 0.0001f)
        assertEquals(0.5f, KeyGeometry.pointDistance(rect, 3.5f, 2.5f), 0.0001f)
        assertEquals(0.5f, KeyGeometry.pointDistance(rect, 4.5f, 1.5f), 0.0001f)
    }

    @Test
    fun touchNearKeyEdgeFindsNeighborConsonant() {
        // ㅂ(x 0..1)의 오른쪽 경계 가까이: 오른쪽 이웃 ㅈ
        assertEquals(listOf("ㅈ"), KeyGeometry.touchNeighbors("ㅂ", 0.96f, 1.5f))
        assertEquals(
            listOf("ㅂ", "ㅈ"),
            KeyGeometry.touchCandidates("ㅂ", 0.96f, 1.5f)
        )
        // ㅂ의 아래쪽 경계 가까이: 아래 이웃 ㅁ
        assertEquals(listOf("ㅁ"), KeyGeometry.touchNeighbors("ㅂ", 0.5f, 1.97f))
        // ㄱ(x 3..4, y 1..2)의 아래쪽 경계 가까이: 아래 이웃 ㄹ
        assertEquals(listOf("ㄹ"), KeyGeometry.touchNeighbors("ㄱ", 3.5f, 1.98f))
        // ㄱ의 오른쪽 경계 가까이: 오른쪽 이웃 ㅅ
        assertEquals(listOf("ㅅ"), KeyGeometry.touchNeighbors("ㄱ", 3.97f, 1.5f))
        // ㅇ(x 2..3, y 2..3)의 왼쪽 경계 가까이: 왼쪽 이웃 ㄴ
        assertEquals(listOf("ㄴ"), KeyGeometry.touchNeighbors("ㅇ", 2.04f, 2.5f))
        // ㅇ의 위쪽 경계 가까이: 위 이웃 ㄷ
        assertEquals(listOf("ㄷ"), KeyGeometry.touchNeighbors("ㅇ", 2.5f, 2.05f))
        // ㅋ(x 0.5..1.5, y 3..4)의 오른쪽 경계 가까이: 오른쪽 이웃 ㅌ
        assertEquals(listOf("ㅌ"), KeyGeometry.touchNeighbors("ㅋ", 1.45f, 3.5f))
        // ㅌ의 왼쪽 경계 가까이: 왼쪽 이웃 ㅋ
        assertEquals(listOf("ㅋ"), KeyGeometry.touchNeighbors("ㅌ", 1.55f, 3.5f))
    }

    @Test
    fun touchNearKeyEdgeFindsNeighborVowel() {
        // ㅏ(x 6..7, y 2..3)의 왼쪽 경계 가까이: 왼쪽 이웃 ㅓ
        assertEquals(listOf("ㅓ"), KeyGeometry.touchNeighbors("ㅏ", 6.05f, 2.5f))
        // ㅓ의 오른쪽 경계 가까이: 오른쪽 이웃 ㅏ
        assertEquals(listOf("ㅏ"), KeyGeometry.touchNeighbors("ㅓ", 5.96f, 2.5f))
        // ㅗ(x 5..6, y 1..2)의 아래쪽 경계 가까이: 아래 이웃 ㅓ
        assertEquals(listOf("ㅓ"), KeyGeometry.touchNeighbors("ㅗ", 5.5f, 1.96f))
        // ㅜ의 위쪽 경계 가까이: 위 이웃 ㅓ(또는 옆쪽 ㅎ)이 후보에 듭니다.
        assertTrue(KeyGeometry.touchNeighbors("ㅜ", 5.0f, 3.04f).contains("ㅓ"))
        // ㅡ 오른쪽 끝은 ⌫이 아니라 낱자 후보(ㅏ)만 봅니다.
        assertFalse(KeyGeometry.touchNeighbors("ㅡ", 6.45f, 3.5f).contains("⌫"))
    }

    @Test
    fun touchAtKeyCenterHasNoNeighborCandidates() {
        // 키 한가운데를 눌렀으면 이웃 후보가 없습니다.
        assertTrue(KeyGeometry.touchNeighbors("ㅂ", 0.5f, 1.5f).isEmpty())
        assertTrue(KeyGeometry.touchNeighbors("ㄱ", 3.5f, 1.5f).isEmpty())
        assertTrue(KeyGeometry.touchNeighbors("ㅏ", 6.5f, 2.5f).isEmpty())
        // touchCandidates는 눌린 키 하나만 돌려줍니다.
        assertEquals(listOf("ㅏ"), KeyGeometry.touchCandidates("ㅏ", 6.5f, 2.5f))
    }

    @Test
    fun touchAtCornerCanOfferSeveralNeighbors() {
        // ㄱ의 오른쪽 아래 모서리: 오른쪽 ㅅ, 아래 ㄹ, 대각선 아래 ㅎ
        val atCorner = KeyGeometry.touchNeighbors("ㄱ", 3.97f, 1.97f)
        assertEquals(listOf("ㅅ", "ㄹ", "ㅎ"), atCorner)
        // 후보 수 상한(limit)을 지킵니다.
        assertEquals(1, KeyGeometry.touchNeighbors("ㄱ", 3.97f, 1.97f, limit = 1).size)
        assertEquals(2, KeyGeometry.touchCandidates("ㄱ", 3.97f, 1.97f, limit = 2).size)
    }

    @Test
    fun gridPointMapsButtonLocalTouchToKeyGeometry() {
        // ㅂ 칸(0..1, 1..2)을 꽉 채운 100×100 버튼의 오른쪽 가운데
        val p = KeyGeometry.toGridPoint("ㅂ", 99f, 50f, 100f, 100f)
        assertNotNull(p)
        assertEquals(0.99f, p!!.first, 0.001f)
        assertEquals(1.5f, p.second, 0.001f)

        // ⌫ 칸(6.5..8.0, 3..4)은 1.5칸 폭입니다. 150px 너비의 왼쪽 끝은 x=6.5
        val bs = KeyGeometry.toGridPoint("⌫", 0f, 40f, 150f, 100f)
        assertNotNull(bs)
        assertEquals(6.5f, bs!!.first, 0.001f)
        assertEquals(3.4f, bs.second, 0.001f)

        // 뷰 크기를 모르거나 한글 키가 아니면 null입니다.
        assertNull(KeyGeometry.toGridPoint("ㅂ", 1f, 1f, 0f, 100f))
        assertNull(KeyGeometry.toGridPoint("a", 1f, 1f, 100f, 100f))
    }

    @Test
    fun gridPointTouchNearEdgeProducesNeighborCandidates() {
        // ㅂ 버튼 오른쪽 끝(99%, 50%)을 누르면 ㅈ이 이웃 후보로 잡힙니다.
        val touch = KeyGeometry.toGridPoint("ㅂ", 99f, 50f, 100f, 100f)!!
        assertEquals(
            listOf("ㅈ"),
            KeyGeometry.touchNeighbors("ㅂ", touch.first, touch.second)
        )
        // ㅂ 버튼 한가운데(50%, 50%)는 이웃 후보가 없습니다.
        val center = KeyGeometry.toGridPoint("ㅂ", 50f, 50f, 100f, 100f)!!
        assertTrue(
            KeyGeometry.touchNeighbors("ㅂ", center.first, center.second)
                .isEmpty()
        )
    }
}
