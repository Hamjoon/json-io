package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_2_Test {

    /**
     * Simple POJO used for deserialization tests.
     */
    public static class Person {

        public String name;

        public int age;

        // default constructor required by json‑io
        public Person() {
        }
    }

    /**
     * A thin wrapper around {@link ByteArrayInputStream} that records whether {@code close()}
     * has been invoked.  Used to verify the {@code closeStream} option.
     */
    private static class TrackableInputStream extends ByteArrayInputStream {

        private boolean closed = false;

        TrackableInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /* --------------------------------------------------------------
     *  4. JsonReader constructor exception handling
     *
     *  JsonReader reads from the supplied InputStream during construction.
     *  By providing an InputStream that throws an {@link IOException},
     *  we force the constructor to fail. The method should re‑throw a
     *  {@link JsonIoException} (either the original one or a wrapped one).
     * -------------------------------------------------------------- */
    private static class ExplodingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced I/O failure");
        }
    }

    @Test
    @DisplayName("toObjects throws when InputStream is null")
    void testToObjectsNullInputStream() {
        // let the method use defaults
        ReadOptions options = null;
        Class<Person> type = Person.class;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects((InputStream) null, options, type));
        assertTrue(ex.getMessage().contains("InputStream cannot be null"));
    }

    @Test
    @DisplayName("toObjects correctly deserialises JSON when readOptions is null")
    void testToObjectsWithNullReadOptions() {
        String json = "{\"name\":\"John Doe\",\"age\":42}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person result = JsonIo.toObjects(in, null, Person.class);
        assertNotNull(result);
        assertEquals("John Doe", result.name);
        assertEquals(42, result.age);
    }

    @Test
    @DisplayName("toObjects closes the stream when ReadOptions#isCloseStream is true")
    void testToObjectsClosesStreamWhenOptionSet() {
        // JSON representing a simple Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";
        TrackableInputStream in = new TrackableInputStream(json.getBytes(StandardCharsets.UTF_8));
        // Build a ReadOptions instance that requests the stream to be closed.
        // The builder API is part of json‑io; we use the public builder methods only.
        ReadOptions options = new ReadOptionsBuilder().closeStream(true).build();
        Person result = JsonIo.toObjects(in, options, Person.class);
        assertNotNull(result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
        assertTrue(in.isClosed(), "InputStream should have been closed by JsonIo");
    }

    @Test
    @DisplayName("toObjects propagates JsonIoException thrown from JsonReader constructor")
    void testToObjectsPropagatesJsonReaderConstructorException() {
        InputStream exploding = new ExplodingInputStream();
        ReadOptions options = ReadOptionsBuilder.getDefaultReadOptions();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> JsonIo.toObjects(exploding, options, String.class));
        // The message should contain the original cause's message.
        assertTrue(thrown.getCause() instanceof IOException);
        assertEquals("forced I/O failure", thrown.getCause().getMessage());
    }
}
