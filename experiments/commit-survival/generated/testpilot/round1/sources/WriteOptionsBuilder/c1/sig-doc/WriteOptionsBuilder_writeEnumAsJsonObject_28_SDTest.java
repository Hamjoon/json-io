package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import com.cedarsoftware.util.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumAsJsonObject(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SDTest {

    // Simple enum with a public field to verify serialization behaviour.
    private enum TestEnum {
        A(1), B(2);
        public int value;
        private TestEnum(int v) { this.value = v; }
    }

    @Test
    public void testWriteEnumAsJsonObject() {
        // Default behaviour – enum is written as its name (a JSON string)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        String defaultJson = JsonWriter.objectToJson(TestEnum.A, defaultBuilder.build());
        assertEquals("\"A\"", defaultJson);

        // writeEnumAsJsonObject(true) – only public fields are written (value is public)
        WriteOptionsBuilder publicOnlyBuilder = new WriteOptionsBuilder().writeEnumAsJsonObject(true);
        String publicOnlyJson = JsonWriter.objectToJson(TestEnum.A, publicOnlyBuilder.build());
        // Should be a JSON object containing the public field "value"
        assertTrue(publicOnlyJson.startsWith("{") && publicOnlyJson.endsWith("}"));
        assertThat(publicOnlyJson, Matchers.containsString("\"value\":1"));

        // writeEnumAsJsonObject(false) – all fields (including private) are written.
        // Our enum only has the public field, but the flag should still cause object output.
        WriteOptionsBuilder allFieldsBuilder = new WriteOptionsBuilder().writeEnumAsJsonObject(false);
        String allFieldsJson = JsonWriter.objectToJson(TestEnum.A, allFieldsBuilder.build());
        assertTrue(allFieldsJson.startsWith("{") && allFieldsJson.endsWith("}"));
        assertThat(allFieldsJson, Matchers.containsString("\"value\":1"));
    }
}
