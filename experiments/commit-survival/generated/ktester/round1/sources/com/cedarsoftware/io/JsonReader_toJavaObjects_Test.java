import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonReader_toJavaObjects_Test {

    // real instance (or spy)
//     private JsonReader jsonReader;

    // mocked ReadOptions
//     private ReadOptions mockReadOptions;

    // the mock that will replace the real resolver
//     private Resolver mockResolver;

//     private MockedConstruction<Resolver> resolverMockConstruction;

    // argument passed to toJavaObjects
//     private JsonObject jsonObject;

    private static final String EXPECTED = "expectedResult";

//     class BadErrorMessageReader extends JsonReader {

//         BadErrorMessageReader(InputStream in, ReadOptions opts) {
            super(in, opts);
        }

//         @Override
//         protected String getErrorMessage(String msg) {
//             throw new IllegalStateException("errorMessage broken");
//         }
    }

    /**
     * Subclass that forces {@code getErrorMessage} to throw an exception.
     */
//     class BadErrorMessageReader extends JsonReader {

        BadErrorMessageReader(InputStream in, ReadOptions opts) {
            super(in, opts);
        }

        @Override
        protected String getErrorMessage(String msg) {
            throw new IllegalStateException("errorMessage broken");
        }
    }

//     class BadErrorMessageReader extends JsonReader {

        BadErrorMessageReader(InputStream in, ReadOptions opts) {
            super(in, opts);
        }

        @Override
        protected String getErrorMessage(String msg) {
            throw new IllegalStateException("errorMessage broken");
        }
    }

    /* --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        /* ---- mock ReadOptions ------------------------------------------------ */
//         mockReadOptions = mock(ReadOptions.class);
        // The resolver type decision inside JsonReader depends on this flag.
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(false);
        // Default: we are not interested in automatic stream closing.
        when(mockReadOptions.isCloseStream()).thenReturn(false);
        // The static helper {@code JsonReader.toObjects(...)} forces Java objects.
        when(mockReadOptions.isReturningJavaObjects()).thenReturn(true);
        /* ---- mock construction of Resolver ---------------------------------- */
//         resolverMockConstruction = mockConstruction(Resolver.class, (mock, context) -> {
            mockResolver = mock;
            // Normal successful path – return a known value.
//             when(mock.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(EXPECTED);
            // cleanup() is a void method – we just verify that it is called.
            doNothing().when(mock).cleanup();
        });
        /* ---- create the JsonReader instance ----------------------------------- */
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
//         jsonReader = new JsonReader(emptyStream, mockReadOptions);
        // For the exception‑handling test we need a spy to verify that close() is invoked.
        jsonReader = spy(jsonReader);
        /* ---- a minimal JsonObject used in the tests --------------------------- */
        // no java‑type set – triggers root‑type fallback
//         jsonObject = new JsonObject();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the mock construction so that subsequent tests start fresh.
        resolverMockConstruction.close();
        // Ensure the JsonReader does not keep any open resources.
        jsonReader.close();
    }

    private static Stream<Arguments> nullRootObjProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    /**
     * Sets the {@code javaType} field of a {@link JsonObject} via reflection.
     * The real {@code JsonObject} API does not expose a public setter, so we
     * manipulate the private field directly.
     */
