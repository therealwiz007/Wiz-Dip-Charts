package com.wizlabs.wizdipcharts

import com.wizlabs.wizdipcharts.engine.DipsyAction
import com.wizlabs.wizdipcharts.engine.DipsyBrain
import com.wizlabs.wizdipcharts.engine.DipsyEvent
import com.wizlabs.wizdipcharts.engine.DipsyExpression
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every row of the handoff section 14 state table. */
class DipsyBrainTest {
    private val all = listOf(
        DipsyEvent.FirstRun, DipsyEvent.ResultCalculated, DipsyEvent.DipOutOfRange, DipsyEvent.Copied,
        DipsyEvent.NoDipsToday, DipsyEvent.FindChartHelp, DipsyEvent.NoChartMatch, DipsyEvent.YesterdaySaved,
    )

    @Test fun firstRun() = DipsyBrain.react(DipsyEvent.FirstRun).let {
        assertEquals(DipsyExpression.HAPPY, it.expression); assertEquals(DipsyAction.WAVE, it.action); assertEquals("Let's set up your tanks.", it.line)
    }
    @Test fun resultCalculatedHasNoLineAndDips300ms() = DipsyBrain.react(DipsyEvent.ResultCalculated).let {
        assertEquals(DipsyExpression.PROUD, it.expression); assertEquals(DipsyAction.DIP, it.action); assertEquals("", it.line); assertEquals(300, it.durationMs)
    }
    @Test fun outOfRange() = DipsyBrain.react(DipsyEvent.DipOutOfRange).let {
        assertEquals(DipsyExpression.WORRIED, it.expression); assertEquals(DipsyAction.SHAKE, it.action); assertEquals(240, it.durationMs)
        assertEquals("That dip is above this tank's max.", it.line)
    }
    @Test fun copied() = DipsyBrain.react(DipsyEvent.Copied).let {
        assertEquals(DipsyExpression.PROUD, it.expression); assertEquals(DipsyAction.SPARKLE, it.action); assertEquals("Copied.", it.line); assertTrue(it.durationMs <= 420)
    }
    @Test fun noDipsToday() = DipsyBrain.react(DipsyEvent.NoDipsToday).let {
        assertEquals(DipsyExpression.SLEEPY, it.expression); assertEquals(DipsyAction.NONE, it.action); assertEquals("No dips yet today.", it.line)
    }
    @Test fun findChartHelp() = DipsyBrain.react(DipsyEvent.FindChartHelp).let {
        assertEquals(DipsyExpression.THINKING, it.expression); assertEquals(DipsyAction.NONE, it.action); assertEquals("Match the tank size from your chart sheet.", it.line)
    }
    @Test fun yesterdaySaved() = DipsyBrain.react(DipsyEvent.YesterdaySaved).let {
        assertEquals(DipsyExpression.HAPPY, it.expression); assertEquals(DipsyAction.HOP, it.action); assertEquals("Yesterday's stock is saved.", it.line)
    }
    @Test fun noMatchIsWorried() = assertEquals(DipsyExpression.WORRIED, DipsyBrain.react(DipsyEvent.NoChartMatch).expression)
    @Test fun linesFitTheLimitAndOneShotsAreShort() {
        for (e in all) DipsyBrain.react(e).let { assertTrue("${e}: ${it.line}", it.line.length <= DipsyBrain.MAX_LINE); assertTrue(it.durationMs <= 420) }
    }
}
