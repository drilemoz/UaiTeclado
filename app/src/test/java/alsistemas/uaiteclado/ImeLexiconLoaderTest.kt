package alsistemas.uaiteclado

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class ImeLexiconLoaderTest {
    private fun run(base: Int = 1, cities: Int = 1, frequency: Int = 1): List<String> {
        val events = mutableListOf<String>()
        fun stage(name: String, result: Int): Int {
            events.add(name)
            if (result < 0) throw IOException(name)
            return result
        }
        ImeLexiconLoader.load(
            bundled = { stage("base", base) }, cities = { stage("cities", cities) },
            frequency = { stage("frequency", frequency) }, clearCache = { events.add("clear") },
            ready = { events.add("ready") }, failure = { kind, _ -> events.add("failure:$kind") }
        )
        return events
    }
    @Test fun allStagesInOrder() {
        assertEquals(listOf("base", "ready", "cities", "clear", "ready", "frequency", "ready"), run())
    }
    @Test fun absentBaseSkipsOptionalStages() { assertEquals(listOf("base"), run(base = 0)) }
    @Test fun failedBaseReportsAndStops() { assertEquals(listOf("base", "failure:BUNDLED"), run(base = -1)) }
    @Test fun absentCitiesStillLoadsFrequency() {
        assertEquals(listOf("base", "ready", "cities", "frequency", "ready"), run(cities = 0))
    }
    @Test fun failedCitiesStillLoadsFrequency() {
        assertEquals(listOf("base", "ready", "cities", "frequency", "ready"), run(cities = -1))
    }
    @Test fun failedFrequencyPreservesLocalBase() {
        assertEquals(listOf("base", "ready", "cities", "clear", "ready", "frequency", "failure:FREQUENCY"), run(frequency = -1))
    }
    @Test fun emptyFrequencyDoesNotNotifyReady() {
        assertEquals(listOf("base", "ready", "cities", "clear", "ready", "frequency"), run(frequency = 0))
    }
}
