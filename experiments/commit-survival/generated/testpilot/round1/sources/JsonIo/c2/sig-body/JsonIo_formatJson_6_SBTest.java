package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBTest {

    @Test
    public void testFormatJson() {
        // compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":4}}";

        // expected pretty‑printed JSON (JsonPrettyPrinter uses 2‑space indentation and LF line separators)
        String ls = System.lineSeparator();
        String expected = "{" + ls +
                "  \"a\": 1," + ls +
                "  \"b\": [" + ls +
                "    2," + ls +
                "    3" + ls +
                "  ]," + ls +
                "  \"c\": {" + ls +
                "    \"d\": 4" + ls +
                "  }" + ls +
                "}";

        String actual = JsonIo.formatJson(compact);
        assertEquals("The JSON should be formatted with proper indentation and line breaks", expected, actual);
    }
}
