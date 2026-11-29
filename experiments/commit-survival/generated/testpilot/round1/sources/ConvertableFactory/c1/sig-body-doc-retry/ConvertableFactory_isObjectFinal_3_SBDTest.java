package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default and overridden behaviour of {@link ConvertableFactory#isObjectFinal()}.
 */
public class ConvertableFactory_isObjectFinal_3_SBDTest {

    @Test
    public void testIsObjectFinal() {
        // -----------------------------------------------------------------
        // 1. Default implementation – should return true
        // -----------------------------------------------------------------
        // Use a mock that calls real methods so we get the concrete default
        // implementation without having to provide the abstract methods.
        @SuppressWarnings("unchecked")
        ConvertableFactory<Object> defaultFactory =
                (ConvertableFactory<Object>) Mockito.mock(
                        ConvertableFactory.class,
                        // tell Mockito to use the real constructor (which requires the target class)
                        Mockito.withSettings()
                               .useConstructor(Object.class)
                               .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        assertTrue("The default ConvertableFactory should report the object as final",
                defaultFactory.isObjectFinal());

        // -----------------------------------------------------------------
        // 2. Overridden implementation – should return false
        // -----------------------------------------------------------------
        // Provide a concrete anonymous subclass that overrides isObjectFinal().
        ConvertableFactory<Object> overriddenFactory = new ConvertableFactory<Object>(Object.class) {
            @Override
            public Object createObject(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // No real object creation needed for this test.
                return null;
            }

            @Override
            public void populateObject(Object obj, JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // No population needed for this test.
            }

            @Override
            public boolean isObjectFinal() {
                // Custom behaviour for the test.
                return false;
            }
        };

        assertFalse("An overridden ConvertableFactory should be able to report the object as non‑final",
                overriddenFactory.isObjectFinal());
    }
}
