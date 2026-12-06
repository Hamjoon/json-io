package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_STest {

    private enum SampleEnum { FIRST, SECOND }

    @Test
    public void testWriteEnumAsJsonObject() {
        // Serialize with writeEnumAsJsonObject set to true
        WriteOptions optsObject = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true)
                .build();
        String jsonObject = JsonWriter.objectToJson(SampleEnum.FIRST, optsObject);

        // When enabled, the enum should be represented as a JSON object containing a "name" field
        assertTrue("Enum should be serialized as a JSON object", jsonObject.trim().startsWith("{"));
        assertTrue("JSON should contain the enum name field", jsonObject.contains("\"name\":\"FIRST\""));
        // The output should also contain the type information (the fully‑qualified enum class name)
        assertTrue("JSON should contain type information", jsonObject.contains("@type"));

        // Serialize with writeEnumAsJsonObject set to false (default behaviour)
        WriteOptions optsString = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(false)
                .build();
        String jsonString = JsonWriter.objectToJson(SampleEnum.FIRST, optsString);

        // When disabled, the enum should be serialized as a simple quoted string
        assertEquals("Enum should be serialized as a simple string", "\"FIRST\"", jsonString);
        // No type information or object delimiters should be present
        assertFalse("JSON should not contain object delimiters", jsonString.contains("{"));
        assertFalse("JSON should not contain type information", jsonString.contains("@type"));
    }
}
