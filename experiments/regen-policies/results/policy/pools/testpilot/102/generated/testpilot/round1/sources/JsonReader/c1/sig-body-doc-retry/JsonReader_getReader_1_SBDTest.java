package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonReader_getReader_1_SBDTest {

    @Test
    public void testGetReader() throws Exception {
        // Arrange – a simple JSON payload and an InputStream that supplies it
        String json = "{\"a\":1}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – create a JsonReader instance using a public constructor,
        // then obtain the protected getReader method via reflection and invoke it
        JsonReader jsonReader = new JsonReader(new ReadOptions()); // use a public ctor
        Method getReaderMethod = JsonReader.class
                .getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);
        Object fastReaderObj = getReaderMethod.invoke(jsonReader, input);

        // Assert – the returned object is a Reader (FastReader) and reads the same characters
        assertNotNull("getReader should not return null", fastReaderObj);
        assertTrue("Returned object should be a java.io.Reader", fastReaderObj instanceof Reader);

        try (Reader fastReader = (Reader) fastReaderObj) {
            char[] buffer = new char[json.length()];
            int readCount = fastReader.read(buffer);
            assertEquals("FastReader should read the full JSON payload", json.length(), readCount);
            assertEquals("Content read by FastReader must match original JSON",
                    json, new String(buffer));
        }
    }
}
