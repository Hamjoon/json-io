package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotCustomReadClass_8_SDTest {

    /** Simple class that is not part of the library's defaults. */
    private static class DummyClass {}

    /**
     * Helper that returns a {@link Field} from {@code clazz}.  The library
     * historically renamed the static permanent set from
     * {@code permanentNotCustomReadClasses} to {@code PERMANENT_NOT_CUSTOM_READ_CLASSES}.
     * This method tries both names (and makes the field accessible) so the test
     * works against any version of the library.
     */
    private static Field getStaticPermanentSetField() throws NoSuchFieldException {
        try {
            Field f = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NOT_CUSTOM_READ_CLASSES");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            // fall‑back to the older name used in earlier releases
            Field f = ReadOptionsBuilder.class.getDeclaredField("permanentNotCustomReadClasses");
            f.setAccessible(true);
            return f;
        }
    }

    /**
     * Helper that returns the instance field that holds the per‑builder
     * “not‑custom‑read” class set.  Older versions used {@code notCustomReadClasses},
     * newer ones {@code NOT_CUSTOM_READ_CLASSES}.  The method tries both.
     */
    private static Field getBuilderSetField() throws NoSuchFieldException {
        try {
            Field f = ReadOptionsBuilder.class.getDeclaredField("notCustomReadClasses");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) {
            Field f = ReadOptionsBuilder.class.getDeclaredField("NOT_CUSTOM_READ_CLASSES");
            f.setAccessible(true);
            return f;
        }
    }

    @Test
    public void testAddPermanentNotCustomReadClass() throws Exception {
        // -----------------------------------------------------------------
        // 1. Clean any previous registration of DummyClass (test isolation)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) getStaticPermanentSetField().get(null);
        permanentSet.remove(DummyClass.class);   // ensure a clean start

        // -----------------------------------------------------------------
        // 2. Call the static method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNotCustomReadClass(DummyClass.class);

        // -----------------------------------------------------------------
        // 3. Verify that the class is now present in the permanent set
        // -----------------------------------------------------------------
        assertTrue("DummyClass should be in the permanent not‑custom set",
                permanentSet.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 4. Verify that a newly created builder inherits the permanent entry
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        @SuppressWarnings("unchecked")
        Set<Class<?>> builderSet = (Set<Class<?>>) getBuilderSetField().get(builder);

        assertNotNull("Builder's not‑custom set must not be null", builderSet);
        assertTrue("Builder should contain DummyClass from the permanent list",
                builderSet.contains(DummyClass.class));

        // -----------------------------------------------------------------
        // 5. Clean up – remove the test class from the permanent set so it
        //    does not affect other tests.
        // -----------------------------------------------------------------
        permanentSet.remove(DummyClass.class);
    }
}
