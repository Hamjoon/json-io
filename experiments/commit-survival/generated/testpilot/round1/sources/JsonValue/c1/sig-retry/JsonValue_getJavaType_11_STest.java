package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonValue#getJavaType()}.
 */
public class JsonValue_getJavaType_11_STest {

    @Test
    public void testGetJavaType() {
        // Arrange: create JsonValue instances with explicit java type information
        JsonValue stringValue = new TestJsonValue("hello world", String.class);
        JsonValue intValue    = new TestJsonValue(42, Integer.class);
        JsonValue customValue = new TestJsonValue(new Dummy(), Dummy.class);

        // Act & Assert: verify that getJavaType returns the exact Class supplied at construction
        assertEquals("String type should be returned", String.class, stringValue.getJavaType());
        assertEquals("Integer type should be returned", Integer.class, intValue.getJavaType());
        assertEquals("Custom type should be returned", Dummy.class, customValue.getJavaType());

        // Additional Hamcrest style check for readability
        assertThat(stringValue.getJavaType(), Matchers.sameInstance(String.class));
        assertThat(intValue.getJavaType(), Matchers.sameInstance(Integer.class));
        assertThat(customValue.getJavaType(), Matchers.sameInstance(Dummy.class));
    }

    // Simple dummy class used for a non‑primitive, non‑standard type test
    private static class Dummy {
        // no content needed
    }

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * It simply stores the supplied value and delegates {@code getJavaType()}
     * to the implementation in {@link JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {
        private Object value;

        TestJsonValue(Object value, Class<?> javaType) {
            super(value, javaType);
            this.value = value;
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }
    }
}
