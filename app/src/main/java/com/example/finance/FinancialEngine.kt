package com.example.finance

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

object FinancialEngine {

    fun computeVan(i0: Double, flows: List<Double>, rate: Double): Double {
        var van = i0
        for (t in flows.indices) {
            van += flows[t] / (1.0 + rate).pow(t + 1)
        }
        return van
    }

    fun computeTir(i0: Double, flows: List<Double>): Double {
        if (flows.isEmpty()) return Double.NaN
        var low = -0.95
        var high = 3.0
        var vanLow = computeVan(i0, flows, low)
        val vanHigh = computeVan(i0, flows, high)
        if (!vanLow.isFinite() || !vanHigh.isFinite() || vanLow * vanHigh > 0) {
            return Double.NaN
        }
        repeat(80) {
            val mid = (low + high) / 2.0
            val vanMid = computeVan(i0, flows, mid)
            if (abs(vanMid) < 1e-6) return mid
            if (vanLow * vanMid <= 0) {
                high = mid
            } else {
                low = mid
                vanLow = vanMid
            }
        }
        return (low + high) / 2.0
    }

    fun computeVaue(van: Double, rate: Double, n: Int): Double {
        if (n <= 0) return 0.0
        if (abs(rate) < 1e-9) return van / n
        val factor = (1.0 + rate).pow(n)
        val crf = (rate * factor) / (factor - 1.0)
        return van * crf
    }

    fun computePaybackDiscounted(i0: Double, flows: List<Double>, rate: Double): Double {
        var cum = i0
        for (t in flows.indices) {
            val pvFlow = flows[t] / (1.0 + rate).pow(t + 1)
            val prev = cum
            cum += pvFlow
            if (prev < 0 && cum >= 0 && pvFlow > 0) {
                return t + (-prev) / pvFlow
            }
        }
        return Double.POSITIVE_INFINITY
    }

    fun computeCppc(wdPct: Double, kdPct: Double, kePct: Double, taxPct: Double = 25.0): Double {
        val wd = (wdPct / 100.0).coerceIn(0.0, 1.0)
        val we = max(0.0, 1.0 - wd)
        val kd = kdPct / 100.0
        val ke = kePct / 100.0
        val t = taxPct / 100.0
        return (wd * kd * (1.0 - t) + we * ke) * 100.0
    }

    fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val tmp = y
            y = x % y
            x = tmp
        }
        return if (x == 0) 1 else x
    }

    fun lcm(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 1
        return abs(a * b) / gcd(a, b)
    }

    fun calcUnit4(
        mode: U4Mode,
        rate1: Double,
        mInput: Double,
        p: Double,
        tInput: Double,
        extra1: Double,
        extra2: Double
    ): U4Result {
        val m = max(1.0, mInput)
        val t = max(0.1, tInput)
        val labels = mutableListOf<String>()
        val seriesA = mutableListOf<Double>()
        val seriesB = mutableListOf<Double>()

        return when (mode) {
            U4Mode.NOMINAL_EFECTIVA -> {
                val j = rate1 / 100.0
                val ip = j / m
                val tea = (1.0 + ip).pow(m) - 1.0
                val totalPeriods = (m * t).roundToInt()
                val fv = p * (1.0 + ip).pow(totalPeriods)
                val yrs = ceil(t).toInt().coerceIn(1, 30)
                for (y in 0..yrs) {
                    labels.add("Año $y")
                    val valY = p * (1.0 + tea).pow(y)
                    seriesA.add(valY)
                    seriesB.add(valY - p)
                }
                U4Result(
                    formulaText = "i_p = J / m  |  TEA = (1 + i_p)^m - 1  |  F = P·(1 + i_p)^(m·t)",
                    kpis = listOf(
                        KpiMetric("Efectiva Periódica", Formatters.pct(ip * 100, 4), KpiTone.NEUTRAL),
                        KpiMetric("TEA Anual", Formatters.pct(tea * 100, 4), KpiTone.POSITIVE),
                        KpiMetric("Valor Futuro (${Formatters.number(t, 1)}a)", Formatters.money(fv), KpiTone.ACCENT)
                    ),
                    steps = listOf(
                        "1. Tasa periódica: i = ${Formatters.pct(rate1)} / ${Formatters.number(m, 0)} = ${Formatters.pct(ip * 100, 4)}.",
                        "2. TEA: (1 + ${Formatters.number(ip, 6)})^${Formatters.number(m, 0)} - 1 = ${Formatters.pct(tea * 100, 4)}.",
                        "3. Capitalización ($totalPeriods períodos): F = ${Formatters.money(p)} × (1 + i)^$totalPeriods = ${Formatters.money(fv)}."
                    ),
                    chartLabels = labels,
                    seriesA = seriesA,
                    seriesB = seriesB,
                    labelA = "Monto Futuro ($)",
                    labelB = "Interés Acumulado ($)"
                )
            }

            U4Mode.CONTINUA -> {
                val r = rate1 / 100.0
                val ann = mInput
                val fvCont = p * exp(r * t)
                val teaCont = (exp(r) - 1.0) * 100.0
                val fvAnnuity = if (abs(r) > 1e-9) ann * ((exp(r * t) - 1.0) / (exp(r) - 1.0)) else ann * t
                val yrs = ceil(t).toInt().coerceIn(1, 30)
                for (y in 0..yrs) {
                    labels.add("Año $y")
                    val valY = p * exp(r * y)
                    seriesA.add(valY)
                    seriesB.add(valY - p)
                }
                U4Result(
                    formulaText = "F = P · e^(r·t)  |  TEA = e^r - 1",
                    kpis = listOf(
                        KpiMetric("Monto Continuo", Formatters.money(fvCont), KpiTone.POSITIVE),
                        KpiMetric("TEA Continua", Formatters.pct(teaCont, 4), KpiTone.NEUTRAL),
                        KpiMetric("Futuro Anualidad", Formatters.money(fvAnnuity), KpiTone.ACCENT)
                    ),
                    steps = listOf(
                        "1. F = ${Formatters.money(p)} × e^(${Formatters.number(r, 4)} × ${Formatters.number(t, 2)}) = ${Formatters.money(fvCont)}.",
                        "2. Tasa efectiva anual equivalente: e^${Formatters.number(r, 4)} - 1 = ${Formatters.pct(teaCont, 4)}."
                    ),
                    chartLabels = labels,
                    seriesA = seriesA,
                    seriesB = seriesB,
                    labelA = "Monto Continuo ($)",
                    labelB = "Interés Acumulado ($)"
                )
            }

            U4Mode.ANTICIPADA_FLAT -> {
                val d = rate1 / 100.0
                val iEff = if (d < 1.0) d / (1.0 - d) else 0.0
                val netReceived = p * (1.0 - d)
                val flatInterest = p * d * t
                val approxFlat = if (p > 0 && t > 0) (flatInterest / (0.5 * p * t)) * 100.0 else 0.0
                val yrs = ceil(t).toInt().coerceIn(1, 15)
                for (y in 1..yrs) {
                    labels.add("Año $y")
                    seriesA.add(p * d * y)
                    seriesB.add(max(0.0, p - (p / t) * y))
                }
                U4Result(
                    formulaText = "i_vencida = d / (1 - d)  |  Desembolso = P · (1 - d)",
                    kpis = listOf(
                        KpiMetric("Efectiva Vencida", Formatters.pct(iEff * 100, 4), KpiTone.NEUTRAL),
                        KpiMetric("Desembolso Neto", Formatters.money(netReceived), KpiTone.POSITIVE),
                        KpiMetric("Tasa Real Flat Aprox.", Formatters.pct(approxFlat, 2), KpiTone.WARNING)
                    ),
                    steps = listOf(
                        "1. Si ${Formatters.pct(rate1)} es anticipada: i = d/(1-d) = ${Formatters.pct(iEff * 100, 4)}; desembolso = ${Formatters.money(netReceived)}.",
                        "2. Si es Flat anual sobre ${Formatters.money(p)} en ${Formatters.number(t, 1)}a: interés total = ${Formatters.money(flatInterest)} (real aprox. ${Formatters.pct(approxFlat, 2)})."
                    ),
                    chartLabels = labels,
                    seriesA = seriesA,
                    seriesB = seriesB,
                    labelA = "Interés Acumulado ($)",
                    labelB = "Saldo Promedio ($)"
                )
            }

            U4Mode.PERPETUA -> {
                val i = rate1 / 100.0
                val g = extra1 / 100.0
                val vpConst = if (i > 0) p / i else Double.POSITIVE_INFINITY
                val vpGrow = if (i - g > 0) p / (i - g) else Double.POSITIVE_INFINITY
                val horizon = m.roundToInt().coerceIn(1, 20)
                for (y in 1..horizon) {
                    labels.add("Año $y")
                    seriesA.add(p * (1.0 + g).pow(y - 1))
                    seriesB.add(p)
                }
                U4Result(
                    formulaText = "VP_const = A / i  |  VP_crec = A1 / (i - g)  [i > g]",
                    kpis = listOf(
                        KpiMetric("VP Constante", if (vpConst.isFinite()) Formatters.money(vpConst) else "∞", KpiTone.POSITIVE),
                        KpiMetric("VP Creciente", if (vpGrow.isFinite()) Formatters.money(vpGrow) else "No converge", KpiTone.ACCENT),
                        KpiMetric("Spread (i - g)", Formatters.pct((i - g) * 100, 2), KpiTone.NEUTRAL)
                    ),
                    steps = listOf(
                        "1. Perpetuidad constante: VP = ${Formatters.money(p)} / ${Formatters.number(i, 4)} = ${if (vpConst.isFinite()) Formatters.money(vpConst) else "∞"}.",
                        "2. Perpetuidad creciente (g=${Formatters.pct(extra1)}): ${if (vpGrow.isFinite()) Formatters.money(vpGrow) else "Requiere i > g para converger"}."
                    ),
                    chartLabels = labels,
                    seriesA = seriesA,
                    seriesB = seriesB,
                    labelA = "Flujo Creciente ($)",
                    labelB = "Flujo Constante ($)"
                )
            }

            U4Mode.MONEDA_INFLACION -> {
                val iBs = rate1 / 100.0
                val inf = extra1 / 100.0
                val deval = extra2 / 100.0
                val tc0 = max(0.0001, t)
                val realRate = (1.0 + iBs) / (1.0 + inf) - 1.0
                val equivUsd = (1.0 + iBs) / (1.0 + deval) - 1.0
                val bsEnd = p * (1.0 + iBs).pow(m)
                val tcEnd = tc0 * (1.0 + deval).pow(m)
                val usdEnd = bsEnd / tcEnd
                val horizon = m.roundToInt().coerceIn(1, 25)
                for (y in 0..horizon) {
                    labels.add("Año $y")
                    val bVal = p * (1.0 + iBs).pow(y)
                    val tcVal = tc0 * (1.0 + deval).pow(y)
                    seriesA.add(bVal / tcVal)
                    seriesB.add((p * (1.0 + realRate).pow(y)) / tc0)
                }
                U4Result(
                    formulaText = "(1 + i_real) = (1 + i_Bs)/(1 + π)  |  (1 + i_$) = (1 + i_Bs)/(1 + δ)",
                    kpis = listOf(
                        KpiMetric("Tasa Real (Fisher)", Formatters.pct(realRate * 100, 2), KpiTone.POSITIVE),
                        KpiMetric("Equiv. en USD", Formatters.pct(equivUsd * 100, 2), KpiTone.ACCENT),
                        KpiMetric("Valor Final USD", Formatters.money(usdEnd), KpiTone.NEUTRAL)
                    ),
                    steps = listOf(
                        "1. Tasa real descontando inflación (${Formatters.pct(extra1)}): ${Formatters.pct(realRate * 100, 2)}.",
                        "2. TC año ${Formatters.number(m, 0)} (deval. ${Formatters.pct(extra2)}): ${Formatters.number(tcEnd, 4)} → ${Formatters.money(usdEnd)}."
                    ),
                    chartLabels = labels,
                    seriesA = seriesA,
                    seriesB = seriesB,
                    labelA = "USD Ajustado TC",
                    labelB = "USD Real Constante"
                )
            }
        }
    }

    fun calcUnit5(
        system: U5System,
        p0Input: Double,
        iPct: Double,
        nInput: Int,
        graceInput: Int,
        g: Double
    ): U5Result {
        val p0 = max(0.0, p0Input)
        val i = iPct / 100.0
        val n = nInput.coerceIn(1, 120)
        val grace = graceInput.coerceIn(0, max(0, n - 1))

        val rows = mutableListOf<AmortizationRow>()
        var balance = p0
        var totalInterest = 0.0
        var totalAmort = 0.0
        var totalPayment = 0.0

        when (system) {
            U5System.FRANCES -> {
                val pay = if (i > 0) p0 * (i * (1.0 + i).pow(n)) / ((1.0 + i).pow(n) - 1.0) else p0 / n
                for (t in 1..n) {
                    val beg = balance
                    val interest = beg * i
                    val amort = pay - interest
                    balance = max(0.0, beg - amort)
                    totalInterest += interest
                    totalAmort += amort
                    totalPayment += pay
                    rows.add(AmortizationRow(t, beg, interest, amort, pay, balance))
                }
            }

            U5System.ALEMAN -> {
                val fixedAmort = p0 / n
                for (t in 1..n) {
                    val beg = balance
                    val interest = beg * i
                    val amort = fixedAmort
                    val pay = amort + interest
                    balance = max(0.0, beg - amort)
                    totalInterest += interest
                    totalAmort += amort
                    totalPayment += pay
                    rows.add(AmortizationRow(t, beg, interest, amort, pay, balance))
                }
            }

            U5System.GRACIA_TOTAL -> {
                val amortPeriods = max(1, n - grace)
                var activePrincipal = p0
                for (t in 1..n) {
                    val beg = balance
                    val interest = beg * i
                    if (t <= grace) {
                        balance = beg + interest
                        activePrincipal = balance
                        totalInterest += interest
                        rows.add(AmortizationRow(t, beg, interest, 0.0, 0.0, balance))
                    } else {
                        val pay = if (i > 0) {
                            activePrincipal * (i * (1.0 + i).pow(amortPeriods)) / ((1.0 + i).pow(amortPeriods) - 1.0)
                        } else {
                            activePrincipal / amortPeriods
                        }
                        val amort = pay - interest
                        balance = max(0.0, beg - amort)
                        totalInterest += interest
                        totalAmort += amort
                        totalPayment += pay
                        rows.add(AmortizationRow(t, beg, interest, amort, pay, balance))
                    }
                }
            }

            U5System.GRACIA_PARCIAL -> {
                val amortPeriods = max(1, n - grace)
                val payAfter = if (i > 0) {
                    p0 * (i * (1.0 + i).pow(amortPeriods)) / ((1.0 + i).pow(amortPeriods) - 1.0)
                } else {
                    p0 / amortPeriods
                }
                for (t in 1..n) {
                    val beg = balance
                    val interest = beg * i
                    if (t <= grace) {
                        totalInterest += interest
                        totalPayment += interest
                        rows.add(AmortizationRow(t, beg, interest, 0.0, interest, beg))
                    } else {
                        val amort = payAfter - interest
                        balance = max(0.0, beg - amort)
                        totalInterest += interest
                        totalAmort += amort
                        totalPayment += payAfter
                        rows.add(AmortizationRow(t, beg, interest, amort, payAfter, balance))
                    }
                }
            }

            U5System.GRADIENTE_ARITMETICO -> {
                val denom = if (i > 0) (1.0 - (1.0 + i).pow(-n)) / i else n.toDouble()
                val gradTerm = if (i > 0) g * (denom - n * (1.0 + i).pow(-n)) / i else g * (n * (n - 1) / 2.0) / n
                val a1 = if (denom > 0) (p0 - gradTerm) / denom else p0 / n
                for (t in 1..n) {
                    val beg = balance
                    val interest = beg * i
                    val pay = max(0.0, a1 + (t - 1) * g)
                    val amort = pay - interest
                    balance = max(0.0, beg - amort)
                    totalInterest += interest
                    totalAmort += amort
                    totalPayment += pay
                    rows.add(AmortizationRow(t, beg, interest, amort, pay, balance))
                }
            }
        }

        return U5Result(
            rows = rows,
            totalInterest = totalInterest,
            totalAmortization = totalAmort,
            totalPayment = totalPayment
        )
    }

    fun calcUnit6(
        tmarPct: Double,
        i0: Double,
        flows: List<Double>,
        lifeAInput: Int,
        vaueB: Double,
        lifeBInput: Int
    ): U6Result {
        val k = tmarPct / 100.0
        val n = max(1, flows.size)
        val van = computeVan(i0, flows, k)
        val tir = computeTir(i0, flows)
        val tirPct = if (tir.isNaN()) Double.NaN else tir * 100.0
        val vaue = computeVaue(van, k, n)
        val payback = computePaybackDiscounted(i0, flows, k)

        val lifeA = max(1, lifeAInput)
        val lifeB = max(1, lifeBInput)
        val mcmYears = min(30, lcm(lifeA, lifeB))
        val pwaMcm = if (abs(k) > 1e-9) {
            ((1.0 + k).pow(mcmYears) - 1.0) / (k * (1.0 + k).pow(mcmYears))
        } else {
            mcmYears.toDouble()
        }
        val vanMcmA = vaue * pwaMcm
        val vanMcmB = vaueB * pwaMcm
        val better = if (vaue >= vaueB) "Proyecto A" else "Alternativa B"

        val isViable = van > 0 && (tirPct.isNaN() || tirPct > tmarPct)
        val verdictMsg = if (isViable) {
            "Proyecto viable: VAN positivo (${Formatters.money(van)}) y TIR (${if (tirPct.isNaN()) "—" else Formatters.pct(tirPct)}) supera la TMAR (${Formatters.pct(tmarPct)})."
        } else {
            "Proyecto no viable bajo criterios actuales: VAN (${Formatters.money(van)}) no alcanza la rentabilidad exigida (${Formatters.pct(tmarPct)})."
        }

        val rates = mutableListOf<String>()
        val vans = mutableListOf<Double>()
        for (r in 0..40 step 2) {
            rates.add("$r%")
            vans.add(computeVan(i0, flows, r / 100.0))
        }

        return U6Result(
            van = van,
            tirPct = tirPct,
            vaue = vaue,
            paybackYears = payback,
            mcmYears = mcmYears,
            vanMcmA = vanMcmA,
            vanMcmB = vanMcmB,
            betterAlternative = better,
            isViable = isViable,
            verdictMessage = verdictMsg,
            profileRates = rates,
            profileVans = vans
        )
    }

    fun calcUnit7(
        capex: Double,
        wc: Double,
        salvage: Double,
        yearsInput: Int,
        rev: Double,
        opex: Double,
        taxPct: Double,
        debtPctInput: Double,
        kdPct: Double,
        tmarPct: Double,
        deprMethod: DeprMethod
    ): U7Result {
        val years = yearsInput.coerceIn(1, 10)
        val tax = taxPct / 100.0
        val debtPct = (debtPctInput / 100.0).coerceIn(0.0, 0.95)
        val kd = kdPct / 100.0
        val tmar = tmarPct / 100.0

        val totalInv0 = capex + wc
        val loan0 = totalInv0 * debtPct
        val equity0 = totalInv0 - loan0
        val annualAmort = loan0 / years
        var loanBalance = loan0

        val sumDigits = (years * (years + 1)) / 2.0
        val fnePuro = mutableListOf(-totalInv0)
        val fneInv = mutableListOf(-equity0)
        val deprArr = mutableListOf(0.0)
        val labels = mutableListOf("Año 0")

        for (t in 1..years) {
            labels.add("Año $t")
            val depr = when (deprMethod) {
                DeprMethod.LINEAL -> (capex - salvage) / years
                DeprMethod.SDA -> ((capex - salvage) * (years - t + 1)) / sumDigits
            }
            val ebit = rev - opex - depr
            val interest = loanBalance * kd
            val ebt = ebit - interest
            val taxes = max(0.0, ebt) * tax
            val netIncome = ebt - taxes
            val recovery = if (t == years) wc + salvage else 0.0

            val puroFlow = ebit * (1.0 - tax) + depr + recovery
            val invFlow = netIncome + depr + recovery - annualAmort

            loanBalance = max(0.0, loanBalance - annualAmort)
            deprArr.add(depr)
            fnePuro.add(puroFlow)
            fneInv.add(invFlow)
        }

        val vanPuro = computeVan(fnePuro[0], fnePuro.drop(1), tmar)
        val vanInv = computeVan(fneInv[0], fneInv.drop(1), tmar)
        val tirPuro = computeTir(fnePuro[0], fnePuro.drop(1)) * 100.0
        val tirInv = computeTir(fneInv[0], fneInv.drop(1)) * 100.0

        return U7Result(
            vanPuro = vanPuro,
            vanInversionista = vanInv,
            tirPuroPct = tirPuro,
            tirInversionistaPct = tirInv,
            yearLabels = labels,
            depreciation = deprArr,
            fnePuro = fnePuro,
            fneInversionista = fneInv
        )
    }

    fun calcUnit8(
        tmarPct: Double,
        defMv: Double,
        defCao: Double,
        defLifeInput: Int,
        retP: Double,
        retCao: Double,
        retS: Double,
        retNInput: Int,
        bcInv: Double,
        bcBen: Double,
        bcOm: Double,
        bcIPct: Double,
        bcNInput: Int
    ): U8Result {
        val tmar = tmarPct / 100.0
        val defLife = max(1, defLifeInput)
        val retN = max(1, retNInput)

        val crfDef = if (tmar > 0) (tmar * (1.0 + tmar).pow(defLife)) / ((1.0 + tmar).pow(defLife) - 1.0) else 1.0 / defLife
        val caueDef = defMv * crfDef + defCao

        val crfRet = if (tmar > 0) (tmar * (1.0 + tmar).pow(retN)) / ((1.0 + tmar).pow(retN) - 1.0) else 1.0 / retN
        val sffRet = if (tmar > 0) tmar / ((1.0 + tmar).pow(retN) - 1.0) else 1.0 / retN
        val caueRet = retP * crfRet + retCao - retS * sffRet

        val winner = if (caueRet < caueDef) "Reemplazar por Retador" else "Conservar Defensor"

        val bcI = bcIPct / 100.0
        val bcN = max(1, bcNInput)
        val pwa = if (bcI > 0) ((1.0 + bcI).pow(bcN) - 1.0) / (bcI * (1.0 + bcI).pow(bcN)) else bcN.toDouble()
        val vpBen = bcBen * pwa
        val vpOm = bcOm * pwa
        val bcConv = if (bcInv + vpOm > 0) vpBen / (bcInv + vpOm) else 0.0
        val bcMod = if (bcInv > 0) (vpBen - vpOm) / bcInv else 0.0

        return U8Result(
            caueDefensor = caueDef,
            caueRetador = caueRet,
            replaceWinner = winner,
            annualSavings = abs(caueDef - caueRet),
            vpBenefits = vpBen,
            vpOm = vpOm,
            bcConv = bcConv,
            bcMod = bcMod,
            bcViable = bcConv >= 1.0
        )
    }

    fun calcUnit9(
        tmarPct: Double,
        nInput: Int,
        budget: Double,
        alts: List<AlternativeItem>
    ): U9Result {
        val k = tmarPct / 100.0
        val n = max(1, nInput)

        val enriched = alts.map { item ->
            val flows = List(n) { item.fne }
            val van = computeVan(-item.inv, flows, k)
            val tir = computeTir(-item.inv, flows) * 100.0
            EnrichedAlternative(item, van, tir)
        }

        val sorted = enriched.sortedBy { it.item.inv }
        var champion = EnrichedAlternative(AlternativeItem(0, "No hacer nada (0)", 0.0, 0.0), 0.0, 0.0)
        val steps = mutableListOf<IncrementalStep>()

        for (cand in sorted) {
            if (cand.item.inv == 0.0 && cand.van < 0.0) continue
            val dInv = cand.item.inv - champion.item.inv
            val dFne = cand.item.fne - champion.item.fne
            if (dInv > 0.0) {
                val dFlows = List(n) { dFne }
                val dVan = computeVan(-dInv, dFlows, k)
                val dTir = computeTir(-dInv, dFlows) * 100.0
                val accepted = dVan > 0.0
                steps.add(
                    IncrementalStep(
                        challengerName = cand.item.name,
                        defenderName = champion.item.name,
                        deltaInv = dInv,
                        deltaVan = dVan,
                        deltaTirPct = dTir,
                        accepted = accepted
                    )
                )
                if (accepted) champion = cand
            } else if (cand.van > champion.van) {
                champion = cand
            }
        }

        val mCount = min(8, enriched.size)
        var bestCombo = BudgetComboResult("Ninguna", 0.0, 0.0)
        val totalCombos = 1 shl mCount
        for (mask in 0 until totalCombos) {
            var sumInv = 0.0
            var sumVan = 0.0
            val names = mutableListOf<String>()
            for (b in 0 until mCount) {
                if ((mask and (1 shl b)) != 0) {
                    sumInv += enriched[b].item.inv
                    sumVan += enriched[b].van
                    names.add(enriched[b].item.name)
                }
            }
            if (sumInv <= budget && sumVan > bestCombo.totalVan) {
                bestCombo = BudgetComboResult(
                    label = if (names.isEmpty()) "Ninguna" else names.joinToString(" + "),
                    totalInv = sumInv,
                    totalVan = sumVan
                )
            }
        }

        return U9Result(
            alternatives = enriched,
            incrementalSteps = steps,
            bestExclusiveName = champion.item.name,
            bestExclusiveVan = champion.van,
            budgetCombo = bestCombo
        )
    }

    fun calcUnit10(
        inv: Double,
        tmarPct: Double,
        nInput: Int,
        pess: Double,
        most: Double,
        opt: Double,
        sensPctInput: Double,
        iters: Int,
        seed: Int = 42
    ): U10Result {
        val k = tmarPct / 100.0
        val n = nInput.coerceIn(1, 25)
        val sensPct = (sensPctInput / 100.0).coerceIn(0.05, 0.80)
        val safeIters = iters.coerceIn(200, 5000)

        val pertMean = (pess + 4.0 * most + opt) / 6.0
        val pertStd = abs(opt - pess) / 6.0
        val vanPert = computeVan(-inv, List(n) { pertMean }, k)
        val vanBase = computeVan(-inv, List(n) { most }, k)

        val vanFneLow = computeVan(-inv, List(n) { most * (1.0 - sensPct) }, k)
        val vanFneHigh = computeVan(-inv, List(n) { most * (1.0 + sensPct) }, k)
        val vanInvLow = computeVan(-(inv * (1.0 - sensPct)), List(n) { most }, k)
        val vanInvHigh = computeVan(-(inv * (1.0 + sensPct)), List(n) { most }, k)

        val rng = Random(seed)
        val mcVans = DoubleArray(safeIters)
        var profitCount = 0
        val lowBound = minOf(pess, most, opt)
        val highBound = maxOf(pess, most, opt)
        val modeBound = most.coerceIn(lowBound, highBound)

        for (s in 0 until safeIters) {
            val u = rng.nextDouble()
            val sampleFne = if (highBound > lowBound) {
                val fc = (modeBound - lowBound) / (highBound - lowBound)
                if (u < fc) {
                    lowBound + sqrt(u * (highBound - lowBound) * (modeBound - lowBound))
                } else {
                    highBound - sqrt((1.0 - u) * (highBound - lowBound) * (highBound - modeBound))
                }
            } else {
                modeBound
            }
            val simVan = computeVan(-inv, List(n) { sampleFne }, k)
            mcVans[s] = simVan
            if (simVan > 0.0) profitCount++
        }

        val probProfit = (profitCount.toDouble() / safeIters) * 100.0
        val mcMean = mcVans.average()
        val sorted = mcVans.sortedArray()
        val p10 = sorted[((0.10 * (sorted.size - 1)).toInt()).coerceIn(0, sorted.lastIndex)]
        val p90 = sorted[((0.90 * (sorted.size - 1)).toInt()).coerceIn(0, sorted.lastIndex)]

        val minV = sorted.first()
        val maxV = sorted.last()
        val bins = 8
        val step = if (maxV > minV) (maxV - minV) / bins else 1.0
        val histLabels = List(bins) { b -> Formatters.money(minV + b * step) }
        val histCounts = IntArray(bins)
        for (v in mcVans) {
            val idx = floor((v - minV) / step).toInt().coerceIn(0, bins - 1)
            histCounts[idx]++
        }

        val sensPctLabel = Formatters.number(sensPct * 100, 0)
        return U10Result(
            pertMean = pertMean,
            pertStd = pertStd,
            vanPert = vanPert,
            vanBase = vanBase,
            mcMeanVan = mcMean,
            probProfitPct = probProfit,
            p10 = p10,
            p90 = p90,
            sensitivityLabels = listOf(
                "FNE -$sensPctLabel%",
                "Base",
                "FNE +$sensPctLabel%",
                "Inv -$sensPctLabel%",
                "Inv +$sensPctLabel%"
            ),
            sensitivityValues = listOf(vanFneLow, vanBase, vanFneHigh, vanInvLow, vanInvHigh),
            histogramLabels = histLabels,
            histogramCounts = histCounts.toList()
        )
    }

    fun calcIdeaAnalyzer(
        invInput: Double,
        tmarPct: Double,
        price: Double,
        varCost: Double,
        fixedCost: Double,
        units1Input: Double,
        growthPct: Double,
        yearsInput: Int,
        taxPctInput: Double,
        volPctInput: Double,
        seed: Int = 77
    ): IdeaResult {
        val inv = max(0.0, invInput)
        val k = tmarPct / 100.0
        val units1 = max(0.0, units1Input)
        val growth = growthPct / 100.0
        val years = yearsInput.coerceIn(1, 15)
        val tax = (taxPctInput / 100.0).coerceIn(0.0, 0.80)
        val vol = (volPctInput / 100.0).coerceIn(0.05, 0.80)

        val contribMargin = price - varCost
        val beUnits = if (contribMargin > 0) fixedCost / contribMargin else Double.POSITIVE_INFINITY
        val beSales = if (beUnits.isFinite()) beUnits * price else Double.POSITIVE_INFINITY

        val annualFlows = mutableListOf<Double>()
        val cumFlows = mutableListOf(-inv)
        var runningCum = -inv

        for (t in 1..years) {
            val qT = units1 * (1.0 + growth).pow(t - 1)
            val ebitT = qT * contribMargin - fixedCost
            val fneT = if (ebitT >= 0) ebitT * (1.0 - tax) else ebitT
            annualFlows.add(fneT)
            runningCum += fneT
            cumFlows.add(runningCum)
        }

        val van = computeVan(-inv, annualFlows, k)
        val tir = computeTir(-inv, annualFlows)
        val tirPct = if (tir.isNaN()) Double.NaN else tir * 100.0

        val rng = Random(seed)
        val sims = 1200
        var wins = 0
        for (s in 0 until sims) {
            val factor = max(0.1, 1.0 + ((rng.nextDouble() + rng.nextDouble() - 1.0) * vol))
            val simFlows = List(years) { idx ->
                val qSim = units1 * (1.0 + growth).pow(idx) * factor
                val ebitSim = qSim * contribMargin - fixedCost
                if (ebitSim >= 0) ebitSim * (1.0 - tax) else ebitSim
            }
            if (computeVan(-inv, simFlows, k) > 0.0) wins++
        }
        val probProfit = (wins.toDouble() / sims) * 100.0

        val isProfitable = van > 0 && (tirPct.isNaN() || tirPct > tmarPct)
        val isBorderline = !isProfitable && (van >= -inv * 0.15 || probProfit >= 45.0)

        val (title, tone) = when {
            isProfitable -> "IDEA RENTABLE — RECOMENDADA PARA EJECUTAR" to IdeaVerdictTone.PROFITABLE
            isBorderline -> "ZONA AJUSTADA — REVISAR PRECIOS, COSTOS O ESCALA" to IdeaVerdictTone.BORDERLINE
            else -> "NO RENTABLE BAJO SUPUESTOS ACTUALES" to IdeaVerdictTone.NOT_PROFITABLE
        }

        val recommendation = when {
            contribMargin <= 0 -> "El margen unitario es menor o igual a cero. Aumenta el precio o reduce el costo variable antes de invertir."
            van > 0 -> "La idea genera valor neto sobre la TMAR (${Formatters.pct(tmarPct)}). Valida la demanda real con un piloto controlado antes de escalar."
            else -> "Reduce la inversión inicial, optimiza costos fijos o incrementa el volumen/precio para llevar el VAN a terreno positivo."
        }

        val labels = (0..years).map { "Año $it" }
        val ratio = if (beUnits.isFinite() && beUnits > 0) units1 / beUnits else Double.NaN

        return IdeaResult(
            van = van,
            tirPct = tirPct,
            contribMargin = contribMargin,
            breakEvenUnits = beUnits,
            breakEvenSales = beSales,
            year1RatioToBreakEven = ratio,
            probProfitPct = probProfit,
            verdictTitle = title,
            verdictTone = tone,
            recommendation = recommendation,
            yearLabels = labels,
            annualFlows = listOf(0.0) + annualFlows,
            cumulativeFlows = cumFlows
        )
    }

    fun calcAnexoFactors(
        iPct: Double,
        nMaxInput: Int,
        factorType: FactorType,
        nPointInput: Int,
        amount: Double
    ): AnexoResult {
        val i = iPct / 100.0
        val nMax = nMaxInput.coerceIn(1, 60)
        val nPoint = nPointInput.coerceIn(1, 60)

        fun rowFor(nVal: Int): FactorRow {
            val powPos = (1.0 + i).pow(nVal)
            val powNeg = (1.0 + i).pow(-nVal)
            val fa = if (abs(i) > 1e-12) (powPos - 1.0) / i else nVal.toDouble()
            val af = if (abs(fa) > 1e-12) 1.0 / fa else 1.0 / nVal
            val pa = if (abs(i) > 1e-12) (1.0 - powNeg) / i else nVal.toDouble()
            val ap = if (abs(pa) > 1e-12) 1.0 / pa else 1.0 / nVal
            val pg = if (abs(i) > 1e-12) (fa - nVal) / (i * powPos) else (nVal * (nVal - 1)) / 2.0
            val ag = if (abs(pa) > 1e-12) pg / pa else (nVal - 1) / 2.0
            return FactorRow(nVal, powPos, powNeg, fa, af, pa, ap, pg, ag)
        }

        val pointFactor = rowFor(nPoint).valueFor(factorType)
        val rows = (1..nMax).map { rowFor(it) }

        return AnexoResult(
            selectedFactorValue = pointFactor,
            convertedAmount = amount * pointFactor,
            rows = rows
        )
    }
}
