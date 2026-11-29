package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDUTest {

    /**
     * Simple POJO used for the test.  It contains a non‑standard getter
     * {@code getEpochSecond()} that we will register as the accessor for the
     * logical property {@code "second"}.
     */
    public static class Sample {
        private long epochSecond;

        public Sample(long epochSecond) {
            this.epochSecond = epochSecond;
        }

        public long getEpochSecond() {
            return epochSecond;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Obtain the private static map that holds the permanent
        //     non‑standard getters.  The field name in json‑io is
        //     PERMANENT_NON_STANDARD_GETTERS.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the Sample class (important when tests run
        // in the same JVM).
        permanentMap.remove(Sample.class);

        // -----------------------------------------------------------------
        // 2.  Register the non‑standard getter.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "second", "getEpochSecond");

        // -----------------------------------------------------------------
        // 3.  Verify that the internal map now contains the expected entry.
        // -----------------------------------------------------------------
        Map<String, String> inner = permanentMap.get(Sample.class);
        assertNotNull("The inner map for Sample should have been created", inner);
        assertEquals("The method name stored for field 'second' is incorrect",
                "getEpochSecond", inner.get("second"));

        // -----------------------------------------------------------------
        // 4.  Verify that the accessor factory can retrieve an accessor for the
        //     newly registered logical property.
        // -----------------------------------------------------------------
        // Use reflection to avoid compile‑time coupling to a particular
        // AccessorFactory implementation (the class may be an interface in some
        // versions of json‑io).
        Class<?> accessorFactoryClass = Class.forName("com.cedarsoftware.io.reflect.AccessorFactory");
        Object accessorFactory = accessorFactoryClass.getMethod("getInstance").invoke(null);
        Object accessor = accessorFactoryClass
                .getMethod("getAccessor", Class.class, String.class)
                .invoke(accessorFactory, Sample.class, "second");

        assertNotNull("AccessorFactory should return a non‑null accessor for the registered field", accessor);

        // Create a Sample instance and confirm that the accessor actually invokes
        // the registered method.
        Sample sample = new Sample(42L);
        Object value = accessor.getClass().getMethod("get", Object.class).invoke(accessor, sample);
        assertEquals("Accessor should return the value produced by getEpochSecond()", 42L, value);
    }
}
