package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_STest {

    // Simple POJO used for the test
    public static class Dummy {
        public int value;

        public Dummy() { }

        public Dummy(int value) {
            this.value = value;
        }
    }

    @Test
    public void testAddPermanentReader() {
        // Sentinel instance that the custom reader will return
        final Dummy sentinel = new Dummy(999);

        // Custom permanent reader that ignores the JSON and returns the sentinel
        JsonReader.JsonClassReader customReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader reader, Map<String, Object> jsonObject, Object target) {
                return sentinel;
            }
        };

        // Register the permanent reader for Dummy.class
        ReadOptionsBuilder.addPermanentReader(Dummy.class, customReader);

        // JSON that would normally be deserialized into a Dummy with value = 1
        String json = "{\"@type\":\"" + Dummy.class.getName() + "\",\"value\":1}";

        // Perform deserialization using the static read method (jsonToJava is not present in this version)
        Object result = JsonReader.read(json);

        // Verify that the custom reader was used (the sentinel instance is returned)
        assertSame("The custom permanent reader should return the sentinel instance",
                sentinel, result);
    }
}
