package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SDTest {

    /** Simple POJO used for deserialization verification. */
    public static class Person {
        public String name;
        public int age;

        // Required no‑arg constructor for JsonIo
        public Person() {
        }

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
            int result = (name != null ? name.hashCode() : 0);
            result = 31 * result + age;
            return result;
        }
    }

    /** InputStream that records whether close() has been called and refuses further reads. */
    private static class TrackingInputStream extends InputStream {
        private final InputStream delegate;
        boolean closed = false;

        TrackingInputStream(InputStream delegate) {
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
        public int read(byte[] b, int off, int len) throws IOException {
            if (closed) {
                throw new IOException("Stream already closed");
            }
            return delegate.read(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }
    }

    @Test
    public void testToJava() throws Exception {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Wrap the JSON bytes in a tracking stream so we can verify that JsonIo closes it
        TrackingInputStream in = new TrackingInputStream(
                new ByteArrayInputStream(json.getBytes("UTF-8")));

        // Perform the conversion using the default ReadOptions (null)
        Person actual = JsonIo.toJava(in, null).asClass(Person.class);

        // Verify that the deserialized object matches the expected state
        Person expected = new Person("Alice", 30);
        assertEquals("Deserialized Person does not match expected", expected, actual);

        // JsonIo should have closed the stream after reading
        assertTrue("InputStream should be closed after JsonIo.toJava", in.closed);

        // Any further read attempts must fail with IOException
        try {
            in.read();
            fail("Expected IOException when reading from a closed stream");
        } catch (IOException ignored) {
            // Expected path
        }
    }
}
