package com.example

import com.example.finance.AlternativeItem
import com.example.finance.DeprMethod
import com.example.finance.FactorType
import com.example.finance.FinancialEngine
import com.example.finance.IdeaVerdictTone
import com.example.finance.U4Mode
import com.example.finance.U5System
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialEngineTest {

    @Test
    fun u4_nominalToEffective_calculatesCorrectly() {
        val res = FinancialEngine.calcUnit4(
            mode = U4Mode.NOMINAL_EFECTIVA,
            rate1 = 24.0,
            mInput = 12.0,
            p = 10000.0,
            tInput = 3.0,
            extra1 = 0.0,
            extra2 = 0.0
        )
        // (1 + 0.02)^12 - 1 = 26.8242%
        assertTrue(res.kpis[1].value.contains("26.82"))
        assertEquals(4, res.chartLabels.size)
    }

    @Test
    fun u5_frenchAmortization_reachesZeroEndingBalance() {
        val res = FinancialEngine.calcUnit5(
            system = U5System.FRANCES,
            p0Input = 40000.0,
            iPct = 1.5,
            nInput = 12,
            graceInput = 0,
            g = 0.0
        )
        assertEquals(12, res.rows.size)
        assertEquals(0.0, res.rows.last().endingBalance, 0.05)
        assertEquals(40000.0, res.totalAmortization, 0.1)
    }

    @Test
    fun u6_vanAndTir_matchKnownPreset() {
        val res = FinancialEngine.calcUnit6(
            tmarPct = 15.0,
            i0 = -100000.0,
            flows = listOf(32000.0, 36000.0, 40000.0, 44000.0),
            lifeAInput = 4,
            vaueB = 11500.0,
            lifeBInput = 6
        )
        assertTrue(res.van > 0.0)
        assertTrue(res.tirPct > 15.0)
        assertTrue(res.isViable)
        assertEquals(12, res.mcmYears)
    }

    @Test
    fun u7_industrialProject_computesPureAndInvestorVan() {
        val res = FinancialEngine.calcUnit7(
            capex = 120000.0,
            wc = 20000.0,
            salvage = 15000.0,
            yearsInput = 5,
            rev = 95000.0,
            opex = 48000.0,
            taxPct = 25.0,
            debtPctInput = 50.0,
            kdPct = 10.0,
            tmarPct = 14.0,
            deprMethod = DeprMethod.LINEAL
        )
        assertEquals(6, res.yearLabels.size)
        assertTrue(res.vanPuro > 0.0)
        assertTrue(res.vanInversionista > res.vanPuro)
    }

    @Test
    fun u8_replacementAndBc_evaluateCorrectly() {
        val res = FinancialEngine.calcUnit8(
            tmarPct = 12.0,
            defMv = 18000.0,
            defCao = 14500.0,
            defLifeInput = 3,
            retP = 55000.0,
            retCao = 8200.0,
            retS = 10000.0,
            retNInput = 5,
            bcInv = 200000.0,
            bcBen = 68000.0,
            bcOm = 16000.0,
            bcIPct = 10.0,
            bcNInput = 10
        )
        assertTrue(res.bcConv > 1.0)
        assertTrue(res.bcViable)
    }

    @Test
    fun u9_incrementalAndBudget_selectOptimalOptions() {
        val alts = listOf(
            AlternativeItem(1, "A", 40000.0, 14500.0),
            AlternativeItem(2, "B", 75000.0, 25500.0),
            AlternativeItem(3, "C", 115000.0, 36800.0)
        )
        val res = FinancialEngine.calcUnit9(12.0, 5, 150000.0, alts)
        assertTrue(res.bestExclusiveVan > 0.0)
        assertTrue(res.budgetCombo.totalInv <= 150000.0)
    }

    @Test
    fun ideaAnalyzer_evaluatesProfitableAndUnprofitableIdeas() {
        val profitable = FinancialEngine.calcIdeaAnalyzer(
            invInput = 25000.0,
            tmarPct = 16.0,
            price = 18.0,
            varCost = 6.5,
            fixedCost = 14000.0,
            units1Input = 2400.0,
            growthPct = 12.0,
            yearsInput = 5,
            taxPctInput = 25.0,
            volPctInput = 25.0
        )
        assertEquals(IdeaVerdictTone.PROFITABLE, profitable.verdictTone)
        assertTrue(profitable.van > 0.0)

        val unprofitable = FinancialEngine.calcIdeaAnalyzer(
            invInput = 100000.0,
            tmarPct = 18.0,
            price = 10.0,
            varCost = 8.0,
            fixedCost = 20000.0,
            units1Input = 1000.0,
            growthPct = 0.0,
            yearsInput = 3,
            taxPctInput = 25.0,
            volPctInput = 20.0
        )
        assertEquals(IdeaVerdictTone.NOT_PROFITABLE, unprofitable.verdictTone)
        assertTrue(unprofitable.van < 0.0)
    }

    @Test
    fun anexo_factors_matchCompoundInterest() {
        val res = FinancialEngine.calcAnexoFactors(8.0, 15, FactorType.FP, 10, 1000.0)
        assertEquals(2.1589, res.selectedFactorValue, 0.001)
        assertEquals(2158.92, res.convertedAmount, 0.5)
    }
}
