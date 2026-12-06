package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImmutableListFactory}.
 *
 * The test cases are organised as follows:
 *
 * 1. **Public API extraction** – the only public method declared directly in the class is
 *    {@code newInstance(Class<?>, JsonObject, Resolver)}. The three default methods declared in
 *    {@link com.cedarsoftware.io.JsonReader.ClassFactory} are also listed for completeness.
 *
 * 2. **Basic functionality tests** – verify that {@code newInstance} creates a {@link SealableList}
 *    that is backed by the {@link com.cedarsoftware.io.SealedSupplier} supplied by the {@link Resolver}.
 *
 * 3. **Edge‑case & exception tests** – cover null arguments and ensure the method behaves as
 *    expected (throws {@link NullPointerException} when a required argument is {@code null}).
 *
 * 4. **Default‑method sanity checks** – confirm the default implementations from the
 *    {@code ClassFactory} interface behave as documented (they should return {@code false}
 *    for {@code isObjectFinal()} and perform no‑op for the other methods).
 */
public class ImmutableListFactoryTest {

    // ------------------------------------------------------------------------
    // 1. Public methods of ImmutableListFactory (including inherited defaults)
    // ------------------------------------------------------------------------
    //   - Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    //   - default boolean isObjectFinal()
    //   - default void gatherRemainingValues(Resolver resolver, JsonObject jObj,
    //                                        List<Object> arguments, Set<String> excludedFields)
    // ------------------------------------------------------------------------

    /**
     * Helper that creates a minimal, fully‑initialised {@link JsonReader} instance.
     * The reader supplies a concrete {@link Resolver} that can be used in the tests.
     */
    private static JsonReader createJsonReader() {
        // An empty JSON document is sufficient – we never actually read from it.
        ByteArrayInputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        return new JsonReader(emptyStream, new com.cedarsoftware.io.ReadOptions());
    }

    /**
     * Basic test – verifies that {@code newInstance} returns a non‑null {@link SealableList}
     * and that the list’s sealed supplier is the same instance supplied by the resolver.
     */
    @Test
    public void testNewInstanceCreatesSealableList() {
        JsonReader reader = createJsonReader();
        Resolver resolver = reader.getResolver();

        ImmutableListFactory factory = new ImmutableListFactory();

        // The arguments themselves are not used by the implementation, but we pass
        // realistic values to match the method signature.
        Class<?> dummyClass = java.util.List.class;
        JsonObject dummyJsonObject = new JsonObject();

        Object result = factory.newInstance(dummyClass, dummyJsonObject, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be a SealableList", result instanceof SealableList);

        // Verify that the sealed supplier inside the list is the same as the one from the resolver.
        SealableList<?> sealableList = (SealableList<?>) result;
        assertSame("SealableList must use the resolver's sealed supplier",
                resolver.getSealedSupplier(),
                sealableList.getSealedSupplier());
    }

    /**
     * Edge‑case: passing {@code null} for the {@link Resolver} argument must result in a
     * {@link NullPointerException} because the implementation dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        ImmutableListFactory factory = new ImmutableListFactory();
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    /**
     * Edge‑case: passing {@code null} for the {@code Class<?>} argument.
     * The implementation does not use this argument, so a non‑null {@link SealableList}
     * should still be returned.
     */
    @Test
    public void testNewInstanceWithNullClass() {
        JsonReader reader = createJsonReader();
        Resolver resolver = reader.getResolver();

        ImmutableListFactory factory = new ImmutableListFactory();

        Object result = factory.newInstance(null, new JsonObject(), resolver);
        assertNotNull("Result should not be null when class argument is null", result);
        assertTrue(result instanceof SealableList);
    }

    /**
     * Edge‑case: passing {@code null} for the {@link JsonObject} argument.
     * The method does not reference this argument, so normal operation is expected.
     */
    @Test
    public void testNewInstanceWithNullJsonObject() {
        JsonReader reader = createJsonReader();
        Resolver resolver = reader.getResolver();

        ImmutableListFactory factory = new ImmutableListFactory();

        Object result = factory.newInstance(Object.class, null, resolver);
        assertNotNull("Result should not be null when JsonObject argument is null", result);
        assertTrue(result instanceof SealableList);
    }

    // ------------------------------------------------------------------------
    // 2. Tests for the default methods declared in JsonReader.ClassFactory
    // ------------------------------------------------------------------------

    /**
     * The default implementation of {@code isObjectFinal()} returns {@code false}.
     */
    @Test
    public void testIsObjectFinalDefault() {
        ImmutableListFactory factory = new ImmutableListFactory();
        assertFalse("Default isObjectFinal() should return false", factory.isObjectFinal());
    }

    /**
     * The default implementation of {@code gatherRemainingValues(...)} is a no‑op.
     * We simply invoke it to ensure it does not throw.
     */
    @Test
    public void testGatherRemainingValuesDefaultDoesNotThrow() {
        ImmutableListFactory factory = new ImmutableListFactory();
        JsonReader reader = createJsonReader();
        Resolver resolver = reader.getResolver();
        JsonObject jsonObject = new JsonObject();

        // Using empty collections for the remaining arguments.
        java.util.List<Object> arguments = new java.util.ArrayList<>();
        java.util.Set<String> excludedFields = new java.util.HashSet<>();

        // Should complete without exception.
        factory.gatherRemainingValues(resolver, jsonObject, arguments, excludedFields);
    }
}
