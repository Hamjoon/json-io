package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.HashMap;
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
        Map<String, Object> data = new HashMap<>();
        data.put("a", 1);
        data.put("b", "text");

        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(false)   // compact output
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, data, opts);
        String json = baos.toString("UTF-8");

        // The order of map entries is not guaranteed; JsonIo preserves insertion order for LinkedHashMap,
        // but for a plain HashMap the order may vary.  To keep the test deterministic we accept either order.
        assertTrue("JSON output should contain both fields",
                json.equals("{\"a\":1,\"b\":\"text\"}") || json.equals("{\"b\":\"text\",\"a\":1}"));

        // --------------------------------------------------------------------
        // 2) Verify that the OutputStream is closed when closeStream=true (default).
        // --------------------------------------------------------------------
        OutputStream mockOutClose = Mockito.mock(OutputStream.class);
        WriteOptions closeTrue = new WriteOptionsBuilder()
                .closeStream(true)   // explicitly close after write
                .build();

        JsonIo.toJson(mockOutClose, data, closeTrue);
        // JsonWriter closes the stream via its close() method, which in turn calls OutputStream.close()
        Mockito.verify(mockOutClose, Mockito.times(1)).close();

        // --------------------------------------------------------------------
        // 3) Verify that the OutputStream is NOT closed when closeStream=false.
        // --------------------------------------------------------------------
        OutputStream mockOutNoClose = Mockito.mock(OutputStream.class);
        WriteOptions closeFalse = new WriteOptionsBuilder()
                .closeStream(false)  // keep stream open for further writes
                .build();

        JsonIo.toJson(mockOutNoClose, data, closeFalse);
        Mockito.verify(mockOutNoClose, Mockito.never()).close();
    }
}
