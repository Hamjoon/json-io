package com.cedarsoftware.io;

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
        // Arrange: a simple JSON payload
        String json = "{\"key\":\"value\",\"num\":123}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Obtain the protected getReader(InputStream) method via reflection
        Method getReaderMethod = JsonReader.class.getDeclaredMethod("getReader", InputStream.class);
        getReaderMethod.setAccessible(true);

        // JsonReader does not have a no‑arg constructor. Use the constructor that
        // accepts an InputStream and ReadOptions. The InputStream supplied here is
        // irrelevant because we will invoke getReader with the real stream later.
        ReadOptions dummyOptions = new ReadOptions();               // default options
        InputStream dummyStream = new ByteArrayInputStream(new byte[0]);
        JsonReader readerInstance = new JsonReader(dummyStream, dummyOptions);

        // Act: invoke the protected method with the real JSON input stream
        Reader reader = (Reader) getReaderMethod.invoke(readerInstance, input);

        // Read all characters from the returned Reader
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[64];
        int read;
        while ((read = reader.read(buffer)) != -1) {
            sb.append(buffer, 0, read);
        }
        reader.close();

        // Assert: the content read from the Reader matches the original JSON string
        assertEquals("The Reader should return the exact JSON payload", json, sb.toString());
    }
}
