package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#inject(Object, Object)}.
 */
public class Injector_inject_3_STest {

    /** Simple POJO with a single mutable field that matches the injected value type. */
    public static class MatchingTarget {
        private String message;               // field to be injected
        // a second field of a different type to ensure the injector picks the correct one
        private int count;
    }

    /** POJO that has no field compatible with the injected value type. */
    public static class NonMatchingTarget {
        private int number;
    }

    @Test
    public void testInject() {
        // ----- successful injection -------------------------------------------------
        MatchingTarget good = new MatchingTarget();

        // Injector is an instance class, so create an instance first
        Injector injector = new Injector();

        // inject a String – should be assigned to the 'message' field
        injector.inject(good, "hello world");

        // verify via reflection that the field was set
        try {
            Field f = MatchingTarget.class.getDeclaredField("message");
            f.setAccessible(true);
            Object value = f.get(good);
            assertEquals("hello world", value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying successful injection: " + e);
        }

        // ----- failure injection ----------------------------------------------------
        NonMatchingTarget bad = new NonMatchingTarget();

        try {
            // attempt to inject a String into an object that only has an int field
            injector.inject(bad, "won't work");
            fail("Expected JsonIoException because no compatible field exists");
        } catch (JsonIoException expected) {
            // expected path – verify the message mentions that no field could be found
            assertThat(expected.getMessage(),
                    org.hamcrest.Matchers.containsString("no field"));
        }
    }
}
