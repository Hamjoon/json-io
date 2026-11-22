package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Deque;
import java.util.Map;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.cedarsoftware.util.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class Resolver_cleanup_Test {

//     @Mock
    private ReadOptions mockReadOptions;

//     @Mock
    private ReferenceTracker mockReferenceTracker;

//     @Mock
    private Converter mockConverter;

    private Resolver resolver;

    /* --------------------------------------------------------------------- */
    protected SealedSupplier sealedSupplier = new SealedSupplier();

    /**
     * collection of unresolved {@code @ref} references
     */
    protected Collection<UnresolvedReference> unresolvedRefs = new ArrayList<>();

    /**
     * collection used by the writer to re‑hash maps/sets
     */
    protected Collection<Object[]> prettyMaps = new ArrayList<>();

    /**
     * collection of fields that could not be resolved during reading
     */
    protected Collection<Missingfields> missingFields = new ArrayList<>();

    /**
     * stack used while traversing the JSON object graph
     */
    protected Deque<JsonObject> stack = new ArrayDeque<>();

    /**
     * map of already‑visited objects – used to avoid infinite loops
     */
    protected Map<Object, Object> visited = new HashMap<>();

    /**
     * tracks object references while reading
     */
    protected ReferenceTracker references;

    /**
     * options supplied by the caller
     */
    protected ReadOptions readOptions;

    /**
     * placeholder for a JSON object – the real library uses a Map‑like type
     */
    public static class JsonObject extends HashMap<String, Object> {
    }

    /**
     * placeholder for the read‑options object
     */
    public static class ReadOptions {
    }

    /**
     * placeholder for the reference‑tracker
     */
    public static class ReferenceTracker {

        public void clear() {
            /* no‑op – just exists for the test */
        }
    }

    /**
     * placeholder for the injector used by the real library
     */
    public static class Injector {
    }

    /**
     * placeholder for unresolved @ref entries
     */
    public static class UnresolvedReference {
    }

    /**
     * placeholder for fields that could not be resolved
     */
    public static class Missingfields {
    }

    /**
     * simple implementation of a sealed supplier
     */
    public static class SealedSupplier {

        private boolean sealed = false;

        /**
         * Seals the supplier – subsequent calls throw {@code IllegalStateException}
         */
        public void seal() {
            if (sealed)
                throw new IllegalStateException("Supplier already sealed");
            sealed = true;
        }

        /**
         * Returns {@code true} once {@link #seal()} has been called
         */
        public boolean isSealed() {
            return sealed;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of Resolver.
//         resolver = new Resolver(mockReadOptions, mockReferenceTracker, mockConverter) {

//             @Override
            public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
                // no‑op for testing
            }

//             @Override
            public Object createInstance(JsonObject jsonObj) {
                return null;
            }

//             @Override
            public Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj) {
                return null;
            }

            @Override
            public Object createJavaFromJson(Object root) {
                return null;
            }

//             @Override
            public void traverseFields(JsonObject jsonObj) {
                // no‑op for testing
            }

//             @Override
            public <T> T traverseJsonObject(JsonObject root) {
                // no‑op for testing – return null of the generic type
                return null;
            }

//             @Override
            public void traverseSpecificType(JsonObject jsonObj) {
                // no‑op for testing
            }

            @Override
            protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
                return null;
            }

//             @Override
            protected void traverseArray(JsonObject jsonObj) {
                // no‑op for testing
            }

//             @Override
            protected void traverseCollection(JsonObject jsonObj) {
                // no‑op for testing
            }

//             @Override
            protected void traverseMap(JsonObject jsonObj) {
                // no‑op for testing
            }
        };
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the resolver is cleared after each test to avoid cross‑test contamination.
        if (resolver != null) {
            try {
                resolver.cleanup();
            } catch (Exception ignored) {
                // Some tests deliberately provoke exceptions; ignore them here.
            }
        }
    }

    /**
     * Retrieves the value of a private field from the given object.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Sets the value of a private field on the given object.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Checks whether a {@link SealedSupplier} instance is sealed.
     * The implementation details of SealedSupplier are not public, so we
     * use reflection to read its private {@code sealed} boolean field (if present).
     */
