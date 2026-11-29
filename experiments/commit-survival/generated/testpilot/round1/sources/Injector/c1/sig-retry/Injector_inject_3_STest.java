package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.CoreMatchers.instanceOf;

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
        // Injector's public constructor requires four arguments; the last three can be null for this test
        Injector mutableInjector = new Injector(mutableField, null, null, null);
        mutableInjector.inject(simple, "hello world");
        assertThat("The mutable field should be set to the injected value",
                simple.getValue(), is("hello world"));

        // ----- Injection on a final field should throw JsonIoException -----
        FinalField finalObj = new FinalField();
        java.lang.reflect.Field finalField = FinalField.class.getDeclaredField("value");
        Injector finalInjector = new Injector(finalField, null, null, null);
        try {
            finalInjector.inject(finalObj, "new value");
            fail("Injecting into a final field should have thrown JsonIoException");
        } catch (JsonIoException e) {
            // Expected path – verify the cause is an IllegalAccessException or similar
            assertThat(e.getCause(), instanceOf(IllegalAccessException.class));
        }
    }
}
