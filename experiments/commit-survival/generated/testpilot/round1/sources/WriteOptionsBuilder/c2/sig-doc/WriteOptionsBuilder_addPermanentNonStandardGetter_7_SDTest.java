package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SDTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // A simple class with a non‑standard getter method.
        class Sample {
            public int customGet() {
                return 42;
            }
        }

        // Ensure the static registry is clean for the purpose of this test.
        // (WriteOptionsBuilder does not expose a clear method, so we rely on the
        //  fact that the test runs in isolation.)
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "value", "customGet");

        // ----- Act -----------------------------------------------------------
        // Build a WriteOptions instance after the registration.
        WriteOptions options = new WriteOptionsBuilder().build();

        // Retrieve the internal map that holds permanent non‑standard getters.
        // The method is public in WriteOptions (as of json‑io 4.x).
        Map<Class<?>, Map<String, Accessor>> nonStandardGetters = options.getNonStandardGetters();

        // ----- Assert --------------------------------------------------------
        assertNotNull("The non‑standard getter map must not be null", nonStandardGetters);
        assertTrue("The map must contain an entry for Sample.class", nonStandardGetters.containsKey(Sample.class));

        Map<String, Accessor> classMap = nonStandardGetters.get(Sample.class);
        assertNotNull("The inner map for Sample.class must not be null", classMap);
        assertTrue("The inner map must contain the field name 'value'", classMap.containsKey("value"));

        Accessor accessor = classMap.get("value");
        assertNotNull("The accessor for field 'value' must not be null", accessor);

        // Verify that the accessor actually invokes the expected method.
        Sample instance = new Sample();
        Object result = accessor.get(instance);
        assertEquals("The accessor should return the value from customGet()", 42, result);
    }
}
