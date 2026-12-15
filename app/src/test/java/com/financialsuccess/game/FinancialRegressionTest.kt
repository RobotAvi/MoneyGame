package com.financialsuccess.game

import com.financialsuccess.game.data.GameDataManager
import com.financialsuccess.game.models.FinancialCategory
import com.financialsuccess.game.models.Player
import org.junit.Assert.*
import org.junit.Test

class FinancialRegressionTest {
    private fun player() = Player(
        cash = 100000,
        profession = GameDataManager.getProfessions().first(),
        dream = GameDataManager.getDreams().first()
    )

    @Test fun openingJournalMatchesCash() {
        val p = player()
        val state = GameManager().startNewGame(p.profession, p.dream)
        val entry = state.player.financialJournal.single { it.category == FinancialCategory.GAME_START }
        assertEquals(state.player.cash, entry.amount)
    }

    @Test fun netWorthIncludesCashAndInvestments() {
        val p = player()
        val investment = GameDataManager.getInvestments().first()
        p.investments.add(investment)
        assertEquals(p.cash + investment.cost, p.getNetWorth())
    }

    @Test fun purchaseProducesOneJournalEntry() {
        val manager = GameManager()
        val p = player()
        val asset = GameDataManager.getSmallDeals().first()
        p.cash = asset.downPayment + 1000
        manager.startNewGameWithPlayer(p)
        assertTrue(manager.buyAsset(asset))
        assertEquals(1000, p.cash)
        assertEquals(1, p.financialJournal.count { it.category == FinancialCategory.ASSET_PURCHASE })
    }

    @Test fun childIncreasesRecurringExpenses() {
        val p = player()
        p.addChild()
        assertEquals(1, p.childrenCount)
        assertEquals(18000, p.childrenExpenses)
    }

    @Test fun journalRetainsMoreThanFiveHundredEntries() {
        val p = player()
        repeat(501) { p.logIncome(FinancialCategory.GAME_START, 1, "test") }
        assertEquals(501, p.financialJournal.size)
    }
}
