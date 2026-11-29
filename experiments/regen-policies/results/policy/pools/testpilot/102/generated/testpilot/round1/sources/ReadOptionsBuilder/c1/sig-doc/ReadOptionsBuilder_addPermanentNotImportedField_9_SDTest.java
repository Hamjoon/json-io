package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public int included;
        public int excluded; // this field will be marked as not imported
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // Register the field "excluded" of Sample as a permanent not‑imported field
        ReadOptionsBuilder.addPermanentNotImportedField(Sample.class, "excluded");

        // JSON that contains both fields
        String json = "{\"@type\":\"com.cedarsoftware.io.ReadOptionsBuilder_addPermanentNotImportedField_9_SDTest$Sample\",\"included\":5,\"excluded\":10}";

        // Read the JSON using the default options (which now include the permanent not‑imported field)
        Sample result = (Sample) JsonIo.read(json, new ReadOptionsBuilder().build());

        // The "included" field should be populated
        assertEquals(5, result.included);
        // The "excluded" field should remain at its default value (0) because it was excluded from import
        assertEquals(0, result.excluded);
    }
}
