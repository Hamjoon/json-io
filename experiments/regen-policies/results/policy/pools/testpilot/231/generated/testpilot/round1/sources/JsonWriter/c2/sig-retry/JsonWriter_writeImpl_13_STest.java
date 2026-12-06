package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link JsonWriter#writeImpl(Object, boolean)} method.
 */
public class JsonWriter_writeImpl_13_STest {

    @Test
    public void testWriteImpl() throws Exception {
        // Arrange – a simple list that can be serialized without type information
        List<Integer> list = Arrays.asList(1, 2, 3);

        // Act – write without type information
        ByteArrayOutputStream baosNoType = new ByteArrayOutputStream();
        JsonWriter writerNoType = new JsonWriter(baosNoType);
        writerNoType.writeImpl(list, false);
        String jsonNoType = baosNoType.toString(StandardCharsets.UTF_8.name());

        // Assert – the output should be a plain JSON array
        assertEquals("[1,2,3]", jsonNoType);

        // Act – write with type information
        ByteArrayOutputStream baosWithType = new ByteArrayOutputStream();
        JsonWriter writerWithType = new JsonWriter(baosWithType);
        writerWithType.writeImpl(list, true);
        String jsonWithType = baosWithType.toString(StandardCharsets.UTF_8.name());

        // Assert – the output should contain the type marker used by json‑io
        assertThat(jsonWithType, Matchers.containsString("@type"));
        assertThat(jsonWithType, Matchers.containsString("java.util.ArrayList"));
    }
}