//     private static void setJavaType(JsonObject obj, Class<?> type) {
//         try {
//             Field f = JsonObject.class.getDeclaredField("javaType");
//             f.setAccessible(true);
//             f.set(obj, type);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Generic reflection helper to set a private field on an object.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that {@code toJavaObjects} delegates to {@link Resolver#toJavaObjects},
     * returns the resolver’s result and finally calls {@link Resolver#cleanup}.
     */
    @Test
    void toJavaObjects_delegatesToResolver_andCleansUp() {
        // Act
        String result = jsonReader.toJavaObjects(jsonObject, String.class);
        // Assert – the resolver’s stubbed value is returned.
        assertEquals(EXPECTED, result, "Returned value should be the one supplied by the mock Resolver");
        // Verify interaction with the mock Resolver.
        verify(mockResolver, times(1)).toJavaObjects(jsonObject, String.class);
        verify(mockResolver, times(1)).cleanup();
    }

    /**
     * When the supplied {@code root} type is {@code null} the method should
     * obtain the type from {@link JsonObject#getJavaType()}.  The test supplies
     * a {@code JsonObject} whose {@code javaType} is set to {@code Integer.class}
     * and verifies that the resolver receives that concrete class.
     */
    @Test
    void toJavaObjects_rootIsNull_usesJavaTypeFromJsonObject() {
        // Arrange – tell the JsonObject which Java type it represents.
        // the JsonObject API provides a setter (package‑private)
        jsonObject.setJavaType(Integer.class);
        // Act
        Object result = jsonReader.toJavaObjects(jsonObject, null);
        // Assert
        assertEquals(EXPECTED, result);
        verify(mockResolver).toJavaObjects(jsonObject, Integer.class);
        verify(mockResolver).cleanup();
    }

    /**
     * If the underlying {@link Resolver} throws a checked exception, the method
     * must wrap it in a {@link JsonIoException}.  When {@code readOptions.isCloseStream()}
     * returns {@code true}, the {@code JsonReader} must also close its input stream.
     */
//     @Test
//     void toJavaObjects_resolverThrowsException_wrapsInJsonIoException_andClosesIfNeeded() {
//         // Arrange – make the resolver throw a RuntimeException.
//         RuntimeException cause = new RuntimeException("boom");
//         when(mockResolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenThrow(cause);
//         // Enable the “close‑stream‑on‑error” behaviour.
//         when(mockReadOptions.isCloseStream()).thenReturn(true);
//         // Act & Assert – the exception is wrapped.
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.toJavaObjects(jsonObject, String.class), "Resolver exception should be wrapped in JsonIoException");
//         assertSame(cause, thrown.getCause(), "Original cause must be preserved");
//         // Verify that JsonReader.close() was invoked as a result of the error.
//         verify(jsonReader, times(1)).close();
//         // Cleanup must still be called even when an exception occurs.
//         verify(mockResolver, times(1)).cleanup();
//     }

    /**
     * When both {@code root} and the hinted type are {@code null} the method must
     * fall back to {@code Object.class}.
     */
    @Test
    void toJavaObjects_rootIsNull_noJavaType_fallsBackToObject() {
        Object result = jsonReader.toJavaObjects(jsonObject, null);
        assertEquals(EXPECTED, result);
        verify(mockResolver).toJavaObjects(jsonObject, Object.class);
        verify(mockResolver).cleanup();
    }

    /**
     * Non‑null {@code root} overrides any hint present in the {@link JsonObject}.
     */
    @Test
    void toJavaObjects_rootNonNullOverridesHintedType() {
        // hint that should be ignored
        setJavaType(jsonObject, Integer.class);
        Object result = jsonReader.toJavaObjects(jsonObject, String.class);
        assertEquals(EXPECTED, result);
        verify(mockResolver).toJavaObjects(jsonObject, String.class);
        verify(mockResolver).cleanup();
        // successful path never closes
        verify(jsonReader, never()).close();
    }

    /**
     * If the underlying {@link Resolver} throws a {@link JsonIoException},
     * the method must re‑throw it unchanged.  Cleanup must still be executed.
     */
//     @Test
//     void toJavaObjects_resolverThrowsJsonIoException_rethrowsUnchanged() {
//         JsonIoException jsonIoEx = new JsonIoException("resolver failure");
//         when(mockResolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenThrow(jsonIoEx);
//         // also test close‑stream flag
//         when(mockReadOptions.isCloseStream()).thenReturn(true);
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.toJavaObjects(jsonObject, String.class));
//         assertSame(jsonIoEx, thrown, "JsonIoException should be re‑thrown unchanged");
//         verify(mockResolver).cleanup();
//         // close because flag true
//         verify(jsonReader, times(1)).close();
//     }

    /**
     * When the resolver throws a generic exception and {@code readOptions.isCloseStream()}
     * is {@code true}, the stream must be closed and the original exception wrapped
     * in a {@link JsonIoException}.
     */
