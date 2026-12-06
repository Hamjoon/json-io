package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#inject(Object, Object)} focusing on the null‑object guard.
 */
public class Injector_inject_3_SBTest {

    /**
     * Simple concrete subclass of {@link Injector} that supplies a field name for error messages.
     */
    private static class TestInjector extends Injector {
        private final String fieldName;

        TestInjector(String fieldName) {
            // Use the constructor Injector(Field, String, String, boolean)
            // Passing null for the Field, the supplied name for both name and display name,
            // and false for the boolean flag (e.g., isStatic) – values are irrelevant for this test.
            super(null, fieldName, fieldName, false);
            this.fieldName = fieldName;
        }

        @Override
        public String getName() {
            return fieldName;
        }

        @Override
        public String getDisplayName() {
            return fieldName;
        }
    }

    @Test
    public void testInject() {
        Injector injector = new TestInjector("myTestField");

        try {
            injector.inject(null, "anyValue");
            fail("Expected JsonIoException to be thrown when target object is null");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the field name supplied by the test injector.
            assertThat(e.getMessage(), Matchers.containsString("myTestField"));
        }
    }
}
