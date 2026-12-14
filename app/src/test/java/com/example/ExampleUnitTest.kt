package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun countriesDataset_has194EntriesAndTranslations() {
    assertEquals(194, com.example.data.CountryCatalog.countries.size)
    assertEquals(194, com.example.data.CountryCatalog.countries.map { it.index }.distinct().size)
    for (i in 0 until 194) {
      for (lang in listOf("hi", "es", "fr")) {
        assertTrue(com.example.data.CountryTranslations.name(lang, i).isNotBlank())
        assertTrue(com.example.data.CountryTranslations.capital(lang, i).isNotBlank())
        assertTrue(com.example.data.CountryTranslations.fact(lang, i).isNotBlank())
      }
    }
  }
}
