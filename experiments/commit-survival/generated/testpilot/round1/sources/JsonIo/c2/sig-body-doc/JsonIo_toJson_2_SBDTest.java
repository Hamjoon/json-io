package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBDTest {

    @Test
    public void testToJson() throws Exception {
        // Prepare a deterministic map so the JSON order is predictable
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        String expectedJson = "{\"a\":1,\"b\":2}";

        // ---------- Scenario 1: default WriteOptions (null) -> stream should be closed ----------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        OutputStream spyOut1 = Mockito.spy(baos1);

        // invoke the method under test
        JsonIo.toJson(spyOut1, map, null);

        // verify that close() was called exactly once
        Mockito.verify(spyOut1, Mockito.times(1)).close();

        // verify the JSON output
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());
        assertEquals("JSON output with default options does not match", expectedJson, json1);

        // ---------- Scenario 2: WriteOptions with closeStream(false) -> stream should stay open ----------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        OutputStream spyOut2 = Mockito.spy(baos2);

        // Build WriteOptions that keep the stream open
        WriteOptions options = WriteOptionsBuilder.builder()
                .closeStream(false)
                .build();

        JsonIo.toJson(spyOut2, map, options);

        // verify that close() was never called
        Mockito.verify(spyOut2, Mockito.never()).close();

        // verify the JSON output is the same
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());
        assertEquals("JSON output with closeStream(false) does not match", expectedJson, json2);
    }
}
