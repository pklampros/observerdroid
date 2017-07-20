package net.orangevertex.observerdroid;

import android.content.Context;
import android.support.test.InstrumentationRegistry;
import android.support.test.runner.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Sample instrumented test to build upon
 */
@RunWith(AndroidJUnit4.class)
public class OverviewActivityInstrumentedTest {
    @Test
    public void useAppContext() throws Exception {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getTargetContext();

        assertEquals("net.orangevertex.observerdroid", appContext.getPackageName());
    }
}
