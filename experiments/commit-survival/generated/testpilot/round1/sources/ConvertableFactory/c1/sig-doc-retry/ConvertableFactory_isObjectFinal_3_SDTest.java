package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * Tests the default behaviour of {@link ConvertableFactory#isObjectFinal()}.
 * The contract (see the comment in the source) states that a ConvertableFactory
 * that fully creates and populates an object should return {@code true}.
 * The base implementation of {@code ConvertableFactory} is expected to do
 * exactly that, so this test verifies that the default implementation returns
 * {@code true}.
 */
public class ConvertableFactory_isObjectFinal_3_SDTest {

    @Test
    public void testIsObjectFinal() {
        // Create a minimal concrete subclass of the (likely abstract) ConvertableFactory.
        ConvertableFactory<Object> factory = new ConvertableFactory<Object>(Object.class) {
            @Override
            public Object create(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Simple placeholder instance – the actual type is irrelevant for this test.
                return new Object();
            }

            @Override
            public void populate(JsonReader reader, JsonObject jsonObject, Resolver resolver, Object instance) {
                // No population needed for this test.
            }
        };

        // The default implementation should report that the object is final.
        assertTrue("ConvertableFactory.isObjectFinal() should return true by default", factory.isObjectFinal());
    }
}
