package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Injector#inject(Object, Object)}.
 */
public class Injector_inject_3_STest {

    // Simple class with a mutable private field
    private static class Simple {
        private String value;
        public String getValue() { return value; }
    }

    // Class with a final field – injection should fail and be wrapped in JsonIoException
    private static class FinalField {
        private final String value = "initial";
        public String getValue() { return value; }
    }

    @Test
    public void testInject() throws Exception {
        // ----- Successful injection on a mutable field -----
        Simple simple = new Simple();
        java.lang.reflect.Field mutableField = Simple.class.getDeclaredField("value");
        // Injector has a public constructor that accepts a Field
        Injector mutableInjector = new Injector(mutableField);
        mutableInjector.inject(simple, "hello world");
        assertThat("The mutable field should be set to the injected value",
                simple.getValue(), Matchers.is("hello world"));

        // ----- Injection on a final field should throw JsonIoException -----
        FinalField finalObj = new FinalField();
        java.lang.reflect.Field finalField = FinalField.class.getDeclaredField("value");
        Injector finalInjector = new Injector(finalField);
        try {
            finalInjector.inject(finalObj, "new value");
            fail("Injecting into a final field should have thrown JsonIoException");
        } catch (JsonIoException e) {
            // Expected path – verify the cause is an IllegalAccessException or similar
            assertThat(e.getCause(), instanceOf(IllegalAccessException.class));
        }
    }

    // Helper matcher for instance type (since Hamcrest's instanceOf is static)
    private static org.hamcrest.Matcher<Object> instanceOf(Class<?> clazz) {
        return org.hamcrest.CoreMatchers.instanceOf(clazz);
    }
}
