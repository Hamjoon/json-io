package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJson_2_SDUTest {

    @Test
    public void testToJson() throws Exception {
        // --------------------------------------------------------------------
        // 1) Verify pretty‑print output and that the stream stays open when
        //    closeStream(false) is used.
        // --------------------------------------------------------------------
        Map<String, Object> first = new LinkedHashMap<>();
        first.put("a", 1);
        first.put("b", "text");

        Map<String, Object> second = new LinkedHashMap<>();
        second.put("c", true);
        second.put("d", 3.14);

        WriteOptions prettyNoClose = new WriteOptionsBuilder()
                .prettyPrint(true)                     // produce multi‑line JSON
                .typeInfo(WriteOptions.TypeInfo.NO)   // suppress @type metadata
                .closeStream(false)                     // keep the stream open
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // first object
        JsonIo.toJson(baos, first, prettyNoClose);
        // second object – should succeed because the stream is still open
        JsonIo.toJson(baos, second, prettyNoClose);
        // manually close after both writes
        baos.close();

        String output = baos.toString("UTF-8");

        // The output should contain two JSON objects back‑to‑back.
        // Because prettyPrint is true each object starts with a newline and an opening brace.
        assertThat(output, startsWith("{\n"));
        assertThat(output, containsString("\"a\" : 1"));
        assertThat(output, containsString("\"b\" : \"text\""));
        // The second object follows immediately after the first (no extra delimiter is added by JsonIo)
        assertThat(output, containsString("\"c\" : true"));
        assertThat(output, containsString("\"d\" : 3.14"));

        // --------------------------------------------------------------------
        // 2) Verify that the default behaviour (closeStream == true) closes the
        //    stream. Use a Mockito mock to capture the close() call.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        // JsonIo will write to the mock; we don't care about the actual bytes.
        JsonIo.toJson(mockOut, first, null); // null => default WriteOptions (closeStream = true)

        // Verify that close() was invoked exactly once.
        Mockito.verify(mockOut, Mockito.times(1)).close();
    }
}
