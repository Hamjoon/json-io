package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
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
        /*
         * In the current version of json‑io the field that stores the permanent
         * non‑reference classes is named PERMANENT_NON_REF_CLASSES (all caps).
         * Older versions used the name permanentNonRefClasses.  To keep the test
         * robust we try both names and, as a last resort, fall back to the first
         * Set‑typed static field we can find.
         */
        Class<?> clazz = WriteOptionsBuilder.class;
        Field field;

        try {
            field = clazz.getDeclaredField("PERMANENT_NON_REF_CLASSES");
        } catch (NoSuchFieldException e1) {
            try {
                field = clazz.getDeclaredField("permanentNonRefClasses");
            } catch (NoSuchFieldException e2) {
                // Find any static Set<Class<?>> field as a safety net
                field = null;
                for (Field f : clazz.getDeclaredFields()) {
                    if (Set.class.isAssignableFrom(f.getType())) {
                        // crude generic check – the field should hold Class objects
                        field = f;
                        break;
                    }
                }
                if (field == null) {
                    throw new IllegalStateException("Unable to locate the permanent non‑ref class set in WriteOptionsBuilder");
                }
            }
        }

        field.setAccessible(true);
        return (Set<Class<?>>) field.get(null);
    }
}
