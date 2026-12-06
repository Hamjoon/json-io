package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_STest {

    private enum SampleEnum { ONE, TWO }

    @Test
    public void testWriteEnumAsJsonObject() {
        // Default behaviour – enum is written as a JSON string
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String defaultJson = JsonWriter.objectToJson(SampleEnum.ONE, defaultOptions);
        assertEquals("\"ONE\"", defaultJson);

        // When writeEnumAsJsonObject(true) is set, enum is written as a JSON object
        WriteOptions enumObjectOptions = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true)
                .build();
        String enumObjectJson = JsonWriter.objectToJson(SampleEnum.ONE, enumObjectOptions);

        // The JSON should contain the special _enum marker and the enum name
        assertTrue("Enum JSON should contain the _enum marker", enumObjectJson.contains("\"_enum\""));
        assertTrue("Enum JSON should contain the enum name", enumObjectJson.contains("\"name\":\"ONE\""));
        // It should not be a plain string
        assertFalse("Enum JSON should not be a plain string", enumObjectJson.equals("\"ONE\""));
    }
}
