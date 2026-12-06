package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonIo_toJson_2_SBDUTest {

    @Test
    public void testToJson() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that JSON is written to a real OutputStream and contains
        //    the expected data.
        // -----------------------------------------------------------------
        Map<String, Object> data = new HashMap<>();
        data.put("key", "value");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        WriteOptions defaultOptions = new WriteOptionsBuilder().build(); // closeStream = true (default)

        JsonIo.toJson(baos, data, defaultOptions);
        String json = baos.toString("UTF-8");

        assertNotNull("JSON string should not be null", json);
        // JsonIo adds type information, but the key/value pair must be present.
        assertThat(json, Matchers.containsString("\"key\""));
        assertThat(json, Matchers.containsString("\"value\""));

        // -----------------------------------------------------------------
        // 2. Verify that the OutputStream is closed when closeStream = true.
        // -----------------------------------------------------------------
        OutputStream mockOutClose = Mockito.mock(OutputStream.class);
        // JsonWriter writes using write(byte[], int, int); stub it to do nothing.
        Mockito.doNothing()
               .when(mockOutClose)
               .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        JsonIo.toJson(mockOutClose, data, defaultOptions);
        // The default options close the stream after writing.
        Mockito.verify(mockOutClose, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // 3. Verify that the OutputStream remains open when closeStream = false.
        // -----------------------------------------------------------------
        OutputStream mockOutNoClose = Mockito.mock(OutputStream.class);
        Mockito.doNothing()
               .when(mockOutNoClose)
               .write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        WriteOptions noCloseOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        JsonIo.toJson(mockOutNoClose, data, noCloseOptions);
        // The stream should NOT be closed.
        Mockito.verify(mockOutNoClose, Mockito.never()).close();
    }
}
