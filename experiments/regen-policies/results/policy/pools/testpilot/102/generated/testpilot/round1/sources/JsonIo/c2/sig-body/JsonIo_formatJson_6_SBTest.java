package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBTest {

    @Test
    public void testFormatJson() {
        // a compact JSON string
        String compact = "{\"name\":\"John\",\"age\":30,\"skills\":[\"Java\",\"JUnit\"]}";

        // invoke the method under test
        String pretty = JsonIo.formatJson(compact);

        // The result should not be the same as the input (it should be pretty‑printed)
        assertNotEquals("The formatted JSON should differ from the compact input", compact, pretty);

        // The pretty‑printed JSON should contain line breaks and indentation
        assertTrue("The formatted JSON should contain line breaks", pretty.contains("\n"));
        assertTrue("The formatted JSON should contain indentation (two spaces)", pretty.contains("  \"name\""));
        assertTrue("The formatted JSON should contain the original keys", pretty.contains("\"name\""));
        assertTrue("The formatted JSON should contain the original values", pretty.contains("\"John\""));
        assertTrue("The formatted JSON should contain the array brackets on separate lines", pretty.contains("[\n"));
    }
}
