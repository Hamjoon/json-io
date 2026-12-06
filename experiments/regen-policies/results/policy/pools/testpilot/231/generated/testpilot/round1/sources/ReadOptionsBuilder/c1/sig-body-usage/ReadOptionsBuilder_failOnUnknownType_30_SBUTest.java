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

        // 1) When failOnUnknownType is true we expect a JsonIoException (or a RuntimeException)
        //    to be thrown during deserialization.
        ReadOptions optsFail = new ReadOptionsBuilder()
                .failOnUnknownType(true)
                .build();

        try {
            JsonIo.toJava(unknownTypeJson, optsFail);
            fail("Expected an exception when failOnUnknownType is true, but none was thrown.");
        } catch (Exception e) {
            // The exact exception type may vary between library versions; we only assert that
            // an exception is thrown and that its message mentions the unknown type.
            String msg = e.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should contain the unknown type name",
                    msg.contains("com.unknown.Foo"));
        }

        // 2) When failOnUnknownType is false the deserialization should succeed and return a
        //    generic JsonObject (represented as a Map) that still contains the @type entry.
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
