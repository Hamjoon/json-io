package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

public class Injector_getName_5_SBTest {

    // Simple class used only for obtaining a Field instance via reflection.
    private static class Dummy {
        // The field name we will verify is returned by Injector#getName()
        private String sampleField;
    }

    @Test
    public void testGetName() {
        try {
            // Obtain the Field object for Dummy.sampleField
            java.lang.reflect.Field field = Dummy.class.getDeclaredField("sampleField");

            // Json‑io's Injector does not expose a public constructor.
            // It provides a static factory method `get(Field)` that returns an Injector
            // capable of reading/writing the supplied field.
            Injector injector = Injector.get(field);

            // Verify that getName() returns the exact name of the field we supplied.
            assertEquals("sampleField", injector.getName());

        } catch (Exception e) {
            // Any unexpected exception should cause the test to fail.
            fail("Unexpected exception while testing Injector#getName(): " + e);
        }
    }
}
