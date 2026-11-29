package com.cedarsoftware.io.factory;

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

    // Simple enum used for testing
    private enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testNewInstance() {
        EnumClassFactory factory = new EnumClassFactory();

        // ---- Successful creation -------------------------------------------------
        JsonObject good = new JsonObject();
        good.put("$enum", "ONE");               // the JSON representation used by json‑io
        Object result = factory.newInstance(SampleEnum.class, good, (Resolver) null);
        assertEquals("Enum constant should be deserialized correctly", SampleEnum.ONE, result);

        // ---- Failure when enum name is not present in the enum type ---------------
        JsonObject bad = new JsonObject();
        bad.put("$enum", "UNKNOWN");            // not a valid constant for SampleEnum
        try {
            factory.newInstance(SampleEnum.class, bad, (Resolver) null);
            fail("Expected JsonIoException because the enum name does not exist");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the unknown name
            assertThat(e.getMessage(), Matchers.containsString("UNKNOWN"));
        }
    }
}
