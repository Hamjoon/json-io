package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.EnumClassFactory;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_STest {

    // Simple enum used for the test
    private enum TestEnum { RED, GREEN, BLUE }

    @Test
    public void testNewInstance() {
        EnumClassFactory factory = new EnumClassFactory();

        // ----- happy path: valid enum name -----
        JsonObject good = new JsonObject();
        good.put("value", "GREEN");               // the JSON field used by EnumClassFactory
        Object result = factory.newInstance(TestEnum.class, good, (Resolver) null);
        assertTrue("Result should be an instance of TestEnum", result instanceof TestEnum);
        assertEquals("Enum constant should be GREEN", TestEnum.GREEN, result);

        // ----- error path: unknown enum name -----
        JsonObject bad = new JsonObject();
        bad.put("value", "YELLOW");               // not a valid constant for TestEnum
        try {
            factory.newInstance(TestEnum.class, bad, (Resolver) null);
            fail("Expected JsonIoException for unknown enum constant");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the offending value
            assertThat(e.getMessage(), Matchers.containsString("YELLOW"));
        }

        // ----- error path: missing 'value' field -----
        JsonObject missing = new JsonObject();    // empty object
        try {
            factory.newInstance(TestEnum.class, missing, (Resolver) null);
            fail("Expected JsonIoException for missing 'value' field");
        } catch (JsonIoException e) {
            // The factory should complain about the missing field
            assertThat(e.getMessage(), Matchers.containsString("value"));
        }
    }
}
