package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SBDUTest {

    @Test
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify JSON content and that the stream is NOT closed when
        //    closeStream(false) is supplied.
        // ------------------------------------------------------------
        Map<String, Integer> first = new LinkedHashMap<>();
        first.put("a", 1);
        first.put("b", 2);

        // Disable class‑type metadata so the output is plain JSON.
        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .closeStream(false)          // keep the stream open
                .prettyPrint(false)          // compact output for easy comparison
                .addClassInfo(false)         // omit @type information
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // first write
        JsonIo.toJson(baos, first, optsNoClose);
        String json1 = baos.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"a\":1,\"b\":2}", json1);

        // second write – should succeed because the stream was not closed
        Map<String, Integer> second = Collections.singletonMap("c", 3);
        JsonIo.toJson(baos, second, optsNoClose);
        String jsonCombined = baos.toString(StandardCharsets.UTF_8.name());

        // The second JSON is appended directly after the first one (no newline)
        assertEquals("{\"a\":1,\"b\":2}{\"c\":3}", jsonCombined);
        assertTrue("Stream should have grown after second write", jsonCombined.length() > json1.length());

        // ------------------------------------------------------------
        // 2. Verify that the default behavior (closeStream true) closes the
        //    OutputStream. Use a Mockito mock to observe the close() call.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        OutputStream mockOut = mock(OutputStream.class);
        // Use default options (null) – defaults to closeStream = true
        JsonIo.toJson(mockOut, first, null);

        // Verify that write was attempted (at least one byte array write)
        verify(mockOut, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());

        // Verify that close() was invoked exactly once
        verify(mockOut, times(1)).close();
    }
}
