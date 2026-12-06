package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Tests the protected {@code JsonReader#getReader(InputStream)} method.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class JsonReader_getReader_1_SDTest {

    /**
     * Subclass of {@link JsonReader} that makes the protected {@code getReader}
     * method visible for testing.
     *
     * JsonReader does not provide a no‑arg constructor, so we invoke the
     * {@code JsonReader(Resolver)} constructor with a {@code null} resolver.
     */
    private static class TestableJsonReader extends JsonReader {
        public TestableJsonReader() {
            super((Resolver) null);
        }

        public Reader getReaderPublic(InputStream in) {
            return super.getReader(in);
        }
    }

    @Test
    public void testGetReader() throws Exception {
        // JSON payload to be read
        String json = "{\"name\":\"John Doe\",\"age\":30,\"active\":true}";
        InputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Obtain a JsonReader instance that can expose the protected method
        TestableJsonReader jsonReader = new TestableJsonReader();

        // Call the method under test
        Reader reader = jsonReader.getReaderPublic(input);
        assertNotNull("Reader should not be null", reader);

        // Verify the concrete type is JsonReader$FastReader (the internal fast reader)
        Class<?> fastReaderClass = Class.forName("com.cedarsoftware.io.JsonReader$FastReader");
        assertTrue("Returned reader should be an instance of JsonReader$FastReader",
                fastReaderClass.isInstance(reader));

        // Read all characters from the returned Reader
        StringBuilder sb = new StringBuilder();
        char[] buffer = new char[64];
        int n;
        while ((n = reader.read(buffer)) != -1) {
            sb.append(buffer, 0, n);
        }
        reader.close();

        // The content read must match the original JSON string
        assertThat(sb.toString(), is(json));
    }
}
