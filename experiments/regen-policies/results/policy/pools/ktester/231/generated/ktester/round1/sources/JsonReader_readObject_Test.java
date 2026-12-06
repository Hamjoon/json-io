package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.*;
// <-- added
// <-- added
import static org.mockito.Mockito.mock;
// <-- added
import static org.mockito.Mockito.when;
// <-- added
import static org.mockito.ArgumentMatchers.any;
// Additional imports required for the test code
// import com.cedarsoftware.util.TypeReference;

@ExtendWith(MockitoExtension.class)
class JsonReader_readObject_Test {

    /**
     * The JsonReader instance used in each test.
     */
    private JsonReader jsonReader;

    /**
     * Sample JSON payload used for the happy‑path test.
     */
    private static final String SIMPLE_JSON = "\"hello world\"";

    /**
     * Simple POJO used for custom‑class deserialization tests.
     */
    public static class MyBean implements Serializable {

        public int id;

        public String name;

        // Needed for Jackson‑style deserialization (public no‑arg ctor)
        public MyBean() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MyBean))
                return false;
            MyBean myBean = (MyBean) o;
            return id == myBean.id && Objects.equals(name, myBean.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "MyBean{id=" + id + ", name='" + name + '\'' + '}';
        }
    }

    /**
     * Dummy type for resolver‑based test.
     */
    public static class CustomType {
    }

    /**
     * Instance that the custom resolver should return.
     */
    public static class CustomResolvedInstance {
    }

    /**
     * Subclass that overrides {@code resolveObjects} to simulate a custom
     * {@link Resolver} handling {@link CustomType}.
     */
    private static class ResolverAwareJsonReader extends JsonReader {

        public ResolverAwareJsonReader(InputStream in) {
            super(in, null);
        }

        @SuppressWarnings("unchecked")
        @Override
        protected <T> T resolveObjects(JsonObject rootObj, Type rootType) {
            if (rootType == CustomType.class) {
                return (T) new CustomResolvedInstance();
            }
            return super.resolveObjects(rootObj, rootType);
        }
    }

    /**
     * Called before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Build a JsonReader that reads from the in‑memory JSON string.
        // Passing {@code null} for ReadOptions makes the constructor fall back
        // to the default options (ReadOptionsBuilder.getDefaultReadOptions()).
        ByteArrayInputStream in = new ByteArrayInputStream(SIMPLE_JSON.getBytes(StandardCharsets.UTF_8));
        jsonReader = new JsonReader(in, null);
    }

    /**
     * Called after each test method.
     */
    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the reader is closed to release any underlying resources.
        if (jsonReader != null) {
            jsonReader.close();
        }
    }

    /**
     * Helper to inject a mock {@link JsonParser} into a {@link JsonReader}.
     */
    private static void injectParser(JsonReader reader, JsonParser mockParser) throws Exception {
        Field parserField = JsonReader.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        parserField.set(reader, mockParser);
    }

    /**
     * Verify that {@code readObject(String.class)} correctly parses a simple JSON string.
     */
    @Test
    void readObject_parsesSimpleString() {
        // GIVEN
        Type targetType = String.class;
        // WHEN
        String result = jsonReader.readObject(targetType);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals("hello world", result, "Parsed string does not match expected value");
    }

    /**
     * Verify that {@code readObject(Integer.class)} correctly parses a numeric JSON value.
     */
    @Test
    void readObject_parsesInteger() {
        // GIVEN
        String intJson = "12345";
        jsonReader = new JsonReader(new ByteArrayInputStream(intJson.getBytes(StandardCharsets.UTF_8)), null);
        Type targetType = Integer.class;
        // WHEN
        Integer result = jsonReader.readObject(targetType);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(12345, result.intValue(), "Parsed integer does not match expected value");
    }

    /**
     * Verify that a malformed JSON triggers a {@link JsonIoException}.
     */
    @Test
    void readObject_malformedJson_throwsJsonIoException() {
        // GIVEN
        // missing quotes, etc.
        String badJson = "{ invalid json }";
        jsonReader = new JsonReader(new ByteArrayInputStream(badJson.getBytes(StandardCharsets.UTF_8)), null);
        Type targetType = Object.class;
        // WHEN / THEN
        assertThrows(JsonIoException.class, () -> jsonReader.readObject(targetType), "Expected JsonIoException for malformed JSON");
    }

    @Test
    void readObject_nullRootType_throwsIllegalArgumentException() {
        // GIVEN
        jsonReader = new JsonReader(new ByteArrayInputStream("\"any\"".getBytes(StandardCharsets.UTF_8)), null);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> jsonReader.readObject(null), "verifyRootType should reject a null rootType");
    }

    @Test
    void readObject_primitiveRootTypeInt_throwsIllegalArgumentException() {
        jsonReader = new JsonReader(new ByteArrayInputStream("123".getBytes(StandardCharsets.UTF_8)), null);
        assertThrows(IllegalArgumentException.class, () -> jsonReader.readObject(int.class), "verifyRootType should reject primitive root types");
    }

    @Test
    void readObject_parsesStringSuccessfully() {
        String json = "\"Hello World\"";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        String result = jsonReader.readObject(String.class);
        assertEquals("Hello World", result);
    }

    @Test
    void readObject_parsesListSuccessfully() {
        String json = "[1,2,3]";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) jsonReader.readObject(List.class);
        assertEquals(Arrays.asList(1, 2, 3), result);
    }

    @Test
    void readObject_parsesCustomBeanSuccessfully() {
        String json = "{\"id\":10,\"name\":\"Bob\"}";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        MyBean bean = jsonReader.readObject(MyBean.class);
        assertEquals(new MyBean() {

            {
                id = 10;
                name = "Bob";
            }
        }, bean);
    }

    @Test
    void readObject_parsesMapSuccessfully() {
        String json = "{\"key\":\"value\"}";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) jsonReader.readObject(Map.class);
        assertEquals(Collections.singletonMap("key", "value"), map);
    }

    @Test
    void readObject_parserThrowsJsonIoException_propagates() throws Exception {
        JsonParser mockParser = mock(JsonParser.class);
        when(mockParser.readValue(any())).thenThrow(new JsonIoException("parser error"));
        jsonReader = new JsonReader(new ByteArrayInputStream("123".getBytes(StandardCharsets.UTF_8)), null);
        injectParser(jsonReader, mockParser);
        assertThrows(JsonIoException.class, () -> jsonReader.readObject(Integer.class), "JsonIoException from parser must be propagated unchanged");
    }

    @Test
    void readObject_parserThrowsGenericException_wrapsInJsonIoException() throws Exception {
        JsonParser mockParser = mock(JsonParser.class);
        when(mockParser.readValue(any())).thenThrow(new IOException("IO failure"));
        jsonReader = new JsonReader(new ByteArrayInputStream("true".getBytes(StandardCharsets.UTF_8)), null);
        injectParser(jsonReader, mockParser);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject(Boolean.class));
        assertTrue(ex.getCause() instanceof IOException);
        assertNotNull(ex.getMessage());
    }

