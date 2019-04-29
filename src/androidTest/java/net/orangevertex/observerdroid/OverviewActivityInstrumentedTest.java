package net.orangevertex.observerdroid;

import android.content.Context;

/**
 * Sample instrumented test to build upon
 */
@RunWith(AndroidJUnit4.class)
class OverviewActivityInstrumentedTest {
    @Test
    public void useAppContext() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getTargetContext();

        assertEquals("net.orangevertex.observerdroid", appContext.getPackageName());
    }
}
