package alsistemas.uaiteclado

import java.io.IOException

/** Ordered preload stages. Optional assets never prevent the next independent stage. */
internal object ImeLexiconLoader {
    enum class Stage { BUNDLED, FREQUENCY }

    fun load(
        bundled: () -> Int,
        cities: () -> Int,
        frequency: () -> Int,
        clearCache: () -> Unit,
        ready: () -> Unit,
        failure: (Stage, IOException) -> Unit
    ) {
        val count = try { bundled() } catch (e: IOException) {
            failure(Stage.BUNDLED, e)
            0
        }
        if (count <= 0) return
        ready()
        val cityCount = try { cities() } catch (_: IOException) { 0 }
        if (cityCount > 0) {
            clearCache()
            ready()
        }
        val frequencyCount = try { frequency() } catch (e: IOException) {
            failure(Stage.FREQUENCY, e)
            0
        }
        if (frequencyCount > 0) ready()
    }
}