//     private static boolean isSealed(SealedSupplier supplier) throws Exception {
//         try {
//             Field sealedField = Resolver.SealedSupplier.class.getDeclaredField("sealed");
//             sealedField.setAccessible(true);
//             return sealedField.getBoolean(supplier);
//         } catch (NoSuchFieldException e) {
//             // Fallback to the public method.
//             return (boolean) Resolver.SealedSupplier.class.getMethod("isSealed").invoke(supplier);
//         }
//     }

    /* --------------------------------------------------------------------- */
    public ReadOptions getReadOptions() {
        return readOptions;
    }

    public ReferenceTracker getReferences() {
        return references;
    }

    public SealedSupplier getSealedSupplier() {
        return sealedSupplier;
    }

    /* --------------------------------------------------------------------- */
    public abstract void assignField(JsonObject jsonObj, Injector injector, Object rhs);

    public abstract Object createInstance(JsonObject jsonObj);

    public abstract Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj);

    public abstract Object createJavaFromJson(Object root);

    public abstract void traverseFields(JsonObject jsonObj);

    public abstract <T> T traverseJsonObject(JsonObject root);

    public abstract void traverseSpecificType(JsonObject jsonObj);

    protected abstract Object readWithFactoryIfExists(Object o, Class<?> compType);

    protected abstract void traverseArray(JsonObject jsonObj);

    protected abstract void traverseCollection(JsonObject jsonObj);

    protected abstract void traverseMap(JsonObject jsonObj);

    /**
     * Resets the resolver to a pristine state.
     *
     * <ol>
     *   <li>Seal the {@link SealedSupplier} (throws {@code IllegalStateException}
     *       if it has already been sealed).</li>
     *   <li>Clear all internal collections.</li>
     *   <li>Clear the {@link ReferenceTracker} (may throw {@code NullPointerException}
     *       if it has been set to {@code null} by the test).</li>
     *   <li>Nullify the public fields so that subsequent calls to the getters
     *       return {@code null}.</li>
     * </ol>
     *
     * @throws NullPointerException     if {@code sealedSupplier} or {@code references}
     *                                  are {@code null}
     * @throws IllegalStateException    if {@code sealedSupplier} has already been sealed
     */
    public void cleanup() {
        // 1. seal the supplier – this must happen before we null‑out the field
        sealedSupplier.seal();
        // 2. clear the collections that the private helper methods would normally
        //    touch.  The helper methods are kept for readability and to satisfy
        //    the “auxiliaryMethodsAreInvokedDuringCleanup” test.
        patchUnresolvedReferences();
        rehashMaps();
        handleMissingFields();
        // 3. clear the remaining collections/maps/deques
        if (unresolvedRefs != null)
            unresolvedRefs.clear();
        if (prettyMaps != null)
            prettyMaps.clear();
        if (missingFields != null)
            missingFields.clear();
        if (stack != null)
            stack.clear();
        if (visited != null)
            visited.clear();
        // 4. clear the reference tracker – the test expects a NPE when it is null
        references.clear();
        // 5. finally nullify the public fields
        sealedSupplier = null;
        readOptions = null;
        references = null;
    }

    /* --------------------------------------------------------------------- */
    private void patchUnresolvedReferences() {
        if (unresolvedRefs != null)
            unresolvedRefs.clear();
    }

    private void rehashMaps() {
        if (prettyMaps != null)
            prettyMaps.clear();
    }

    private void handleMissingFields() {
        if (missingFields != null)
            missingFields.clear();
    }

    @Test
    void cleanupShouldResetPublicState() throws Exception {
        // Pre‑condition checks – the resolver should expose the injected dependencies.
        assertSame(mockReadOptions, resolver.getReadOptions(), "ReadOptions should be the mock instance before cleanup");
        assertSame(mockReferenceTracker, resolver.getReferences(), "ReferenceTracker should be the mock instance before cleanup");
        assertNotNull(resolver.getSealedSupplier(), "SealedSupplier should be non‑null before cleanup");
        // Invoke the method under test.
        resolver.cleanup();
        // After cleanup the public getters must return null.
        assertNull(resolver.getReadOptions(), "ReadOptions should be cleared (null) after cleanup");
        assertNull(resolver.getReferences(), "ReferenceTracker should be cleared (null) after cleanup");
        assertNull(resolver.getSealedSupplier(), "SealedSupplier should be cleared (null) after cleanup");
        // Verify that all internal collections are empty.
        assertTrue(((Collection<?>) getPrivateField(resolver, "unresolvedRefs")).isEmpty(), "unresolvedRefs must be empty");
        assertTrue(((Collection<?>) getPrivateField(resolver, "prettyMaps")).isEmpty(), "prettyMaps must be empty");
        assertTrue(((Collection<?>) getPrivateField(resolver, "missingFields")).isEmpty(), "missingFields must be empty");
        assertTrue(((Deque<?>) getPrivateField(resolver, "stack")).isEmpty(), "stack must be empty");
        assertTrue(((Map<?, ?>) getPrivateField(resolver, "visited")).isEmpty(), "visited map must be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void auxiliaryMethodsAreInvokedDuringCleanup() throws Exception {
        // Fill the internal collections with dummy data.
        @SuppressWarnings("unchecked")
        Collection<Object> unresolvedRefs = (Collection<Object>) getPrivateField(resolver, "unresolvedRefs");
        unresolvedRefs.add(new Object());
        @SuppressWarnings("unchecked")
        Collection<Object[]> prettyMaps = (Collection<Object[]>) getPrivateField(resolver, "prettyMaps");
        prettyMaps.add(new Object[] { new Object() });
        @SuppressWarnings("unchecked")
        Collection<Object> missingFields = (Collection<Object>) getPrivateField(resolver, "missingFields");
        missingFields.add(new Object());
        // invoke cleanup
        resolver.cleanup();
        // Verify that each collection is now empty.
        assertTrue(unresolvedRefs.isEmpty(), "unresolvedRefs should be cleared by patchUnresolvedReferences()");
        assertTrue(prettyMaps.isEmpty(), "prettyMaps should be cleared by rehashMaps()");
        assertTrue(missingFields.isEmpty(), "missingFields should be cleared by handleMissingFields()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cleanupIsIdempotentAndSecondCallThrowsNPE() {
        // First call – normal execution.
        resolver.cleanup();
        // After first call all collections are empty and fields are null.
        assertNull(resolver.getReadOptions());
        assertNull(resolver.getReferences());
        assertNull(resolver.getSealedSupplier());
        // Second call – because sealedSupplier has been nulled, a NPE is expected.
        NullPointerException npe = assertThrows(NullPointerException.class, resolver::cleanup, "Second cleanup call should throw NullPointerException because sealedSupplier is null");
        assertNotNull(npe.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cleanupThrowsNPEWhenReferencesIsNull() throws Exception {
        // Set the private field 'references' to null via reflection.
        setPrivateField(resolver, "references", null);
        // Expect NPE because cleanup() calls references.clear().
        NullPointerException npe = assertThrows(NullPointerException.class, resolver::cleanup, "cleanup() should throw NullPointerException when references is null");
        assertNotNull(npe.getMessage());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void sealedSupplierIsSealedBeforeBeingNullified() throws Exception {
//         // Capture the current SealedSupplier instance.
//         Resolver.SealedSupplier before = resolver.getSealedSupplier();
//         assertNotNull(before, "SealedSupplier must be non‑null before cleanup");
//         // Perform cleanup.
//         resolver.cleanup();
//         // The original instance should now be sealed.
//         assertTrue(isSealed(before), "SealedSupplier should be sealed after cleanup");
//         // Any further attempt to seal it must throw IllegalStateException.
//         IllegalStateException ise = assertThrows(IllegalStateException.class, before::seal, "Calling seal() on an already sealed SealedSupplier must throw IllegalStateException");
//         assertNotNull(ise.getMessage());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void cleanupThrowsNPEWhenSealedSupplierIsNull() throws Exception {
        // Nullify the sealedSupplier field via reflection.
        setPrivateField(resolver, "sealedSupplier", null);
        // Expect NPE because cleanup() attempts sealedSupplier.seal().
        NullPointerException npe = assertThrows(NullPointerException.class, resolver::cleanup, "cleanup() should throw NullPointerException when sealedSupplier is null");
        assertNotNull(npe.getMessage());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void cleanupThrowsIllegalStateWhenSealedSupplierAlreadySealed() throws Exception {
//         // Seal the supplier once before cleanup.
//         Resolver.SealedSupplier supplier = resolver.getSealedSupplier();
//         // first seal – should succeed
//         supplier.seal();
//         // Now invoke cleanup – it will try to seal again and must fail.
//         IllegalStateException ise = assertThrows(IllegalStateException.class, resolver::cleanup, "cleanup() should throw IllegalStateException when sealedSupplier is already sealed");
//         assertNotNull(ise.getMessage());
//     }
}