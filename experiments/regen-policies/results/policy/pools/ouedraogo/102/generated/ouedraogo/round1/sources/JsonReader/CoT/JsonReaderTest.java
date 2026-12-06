package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.Collection;
import java.util.List;
import com.cedarsoftware.util.ConverterOptions;
import static org.junit.Assert.*;

public class JsonReaderTest {

    /**
     * Simple {@link ReadOptions} implementation that returns safe default values.
     * It configures the reader to operate in “return Java objects” mode so that
     * the internal {@link ObjectResolver} is used (avoiding JSON‑Objects mode
     * complexities). All feature‑flags are set to {@code false} and the
     * {@code ConverterOptions} are {@code null} (the {@link Converter} can handle a
     * {@code null} options argument).
     */
    private static class SimpleReadOptions implements ReadOptions {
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
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 0; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return null; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return null; }
        @Override public JsonReader.MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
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

    /* ---------------------------------------------------------------------- */
    /*  Public method list (extracted from JsonReader)                       */
    /* ---------------------------------------------------------------------- */
    // public JsonReader(InputStream input, ReadOptions readOptions)
    // public JsonReader(InputStream input, ReadOptions readOptions, ReferenceTracker references)
    // public JsonReader(ReadOptions readOptions)
    // public JsonReader(Resolver resolver)
    // public <T> T readObject(Type rootType)
    // public Object toJava(Type rootType, Object root)
    // public Resolver getResolver()
    // public void close()

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReadObjectWithNullRootTypeReturnsNull() throws Exception {
        String json = "null";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                new SimpleReadOptions());
        Object result = reader.readObject(null);
        assertNull("readObject(null) should return null for JSON literal null", result);
        reader.close();
    }

    @Test
    public void testReadObjectStringValue() throws Exception {
        String json = "\"hello world\"";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                new SimpleReadOptions());
        String result = reader.readObject(String.class);
        assertEquals("hello world", result);
        reader.close();
    }

    @Test(expected = JsonIoException.class)
    public void testReadObjectMalformedJsonThrowsException() throws Exception {
        // Missing closing brace – parser should throw JsonIoException which is
        // propagated by readObject().
        String json = "{\"bad\":123";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                new SimpleReadOptions());
        try {
            reader.readObject(Object.class);
        } finally {
            reader.close();
        }
    }

    @Test
    public void testToJavaSimpleConversion() {
        JsonReader reader = new JsonReader(new SimpleReadOptions());
        // Converter should turn the String "123" into an Integer.
        Integer result = (Integer) reader.toJava(Integer.class, "123");
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testToJavaReturnsNullWhenRootIsNull() {
        JsonReader reader = new JsonReader(new SimpleReadOptions());
        assertNull(reader.toJava(Object.class, null));
    }

    @Test(expected = JsonIoException.class)
    public void testToJavaConversionFailureThrowsException() {
        JsonReader reader = new JsonReader(new SimpleReadOptions());
        // "notABool" cannot be converted to Boolean – Converter will throw.
        reader.toJava(Boolean.class, "notABool");
    }

    @Test
    public void testGetResolverIsNotNull() {
        JsonReader reader = new JsonReader(new SimpleReadOptions());
        Resolver resolver = reader.getResolver();
        assertNotNull("Resolver should be instantiated by the constructor", resolver);
    }

    @Test
    public void testCloseIsIdempotent() {
        JsonReader reader = new JsonReader(new SimpleReadOptions());
        // First close – should succeed.
        reader.close();
        // Second close – must not throw any exception.
        reader.close();
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case tests for the constructor overloads                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithOnlyReadOptionsCreatesReader() {
        JsonReader reader = new JsonReader(new SimpleReadOptions());
        assertNotNull(reader);
        // The internal resolver must be non‑null.
        assertNotNull(reader.getResolver());
        reader.close();
    }

    @Test
    public void testConstructorWithInputStreamAndReadOptionsCreatesReader() {
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)),
                new SimpleReadOptions());
        assertNotNull(reader);
        assertNotNull(reader.getResolver());
        reader.close();
    }

    @Test
    public void testConstructorWithInputStreamReadOptionsAndReferenceTracker() {
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)),
                new SimpleReadOptions(),
                new JsonReader.DefaultReferenceTracker());
        assertNotNull(reader);
        assertNotNull(reader.getResolver());
        reader.close();
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge cases – handling of unsupported root types in       */
    /*  “return JSON objects” mode.                                           */
    /* ---------------------------------------------------------------------- */

    private static class JsonModeReadOptions extends SimpleReadOptions {
        @Override public boolean isReturningJsonObjects() { return true; }
        @Override public boolean isReturningJavaObjects() { return false; }
    }

    @Test(expected = JsonIoException.class)
    public void testReadObjectRootTypeNotSupportedInJsonModeThrows() throws Exception {
        // JSON mode does not allow a concrete root type such as Integer.
        String json = "123";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                new JsonModeReadOptions());
        // The call should trigger verifyRootType() which will reject Integer.class.
        reader.readObject(Integer.class);
    }

    @Test
    public void testReadObjectRootTypeNullInJsonModeSucceeds() throws Exception {
        // When rootType is null JSON mode falls back to returning a JsonObject.
        String json = "{\"a\":1}";
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                new JsonModeReadOptions());
        Object result = reader.readObject(null);
        assertTrue("Result should be a JsonObject when returning JSON objects", result instanceof JsonObject);
        reader.close();
    }
}
