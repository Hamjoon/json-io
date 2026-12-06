package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Minimal implementation of {@link ReadOptions} that returns sensible defaults for the
 * unit‑tests.  All boolean flags are {@code false}, numeric values are {@code 0},
 * and object‑returning methods return {@code null} (or simple empty collections where
 * required).  This avoids the need for a full‑blown configuration object while still
 * exercising the {@link JsonReader} code paths.
 */
class SimpleReadOptions implements ReadOptions {
    @Override public boolean isFloatingPointDouble() { return false; }
    @Override public boolean isFloatingPointBigDecimal() { return false; }
    @Override public boolean isFloatingPointBoth() { return false; }
    @Override public boolean isIntegerTypeLong() { return false; }
    @Override public boolean isIntegerTypeBigInteger() { return false; }
    @Override public boolean isIntegerTypeBoth() { return false; }
    @Override public boolean isAllowNanAndInfinity() { return false; }
    @Override public ClassLoader getClassLoader() { return null; }
    @Override public boolean isFailOnUnknownType() { return false; }
    @Override public Class<?> getUnknownTypeClass() { return null; }
    @Override public boolean isCloseStream() { return true; }               // close the stream after read
    @Override public int getMaxDepth() { return 0; }
    @Override public int getLruSize() { return 0; }
    @Override public String getTypeNameAlias(String typeName) { return null; }
    @Override public boolean isClassCoerced(String className) { return false; }
    @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
    @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
    @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
    @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return false; }
    @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
    @Override public JsonReader.ClassFactory getClassFactory(Class<?> c) { return null; }
    @Override public JsonReader.JsonClassReader getCustomReader(Class<?> c) { return null; }
    @Override public boolean isReturningJsonObjects() { return false; }
    @Override public boolean isReturningJavaObjects() { return true; }
    @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return null; }
    @Override public void clearCaches() {}
    @Override public Map<String, java.lang.reflect.Field> getDeepDeclaredFields(Class<?> c) { return null; }
    @Override public ConverterOptions getConverterOptions() { return null; }
    @Override public Object getCustomOption(String key) { return null; }
}

/**
 * Helper InputStream that records whether {@code close()} has been called.
 */
class TrackableInputStream extends InputStream {
    private final InputStream delegate;
    private boolean closed = false;

    TrackableInputStream(byte[] data) {
        this.delegate = new ByteArrayInputStream(data);
    }

    @Override public int read() throws IOException { return delegate.read(); }
    @Override public void close() throws IOException {
        closed = true;
        delegate.close();
    }
    boolean isClosed() { return closed; }
}

/**
 * JUnit‑4 test suite for {@link JsonReader}.
 */
public class JsonReaderTest {

    private ReadOptions defaultOptions;

    @Before
    public void setUp() {
        defaultOptions = new SimpleReadOptions();
    }

    /** --------------------------------------------------------------
     *  Public method list (extracted from JsonReader)
     *  --------------------------------------------------------------
     *  Constructors
     *    JsonReader(InputStream input, ReadOptions readOptions)
     *    JsonReader(InputStream inputStream, ReadOptions readOptions, ReferenceTracker references)
     *    JsonReader(ReadOptions readOptions)
     *
     *  Instance methods
     *    <T> T readObject(Class<T> rootType)
     *    Resolver getResolver()
     *    void close()
     * -------------------------------------------------------------- */

    /*** BASIC TESTS ***/

    @Test
    public void testConstructorWithInputStreamAndOptions() throws Exception {
        InputStream in = new ByteArrayInputStream("{\"a\":1}".getBytes("UTF-8"));
        JsonReader reader = new JsonReader(in, defaultOptions);
        assertNotNull("Reader should be created", reader);
        assertNotNull("Resolver should be non‑null", reader.getResolver());
    }

    @Test
    public void testReadObjectWithPrimitiveString() {
        String json = "\"hello world\"";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        String result = reader.readObject(String.class);
        assertEquals("hello world", result);
    }

    @Test
    public void testReadObjectWithPrimitiveBoolean() {
        String json = "true";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        Boolean result = reader.readObject(Boolean.class);
        assertTrue(result);
    }

    @Test
    public void testReadObjectWithNullRootTypeReturnsTypedPrimitive() {
        String json = "123";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        Object result = reader.readObject(null);
        // The library returns a Number (Long by default) for integer literals
        assertThat(result, anyOf(instanceOf(Long.class), instanceOf(Integer.class), instanceOf(BigInteger.class)));
    }

