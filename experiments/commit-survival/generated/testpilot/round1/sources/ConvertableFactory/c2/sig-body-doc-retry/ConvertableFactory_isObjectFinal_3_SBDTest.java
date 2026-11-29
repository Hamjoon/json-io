package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * Tests the default implementation of {@link ConvertableFactory#isObjectFinal()}.
 * The base class is expected to return {@code true}. This test creates a minimal
 * anonymous subclass (the only abstract method to implement is {@code create})
 * and verifies the contract.
 */
public class ConvertableFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        // ConvertableFactory requires a Class argument in its constructor.
        ConvertableFactory<Object> factory = new ConvertableFactory<Object>(Object.class) {
            @Override
            public Object create(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // The body is irrelevant for this test; we simply need a concrete instance.
                return null;
            }
        };

        // The default implementation should always return true.
        assertTrue("ConvertableFactory.isObjectFinal() should return true by default",
                factory.isObjectFinal());
    }
}
