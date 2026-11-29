package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_STest {

    // Simple enum used for testing – must be visible to EnumClassFactory
    public enum TestEnum {
        ONE, TWO
    }

    @Test
    public void testNewInstance() {
        EnumClassFactory factory = new EnumClassFactory();
        Resolver resolver = Mockito.mock(Resolver.class);

        // ----- happy path: valid enum name -----
        JsonObject good = new JsonObject();
        // json‑io stores the enum name under the "@enum" key
        good.put("@enum", "ONE");

        Object result = factory.newInstance(TestEnum.class, good, resolver);
        assertEquals(TestEnum.ONE, result);

        // ----- error path: unknown enum name -----
        JsonObject bad = new JsonObject();
        bad.put("@enum", "THREE"); // not a valid constant for TestEnum

        try {
            factory.newInstance(TestEnum.class, bad, resolver);
            fail("Expected JsonIoException for unknown enum constant");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the offending value
            assertThat(e.getMessage(), Matchers.containsString("THREE"));
        }
    }
}
