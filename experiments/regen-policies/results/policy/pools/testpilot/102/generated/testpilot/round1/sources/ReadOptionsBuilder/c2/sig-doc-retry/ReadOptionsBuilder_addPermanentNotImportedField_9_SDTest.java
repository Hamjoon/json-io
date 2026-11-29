package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SDTest {

    /**
     * Simple POJO used for the test. The field {@code excluded} will be added to the
     * permanent‑not‑imported list, therefore it must remain {@code null} after deserialization.
     */
    public static class Example {
        public String included;
        public String excluded;
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // Build ReadOptions that permanently excludes the "excluded" field of Example
        ReadOptions options = new ReadOptionsBuilder()
                .addPermanentNotImportedField(Example.class, "excluded")
                .build();

        // JSON that contains both fields
        String json = "{\"@type\":\"com.cedarsoftware.io.ReadOptionsBuilder_addPermanentNotImportedField_9_SDTest$Example\","
                + "\"included\":\"value1\","
                + "\"excluded\":\"value2\"}";

        // Deserialize using the options
        Object result = JsonIo.read(json, options);
        assertTrue("Result should be an instance of Example", result instanceof Example);
        Example example = (Example) result;

        // Verify that the included field is populated
        assertEquals("value1", example.included);
        // Verify that the excluded field is NOT populated (permanent not‑imported)
        assertNull("Field 'excluded' should be null because it was permanently excluded", example.excluded);
    }
}
