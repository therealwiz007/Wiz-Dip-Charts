package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.engine.DipsyExpression
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every row of the handoff section 14 state table plus the liveliness contract. */
class DipsyBrainTest {
    private val all = listOf(
        DipsyEvent.FirstRun, DipsyEvent.ResultCalculated(0.5f), DipsyEvent.ResultCalculated(0.95f), DipsyEvent.DipOutOfRange,
        DipsyEvent.InvalidInput, DipsyEvent.Waiting, DipsyEvent.Copied, DipsyEvent.Shared, DipsyEvent.NoDipsToday,
        DipsyEvent.FindChartHelp, DipsyEvent.NoChartMatch, DipsyEvent.YesterdaySaved,
    )

    @Test fun firstRun() = DipsyBrain.react(DipsyEvent.FirstRun).let {
        assertEquals(DipsyExpression.HAPPY, it.expression); assertEquals(DipsyAction.WAVE, it.action); assertEquals("Let's set up your tanks.", it.line)
    }
    @Test fun resultInRangeIsHappyAndDips300ms() = DipsyBrain.react(DipsyEvent.ResultCalculated(0.6f)).let {
        assertEquals(DipsyExpression.HAPPY, it.expression); assertEquals(DipsyAction.DIP, it.action); assertEquals("", it.line); assertEquals(300, it.durationMs)
    }
    @Test fun nearFullTankIsSurprised() {
        assertEquals(DipsyExpression.SURPRISED, DipsyBrain.react(DipsyEvent.ResultCalculated(0.9f)).expression)
        assertEquals(DipsyExpression.HAPPY, DipsyBrain.react(DipsyEvent.ResultCalculated(0.89f)).expression)
    }
    @Test fun outOfRangeIsWorriedAndShakes() = DipsyBrain.react(DipsyEvent.DipOutOfRange).let {
        assertEquals(DipsyExpression.WORRIED, it.expression); assertEquals(DipsyAction.SHAKE, it.action); assertEquals(240, it.durationMs)
        assertEquals("That dip is above this tank's max.", it.line)
    }
    @Test fun invalidIsWorriedWaitingIsCurious() {
        assertEquals(DipsyExpression.WORRIED, DipsyBrain.react(DipsyEvent.InvalidInput).expression)
        assertEquals(DipsyExpression.CURIOUS, DipsyBrain.react(DipsyEvent.Waiting).expression)
    }
    @Test fun copied() = DipsyBrain.react(DipsyEvent.Copied).let {
        assertEquals(DipsyExpression.PROUD, it.expression); assertEquals(DipsyAction.SPARKLE, it.action); assertEquals("Copied.", it.line); assertTrue(it.durationMs <= 420)
    }
    @Test fun sharedIsExcited() = assertEquals(DipsyExpression.EXCITED, DipsyBrain.react(DipsyEvent.Shared).expression)
    @Test fun noDipsToday() = DipsyBrain.react(DipsyEvent.NoDipsToday).let {
        assertEquals(DipsyExpression.SLEEPY, it.expression); assertEquals(DipsyAction.NONE, it.action); assertEquals("No dips yet today.", it.line)
    }
    @Test fun findChartHelp() = DipsyBrain.react(DipsyEvent.FindChartHelp).let {
        assertEquals(DipsyExpression.THINKING, it.expression); assertEquals(DipsyAction.NONE, it.action); assertEquals("Match the tank size from your chart sheet.", it.line)
    }
    @Test fun noMatchIsSad() = assertEquals(DipsyExpression.SAD, DipsyBrain.react(DipsyEvent.NoChartMatch).expression)
    @Test fun yesterdaySaved() = DipsyBrain.react(DipsyEvent.YesterdaySaved).let {
        assertEquals(DipsyExpression.HAPPY, it.expression); assertEquals(DipsyAction.HOP, it.action); assertEquals("Yesterday's stock is saved.", it.line)
    }
    @Test fun linesFitTheLimitAndOneShotsAreShort() {
        for (e in all) DipsyBrain.react(e).let { assertTrue("${e}: ${it.line}", it.line.length <= DipsyBrain.MAX_LINE); assertTrue(it.durationMs <= 600) }
    }
    @Test fun atLeastEightEmotionsAreUsed() {
        val used = (all.map { DipsyBrain.react(it).expression } + DipsyBrain.tapPool.map { it.expression }).toSet()
        assertTrue("used=$used", used.size >= 8)
        assertEquals(11, DipsyExpression.values().size)
    }
    @Test fun tapPoolHasFourDifferentReactionsAndCycles() {
        assertTrue(DipsyBrain.tapPool.size >= 4)
        assertEquals(DipsyBrain.tapPool.size, DipsyBrain.tapPool.map { it.action }.toSet().size)
        val seq = (1..8).map { DipsyBrain.tapReaction(it) }
        assertEquals(seq.take(4), seq.drop(4))
        assertTrue(seq.take(4).all { it.durationMs <= 600 })
    }
}