//     @Test
//     void toJavaObjects_resolverThrowsGenericException_closeStreamTrue_wrapsAndCloses() {
//         RuntimeException cause = new RuntimeException("boom");
//         when(mockResolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenThrow(cause);
//         when(mockReadOptions.isCloseStream()).thenReturn(true);
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.toJavaObjects(jsonObject, String.class));
//         assertSame(cause, thrown.getCause(), "Original cause must be preserved");
//         verify(jsonReader, times(1)).close();
//         verify(mockResolver, times(1)).cleanup();
//     }

    /**
     * Same as above but with {@code closeStream = false}.  The stream must stay open.
     */
//     @Test
//     void toJavaObjects_resolverThrowsGenericException_closeStreamFalse_wrapsNoClose() {
//         RuntimeException cause = new RuntimeException("boom");
//         when(mockResolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenThrow(cause);
//         when(mockReadOptions.isCloseStream()).thenReturn(false);
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.toJavaObjects(jsonObject, String.class));
//         assertSame(cause, thrown.getCause());
//         verify(jsonReader, never()).close();
//         verify(mockResolver, times(1)).cleanup();
//     }

    /**
     * If {@code rootObj} is {@code null} a {@link NullPointerException} is thrown,
     * caught and wrapped in a {@link JsonIoException}.  The stream is closed only
     * when {@code readOptions.isCloseStream()} is {@code true}.
     */
//     @ParameterizedTest
//     @MethodSource("nullRootObjProvider")
//     void toJavaObjects_nullRootObj_wrapsNPE(boolean closeStream) {
//         when(mockReadOptions.isCloseStream()).thenReturn(closeStream);
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> jsonReader.toJavaObjects(null, String.class));
//         assertTrue(thrown.getCause() instanceof NullPointerException);
//         verify(mockResolver, times(1)).cleanup();
//         if (closeStream) {
//             verify(jsonReader, times(1)).close();
//         } else {
//             verify(jsonReader, never()).close();
//         }
//     }

    /**
     * Successful conversion when {@code closeStream} is {@code true} must **not**
     * close the stream – only error paths trigger closing.
     */
    @Test
    void toJavaObjects_successfulCloseStreamTrue_doesNotClose() {
        when(mockReadOptions.isCloseStream()).thenReturn(true);
        String result = jsonReader.toJavaObjects(jsonObject, String.class);
        assertEquals(EXPECTED, result);
        verify(jsonReader, never()).close();
        verify(mockResolver, times(1)).cleanup();
    }

    /**
     * Successful conversion when {@code closeStream} is {@code false} must not close.
     */
    @Test
    void toJavaObjects_successfulCloseStreamFalse_doesNotClose() {
        when(mockReadOptions.isCloseStream()).thenReturn(false);
        String result = jsonReader.toJavaObjects(jsonObject, String.class);
        assertEquals(EXPECTED, result);
        verify(jsonReader, never()).close();
        verify(mockResolver, times(1)).cleanup();
    }

    /**
     * If the resolver returns {@code null}, the method must propagate {@code null}
     * without throwing.
     */
//     @Test
//     void toJavaObjects_resolverReturnsNull_propagatesNull() {
//         when(mockResolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
//         Object result = jsonReader.toJavaObjects(jsonObject, String.class);
//         assertNull(result);
//         verify(mockResolver, times(1)).cleanup();
//         verify(jsonReader, never()).close();
//     }

    /**
     * When {@code root} is {@code null} and the {@link JsonObject} carries a primitive
     * type hint (e.g., {@code int.class}), that primitive class must be used.
     */
    @Test
    void toJavaObjects_rootNull_primitiveHintUsed() {
        setJavaType(jsonObject, int.class);
        Object result = jsonReader.toJavaObjects(jsonObject, null);
        assertEquals(EXPECTED, result);
        verify(mockResolver).toJavaObjects(jsonObject, int.class);
        verify(mockResolver).cleanup();
    }

    /**
     * If the {@link JsonReader} is constructed with a {@code null} {@link ReadOptions},
     * the catch block will throw a {@link NullPointerException} when it tries to
     * evaluate {@code readOptions.isCloseStream()}.  The NPE should escape unwrapped.
     */
