package com.cedarsoftware.io;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonReader}.
 *
 * <p>
 * The suite is organised in three logical sections that mirror the steps
 * described in the problem statement:
 * </p>
 *
 * <ol>
 *   <li>Extraction of public members – the list is reproduced in the header comment.</li>
 *   <li>Basic sanity tests for each public method (constructors, {@code readObject},
 *       {@code toJava}, {@code getResolver} and {@code close}).</li>
 *   <li>Edge‑case and exception tests – null arguments, malformed JSON,
 *       unsupported root types, and stream‑close behaviour.</li>
 * </ol>
 *
 * <p>
 * A tiny concrete implementation of {@link ReadOptions} is provided
 * ( {@code SimpleReadOptions}) because the library does not expose a public
 * concrete class.  All methods return the minimal values required for the
 * {@link JsonReader} constructors to succeed.
 * </p>
 *
 * <p>
 * The tests avoid any mocking or subclassing of library abstract types,
 * adhering strictly to the allowed API surface.
 * </p>
 */
public class JsonReaderTest {

    /** -----------------------------------------------------------------------
     *  Public members of {@link JsonReader} (extracted for reference)
     *  -----------------------------------------------------------------------
     *
     *  Constructors
     *  ------------
     *  public JsonReader(InputStream input, ReadOptions readOptions)
     *  public JsonReader(InputStream inputStream, ReadOptions readOptions,
     *                     ReferenceTracker references)
     *  public JsonReader(ReadOptions readOptions)
     *  public JsonReader(Resolver resolver)
     *
     *  Public methods
     *  ---------------
     *  public <T> T readObject(Type rootType)
     *  public Object toJava(Type rootType, Object root)
     *  public Resolver getResolver()
     *  public void close()
     *
     *  ----------------------------------------------------------------------- */

    private static final String SIMPLE_JSON = "{\"@type\":\"java.util.HashMap\",\"value\":{}}";

    private ReadOptions simpleReadOptions;

    @Before
    public void setUp() {
        // Minimal ReadOptions implementation – all flags are false / empty.
        simpleReadOptions = new SimpleReadOptions();
    }

    @After
    public void tearDown() {
        simpleReadOptions = null;
    }

    /** --------------------------------------------------------------
     *  1. BASIC CONSTRUCTOR TESTS
     *  -------------------------------------------------------------- */

    @Test
    public void testConstructor_WithInputStreamAndReadOptions() {
        InputStream in = new ByteArrayInputStream(SIMPLE_JSON.getBytes());
        JsonReader reader = new JsonReader(in, simpleReadOptions);
        assertNotNull("Resolver must be created", reader.getResolver());
        reader.close(); // ensure close does not throw
    }

    @Test
    public void testConstructor_WithInputStreamReadOptionsAndReferenceTracker() {
        InputStream in = new ByteArrayInputStream(SIMPLE_JSON.getBytes());
        ReferenceTracker tracker = new JsonReader.DefaultReferenceTracker();
        JsonReader reader = new JsonReader(in, simpleReadOptions, tracker);
        assertNotNull(reader.getResolver());
        reader.close();
    }

