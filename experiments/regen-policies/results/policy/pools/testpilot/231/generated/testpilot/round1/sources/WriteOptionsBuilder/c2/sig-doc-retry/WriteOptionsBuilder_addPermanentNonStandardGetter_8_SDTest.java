package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.AccessorFactoryImpl;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDTest {

    /**
     * Simple POJO that contains a non‑standard getter method.
     */
    public static class Sample {
        public String getFooBar() {
            return "hello";
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() {
        // Before registration the accessor for the non‑standard property must be absent.
        AccessorFactory accessorFactory = AccessorFactoryImpl.getInstance();
        Accessor before = accessorFactory.getAccessor(Sample.class, "fooBar");
        assertNull("Accessor should be null before registration", before);

        // Register the non‑standard getter.
        WriteOptionsBuilder.addPermanentNonStandardGetter(Sample.class, "fooBar", "getFooBar");

        // After registration the accessor must be present and functional.
        Accessor after = accessorFactory.getAccessor(Sample.class, "fooBar");
        assertNotNull("Accessor should be present after registration", after);

        // Verify that invoking the accessor returns the expected value.
        Sample sample = new Sample();
        Object value = after.get(sample);
        assertEquals("hello", value);
    }
}
