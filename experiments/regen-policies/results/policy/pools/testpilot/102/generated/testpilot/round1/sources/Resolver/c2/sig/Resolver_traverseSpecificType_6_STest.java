package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for the protected {@code Resolver#traverseSpecificType(JsonObject)} method.
 */
public class Resolver_traverseSpecificType_6_STest {

    /**
     * Subclass that exposes the protected {@code traverseSpecificType} method for testing.
     */
    private static class TestResolver extends Resolver {
        public Object callTraverseSpecificType(JsonObject jsonObj) {
            return super.traverseSpecificType(jsonObj);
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
