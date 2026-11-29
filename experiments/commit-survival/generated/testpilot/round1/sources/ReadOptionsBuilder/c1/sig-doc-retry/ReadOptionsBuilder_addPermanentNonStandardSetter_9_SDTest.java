package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_SDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Ensure a clean state – clear any previously registered permanent
        //    non‑standard setters that might be left over from other tests.
        // -----------------------------------------------------------------
        // The permanent map lives in ReadOptions (not in the builder).
        Field permanentMapField = ReadOptions.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
        permanentMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) permanentMapField.get(null);
        permanentMap.clear();

        // -----------------------------------------------------------------
        // 2. Register a permanent non‑standard setter for Throwable.cause.
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");

        // -----------------------------------------------------------------
        // 3. Build a fresh ReadOptions instance – it should contain the mapping
        //    we just added because the builder incorporates the permanent map.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // 4. Extract the internal non‑standard setter map from the options.
        //    The field is private, so we use reflection to obtain it.
        // -----------------------------------------------------------------
        Method getNonStandardSetters = options.getClass()
                .getDeclaredMethod("getNonStandardSetters");
        getNonStandardSetters.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardSetters =
                (Map<Class<?>, Map<String, String>>) getNonStandardSetters.invoke(options);

        // -----------------------------------------------------------------
        // 5. Verify that the mapping for Throwable is present and correct.
        // -----------------------------------------------------------------
        assertNotNull("Non‑standard setter map must not be null", nonStandardSetters);
        Map<String, String> throwableMap = nonStandardSetters.get(Throwable.class);
        assertNotNull("Mapping for Throwable must exist", throwableMap);
        assertEquals("Alias for field 'cause' must be 'initCause'",
                "initCause", throwableMap.get("cause"));
    }
}
