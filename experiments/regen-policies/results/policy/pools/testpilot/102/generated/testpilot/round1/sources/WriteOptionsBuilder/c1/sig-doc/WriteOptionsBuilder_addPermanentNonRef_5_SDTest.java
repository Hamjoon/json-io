package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    @Test
    public void testAddPermanentNonRef() throws Exception {
        // a simple class used only for this test
        class Dummy {}

        // obtain the internal permanent‑non‑ref set via reflection
        Set<Class<?>> permanentSet = getPermanentNonRefSet();

        // the set must not contain the class before we add it
        assertFalse("Dummy should not be present before addPermanentNonRef", permanentSet.contains(Dummy.class));

        // invoke the method under test
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);

        // after the call the class must be present in the permanent set
        assertTrue("Dummy should be present after addPermanentNonRef", permanentSet.contains(Dummy.class));
    }

    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getPermanentNonRefSet() throws Exception {
        // The WriteOptionsBuilder keeps a static Set<Class<?>> called permanentNonRefClasses.
        // Access it reflectively for verification.
        java.lang.reflect.Field field = WriteOptionsBuilder.class.getDeclaredField("permanentNonRefClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(null);
    }
}