//     @Test
//     void readObject_genericSetStringSuccessfully() {
//         String json = "[\"a\",\"b\",\"c\"]";
//         jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
//         Type setType = new TypeReference<Set<String>>() {
//         }.getType();
//         @SuppressWarnings("unchecked")
//         Set<String> result = (Set<String>) jsonReader.readObject(setType);
//         assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b", "c")), result);
//     }

//     @Test
//     void readObject_genericSortedMapSuccessfully() {
//         String json = "{\"one\":1,\"two\":2}";
//         jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
//         Type mapType = new TypeReference<SortedMap<String, Integer>>() {
//         }.getType();
//         @SuppressWarnings("unchecked")
//         SortedMap<String, Integer> result = (SortedMap<String, Integer>) jsonReader.readObject(mapType);
//         assertTrue(result instanceof TreeMap);
//         // Verify natural ordering of keys
//         Iterator<String> it = result.keySet().iterator();
//         assertEquals("one", it.next());
//         assertEquals("two", it.next());
//         assertEquals(1, result.get("one"));
//         assertEquals(2, result.get("two"));
//     }

    @Test
    void readObject_stringArraySuccessfully() {
        String json = "[\"x\",\"y\",\"z\"]";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        String[] result = jsonReader.readObject(String[].class);
        assertArrayEquals(new String[] { "x", "y", "z" }, result);
    }

    @Test
    void readObject_intPrimitiveArraySuccessfully() {
        String json = "[1,2,3]";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        int[] result = jsonReader.readObject(int[].class);
        assertArrayEquals(new int[] { 1, 2, 3 }, result);
    }

    @Test
    void readObject_atomicIntegerSuccessfully() {
        String json = "42";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        AtomicInteger result = jsonReader.readObject(AtomicInteger.class);
        assertEquals(42, result.get());
    }

    @Test
    void readObject_atomicBooleanSuccessfully() {
        String json = "true";
        jsonReader = new JsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), null);
        AtomicBoolean result = jsonReader.readObject(AtomicBoolean.class);
        assertTrue(result.get());
    }

    @Test
    void readObject_customResolverIsInvoked() {
        // content irrelevant – resolver will produce result
        String json = "{}";
        ResolverAwareJsonReader reader = new ResolverAwareJsonReader(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        Object result = reader.readObject(CustomType.class);
        assertTrue(result instanceof CustomResolvedInstance, "Resolver should return a CustomResolvedInstance for CustomType");
    }
}