//     @Test
//     void toJavaObjects_nullReadOptions_NPEEscapes() {
//         // Build a JsonReader with a null ReadOptions.
//         InputStream empty = new ByteArrayInputStream(new byte[0]);
//         JsonReader reader = new JsonReader(empty, null);
//         // Spy to verify close() is not called (the NPE occurs before any close logic).
//         JsonReader spyReader = spy(reader);
//         RuntimeException cause = new RuntimeException("boom");
//         // Force resolver to throw – we need a mock resolver for this instance.
//         Resolver resolver = mock(Resolver.class);
//         when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenThrow(cause);
//         // Inject the mock resolver via reflection.
//         setField(spyReader, "resolver", resolver);
//         // The method should throw the NPE from readOptions.isCloseStream().
//         assertThrows(NullPointerException.class, () -> spyReader.toJavaObjects(jsonObject, String.class));
//         // No interaction with close() because the NPE occurs before the catch block.
//         verify(spyReader, never()).close();
//     }

    /**
     * If the {@link JsonReader} is constructed with a {@code null} {@link Resolver},
     * any attempt to call {@code resolver.toJavaObjects} or {@code resolver.cleanup()}
     * results in a {@link NullPointerException}.  The NPE from the finally block
     * must override any previously thrown exception.
     */
//     @Test
//     void toJavaObjects_nullResolver_NPEFromFinallyOverrides() {
//         // Build a JsonReader with a valid ReadOptions but replace resolver with null.
//         InputStream empty = new ByteArrayInputStream(new byte[0]);
//         JsonReader reader = new JsonReader(empty, mockReadOptions);
//         JsonReader spyReader = spy(reader);
//         // Inject null resolver.
//         setField(spyReader, "resolver", null);
//         // Invoke – a NullPointerException should be thrown (from the finally block).
//         assertThrows(NullPointerException.class, () -> spyReader.toJavaObjects(jsonObject, String.class));
//     }

    /**
     * Subclass {@link JsonReader} to make {@code getErrorMessage} throw a
     * {@link RuntimeException}.  When the resolver throws a non‑JsonIoException,
     * the wrapper attempt fails and the RuntimeException should escape.
     */
//     @Test
//     void toJavaObjects_getErrorMessageThrows_propagatesRuntimeException() {
//         // Subclass that overrides getErrorMessage to throw.
//         class BadErrorMessageReader extends JsonReader {
// 
//             BadErrorMessageReader(InputStream in, ReadOptions opts) {
//                 super(in, opts);
//             }
// 
//             @Override
//             protected String getErrorMessage(String msg) {
//                 throw new IllegalStateException("errorMessage broken");
//             }
//         }
//         InputStream empty = new ByteArrayInputStream(new byte[0]);
//         BadErrorMessageReader reader = new BadErrorMessageReader(empty, mockReadOptions);
//         BadErrorMessageReader spyReader = spy(reader);
//         // Mock resolver to throw a generic exception.
//         when(mockResolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenThrow(new IllegalArgumentException("bad arg"));
//         // Replace the resolver inside the reader with our mock.
//         setField(spyReader, "resolver", mockResolver);
//         // Expect the RuntimeException from getErrorMessage to escape.
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyReader.toJavaObjects(jsonObject, String.class));
//         assertEquals("errorMessage broken", thrown.getMessage());
//         // Cleanup should not be called because the exception occurs before finally.
//         verify(mockResolver, never()).cleanup();
//     }
}