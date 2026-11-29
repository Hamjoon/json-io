package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_clear_18_SBTest {

    @Test
    public void testClear() {
        JsonValue jv = new JsonValue();

        // Use reflection to set the internal fields regardless of their visibility
        try {
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.setInt(jv, 123);

            Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
            javaTypeField.setAccessible(true);
            javaTypeField.set(jv, String.class);

            Field refIdField = JsonValue.class.getDeclaredField("refId");
            refIdField.setAccessible(true);
            refIdField.set(jv, Integer.valueOf(456));
        } catch (Exception e) {
            fail("Failed to set up JsonValue fields via reflection: " + e);
        }

        // Invoke the method under test
        jv.clear();

        // Verify that the fields have been reset to their default values
        try {
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            assertEquals("id should be reset to -1 after clear()", -1, idField.getInt(jv));

            Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
            javaTypeField.setAccessible(true);
            assertNull("javaType should be null after clear()", javaTypeField.get(jv));

            Field refIdField = JsonValue.class.getDeclaredField("refId");
            refIdField.setAccessible(true);
            assertNull("refId should be null after clear()", refIdField.get(jv));
        } catch (Exception e) {
            fail("Failed to verify JsonValue fields via reflection: " + e);
        }
    }
}
