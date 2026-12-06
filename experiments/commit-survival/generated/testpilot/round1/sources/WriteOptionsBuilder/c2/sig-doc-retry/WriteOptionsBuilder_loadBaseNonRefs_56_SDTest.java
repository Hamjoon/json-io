package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_loadBaseNonRefs_56_SDTest {

    /**
     * Verify that {@code WriteOptionsBuilder.loadBaseNonRefs()} correctly populates the internal
     * set of non‑referenceable (immutable) classes.
     *
     * The test uses reflection to:
     *   1. Reset the internal collection to an empty {@code Set}.
     *   2. Invoke the private static {@code loadBaseNonRefs()} method.
     *   3. Retrieve the populated collection and assert that it contains a known immutable class
     *      (e.g., {@link String}) and does not contain a mutable class (e.g., {@link java.util.ArrayList}).
     */
    @Test
    public void testLoadBaseNonRefs() throws Exception {
        // --------------------------------------------------------------------
        // 1. Locate the private static field that holds the non‑reference classes.
        //    The field name may differ between library versions, so we try the
        //    two most likely names.
        // --------------------------------------------------------------------
        Field nonRefsField;
        try {
            nonRefsField = WriteOptionsBuilder.class.getDeclaredField("baseNonRefs");
        } catch (NoSuchFieldException ignored) {
            // fallback to the constant‑style name used in older releases
            nonRefsField = WriteOptionsBuilder.class.getDeclaredField("BASE_NON_REFS");
        }
        nonRefsField.setAccessible(true);

        // --------------------------------------------------------------------
        // 2. Reset the field to an empty set to guarantee a clean start.
        //    The field is declared as `static final Set<...>`, therefore we
        //    cannot reassign it. Instead we clear the existing Set instance.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Set<Class<?>> currentSet = (Set<Class<?>>) nonRefsField.get(null);
        currentSet.clear();

        // --------------------------------------------------------------------
        // 3. Invoke the static method that loads the definitions from the
        //    resource file (nonRefs.txt). The method is package‑private, so we
        //    obtain it via reflection and make it accessible.
        // --------------------------------------------------------------------
        Method loadMethod = WriteOptionsBuilder.class.getDeclaredMethod("loadBaseNonRefs");
        loadMethod.setAccessible(true);
        loadMethod.invoke(null);

        // --------------------------------------------------------------------
        // 4. Retrieve the populated set and perform assertions.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Set<Class<?>> loaded = (Set<Class<?>>) nonRefsField.get(null);
        assertNotNull("The non‑reference set should not be null after loading.", loaded);
        assertTrue("The set should contain java.lang.String as a known immutable type.",
                loaded.contains(String.class));
        assertFalse("The set should not contain java.util.ArrayList (a mutable type).",
                loaded.contains(java.util.ArrayList.class));
    }
}
