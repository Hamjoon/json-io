package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.FastReader;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonReader_getReader_1_SBDTest {

    @Test
    public void testGetReader() throws Exception {
        // Arrange: a simple JSON payload
        String json = "{\"key\":\"value\",\"num\":123}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act: invoke the protected getReader(InputStream) via reflection
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);

        // JsonReader is not abstract in the current library, but to be safe we create an anonymous subclass
        JsonReader readerInstance = new JsonReader() {};
        FastReader fastReader = (FastReader) getReaderMethod.invoke(readerInstance, input);

        // Read all characters from the FastReader
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[64];
        int read;
        while ((read = fastReader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        fastReader.close();

        // Assert: the content read from the FastReader matches the original JSON string
        assertEquals("The FastReader should return the exact JSON payload", json, sb.toString());
    }
}
