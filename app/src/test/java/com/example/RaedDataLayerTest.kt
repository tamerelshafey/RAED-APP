package com.example

import com.example.data.config.SupabaseConfig
import com.example.data.remote.AuthResponse
import com.example.data.remote.CoachingSessionDto
import com.example.data.remote.DailyChallengeDto
import com.example.domain.model.PillarType
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserRole
import com.example.util.DateFormatterUtil
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RaedDataLayerTest {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Test
    fun sanitizeUrl_handlesQuotesWhitespaceAndMissingScheme() {
        assertEquals(
            "https://abcxyz.supabase.co",
            SupabaseConfig.sanitizeUrl("  \"abcxyz.supabase.co/\"  "),
        )
        assertEquals(
            "https://abcxyz.supabase.co",
            SupabaseConfig.sanitizeUrl("https://abcxyz.supabase.co///"),
        )
        assertEquals("", SupabaseConfig.sanitizeUrl("   "))
    }

    @Test
    fun roleAndPillarMapping_handlesArabicAndEnglishValues() {
        assertEquals(UserRole.PARENT, UserRole.fromRaw("parent"))
        assertEquals(UserRole.COACH, UserRole.fromRaw("coach"))
        assertEquals(UserRole.STUDENT, UserRole.fromRaw(null))

        assertEquals(PillarType.VALUES_FAITH, PillarType.fromKey("values_faith"))
        assertEquals(PillarType.PSYCHOLOGICAL, PillarType.fromKey("mental"))
        assertEquals(SessionStatus.COMPLETED, SessionStatus.fromRaw("completed"))
    }

    @Test
    fun moshiAdapters_parseSupabasePayloadsSafely() {
        val authJson = """
            {
              "access_token": "jwt.token.value",
              "refresh_token": "refresh.value",
              "user": {
                "id": "u-123",
                "email": "student@raed.app",
                "user_metadata": {"full_name": "أحمد", "role": "student"}
              }
            }
        """.trimIndent()
        val auth = moshi.adapter(AuthResponse::class.java).fromJson(authJson)
        assertEquals("jwt.token.value", auth?.accessToken)
        assertEquals("u-123", auth?.user?.id)

        val challengeJson = """
            {
              "id": "c-1",
              "student_id": "u-123",
              "pillar_key": "values_faith",
              "title": "قراءة صفحة يومية",
              "points": 25,
              "is_completed": false
            }
        """.trimIndent()
        val challenge = moshi.adapter(DailyChallengeDto::class.java).fromJson(challengeJson)
        assertEquals(25, challenge?.points)
        assertFalse(challenge?.isCompleted ?: true)

        val sessionJson = """
            {
              "id": "s-1",
              "student_id": "u-123",
              "coach_name": "أ. عمر",
              "scheduled_at": "2026-12-05T15:30:00Z",
              "status": "scheduled"
            }
        """.trimIndent()
        val session = moshi.adapter(CoachingSessionDto::class.java).fromJson(sessionJson)
        assertEquals("أ. عمر", session?.coachName)
    }

    @Test
    fun dateFormatter_formatsIsoTimestampWithoutCrashing() {
        val formatted = DateFormatterUtil.formatArabicDateTime("2026-12-05T15:30:00Z")
        assertTrue(formatted.isNotBlank())
        assertEquals("موعد خاص", DateFormatterUtil.formatArabicDateTime("موعد خاص"))
    }
}