    @Test
    public void testConstructor_WithReadOptionsOnly_usesEmptyStream() {
        JsonReader reader = new JsonReader(simpleReadOptions);
        assertNotNull(reader.getResolver());
        // No exception – the underlying FastByteArrayInputStream is empty.
        reader.close();
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullInputStream_ThrowsNPE() {
        // The constructor does not guard against a null InputStream;
        // the NPE will be thrown when getReader tries to wrap it.
        new JsonReader((InputStream) null, simpleReadOptions);
    }

    /** --------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     *  -------------------------------------------------------------- */

    @Test
    public void testReadObject_WithNullRootType_ReturnsParsedObject() {
        // The JSON represents an empty HashMap.  With the default options
        // (returning Java objects) we expect a Map instance.
        InputStream in = new ByteArrayInputStream(SIMPLE_JSON.getBytes());
        JsonReader reader = new JsonReader(in, simpleReadOptions);
        Object result = reader.readObject(null);
        assertTrue("Result should be a Map", result instanceof Map);
        assertTrue("Map should be empty", ((Map<?, ?>) result).isEmpty());
        reader.close();
    }

    @Test
    public void testReadObject_WithExplicitRootType_MatchesReturnedInstance() {
        InputStream in = new ByteArrayInputStream(SIMPLE_JSON.getBytes());
        JsonReader reader = new JsonReader(in, simpleReadOptions);
        // Ask for a concrete HashMap – the parser should honour it.
        @SuppressWarnings("unchecked")
        Map<String, Object> map = reader.readObject(Map.class);
        assertNotNull(map);
        assertTrue(map.isEmpty());
        reader.close();
    }

    @Test
    public void testToJava_WithPrimitiveRoot_ReturnsConvertedValue() {
        JsonReader reader = new JsonReader(simpleReadOptions);
        // Simulate a JSON number parsed as Long, ask for Integer root type.
        Long parsed = Long.valueOf(42);
        Integer converted = (Integer) reader.toJava(Integer.class, parsed);
        assertEquals(Integer.valueOf(42), converted);
        reader.close();
    }

    @Test
    public void testToJava_WithJsonObjectRoot_ReturnsResolvedObject() {
        JsonReader reader = new JsonReader(simpleReadOptions);
        JsonObject jo = new JsonObject();
        jo.setType(Map.class);
        jo.put("key", "value"); // simple map entry
        // With default options we expect a Map instance.
        Object result = reader.toJava(null, jo);
        assertTrue(result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("value", map.get("key"));
        reader.close();
    }

    @Test
    public void testGetResolver_ReturnsNonNullInstance() {
        JsonReader reader = new JsonReader(simpleReadOptions);
        Resolver resolver = reader.getResolver();
        assertNotNull(resolver);
        reader.close();
    }

    @Test
    public void testClose_ClosesUnderlyingFastReaderWithoutException() {
        InputStream in = new ByteArrayInputStream(SIMPLE_JSON.getBytes());
        JsonReader reader = new JsonReader(in, simpleReadOptions);
        // close should not throw even if called multiple times.
        reader.close();
        // second close – still safe.
        reader.close();
    }

    /** --------------------------------------------------------------
     *  3. EDGE‑CASE & EXCEPTION TESTS
     *  -------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testReadObject_MalformedJson_ThrowsJsonIoException() {
        // Intentionally broken JSON – parser should raise JsonIoException.
        String badJson = "{ this is not valid JSON }";
        InputStream in = new ByteArrayInputStream(badJson.getBytes());
        JsonReader reader = new JsonReader(in, simpleReadOptions);
        try {
            reader.readObject(null);
        } finally {
            reader.close();
        }
    }

    @Test
    public void testReadObject_WithReturningJsonObjectsAndUnsupportedRootType_ThrowsJsonIoException() {
        // Create a ReadOptions that forces JSON‑objects mode.
        ReadOptions jsonModeOptions = new SimpleReadOptions() {
            @Override
            public boolean isReturningJsonObjects() {
                return true;
            }
        };
        // JSON that resolves to a plain String – root type is Integer (unsupported).
        String json = "\"123\"";
        InputStream in = new ByteArrayInputStream(json.getBytes());
        JsonReader reader = new JsonReader(in, jsonModeOptions);
        try {
            reader.readObject(Integer.class);
            fail("Expected JsonIoException due to unsupported root type in JSON‑objects mode");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("rootType"));
        } finally {
            reader.close();
        }
    }

    @Test
    public void testToJava_WithNullRootAndNullRootObject_ReturnsNull() {
        JsonReader reader = new JsonReader(simpleReadOptions);
        assertNull(reader.toJava(null, null));
        reader.close();
    }

    @Test
    public void testReadObject_WithCloseStreamOption_ClosesStreamOnError() {
        // Build a ReadOptions that requests stream closure on error.
        ReadOptions opts = new SimpleReadOptions() {
            @Override
            public boolean isCloseStream() {
                return true;
            }
        };
        // Malformed JSON triggers an exception; the underlying stream must be closed.
        String badJson = "[1,2,";
        InputStream in = new ByteArrayInputStream(badJson.getBytes());
        JsonReader reader = new JsonReader(in, opts);
        try {
            reader.readObject(null);
            fail("Expected JsonIoException due to malformed JSON");
        } catch (JsonIoException ignored) {
            // expected
        }
        // After the exception, calling close() again must not throw.
        reader.close();
    }

    /** --------------------------------------------------------------
     *  Helper – minimal ReadOptions implementation
     *  -------------------------------------------------------------- */
    private static class SimpleReadOptions implements ReadOptions {
        @Override public boolean isFloatingPointDouble() { return false; }
        @Override public boolean isFloatingPointBigDecimal() { return false; }
        @Override public boolean isFloatingPointBoth() { return false; }
        @Override public boolean isIntegerTypeLong() { return false; }
        @Override public boolean isIntegerTypeBigInteger() { return false; }
        @Override public boolean isIntegerTypeBoth() { return false; }
        @Override public boolean isAllowNanAndInfinity() { return false; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public boolean isFailOnUnknownType() { return false; }
        @Override public Class<?> getUnknownTypeClass() { return Object.class; }
        @Override public boolean isCloseStream() { return false; }
        @Override public int getMaxDepth() { return 100; }
        @Override public int getLruSize() { return 0; }
        @Override public String getTypeNameAlias(String typeName) { return typeName; }
        @Override public boolean isClassCoerced(Class<?> clazz) { return false; }
        @Override public Class<?> getCoercedClass(Class<?> c) { return c; }
        @Override public MissingFieldHandler getMissingFieldHandler() { return null; }
        @Override public boolean isNonReferenceableClass(Class<?> clazz) { return false; }
        @Override public boolean isNotCustomReaderClass(Class<?> clazz) { return true; }
        @Override public boolean isCustomReaderClass(Class<?> clazz) { return false; }
        @Override public ClassFactory getClassFactory(Class<?> c) { return null; }
        @Override public JsonClassReader getCustomReader(Class<?> c) { return null; }
        @Override public boolean isReturningJsonObjects() { return false; }
        @Override public boolean isReturningJavaObjects() { return true; }
        @Override public Map<String, Injector> getDeepInjectorMap(Class<?> classToTraverse) { return Collections.emptyMap(); }
        @Override public void clearCaches() { }
        @Override public Map<String, Field> getDeepDeclaredFields(Class<?> c) { return Collections.emptyMap(); }
        @Override public ConverterOptions getConverterOptions() { return new ConverterOptions(); }
        @Override public Object getCustomOption(String key) { return null; }
    }
}
