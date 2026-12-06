package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.AccessorFactory;   // <-- corrected import
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDTest {

    /**
     * Simple POJO used for the test. It does **not** follow the JavaBeans naming convention for the
     * property {@code bar}. Instead it provides a method {@code getFoo()} that returns the value.
     */
    public static class Dummy {
        private final int value;

        public Dummy(int value) {
            this.value = value;
        }

        // non‑standard getter – the property name we will expose is "bar"
        public int getFoo() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() {
        // Before registration the AccessorFactory should not know about a "bar" accessor for Dummy
        Accessor preAccessor = AccessorFactory.getAccessor(Dummy.class, "bar");
        assertNull("No accessor should exist before registration", preAccessor);

        // Register the non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "bar", "getFoo");

        // After registration the AccessorFactory must return a non‑null accessor
        Accessor accessor = AccessorFactory.getAccessor(Dummy.class, "bar");
        assertNotNull("Accessor should be created after registration", accessor);

        // Verify that the accessor actually invokes Dummy.getFoo()
        Dummy instance = new Dummy(123);
        Object result = accessor.get(instance);
        assertEquals("Accessor should return the value from getFoo()", 123, result);
    }
}
