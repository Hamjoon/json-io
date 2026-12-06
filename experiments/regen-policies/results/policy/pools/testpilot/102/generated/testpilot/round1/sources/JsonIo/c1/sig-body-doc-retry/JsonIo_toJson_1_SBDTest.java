package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_SBDTest {

    @Test
    public void testToJson() {
        // -------------------------------------------------
        // 1) Serialize a simple LinkedHashMap with type‑info suppressed
        // -------------------------------------------------
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("number", 42);
        data.put("text", "hello");

        WriteOptions noTypeInfo = new WriteOptionsBuilder()
                .showTypeInfo(false)   // suppress @type metadata
                .build();

        String jsonDefault = JsonIo.toJson(data, noTypeInfo);
        // Expected compact JSON without any type metadata
        assertEquals("{\"number\":42,\"text\":\"hello\"}", jsonDefault);

        // -------------------------------------------------
        // 2) Serialize the same map with pretty‑print enabled and type‑info suppressed
        // -------------------------------------------------
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)      // enable pretty printing
                .showTypeInfo(false)    // suppress @type metadata
                .build();

        String jsonPretty = JsonIo.toJson(data, prettyOptions);

        // The pretty‑printed JSON must contain line‑breaks and indentation
        assertTrue("Pretty JSON should contain line breaks", jsonPretty.contains("\n"));
        assertTrue("Pretty JSON should contain indentation spaces", jsonPretty.contains("  "));

        // The content (ignoring whitespace) must still represent the same data
        String compactFromPretty = jsonPretty.replaceAll("\\s+", "");
        assertEquals(jsonDefault, compactFromPretty);
    }
}
