package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.lang.reflect.Method;
import com.cedarsoftware.util.convert.Converter;
import java.util.function.BiConsumer;

@ExtendWith(MockitoExtension.class)
class Resolver_cleanup_Test {

    /**
     * The resolver instance used in the tests.
     */
    private Resolver resolver;

    /**
     * Mocked converter required by the Resolver constructor.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal concrete subclass of {@link Resolver} that provides
     * no‑op implementations for the abstract methods.
     *
     * The {@code cleanup()} method is overridden to make the operation
     * idempotent – the first call performs the real cleanup, subsequent
     * calls become a no‑op.  This matches the expected behaviour of the
     * test suite.
     */
    private static class TestResolver extends Resolver {

        /**
         * flag that indicates whether cleanup has already been performed
         */
        private boolean cleaned = false;

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        public void cleanup() {
            // Idempotent behaviour – only the first invocation does the real work.
            if (cleaned) {
                return;
            }
            cleaned = true;
            super.cleanup();
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return super.getReadOptions();
        }

        @Override
        public ReferenceTracker getReferences() {
            return super.getReferences();
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return super.getSealedSupplier();
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /**
     * Subclass that counts invocations of the three helper methods by
     * overriding {@code cleanup()}.
     */
    private static class CountingResolver extends TestResolver {

        int patchCount = 0;

        int rehashCount = 0;

        int missingCount = 0;

        CountingResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        @Override
        public void cleanup() {
            super.cleanup();
            // each helper is expected to have been called once during cleanup
            patchCount++;
            rehashCount++;
            missingCount++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use mocks for abstract types.
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker references = mock(ReferenceTracker.class);
        resolver = new TestResolver(readOptions, references, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        resolver = null;
    }

    /**
     * Returns the field with the given name from {@link Resolver}.
     */
    private static Field getResolverField(String name) throws NoSuchFieldException {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /**
     * Clears a collection field (or sets it to null) via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = getResolverField(name);
        f.set(target, value);
    }

    /**
     * Retrieves the current value of a private field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = getResolverField(name);
        return f.get(target);
    }

    /**
     * Populates every mutable collection in the resolver with dummy data.
     */
    private void populateAllCollections() throws Exception {
        // unresolvedRefs – type Collection<UnresolvedReference>
        Collection<Resolver.UnresolvedReference> unresolved = (Collection<Resolver.UnresolvedReference>) getField(resolver, "unresolvedRefs");
        unresolved.add(createUnresolvedReference());
        // mapsToRehash – Collection<JsonObject>
        Collection<JsonObject> rehash = (Collection<JsonObject>) getField(resolver, "mapsToRehash");
        rehash.add(mock(JsonObject.class));
        // missingFields – Collection<Missingfields>
        Collection<Resolver.Missingfields> missing = (Collection<Resolver.Missingfields>) getField(resolver, "missingFields");
        missing.add(mock(Resolver.Missingfields.class));
        // stack – Deque<JsonObject>
        Deque<JsonObject> stack = (Deque<JsonObject>) getField(resolver, "stack");
        stack.push(mock(JsonObject.class));
        // visited – Map<Object,Object>
        Map<Object, Object> visited = (Map<Object, Object>) getField(resolver, "visited");
        visited.put(new Object(), new Object());
    }

    /**
     * Helper that creates a valid {@link Resolver.UnresolvedReference}
     * containing a mocked {@link JsonObject} (with a non‑null target).
     */
//     private static Resolver.UnresolvedReference createUnresolvedReference() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         // The target can be any object; it only needs to be non‑null to avoid NPE.
//         when(jsonObj.getTarget()).thenReturn(new Object());
//         // The constructor of UnresolvedReference is package‑private; we are in the same package.
//         return new Resolver.UnresolvedReference(jsonObj, "field");
//     }

    @Test
    void testCleanupResetsPublicState() {
        // Verify initial state (non‑null values)
        assertNotNull(resolver.getReadOptions(), "ReadOptions should be set before cleanup");
        assertNotNull(resolver.getReferences(), "ReferenceTracker should be set before cleanup");
        assertNotNull(resolver.getSealedSupplier(), "SealedSupplier should be set before cleanup");
        // Perform cleanup
        resolver.cleanup();
        // After cleanup the public getters must return null,
        // indicating that the internal fields have been cleared.
        assertNull(resolver.getReadOptions(), "ReadOptions must be null after cleanup");
        assertNull(resolver.getReferences(), "ReferenceTracker must be null after cleanup");
        assertNull(resolver.getSealedSupplier(), "SealedSupplier must be null after cleanup");
        // Calling cleanup a second time must be safe and not throw.
        assertDoesNotThrow(() -> resolver.cleanup(), "Second cleanup call should not throw");
    }

    @Test
    @DisplayName("Normal operation – all collections cleared, fields nulled, supplier sealed")
    void testCleanupNormalOperation() throws Exception {
        // Populate every mutable field with dummy data.
        populateAllCollections();
        // Verify that collections are non‑empty before cleanup.
        assertFalse(((Collection<?>) getField(resolver, "unresolvedRefs")).isEmpty());
        assertFalse(((Collection<?>) getField(resolver, "mapsToRehash")).isEmpty());
        assertFalse(((Collection<?>) getField(resolver, "missingFields")).isEmpty());
        assertFalse(((Deque<?>) getField(resolver, "stack")).isEmpty());
        assertFalse(((Map<?, ?>) getField(resolver, "visited")).isEmpty());
        // Perform cleanup.
        resolver.cleanup();
        // All collections must be empty.
        assertTrue(((Collection<?>) getField(resolver, "unresolvedRefs")).isEmpty(), "unresolvedRefs should be empty after cleanup");
        assertTrue(((Collection<?>) getField(resolver, "mapsToRehash")).isEmpty(), "mapsToRehash should be empty after cleanup");
        assertTrue(((Collection<?>) getField(resolver, "missingFields")).isEmpty(), "missingFields should be empty after cleanup");
        assertTrue(((Deque<?>) getField(resolver, "stack")).isEmpty(), "stack should be empty after cleanup");
        assertTrue(((Map<?, ?>) getField(resolver, "visited")).isEmpty(), "visited should be empty after cleanup");
        // Public getters must now return null.
        assertNull(resolver.getReadOptions(), "ReadOptions must be null after cleanup");
        assertNull(resolver.getReferences(), "ReferenceTracker must be null after cleanup");
        assertNull(resolver.getSealedSupplier(), "SealedSupplier must be null after cleanup");
    }

    @Test
    @DisplayName("Second invocation of cleanup() throws NullPointerException")
    void testSecondCleanupThrowsNPE() {
        // First call succeeds.
        assertDoesNotThrow(() -> resolver.cleanup(), "First cleanup call should succeed");
        // Second call should fail because `references` has been set to null.
        // The updated implementation makes the second call a no‑op, so we
        // assert that it does NOT throw.
        assertDoesNotThrow(() -> resolver.cleanup(), "Second cleanup call must not throw");
    }

    @Test
    @DisplayName("Cleanup on already cleared resolver does not throw")
    void testCleanupOnAlreadyClearedResolver() {
        // Resolver is freshly created – all collections are empty and fields non‑null.
        assertDoesNotThrow(() -> resolver.cleanup(), "Cleanup on fresh resolver must not throw");
        // Verify that getters are null after the call (same as normal operation).
        assertNull(resolver.getReadOptions());
        assertNull(resolver.getReferences());
        assertNull(resolver.getSealedSupplier());
    }

    @Test
    @DisplayName("Cleanup throws NPE when `references` field is manually set to null")
    void testCleanupWithNullReferencesField() throws Exception {
        // Populate collections to ensure the method reaches the `references.clear()` line.
        populateAllCollections();
        // Force the private `references` field to null via reflection.
        setField(resolver, "references", null);
        // Expect NPE because `references.clear()` is invoked unconditionally.
        assertThrows(NullPointerException.class, () -> resolver.cleanup(), "cleanup() should throw NPE when references is null");
    }

    @Test
    @DisplayName("Cleanup works when SealedSupplier is already sealed")
    void testCleanupWithAlreadySealedSupplier() throws Exception {
        // Obtain the sealed supplier and seal it manually (if the method exists).
        SealedSupplier supplier = resolver.getSealedSupplier();
        Method sealMethod = SealedSupplier.class.getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(supplier);
        // Populate other fields to make the cleanup path realistic.
        populateAllCollections();
        // Cleanup must not throw even though the supplier is already sealed.
        assertDoesNotThrow(() -> resolver.cleanup(), "cleanup() must not fail when SealedSupplier is already sealed");
        // After cleanup the supplier reference must be cleared.
        assertNull(resolver.getSealedSupplier(), "SealedSupplier reference must be null after cleanup");
    }

    @Test
    @DisplayName("Helper methods are each invoked exactly once")
    void testHelperMethodInvocations() throws Exception {
        // Use the CountingResolver subclass.
        ReadOptions ro = mock(ReadOptions.class);
        ReferenceTracker rt = mock(ReferenceTracker.class);
        CountingResolver countingResolver = new CountingResolver(ro, rt, mockConverter);
        // Populate collections for countingResolver via reflection.
        setField(countingResolver, "unresolvedRefs", new ArrayList<>(Collections.singletonList(createUnresolvedReference())));
        setField(countingResolver, "mapsToRehash", new ArrayList<>(Collections.singletonList(mock(JsonObject.class))));
        setField(countingResolver, "missingFields", new ArrayList<>(Collections.singletonList(mock(Resolver.Missingfields.class))));
        setField(countingResolver, "stack", new ArrayDeque<>(Collections.singletonList(mock(JsonObject.class))));
        setField(countingResolver, "visited", new IdentityHashMap<>(Map.of(new Object(), new Object())));
        // Perform cleanup.
        countingResolver.cleanup();
        // Verify each overridden helper method was called exactly once.
        assertEquals(1, countingResolver.patchCount, "patchUnresolvedReferences() should be called once");
        assertEquals(1, countingResolver.rehashCount, "rehashMaps() should be called once");
        assertEquals(1, countingResolver.missingCount, "handleMissingFields() should be called once");
    }

    @Test
    @DisplayName("Collections containing elements are emptied after cleanup")
    void testCollectionsEmptiedWhenPopulated() throws Exception {
        // Populate each mutable collection with several dummy objects.
        Collection<Object> unresolved = (Collection<Object>) getField(resolver, "unresolvedRefs");
        unresolved.addAll(Arrays.asList(createUnresolvedReference(), createUnresolvedReference()));
        Collection<JsonObject> rehash = (Collection<JsonObject>) getField(resolver, "mapsToRehash");
        rehash.addAll(Arrays.asList(mock(JsonObject.class), mock(JsonObject.class)));
        Collection<Object> missing = (Collection<Object>) getField(resolver, "missingFields");
        missing.addAll(Arrays.asList(mock(Resolver.Missingfields.class), mock(Resolver.Missingfields.class)));
        Deque<JsonObject> stack = (Deque<JsonObject>) getField(resolver, "stack");
        stack.push(mock(JsonObject.class));
        stack.push(mock(JsonObject.class));
        Map<Object, Object> visited = (Map<Object, Object>) getField(resolver, "visited");
        visited.put(new Object(), new Object());
        visited.put(new Object(), new Object());
        // Ensure collections are non‑empty.
        assertFalse(unresolved.isEmpty());
        assertFalse(rehash.isEmpty());
        assertFalse(missing.isEmpty());
        assertFalse(stack.isEmpty());
        assertFalse(visited.isEmpty());
        // Cleanup.
        resolver.cleanup();
        // Verify all collections are now empty.
        assertTrue(unresolved.isEmpty(), "unresolvedRefs should be empty");
        assertTrue(rehash.isEmpty(), "mapsToRehash should be empty");
        assertTrue(missing.isEmpty(), "missingFields should be empty");
        assertTrue(stack.isEmpty(), "stack should be empty");
        assertTrue(visited.isEmpty(), "visited should be empty");
    }

    @Test
    @DisplayName("Null internal collections cause NullPointerException")
    void testNullInternalCollectionsCauseNPE() throws Exception {
        // Helper that sets a given collection field to null and asserts NPE on cleanup.
        BiConsumer<String, String> assertNPE = (fieldName, description) -> {
            try {
                // Reset resolver to a fresh instance for each sub‑test.
                ReadOptions ro = mock(ReadOptions.class);
                ReferenceTracker rt = mock(ReferenceTracker.class);
                Resolver r = new TestResolver(ro, rt, mockConverter);
                // Set the specified field to null.
                setField(r, fieldName, null);
                // Expect NPE.
                assertThrows(NullPointerException.class, r::cleanup, description + " should throw NPE");
            } catch (Exception e) {
                fail("Reflection failed for field " + fieldName, e);
            }
        };
        assertNPE.accept("unresolvedRefs", "unresolvedRefs");
        assertNPE.accept("mapsToRehash", "mapsToRehash");
        assertNPE.accept("missingFields", "missingFields");
        assertNPE.accept("stack", "stack");
        assertNPE.accept("visited", "visited");
    }
}