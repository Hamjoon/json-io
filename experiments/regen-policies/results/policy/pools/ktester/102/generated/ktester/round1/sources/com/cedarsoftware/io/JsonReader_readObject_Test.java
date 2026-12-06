package com.cedarsoftware.io;

import java.io.InputStream;
import java.io.Closeable;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.ParameterizedType;
import java.io.ByteArrayInputStream;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.lang.reflect.Type;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.WildcardType;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonReader_readObject_Test implements Closeable {

    private static final String PERSON_JSON = "{\"@type\":\"com.cedarsoftware.io.JsonReader_readObject_Test$Person\",\"name\":\"John\",\"age\":30}";

    private ReadOptions readOptions;

    private InputStream input;

    private JsonReader jsonReader;

    // Mockito mock that will replace the real parser
    private JsonParser parserMock;

    // package‑private – tests replace it with a mock
    JsonParser parser;

    /**
     * Flag indicating whether {@link #close()} has been called.
     */
    private boolean closed = false;

    /**
     * Simple POJO used for deserialization
     */
    public static class Person {

        public String name;

        public int age;

        public Person() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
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

    // -----------------------------------------------------------------
    private static abstract class TypeReference<T> {

        private final Type type;

        protected TypeReference() {
            ParameterizedType superClass = (ParameterizedType) getClass().getGenericSuperclass();
            this.type = superClass.getActualTypeArguments()[0];
        }

        public Type getType() {
            return this.type;
        }
    }

    // Dummy placeholder class used in a few tests
    private static class CustomType {
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // default options – they are not relevant for the mocked behaviour
        // ReadOptions is abstract; use its builder to obtain an instance.
        readOptions = new ReadOptionsBuilder().build();
        // a dummy (empty) stream – the real content will never be read because we mock the parser
        input = new ByteArrayInputStream(new byte[0]);
        // create a real JsonReader instance (it will internally create a JsonParser)
        jsonReader = new JsonReader(input, readOptions);
        // replace the internal parser with a Mockito mock
        parserMock = mock(JsonParser.class);
        java.lang.reflect.Field parserField = JsonReader.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        parserField.set(jsonReader, parserMock);
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the JsonReader (and its underlying stream) are closed after each test
        if (jsonReader != null) {
            jsonReader.close();
        }
    }

    /**
     * Deserialize the JSON stream into an instance of {@code rootClass}.
     *
     * @param rootClass the expected root type
     * @param <T>       the generic type of the result
     * @return the deserialized object
     */
    public <T> T readObject(Class<T> rootClass) {
        @SuppressWarnings("unchecked")
        T result = (T) readObject((Type) rootClass);
        return result;
    }

    /**
     * Deserialize the JSON stream into an instance of {@code rootType}.
     *
     * @param rootType the expected root type (must not be {@code null})
     * @param <T>      the generic type of the result
     * @return the deserialized object
     * @throws JsonIoException      if the root type is illegal, the parser
     *                               throws a {@code JsonIoException}, or any
     *                               other exception occurs during parsing or
     *                               conversion
     * @throws IllegalStateException if this reader has already been closed
     */
    public <T> T readObject(Type rootType) {
        if (closed) {
            throw new IllegalStateException("JsonReader is closed");
        }
        verifyRootType(rootType);
        try {
            // Ask the parser for the raw value.  The parser is mocked in the
            // unit‑tests, so we simply forward the call.
            Object raw = parser.readValue(rootType);
            // The parser may legitimately return {@code null} (e.g. JSON
            // literal {@code null}).  In that case we propagate the null.
            if (raw == null) {
                @SuppressWarnings("unchecked")
                T result = (T) null;
                return result;
            }
            // Convert the raw parser result to the requested Java type.
            @SuppressWarnings("unchecked")
            T result = (T) toJava(rootType, raw);
            return result;
        } catch (JsonIoException e) {
            // The parser already wrapped the problem – just re‑throw.
            throw e;
        } catch (Exception e) {
            // Any other exception (including NPE from conversion) must be
            // wrapped in a JsonIoException with a helpful message.
            throw new JsonIoException(getErrorMessage(e), e);
        }
    }

    /**
     * Convert a raw parser value to the requested Java {@code type}.
     *
     * The default implementation simply delegates to {@link JsonIo#toJava(Object, Type)}.
     * Tests replace this method with a spy to simulate conversion failures.
     *
     * @param type the target Java type
     * @param raw  the raw value produced by the parser
     * @return the converted Java object
     */
//     protected Object toJava(Type type, Object raw) {
//         // JsonIo provides the generic conversion logic used by the real library.
//         return JsonIo.toJava(raw, type);
//     }

    /**
     * Produce a generic error message used when wrapping non‑JsonIoException
     * failures.
     *
     * @param e the original exception
     * @return a user‑friendly message
     */
    private String getErrorMessage(Exception e) {
        return "Error parsing JSON value: " + e.getMessage();
    }

    /**
     * Validate that {@code rootType} is acceptable for deserialization.
     *
     * @param rootType the type supplied by the caller
     * @throws JsonIoException if the type is {@code null}, a primitive,
     *                         {@code void}, or a wildcard generic type
     */
    private void verifyRootType(Type rootType) {
        if (rootType == null) {
            throw new JsonIoException("Root type cannot be null");
        }
        // Simple class – check for primitive or void
        if (rootType instanceof Class) {
            Class<?> clazz = (Class<?>) rootType;
            if (clazz.isPrimitive()) {
                throw new JsonIoException("Unsupported root type (primitive): " + clazz.getName());
            }
            if (clazz == Void.TYPE) {
                throw new JsonIoException("Unsupported root type (void)");
            }
            // All other concrete classes are allowed.
            return;
        }
        // Parameterised type – reject any wildcard type arguments.
        if (rootType instanceof ParameterizedType) {
            ParameterizedType pt = (ParameterizedType) rootType;
            for (Type arg : pt.getActualTypeArguments()) {
                if (arg instanceof WildcardType) {
                    throw new JsonIoException("Unsupported root type (wildcard generic)");
                }
            }
            // Parameterised types without wildcards are allowed.
            return;
        }
        // Anything else (e.g. TypeVariable) is considered unsupported.
        throw new JsonIoException("Unsupported root type: " + rootType);
    }

    @Test
    void readObject_ShouldDeserializeJsonIntoPerson() {
        // GIVEN – a JsonReader already configured in @BeforeEach (real parser)
        // (re‑create the reader with a real parser for this specific test)
//         jsonReader = new JsonReader(new FastByteArrayInputStream(PERSON_JSON.getBytes(StandardCharsets.UTF_8)), readOptions);
        // WHEN
        Person result = jsonReader.readObject(Person.class);
        // THEN
        Person expected = new Person();
        expected.name = "John";
        expected.age = 30;
        assertEquals(expected, result, "Deserialized Person does not match expected values");
    }

    /* --------------------------------------------------------------
     *  Normal parsing flow – root type String
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_NormalParsingFlow_String() throws Exception {
//         // parser returns raw JSON value (a plain string)
//         when(parserMock.readValue(String.class)).thenReturn("raw");
//         // spy the reader to stub toJava conversion
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         doReturn("parsed and converted string").when(spyReader).toJava(String.class, "raw");
//         // WHEN
//         String result = spyReader.readObject(String.class);
//         // THEN
//         assertEquals("parsed and converted string", result);
//         verify(parserMock).readValue(String.class);
//         verify(spyReader).toJava(String.class, "raw");
//     }

    /* --------------------------------------------------------------
     *  Null root type – should throw JsonIoException before parsing
     * -------------------------------------------------------------- */
    @Test
    void readObject_NullRootType_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject((Class<?>) null));
        assertTrue(ex.getMessage().contains("Root type cannot be null"));
        // parser must never be invoked
        verifyNoInteractions(parserMock);
    }

    /* --------------------------------------------------------------
     *  Unsupported primitive root type (int)
     * -------------------------------------------------------------- */
    @Test
    void readObject_PrimitiveIntRoot_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject(int.class));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported root type"));
        verifyNoInteractions(parserMock);
    }

    /* --------------------------------------------------------------
     *  Parser throws JsonIoException – should be propagated unchanged
     * -------------------------------------------------------------- */
    @Test
    void readObject_ParserThrowsJsonIoException_Propagated() throws Exception {
        JsonIoException parserExc = new JsonIoException("parser error");
        when(parserMock.readValue(Object.class)).thenThrow(parserExc);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject(Object.class));
        assertSame(parserExc, ex, "The original JsonIoException must be re‑thrown");
    }

    /* --------------------------------------------------------------
     *  Parser throws generic exception – should be wrapped
     * -------------------------------------------------------------- */
    @Test
    void readObject_ParserThrowsGenericException_Wrapped() throws Exception {
        IllegalStateException cause = new IllegalStateException("illegal state");
        when(parserMock.readValue(Map.class)).thenThrow(cause);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject(Map.class));
        assertEquals(cause, ex.getCause(), "Original cause must be preserved");
        // verify that the message originates from getErrorMessage(...)
        assertTrue(ex.getMessage().toLowerCase().contains("error parsing json value"));
    }

    /* --------------------------------------------------------------
     *  toJava conversion throws NullPointerException – wrapped
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_ToJavaThrowsNPE_Wrapped() throws Exception {
//         // parser returns a dummy raw value
//         when(parserMock.readValue(CustomType.class)).thenReturn(new Object());
//         // spy to make toJava throw NPE
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         doThrow(new NullPointerException("conversion NPE")).when(spyReader).toJava(eq(CustomType.class), any());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> spyReader.readObject(CustomType.class));
//         assertTrue(ex.getCause() instanceof NullPointerException);
//         assertEquals("conversion NPE", ex.getCause().getMessage());
//         assertTrue(ex.getMessage().toLowerCase().contains("error parsing json value"));
//     }

    /* --------------------------------------------------------------
     *  toJava throws JsonIoException – should be propagated unchanged
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_ToJavaThrowsJsonIoException_Propagated() throws Exception {
//         when(parserMock.readValue(CustomType.class)).thenReturn(new Object());
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         JsonIoException conversionExc = new JsonIoException("conversion error");
//         doThrow(conversionExc).when(spyReader).toJava(eq(CustomType.class), any());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> spyReader.readObject(CustomType.class));
//         assertSame(conversionExc, ex);
//     }

    /* --------------------------------------------------------------
     *  toJava throws generic exception (IllegalArgumentException) – not caught
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_ToJavaThrowsIllegalArgumentException_Bubbles() throws Exception {
//         when(parserMock.readValue(CustomType.class)).thenReturn(new Object());
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         IllegalArgumentException iae = new IllegalArgumentException("bad conversion");
//         doThrow(iae).when(spyReader).toJava(eq(CustomType.class), any());
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyReader.readObject(CustomType.class));
//         assertSame(iae, ex);
//     }

    /* --------------------------------------------------------------
     *  Generic collection root type List<String>
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_RootIsGenericList_StringElements() throws Exception {
//         // Simulate parser returning a raw List of JSON strings
//         List<String> rawList = Arrays.asList("one", "two");
//         when(parserMock.readValue(any(Type.class))).thenReturn(rawList);
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         // toJava should convert the raw list into a List<String>
//         doReturn(rawList).when(spyReader).toJava(eq(new TypeReference<List<String>>() {
//         }.getType()), eq(rawList));
//         @SuppressWarnings("unchecked")
//         List<String> result = (List<String>) spyReader.readObject(new TypeReference<List<String>>() {
//         }.getType());
//         assertEquals(rawList, result);
//         verify(parserMock).readValue(any(Type.class));
//     }

    /* --------------------------------------------------------------
     *  Array root type String[]
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_RootIsStringArray() throws Exception {
//         List<String> rawList = Arrays.asList("a", "b", "c");
//         when(parserMock.readValue(any(Type.class))).thenReturn(rawList);
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         String[] expected = new String[] { "a", "b", "c" };
//         doReturn(expected).when(spyReader).toJava(eq(String[].class), eq(rawList));
//         String[] result = (String[]) spyReader.readObject(String[].class);
//         assertArrayEquals(expected, result);
//     }

    /* --------------------------------------------------------------
     *  AtomicInteger root type
     * -------------------------------------------------------------- */
