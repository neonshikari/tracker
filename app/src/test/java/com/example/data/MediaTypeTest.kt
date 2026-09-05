package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class MediaTypeTest(
    private val mediaType: MediaType,
    private val expectedVerb: String
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} returns {1}")
        fun data(): Collection<Array<Any>> {
            return listOf(
                arrayOf(MediaType.MOVIE, "watched"),
                arrayOf(MediaType.TV_SHOW, "watched"),
                arrayOf(MediaType.ANIME, "watched"),
                arrayOf(MediaType.GAME, "played"),
                arrayOf(MediaType.BOOK, "read"),
                arrayOf(MediaType.MANGA, "read"),
                arrayOf(MediaType.COMIC, "read"),
                arrayOf(MediaType.MUSIC, "listened")
            )
        }
    }

    @Test
    fun getTimesConsumedVerb_returnsCorrectVerb() {
        assertEquals(expectedVerb, mediaType.getTimesConsumedVerb())
    }
}