    @Test
    public void testReadObjectWithEmptyJsonObjectReturnsMapWhenReturningJsonObjects() {
        // Create a ReadOptions that forces JsonReader to return JsonObject maps
        ReadOptions mapOptions = new SimpleReadOptions() {
            @Override public boolean isReturningJsonObjects() { return true; }
        };
        String json = "{}";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), mapOptions);
        @SuppressWarnings("unchecked")
        Map<String, Object> result = reader.readObject(Map.class);
        assertNotNull(result);
        assertTrue("Map should be empty", result.isEmpty());
    }

    @Test
    public void testReadObjectArrayRoot() {
        String json = "[1,2,3]";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        Object[] array = reader.readObject(Object[].class);
        assertArrayEquals(new Object[]{1L, 2L, 3L}, array);
    }

    @Test
    public void testGetResolverIsNeverNull() {
        JsonReader reader = new JsonReader(new ByteArrayInputStream("{}".getBytes()), defaultOptions);
        assertNotNull(reader.getResolver());
    }

    @Test
    public void testCloseClosesUnderlyingInput() throws Exception {
        TrackableInputStream tis = new TrackableInputStream("{\"x\":1}".getBytes());
        JsonReader reader = new JsonReader(tis, defaultOptions);
        assertFalse("Stream should be open before close()", tis.isClosed());
        reader.close();
        assertTrue("Stream should be closed after close()", tis.isClosed());
    }

    /*** EDGE CASES & EXCEPTION HANDLING ***/

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullInputStreamThrowsNPE() {
        // The JsonReader code does not guard against a null InputStream;
        // passing null should result in a NPE when the FastReader tries to wrap it.
        new JsonReader(null, defaultOptions);
    }

    @Test
    public void testReadObjectRootTypeMismatchThrowsJsonIoException() {
        String json = "\"not-a-number\"";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        try {
            // Expecting a Number but the JSON is a String – this should trigger a mismatch.
            reader.readObject(Long.class);
            fail("Expected JsonIoException due to type mismatch");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Return type mismatch"));
        }
    }

    @Test
    public void testReadObjectWithMalformedJsonThrowsJsonIoException() {
        String malformed = "{unquotedKey:123}";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(malformed.getBytes()), defaultOptions);
        try {
            reader.readObject(Map.class);
            fail("Expected JsonIoException because of malformed JSON");
        } catch (JsonIoException e) {
            // The exact message depends on the parser; we only assert that it is a JsonIoException.
            assertThat(e.getMessage(), not(isEmptyOrNullString()));
        }
    }

    @Test
    public void testReadObjectWhenRootIsJsonObjectAndRootTypeIsMap() {
        // JSON with a single field; we request Map.class as the root type.
        String json = "{\"name\":\"Bob\",\"age\":30}";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        @SuppressWarnings("unchecked")
        Map<String, Object> result = reader.readObject(Map.class);
        assertNotNull(result);
        assertEquals("Bob", result.get("name"));
        // Numbers are parsed as Long by default
        assertEquals(30L, result.get("age"));
    }

    @Test
    public void testReadObjectWhenRootIsJsonObjectAndRootTypeIsCustomPojo() {
        // Simple POJO for the test
        class Person {
            public String name;
            public long age;
        }
        String json = "{\"name\":\"Alice\",\"age\":25}";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), defaultOptions);
        Person p = reader.readObject(Person.class);
        assertNotNull(p);
        assertEquals("Alice", p.name);
        assertEquals(25L, p.age);
    }

    @Test
    public void testReadObjectWithBigDecimalWhenOptionEnabled() {
        // Create a ReadOptions that enables BigDecimal handling.
        ReadOptions bigDecOptions = new SimpleReadOptions() {
            @Override public boolean isFloatingPointBigDecimal() { return true; }
        };
        String json = "12345.6789";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), bigDecOptions);
        BigDecimal bd = reader.readObject(BigDecimal.class);
        assertEquals(new BigDecimal("12345.6789"), bd);
    }

    @Test
    public void testReadObjectWithBigIntegerWhenOptionEnabled() {
        // Create a ReadOptions that enables BigInteger handling.
        ReadOptions bigIntOptions = new SimpleReadOptions() {
            @Override public boolean isIntegerTypeBigInteger() { return true; }
        };
        String json = "9876543210123456789";
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), bigIntOptions);
        BigInteger bi = reader.readObject(BigInteger.class);
        assertEquals(new BigInteger("9876543210123456789"), bi);
    }
}
