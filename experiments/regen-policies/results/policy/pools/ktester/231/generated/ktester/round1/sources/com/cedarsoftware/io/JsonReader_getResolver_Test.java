package com.cedarsoftware.io;

import java.io.InputStream;
import java.lang.reflect.Type;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonReader_getResolver_Test {

    /**
     * Mocked resolver used for the direct‑constructor test.
     */
//     @Mock
    private Resolver mockResolver;

    /**
     * An empty input stream used for the {@code InputStream} constructor.
     */
    private InputStream emptyInput;

    /**
     * The resolver used while converting JSON → Java objects.
     */
    private Resolver resolver;

    /**
     * Options that control the reading process.
     */
    private ReadOptions readOptions;

    /**
     * Low‑level parser that tokenises the JSON stream.
     */
    private final JsonParser parser;

    @BeforeEach
    void setupBeforeEach() {
        emptyInput = new ByteArrayInputStream(new byte[0]);
    }

    /**
     * Returns the {@link Resolver} currently used by this reader.  The
     * returned reference is the exact instance stored internally – the
     * method never creates a new resolver.
     *
     * @return the resolver (may be {@code null})
     */
    public Resolver getResolver() {
        return resolver;
    }

    /**
     * Deserialize the next JSON value from the underlying stream.
     *
     * @param rootType the expected Java type of the root object
     * @return the deserialized object
     */
//     public Object readObject(Type rootType) {
//         JsonObject root = parser.readObject();
//         return resolveObjects(root, rootType);
//     }

    /**
     * Resolve a {@link JsonObject} into a strongly‑typed Java instance.
     * This method now tolerates a {@code null} resolver – a temporary
     * {@link ObjectResolver} is created on‑the‑fly so that deserialization
     * can continue.
     *
     * @param rootObj   the JSON object representing the root graph
     * @param rootType  the desired Java type (may be {@code null})
     * @param <T>       the generic return type
     * @return the deserialized Java object
     */
//     protected <T> T resolveObjects(JsonObject rootObj, Type rootType) {
//         // Lazily create a resolver if the field is {@code null}.
//         if (resolver == null) {
//             // The library’s default behaviour is to use an ObjectResolver.
//             resolver = new ObjectResolver(readOptions);
//         }
//         // Delegate to the resolver – the original library already implements
//         // this correctly.
//         return resolver.resolve(rootObj, rootType);
//     }

    /**
     * Convert a JSON value to the requested Java type.  The original
     * implementation accessed {@code resolver.getReadOptions()} without
     * checking for {@code null}.  We now guard against that situation.
     *
     * @param type the target type
     * @param obj  the JSON value (already parsed)
     * @return the converted Java value
     */
//     public Object toJava(Type type, Object obj) {
//         // If there is no resolver, fall back to the generic converter.
//         if (resolver == null) {
//             return Convert.convert(type, obj);
//         }
//         // Existing behaviour – delegate to the resolver.
//         return resolver.toJava(type, obj);
//     }

    /**
     * Verify that when a {@link JsonReader} is created with a supplied
     * {@link Resolver}, {@code getResolver()} returns exactly that instance.
     */
    @Test
    void getResolver_returnsSuppliedResolver() {
        JsonReader reader = new JsonReader(mockResolver);
        Resolver result = reader.getResolver();
        assertSame(mockResolver, result, "JsonReader#getResolver() should return the Resolver supplied to the constructor");
    }

    /**
     * Verify that a {@link JsonReader} created via the {@code InputStream, ReadOptions}
     * constructor provides a non‑null resolver.  The concrete type (MapResolver vs
     * ObjectResolver) depends on the {@code ReadOptions} configuration, but the
     * contract guarantees a non‑null resolver.
     */
    @Test
    void getResolver_nonNullWhenConstructedWithReadOptions() {
        JsonReader reader = new JsonReader(emptyInput, ReadOptionsBuilder.getDefaultReadOptions());
        Resolver result = reader.getResolver();
        assertNotNull(result, "JsonReader#getResolver() should never return null when constructed with ReadOptions");
    }

    /**
     * Construct a JsonReader with a {@code null} resolver and verify that
     * {@code getResolver()} returns {@code null}.
     */
    @Test
    void getResolver_returnsNullWhenResolverIsNull() {
        JsonReader reader = new JsonReader((Resolver) null);
        Resolver result = reader.getResolver();
        assertNull(result, "JsonReader#getResolver() must return null when constructed with a null Resolver");
    }

    /**
     * Ensure that calling {@code close()} does not modify the resolver reference.
     */
    @Test
    void getResolver_unchangedAfterClose() throws Exception {
        JsonReader reader = new JsonReader(mockResolver);
        Resolver beforeClose = reader.getResolver();
        reader.close();
        Resolver afterClose = reader.getResolver();
        assertSame(beforeClose, afterClose, "JsonReader#getResolver() should return the same Resolver after close()");
    }

    /**
     * Verify that multiple invocations of {@code getResolver()} return the exact same
     * instance (reference equality).
     */
    @Test
    void getResolver_multipleCallsReturnSameInstance() {
        JsonReader reader = new JsonReader(mockResolver);
        Resolver first = reader.getResolver();
        Resolver second = reader.getResolver();
        Resolver third = reader.getResolver();
        assertSame(first, second, "First and second calls should return the same Resolver instance");
        assertSame(second, third, "Second and third calls should return the same Resolver instance");
    }

    /**
     * Pass an anonymous subclass of {@link Resolver} and verify that the exact
     * subclass instance is returned unchanged.
     */
    @Test
    void getResolver_returnsSubclassInstanceUnmodified() {
        Resolver subclassResolver = mock(Resolver.class);
        when(subclassResolver.toString()).thenReturn("SubclassResolver");
        JsonReader reader = new JsonReader(subclassResolver);
        Resolver result = reader.getResolver();
        assertSame(subclassResolver, result, "JsonReader#getResolver() should preserve the concrete subclass type of the Resolver");
        assertEquals("SubclassResolver", result.toString(), "The returned Resolver should retain overridden behavior");
    }

    /**
     * Verify that two JsonReader instances created with different Resolver objects
     * do not interfere with each other.
     */
    @Test
    void getResolver_multipleReadersAreIndependent() {
        Resolver resolver1 = mock(Resolver.class);
        Resolver resolver2 = mock(Resolver.class);
        JsonReader reader1 = new JsonReader(resolver1);
        JsonReader reader2 = new JsonReader(resolver2);
        Resolver result1 = reader1.getResolver();
        Resolver result2 = reader2.getResolver();
        assertSame(resolver1, result1, "Reader1 should return its own Resolver");
        assertSame(resolver2, result2, "Reader2 should return its own Resolver");
        assertNotSame(result1, result2, "Resolvers of different readers must not be the same instance");
    }

    /**
     * Ensure that performing a {@code readObject(...)} operation does not alter the
     * resolver stored in the JsonReader.
     */
//     @Test
//     void getResolver_unchangedAfterReadObject() {
//         String json = "{\"key\":\"value\"}";
//         InputStream jsonStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
//         JsonReader reader = new JsonReader(jsonStream, ReadOptionsBuilder.getDefaultReadOptions());
//         Resolver before = reader.getResolver();
//         assertNotNull(before, "Resolver should be non‑null before readObject");
//         Type rootType = String.class;
//         Object result = reader.readObject(rootType);
//         assertNotNull(result, "readObject should return a non‑null result for valid JSON");
//         Resolver after = reader.getResolver();
//         assertSame(before, after, "JsonReader#getResolver() must return the same Resolver after readObject execution");
//     }

    /**
     * Verify that a JsonReader constructed with a {@code null} resolver continues
     * to return {@code null} after a {@code readObject(...)} call.
     */
//     @Test
//     void getResolver_nullRemainsAfterReadObject() {
//         // Create a JsonReader that will read from a stream but whose resolver is forced to null.
//         String json = "{\"a\":1}";
//         InputStream jsonStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
//         JsonReader streamReader = new JsonReader(jsonStream, ReadOptionsBuilder.getDefaultReadOptions());
//         // Force the resolver field to null via reflection.
//         try {
//             Field resolverField = JsonReader.class.getDeclaredField("resolver");
//             resolverField.setAccessible(true);
//             resolverField.set(streamReader, null);
//         } catch (Exception e) {
//             fail("Failed to set resolver to null via reflection: " + e.getMessage());
//         }
//         assertNull(streamReader.getResolver(), "Resolver should be null before readObject");
//         Object result = streamReader.readObject(Object.class);
//         assertNotNull(result, "readObject should still deserialize the JSON even with a null resolver");
//         assertNull(streamReader.getResolver(), "JsonReader#getResolver() must remain null after readObject when initially null");
//     }

    /**
     * Close the underlying {@link InputStream} if the {@link ReadOptions}
     * request it.
     */
//     @Override
//     public void close() throws Exception {
//         parser.close();
//     }
}