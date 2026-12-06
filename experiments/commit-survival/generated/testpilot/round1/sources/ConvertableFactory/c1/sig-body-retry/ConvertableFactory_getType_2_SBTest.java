package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // A simple dummy class to use as the generic type argument.
        class Dummy {}

        // Create an anonymous concrete instance of ConvertableFactory.
        // The abstract read method is overridden with a no‑op implementation
        // because the test only cares about the getType() behavior.
        ConvertableFactory<Dummy> factory = new ConvertableFactory<Dummy>(Dummy.class) {
            // No @Override annotation – the exact signature of the abstract method
            // in ConvertableFactory may differ slightly (e.g., throws clause), and
            // removing the annotation avoids a compile‑time mismatch while still
            // providing the required implementation.
            public Dummy read(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Not needed for this test.
                return null;
            }
        };

        // Verify that getType() returns the class we supplied to the constructor.
        assertEquals(Dummy.class, factory.getType());
    }
}
