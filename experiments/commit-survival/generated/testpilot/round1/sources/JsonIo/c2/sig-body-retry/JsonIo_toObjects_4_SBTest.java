package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SBTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person p = (Person) o;
            return age == p.age && (name == null ? p.name == null : name.equals(p.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    /**
     * InputStream that tracks whether {@code close()} has been called.
     * After being closed, any attempt to read throws an {@link IOException},
     * mimicking the behaviour of streams that cannot be used after closure.
     */
    private static class CloseTrackingInputStream extends InputStream {
        private final InputStream delegate;
        private boolean closed = false;

        CloseTrackingInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            return delegate.read();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a POJO and serialize it to JSON.
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = WriteOptionsBuilder.builder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Wrap the JSON bytes in a tracking InputStream.
        CloseTrackingInputStream trackingIn = new CloseTrackingInputStream(
                new java.io.ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));

        // Build ReadOptions that request the stream be closed after reading.
        ReadOptions readOptions = new ReadOptionsBuilder()
                .withCloseStream(true)
                .build();

        // Act – deserialize the JSON back into a Person instance.
        Person deserialized = JsonIo.toObjects(trackingIn, readOptions, Person.class);

        // Assert – the deserialized object matches the original.
        assertEquals("Deserialized object should equal the original", original, deserialized);

        // Assert – the InputStream was closed by JsonIo (as requested by the options).
        assertTrue("InputStream should be closed after toObjects", trackingIn.isClosed());

        // Verify that further reads on the closed stream throw IOException.
        try {
            trackingIn.read();
            fail("Reading from a closed stream should throw IOException");
        } catch (IOException expected) {
            // expected path
        }
    }
}
