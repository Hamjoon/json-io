package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SBDUTest {

    @Test
    public void testToJson() throws Exception {
        // --------------------------------------------------------------------
        // 1) Verify that JSON is correctly written to a normal OutputStream.
        // --------------------------------------------------------------------
        // Use LinkedHashMap to guarantee insertion order (a then b)
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("a", 1);
        data.put("b", "text");

        // Disable class metadata so the output is a plain JSON object
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(false)      // compact output
                .addClassInfo(false)     // no @type information
                .closeStream(false)      // keep stream open for the next assertions
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, data, opts);
        String json = baos.toString("UTF-8");

        // With deterministic ordering we can assert the exact string
        assertEquals("{\"a\":1,\"b\":\"text\"}", json);

        // --------------------------------------------------------------------
        // 2) Verify that the OutputStream is closed when closeStream=true (default).
        // --------------------------------------------------------------------
        OutputStream mockOutClose = Mockito.mock(OutputStream.class);
        WriteOptions closeTrue = new WriteOptionsBuilder()
                .addClassInfo(false)   // keep output simple
                .closeStream(true)     // explicitly close after write
                .build();

        JsonIo.toJson(mockOutClose, data, closeTrue);
        // JsonWriter closes the stream via its close() method, which in turn calls OutputStream.close()
        Mockito.verify(mockOutClose, Mockito.times(1)).close();

        // --------------------------------------------------------------------
        // 3) Verify that the OutputStream is NOT closed when closeStream=false.
        // --------------------------------------------------------------------
        OutputStream mockOutNoClose = Mockito.mock(OutputStream.class);
        WriteOptions closeFalse = new WriteOptionsBuilder()
                .addClassInfo(false)   // keep output simple
                .closeStream(false)  // keep stream open for further writes
                .build();

        JsonIo.toJson(mockOutNoClose, data, closeFalse);
        Mockito.verify(mockOutNoClose, Mockito.never()).close();
    }
}
