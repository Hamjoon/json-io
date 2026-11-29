package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class JsonIo_toJson_2_SDTest {

    @Test
    public void testToJson() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that JsonIo writes correct JSON to a real OutputStream
        //    and respects the closeStream option (stream stays open).
        // -----------------------------------------------------------------
        Map<String, Integer> first = new LinkedHashMap<>();
        first.put("a", 1);
        first.put("b", 2);

        Map<String, Integer> second = Collections.singletonMap("c", 3);

        // Build options that keep the stream open after each write
        WriteOptions keepOpen = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // first object
        JsonIo.toJson(baos, first, keepOpen);
        // second object – the stream must still be usable
        JsonIo.toJson(baos, second, keepOpen);

        String result = baos.toString("UTF-8");

        // The two JSON fragments should be concatenated in order
        assertThat(result, org.hamcrest.Matchers.startsWith("{\"a\":1,\"b\":2}"));
        assertThat(result, org.hamcrest.Matchers.endsWith("{\"c\":3}"));
        assertThat(result, containsString("{\"a\":1,\"b\":2}{\"c\":3}"));

        // -----------------------------------------------------------------
        // 2. Verify that when no WriteOptions are supplied the stream is closed
        //    (JsonIo should call OutputStream.close()).
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        OutputStream mockOut = mock(OutputStream.class);
        // make the mock behave like a normal stream for write(byte[])
        doAnswer(invocation -> {
            // simply pretend the write succeeded
            return null;
        }).when(mockOut).write(Mockito.<byte[]>any(), anyInt(), anyInt());

        // Use a simple object for serialization
        Map<String, String> simple = Collections.singletonMap("x", "y");

        // Call toJson with null options – default behavior should close the stream
        JsonIo.toJson(mockOut, simple, null);

        // Capture the bytes that were written
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        verify(mockOut, atLeastOnce()).write(bytesCaptor.capture(), anyInt(), anyInt());

        // Verify that the written JSON matches the expected representation
        String writtenJson = new String(bytesCaptor.getAllValues().get(0), "UTF-8");
        assertThat(writtenJson, is("{\"x\":\"y\"}"));

        // Verify that close() was invoked exactly once
        verify(mockOut, times(1)).close();
    }
}
