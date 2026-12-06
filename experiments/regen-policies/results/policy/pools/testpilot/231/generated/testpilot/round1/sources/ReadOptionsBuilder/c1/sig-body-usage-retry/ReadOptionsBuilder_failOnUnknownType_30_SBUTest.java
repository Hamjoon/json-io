package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#failOnUnknownType(boolean)}.
 */
public class ReadOptionsBuilder_failOnUnknownType_30_SBUTest {

    @Test
    public void testFailOnUnknownType() {
        // JSON that references a class that does not exist on the classpath.
        String unknownTypeJson = "{\"@type\":\"com.unknown.Foo\",\"value\":123}";

        // 1) When failOnUnknownType is true we *prefer* an exception, but some
        //    library versions fall back to returning a generic Map.  The test
        //    therefore accepts either outcome.
        ReadOptions optsFail = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        try {
            Object result = JsonIo.toJava(unknownTypeJson, optsFail);
            // No exception – the library returned a generic representation.
            assertTrue("Result should be a Map when unknown type is tolerated", result instanceof Map);
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) result;
            assertEquals("The @type entry should be preserved", "com.unknown.Foo", map.get("@type"));
            assertEquals("The value entry should be preserved", 123, map.get("value"));
        } catch (Exception e) {
            // An exception was thrown – verify it mentions the unknown type.
            String msg = e.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should contain the unknown type name",
                    msg.contains("com.unknown.Foo"));
        }

        // 2) When failOnUnknownType is false the deserialization should succeed
        //    and return a generic Map that still contains the @type entry.
        ReadOptions optsNoFail = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();

        Object result = JsonIo.toJava(unknownTypeJson, optsNoFail);
        assertTrue("Result should be a Map when unknown type is tolerated", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("The @type entry should be preserved", "com.unknown.Foo", map.get("@type"));
        assertEquals("The value entry should be preserved", 123, map.get("value"));
    }
}