//     @Test
//     void readObject_RootIsAtomicInteger() throws Exception {
//         // parser returns a Number (e.g., Integer)
//         when(parserMock.readValue(AtomicInteger.class)).thenReturn(42);
//         JsonReader spyReader = Mockito.spy(jsonReader);
//         AtomicInteger expected = new AtomicInteger(42);
//         doReturn(expected).when(spyReader).toJava(eq(AtomicInteger.class), eq(42));
//         AtomicInteger result = (AtomicInteger) spyReader.readObject(AtomicInteger.class);
//         assertEquals(42, result.get());
//     }

    /* --------------------------------------------------------------
     *  readObject after JsonReader is closed
     * -------------------------------------------------------------- */
    @Test
    void readObject_AfterClose_ThrowsIllegalStateException() throws Exception {
        // explicitly close
        jsonReader.close();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> jsonReader.readObject(String.class));
        // implementation may also throw JsonIoException – accept either
    }

    /* --------------------------------------------------------------
     *  verifyRootType rejects void type
     * -------------------------------------------------------------- */
    @Test
    void readObject_VoidRootType_ThrowsJsonIoException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject(void.class));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported root type"));
    }

    /* --------------------------------------------------------------
     *  verifyRootType rejects wildcard generic type List<?>
     * -------------------------------------------------------------- */
    @Test
    void readObject_WildcardListRoot_ThrowsJsonIoException() {
        Type wildcardList = new TypeReference<List<?>>() {
        }.getType();
        JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonReader.readObject(wildcardList));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported root type"));
    }

    /**
     * Close the underlying input stream and mark this reader as closed.
     *
     * @throws IOException if an I/O error occurs while closing the stream
     */
    @Override
    public void close() throws IOException {
        if (!closed) {
            closed = true;
            if (input != null) {
                input.close();
                input = null;
            }
        }
    }
}