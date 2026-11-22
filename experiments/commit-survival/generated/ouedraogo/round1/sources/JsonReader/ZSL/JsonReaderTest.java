package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonReader}.
 *
 * <p>The tests focus on the public contract of {@code JsonReader} while also exercising
 * the private helper methods via reflection (as they contain the bulk of the
 * decision‑making logic).  All objects are created through the library’s public
 * constructors – no mocking of library types is performed.</p>
 */
public class JsonReaderTest {

    /** Helper to build a {@link JsonReader} from a JSON string. */
    private JsonReader createReader(String json) {
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // Passing {@code null} forces JsonReader to use the library defaults via ReadOptionsBuilder.
        return new JsonReader(in, null);
    }

    /** Helper to invoke a private method via reflection. */
    private static Object invokePrivate(JsonReader reader, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        java.lang.reflect.Method m = JsonReader.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(reader, args);
    }

    @Test
    public void testIsJsonPrimitiveRecognisesSupportedTypes() throws Exception {
        JsonReader reader = createReader("{}"); // any JSON – we only need the instance

        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, Long.valueOf(10L)));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, new BigInteger("12345678901234567890")));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, Double.valueOf(3.14)));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, new BigDecimal("1.618")));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, Boolean.TRUE));
        assertTrue((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, "a string"));

        // a non‑primitive (e.g. a map) must return false
        assertFalse((Boolean) invokePrivate(reader, "isJsonPrimitive",
                new Class[]{Object.class}, Collections.emptyMap()));
    }

    @Test
    public void testPickNotEmptyReturnsFirstWhenNotEmpty() throws Exception {
        JsonReader reader = createReader("{}");

        Map<String, String> a = new HashMap<>();
        a.put("k", "v");
        Map<String, String> b = new HashMap<>();

        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) invokePrivate(reader, "pickNotEmpty",
                new Class[]{Map.class, Map.class}, a, b);
        assertSame(a, result);

        // when first is empty, second should be returned
        @SuppressWarnings("unchecked")
        Map<String, String> result2 = (Map<String, String>) invokePrivate(reader, "pickNotEmpty",
                new Class[]{Map.class, Map.class}, b, a);
        assertSame(a, result2);
    }

    @Test
    public void testAttemptTypeConversionFailsWhenUnsupported() throws Exception {
        JsonReader reader = createReader("{}");

        // Graph is a plain String, target type is Integer – conversion is not supported by the
        // library’s default Converter, so a JsonIoException must be thrown.
        Object graph = "not-a-number";
        Class<Integer> target = Integer.class;
        Object returnValue = "ignored";

        try {
            invokePrivate(reader, "attemptTypeConversion",
                    new Class[]{Object.class, Class.class, Object.class},
                    graph, target, returnValue);
            fail("Expected JsonIoException because conversion is unsupported");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            assertTrue(ite.getTargetException() instanceof JsonIoException);
            String msg = ite.getTargetException().getMessage();
            assertTrue(msg.contains("Return type mismatch"));
        }
    }

    @Test
    public void testReadObjectPrimitiveConversion() {
        // JSON number 123 should be converted to a Long when the caller asks for Long.class
        JsonReader reader = createReader("123");
        Long result = reader.readObject(Long.class);
        assertEquals(Long.valueOf(123L), result);
    }

    @Test
    public void testReadObjectRootMapReturnsEmptyMap() {
        // Empty JSON object should become an empty Map when the caller requests Map.class
        JsonReader reader = createReader("{}");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = reader.readObject(Map.class);
        assertNotNull(map);
        assertTrue(map.isEmpty());
    }

    @Test
    public void testCloseClosesUnderlyingInput() throws IOException {
        class TrackingInputStream extends ByteArrayInputStream {
            boolean closed = false;
            TrackingInputStream(byte[] buf) { super(buf); }
            @Override
            public void close() throws IOException {
                closed = true;
                super.close();
            }
        }

        TrackingInputStream tracking = new TrackingInputStream("{}".getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(tracking, null);
        assertFalse(tracking.closed);
        reader.close();
        assertTrue("Underlying stream should be closed after JsonReader.close()", tracking.closed);
    }

    @Test
    public void testGetErrorMessageIncludesSnippetWhenInputPresent() throws Exception {
        JsonReader reader = createReader("{invalidJson");
        // Force a parsing error to capture a snippet – we do not care about the exception type.
        try {
            reader.readObject(Object.class);
            fail("Expected a JsonIoException due to malformed JSON");
        } catch (JsonIoException ex) {
            // Use reflection to call the private helper directly and verify its output format.
            String msg = (String) invokePrivate(reader, "getErrorMessage",
                    new Class[]{String.class}, "custom error");
            assertTrue(msg.startsWith("custom error"));
            assertTrue(msg.contains("Last read:"));
            assertTrue(msg.contains("line:"));
            assertTrue(msg.contains("col:"));
        }
    }
}
