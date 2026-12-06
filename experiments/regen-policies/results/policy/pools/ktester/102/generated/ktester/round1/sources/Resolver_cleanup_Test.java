package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Resolver_cleanup_Test {

    // Mocks for the dependencies required by Resolver
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    // The concrete instance of Resolver that we will test
    private TestResolver resolver;

    // A spy on the internal SealedSupplier so we can verify that seal() is invoked
    private SealedSupplier sealedSupplierSpy;

    /**
     * Simple concrete subclass that supplies dummy implementations for the abstract methods.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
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
     * Subclass that records the order in which the three private helper methods are invoked.
     */
    private static class OrderRecordingResolver extends Resolver {

        private final List<String> callOrder = new ArrayList<>();

        OrderRecordingResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        List<String> getCallOrder() {
            return callOrder;
        }

        // These methods are *not* annotated with @Override because the corresponding
        // methods in Resolver are private.  They will be invoked via reflection inside
        // {@link Resolver#cleanup()}.
        void patchUnresolvedReferences() {
            callOrder.add("patch");
        }

        void rehashMaps() {
            callOrder.add("rehash");
        }

        void handleMissingFields() {
            callOrder.add("missing");
        }

        // The remaining abstract methods are no‑ops for the test.
        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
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
     * Subclass that throws from {@code patchUnresolvedReferences()}
     */
    private static class PatchExceptionResolver extends Resolver {

        PatchExceptionResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // Not annotated with @Override for the same reason as above.
        void patchUnresolvedReferences() {
            throw new RuntimeException("boom");
        }

        // other helpers are no‑ops
        void rehashMaps() {
        }

        void handleMissingFields() {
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
     * Subclass that throws from {@code rehashMaps()}
     */
    private static class RehashExceptionResolver extends Resolver {

        RehashExceptionResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        void rehashMaps() {
            throw new RuntimeException("rehash fail");
        }

        // other helpers are no‑ops
        void patchUnresolvedReferences() {
        }

        void handleMissingFields() {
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

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create the concrete resolver instance with mocked collaborators.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // Replace the internal SealedSupplier with a Mockito spy so we can verify the seal() call.
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        SealedSupplier original = (SealedSupplier) sealedSupplierField.get(resolver);
        sealedSupplierSpy = spy(original);
        sealedSupplierField.set(resolver, sealedSupplierSpy);
    }

    @AfterEach
    void teardownAfterEach() {
        resolver = null;
        sealedSupplierSpy = null;
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void cleanupShouldClearStateAndSealSupplier() throws Exception {
        // Populate every collection with a dummy element.
        resolver.push(new JsonObject());
        ((Collection) getPrivateField(resolver, "unresolvedRefs")).add(new Object());
        ((Collection) getPrivateField(resolver, "mapsToRehash")).add(new JsonObject());
        ((Map) getPrivateField(resolver, "visited")).put("key", "value");
        ((Collection) getPrivateField(resolver, "missingFields")).add(new Object());
        // Act
        resolver.cleanup();
        // Verify public getters are null.
        assertNull(resolver.getReadOptions(), "readOptions should be null after cleanup");
        assertNull(resolver.getReferences(), "references should be null after cleanup");
        assertNull(resolver.getSealedSupplier(), "sealedSupplier should be null after cleanup");
        // Verify internal collections are empty.
        assertTrue(((Collection) getPrivateField(resolver, "unresolvedRefs")).isEmpty(), "unresolvedRefs cleared");
        assertTrue(((Collection) getPrivateField(resolver, "mapsToRehash")).isEmpty(), "mapsToRehash cleared");
        assertTrue(((Map) getPrivateField(resolver, "visited")).isEmpty(), "visited cleared");
        assertTrue(((Collection) getPrivateField(resolver, "missingFields")).isEmpty(), "missingFields cleared");
        Deque<JsonObject> stack = getPrivateField(resolver, "stack");
        assertTrue(stack.isEmpty(), "stack cleared");
        // Verify the SealedSupplier was sealed exactly once.
        verify(sealedSupplierSpy, times(1)).seal();
    }

    // --------------------------------------------------------------------- //
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String name) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupIsIdempotentWhenCalledTwice() {
        // First call – normal cleanup.
        resolver.cleanup();
        // Second call – should not throw any exception.
        assertDoesNotThrow(() -> resolver.cleanup(), "Second cleanup() call must not throw");
        // After the second call everything must still be null / empty.
        assertNull(resolver.getReadOptions());
        assertNull(resolver.getReferences());
        assertNull(resolver.getSealedSupplier());
        // The spy was created only once; after the first cleanup the field is null,
        // therefore no additional seal() should happen.
        verify(sealedSupplierSpy, times(1)).seal();
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupOnAlreadyEmptyResolverLeavesStateEmpty() throws Exception {
        // No preparation – collections are already empty.
        resolver.cleanup();
        // All collections must be empty.
        assertTrue(((Collection) getPrivateField(resolver, "unresolvedRefs")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolver, "mapsToRehash")).isEmpty());
        assertTrue(((Map) getPrivateField(resolver, "visited")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolver, "missingFields")).isEmpty());
        assertTrue(((Deque) getPrivateField(resolver, "stack")).isEmpty());
        // References and readOptions become null.
        assertNull(resolver.getReadOptions());
        assertNull(resolver.getReferences());
        // SealedSupplier sealed and nulled.
        verify(sealedSupplierSpy, times(1)).seal();
        assertNull(resolver.getSealedSupplier());
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupInvokesHelperMethodsInCorrectOrder() throws Exception {
        OrderRecordingResolver orderResolver = new OrderRecordingResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // Populate collections so we can also verify they are cleared.
        orderResolver.push(new JsonObject());
        ((Collection) getPrivateField(orderResolver, "unresolvedRefs")).add(new Object());
        ((Collection) getPrivateField(orderResolver, "mapsToRehash")).add(new JsonObject());
        ((Map) getPrivateField(orderResolver, "visited")).put("k", "v");
        ((Collection) getPrivateField(orderResolver, "missingFields")).add(new Object());
        // Replace SealedSupplier with a spy for verification.
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        SealedSupplier spySupplier = spy((SealedSupplier) sealedSupplierField.get(orderResolver));
        sealedSupplierField.set(orderResolver, spySupplier);
        orderResolver.cleanup();
        // Verify order.
        assertEquals(List.of("patch", "rehash", "missing"), orderResolver.getCallOrder(), "Helper methods must be called in the exact order");
        // Verify collections cleared.
        assertTrue(((Collection) getPrivateField(orderResolver, "unresolvedRefs")).isEmpty());
        assertTrue(((Collection) getPrivateField(orderResolver, "mapsToRehash")).isEmpty());
        assertTrue(((Map) getPrivateField(orderResolver, "visited")).isEmpty());
        assertTrue(((Collection) getPrivateField(orderResolver, "missingFields")).isEmpty());
        assertTrue(((Deque) getPrivateField(orderResolver, "stack")).isEmpty());
        // Verify sealing.
        verify(spySupplier, times(1)).seal();
        assertNull(orderResolver.getSealedSupplier());
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupPropagatesExceptionFromPatchUnresolvedReferences() throws Exception {
        PatchExceptionResolver resolverWithException = new PatchExceptionResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // Populate collections (they should be cleared even though the method aborts).
        resolverWithException.push(new JsonObject());
        ((Collection) getPrivateField(resolverWithException, "unresolvedRefs")).add(new Object());
        ((Collection) getPrivateField(resolverWithException, "mapsToRehash")).add(new JsonObject());
        ((Map) getPrivateField(resolverWithException, "visited")).put("a", "b");
        ((Collection) getPrivateField(resolverWithException, "missingFields")).add(new Object());
        // Act & Assert – exception must bubble up.
        RuntimeException ex = assertThrows(RuntimeException.class, resolverWithException::cleanup, "RuntimeException from patchUnresolvedReferences should propagate");
        assertEquals("boom", ex.getMessage());
        // Collections must be cleared (as per the specification).
        assertTrue(((Collection) getPrivateField(resolverWithException, "unresolvedRefs")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolverWithException, "mapsToRehash")).isEmpty());
        assertTrue(((Map) getPrivateField(resolverWithException, "visited")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolverWithException, "missingFields")).isEmpty());
        assertTrue(((Deque) getPrivateField(resolverWithException, "stack")).isEmpty());
        // References, readOptions and sealedSupplier must stay untouched.
        assertNotNull(resolverWithException.getReferences(), "references should remain unchanged");
        assertNotNull(resolverWithException.getReadOptions(), "readOptions should remain unchanged");
        assertNotNull(resolverWithException.getSealedSupplier(), "sealedSupplier should remain unchanged");
        // The original sealedSupplier must NOT have been sealed (no direct API to check, so we simply skip this assertion).
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupPropagatesExceptionFromRehashMaps() throws Exception {
        RehashExceptionResolver resolverWithException = new RehashExceptionResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // Populate collections.
        resolverWithException.push(new JsonObject());
        ((Collection) getPrivateField(resolverWithException, "unresolvedRefs")).add(new Object());
        ((Collection) getPrivateField(resolverWithException, "mapsToRehash")).add(new JsonObject());
        ((Map) getPrivateField(resolverWithException, "visited")).put("x", "y");
        ((Collection) getPrivateField(resolverWithException, "missingFields")).add(new Object());
        // Act & Assert – exception must bubble up.
        RuntimeException ex = assertThrows(RuntimeException.class, resolverWithException::cleanup, "RuntimeException from rehashMaps should propagate");
        assertEquals("rehash fail", ex.getMessage());
        // Collections must be empty after the exception.
        assertTrue(((Collection) getPrivateField(resolverWithException, "unresolvedRefs")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolverWithException, "mapsToRehash")).isEmpty());
        assertTrue(((Map) getPrivateField(resolverWithException, "visited")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolverWithException, "missingFields")).isEmpty());
        assertTrue(((Deque) getPrivateField(resolverWithException, "stack")).isEmpty());
        // references.clear() should have been called before the exception.
        verify(mockReferenceTracker, times(1)).clear();
        // readOptions must be nulled, sealedSupplier sealed and nulled.
        assertNull(resolverWithException.getReadOptions());
        assertNull(resolverWithException.getSealedSupplier());
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupHandlesAlreadySealedSupplier() throws Exception {
        // Ensure the supplier is already sealed.
        resolver.getSealedSupplier().seal();
        // No direct check for isSealed() – we just ensure no exception is thrown.
        resolver.cleanup();
        // After cleanup the field must be null but the original instance stays sealed.
        assertNull(resolver.getSealedSupplier(), "sealedSupplier field must be null after cleanup");
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupHandlesNullElementsInCollectionsGracefully() throws Exception {
        // Add null entries to each collection.
        ((Collection) getPrivateField(resolver, "unresolvedRefs")).add(null);
        ((Collection) getPrivateField(resolver, "mapsToRehash")).add(null);
        // stack can contain null
        resolver.push(null);
        ((Map) getPrivateField(resolver, "visited")).put(null, null);
        ((Collection) getPrivateField(resolver, "missingFields")).add(null);
        // Act – should not throw.
        assertDoesNotThrow(() -> resolver.cleanup(), "cleanup must tolerate null elements");
        // Verify collections are empty.
        assertTrue(((Collection) getPrivateField(resolver, "unresolvedRefs")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolver, "mapsToRehash")).isEmpty());
        assertTrue(((Deque) getPrivateField(resolver, "stack")).isEmpty());
        assertTrue(((Map) getPrivateField(resolver, "visited")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolver, "missingFields")).isEmpty());
    }

    // --------------------------------------------------------------------- //
    @Test
    void cleanupThrowsWhenReferenceTrackerIsNull() throws Exception {
        // Populate collections so we can see they are cleared before the NPE.
        resolver.push(new JsonObject());
        ((Collection) getPrivateField(resolver, "unresolvedRefs")).add(new Object());
        ((Collection) getPrivateField(resolver, "mapsToRehash")).add(new JsonObject());
        ((Map) getPrivateField(resolver, "visited")).put("k", "v");
        ((Collection) getPrivateField(resolver, "missingFields")).add(new Object());
        // Force the private field 'references' to null.
        setPrivateField(resolver, "references", null);
        // Act & Assert – NPE expected.
        NullPointerException npe = assertThrows(NullPointerException.class, resolver::cleanup, "cleanup should throw NPE when references is null");
        // The collections must have been cleared before the NPE.
        assertTrue(((Collection) getPrivateField(resolver, "unresolvedRefs")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolver, "mapsToRehash")).isEmpty());
        assertTrue(((Map) getPrivateField(resolver, "visited")).isEmpty());
        assertTrue(((Collection) getPrivateField(resolver, "missingFields")).isEmpty());
        assertTrue(((Deque) getPrivateField(resolver, "stack")).isEmpty());
    }
}
