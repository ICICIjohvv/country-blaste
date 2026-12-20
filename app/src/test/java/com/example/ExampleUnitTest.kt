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
  fun countriesDataset_has193EntriesWithoutIsraelAndAlignedTranslations() {
    val countries = com.example.data.CountryCatalog.countries
    assertEquals(193, countries.size)
    assertEquals((0 until 193).toList(), countries.map { it.index })
    assertTrue(countries.none { it.name.equals("Israel", ignoreCase = true) || it.code == "ISR" })
    assertFalse(com.example.data.CountryCatalog.continentOf.containsKey("ISR"))
    assertFalse(com.example.data.CountryCatalog.currencyOf.containsKey("ISR"))
    for (i in 0 until 193) {
      for (lang in listOf("hi", "es", "fr")) {
        assertTrue(com.example.data.CountryTranslations.name(lang, i).isNotBlank())
        assertTrue(com.example.data.CountryTranslations.capital(lang, i).isNotBlank())
        assertTrue(com.example.data.CountryTranslations.fact(lang, i).isNotBlank())
      }
    }
    // Verify Jordan right after Iraq stayed aligned across all languages after removing Israel
    val jordanIdx = countries.indexOfFirst { it.code == "JOR" }
    assertTrue(jordanIdx >= 0)
    assertEquals("Jordania", com.example.data.CountryTranslations.name("es", jordanIdx))
    assertEquals("Jordanie", com.example.data.CountryTranslations.name("fr", jordanIdx))
    assertEquals("जॉर्डन", com.example.data.CountryTranslations.name("hi", jordanIdx))
  }

  @Test
  fun trayDirector_starterBoardAndFirstTrayEnableImmediateClear() {
    val shapes = listOf(
      listOf("#"), listOf("##"), listOf("#", "#"),
      listOf("###"), listOf("#", "#", "#"),
      listOf("####"), listOf("#", "#", "#", "#"),
      listOf("#####"), listOf("#", "#", "#", "#", "#"),
      listOf("##", "##"), listOf("###", "###", "###"),
      listOf("##", "#."), listOf("##", ".#"), listOf("#.", "##"), listOf(".#", "##"),
      listOf("#..", "#..", "###"), listOf("###", ".#.")
    )
    for (seed in 1..20) {
      val rng = com.example.game.Mulberry32(seed * 97)
      var pid = 0
      val board = com.example.game.TrayDirector.createStarterBoard(
        daily = (seed % 2 == 0),
        nextInt = { rng.nextInt(it) },
        nextPieceId = { ++pid }
      )
      val filled = board.sumOf { row -> row.count { it != null } }
      assertTrue("Starter board filled count=$filled out of range", filled in 14..36)
      for (y in 0 until com.example.game.BOARD_SIZE) {
        assertFalse("Starter row $y already full", board[y].all { it != null })
      }
      for (x in 0 until com.example.game.BOARD_SIZE) {
        assertFalse("Starter col $x already full", (0 until com.example.game.BOARD_SIZE).all { y -> board[y][x] != null })
      }

      val tray = com.example.game.TrayDirector.generateSmartTray(
        board = board,
        shapes = shapes,
        score = 0,
        combo = 0,
        isFirstTray = true,
        nextFloat = { rng.nextFloat() },
        nextInt = { rng.nextInt(it) },
        nextPieceId = { ++pid }
      )
      assertEquals(3, tray.size)

      val hasInstantClear = tray.any { piece ->
        var clears = false
        for (r in 0..com.example.game.BOARD_SIZE - piece.rows) {
          for (c in 0..com.example.game.BOARD_SIZE - piece.cols) {
            if (piece.cells.all { (pr, pc) -> board[r + pr][c + pc] == null }) {
              val copy = board.map { it.toMutableList() }
              piece.cells.forEach { (pr, pc) ->
                copy[r + pr][c + pc] = com.example.game.CellInfo(0, pc, pr, piece.cols, piece.rows, piece.id)
              }
              val fullRow = (0 until com.example.game.BOARD_SIZE).any { y -> copy[y].all { it != null } }
              val fullCol = (0 until com.example.game.BOARD_SIZE).any { x -> (0 until com.example.game.BOARD_SIZE).all { y -> copy[y][x] != null } }
              if (fullRow || fullCol) clears = true
            }
          }
        }
        clears
      }
      assertTrue("Seed $seed first tray should contain an instant line-clearing piece", hasInstantClear)
    }
  }
}
