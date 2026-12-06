package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for the protected {@code Resolver#traverseSpecificType(JsonObject)} method.
 */
public class Resolver_traverseSpecificType_6_STest {

    /**
     * Subclass that exposes the protected {@code traverseSpecificType} method for testing
     * and provides minimal implementations of the abstract methods required by {@link Resolver}.
     */
    private static class TestResolver extends Resolver {

        /** Holds the result of the last {@code traverseSpecificType} call (used only for testing). */
        private Object lastResult;

        @Override
        public Object resolveArray(Type type, List<Object> list) {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public Object resolveMap(Type type, Map<String, Object> map) {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public Object resolveObject(Type type, JsonObject json) {
            // Not needed for this test – return null.
            return null;
        }

        /**
         * Calls the protected {@code traverseSpecificType} method and stores the result
         * so that the test can retrieve it.
         *
         * @param jsonObj the {@link JsonObject} to traverse
         * @return the object produced by {@code traverseSpecificType}
         */
        public Object callTraverseSpecificType(JsonObject jsonObj) {
            // The original method returns an {@code Object}; store and return it.
            this.lastResult = super.traverseSpecificType(jsonObj);
            return this.lastResult;
        }
    }

    @Test
    public void testTraverseSpecificType() {
        // Arrange: create a JsonObject that represents a java.util.Date with epoch time 0
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.Date");
        json.put("$val", 0L);   // epoch milliseconds

        TestResolver resolver = new TestResolver();

        // Act: invoke the protected method via the public wrapper
        Object result = resolver.callTraverseSpecificType(json);

        // Assert: the result should be a Date instance with the expected time
        assertTrue("Result should be a Date", result instanceof Date);
        assertEquals("Date should represent epoch (0 ms)", 0L, ((Date) result).getTime());
    }
}
