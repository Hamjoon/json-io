package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConvertableFactory_getType_2_STest {

    // Simple POJO used for the test
    public static class Dummy {
        // no‑op
    }

    @Test
    public void testGetType() {
        // Create an anonymous ConvertableFactory for Dummy that simply returns a new Dummy instance.
        ConvertableFactory<Dummy> factory = new ConvertableFactory<Dummy>(Dummy.class) {
            @Override
            public Dummy create(JsonObject jsonObject, Resolver resolver) {
                // The actual creation logic is irrelevant for this test.
                return new Dummy();
            }
        };

        // Verify that getType() returns the exact class we supplied to the factory.
        assertEquals("The factory should report the Dummy class as its type",
                Dummy.class, factory.getType());
    }
}
