package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.TypeReference;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SBDUTest {

    @Test
    public void testToJson() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify that JSON is correctly written to the stream and
        //    that the stream remains open when closeStream = false.
        // ------------------------------------------------------------
        Map<String, Integer> original = new HashMap<>();
        original.put("alpha", 42);
        original.put("beta", 7);

        WriteOptions optsNoClose = new WriteOptionsBuilder()
                .closeStream(false)          // keep the stream open
                .build();

        ByteArrayOutputStream baosOpen = new ByteArrayOutputStream();
        OutputStream spyOpen = Mockito.spy(baosOpen);

        JsonIo.toJson(spyOpen, original, optsNoClose);

        // the stream must NOT have been closed
        verify(spyOpen, never()).close();

        // the JSON written must be deserializable back to the original map
        String jsonOpen = baosOpen.toString(StandardCharsets.UTF_8.name());
        @SuppressWarnings("unchecked")
        Map<String, Integer> roundTripOpen = JsonIo.fromJson(
                jsonOpen,
                new TypeReference<Map<String, Integer>>() {}.getType()
        );
        assertEquals("Round‑trip map should equal original", original, roundTripOpen);

        // ------------------------------------------------------------
        // 2. Verify that the default options close the stream after writing.
        // ------------------------------------------------------------
        ByteArrayOutputStream baosClosed = new ByteArrayOutputStream();
        OutputStream spyClosed = Mockito.spy(baosClosed);

        // passing null uses the default WriteOptions (closeStream = true)
        JsonIo.toJson(spyClosed, original, null);

        // the stream must have been closed exactly once
        verify(spyClosed, times(1)).close();

        // the JSON written must also be deserializable back to the original map
        String jsonClosed = baosClosed.toString(StandardCharsets.UTF_8.name());
        @SuppressWarnings("unchecked")
        Map<String, Integer> roundTripClosed = JsonIo.fromJson(
                jsonClosed,
                new TypeReference<Map<String, Integer>>() {}.getType()
        );
        assertEquals("Round‑trip map with default options should equal original", original, roundTripClosed);
    }
}
