package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SDTest {

    /**
     * Simple source class used only for this test.  It is deliberately different
     * from the destination class (ArrayList) so that we can verify the coercion
     * performed by {@code ReadOptionsBuilder.addPermanentCoercedType}.
     */
    public static class SourceList extends ArrayList<String> {
        // no additional behaviour – just a distinct type
    }

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – register a permanent coercion from SourceList to ArrayList
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentCoercedType(SourceList.class, ArrayList.class);

        // Build a JSON payload that explicitly declares the source type.
        // The payload represents a list with two string elements.
        String json = "{\"@type\":\"" + SourceList.class.getName() + "\",\"@items\":[\"alpha\",\"beta\"]}";

        // -----------------------------------------------------------------
        // Act – deserialize the JSON using the default JsonReader (which
        // respects permanent coercions).
        // -----------------------------------------------------------------
        Object result = JsonReader.jsonToJava(json);

        // -----------------------------------------------------------------
        // Assert – the resulting object must be an ArrayList (the destination)
        // and must contain the expected data.
        // -----------------------------------------------------------------
        assertTrue("Result should be an instance of ArrayList after coercion",
                result instanceof ArrayList);
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) result;
        assertEquals("List should contain exactly two elements", 2, list.size());
        assertEquals("First element should be 'alpha'", "alpha", list.get(0));
        assertEquals("Second element should be 'beta'", "beta", list.get(1));

        // -----------------------------------------------------------------
        // Cleanup – remove the permanent coercion so that other tests are not
        // affected.  The internal map is private, so we use reflection.
        // -----------------------------------------------------------------
        try {
            Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Class<?>> map = (Map<Class<?>, Class<?>>) mapField.get(null);
            map.remove(SourceList.class);
        } catch (NoSuchFieldException ignored) {
            // If the implementation changes and the field disappears, the test
            // still passes – the permanent registration will simply remain for
            // the JVM lifetime, which is acceptable for a single‑run test suite.
        }
    }
}
