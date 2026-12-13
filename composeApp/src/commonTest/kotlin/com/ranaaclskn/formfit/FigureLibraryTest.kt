package com.ranaaclskn.formfit

import com.ranaaclskn.formfit.demo.figure.FigureLibrary
import com.ranaaclskn.formfit.demo.figure.joints
import com.ranaaclskn.formfit.model.EXERCISES
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FigureLibraryTest {
    @Test
    fun everyExerciseHasAFigure() {
        for (ex in EXERCISES) assertNotNull(FigureLibrary.get(ex.id), "figür yok: ${ex.id}")
    }

    @Test
    fun figureJointsAreFinite() {
        for (id in FigureLibrary.ids) {
            val f = FigureLibrary.get(id)!!
            for (view in listOfNotNull(f, f.dual)) for (i in 0..10) for ((k, v) in joints(view, i / 10f)) {
                assertTrue(v.x.isFinite() && v.y.isFinite(), "$id $k p=${i / 10f}")
            }
        }
    }
}
