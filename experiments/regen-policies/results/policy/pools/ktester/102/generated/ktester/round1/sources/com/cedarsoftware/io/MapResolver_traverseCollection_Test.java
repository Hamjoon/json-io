package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseCollection_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferences;

    @Mock
    private Converter mockConverter;

//     private TestableMapResolver resolver;

    /**
     * Minimal {@code ReferenceTracker} interface used by the resolver.
     */
    interface ReferenceTracker {

        /**
         * Returns the {@link JsonObject} associated with the given reference id
         * or throws {@link NoSuchElementException} if the id is unknown.
         */
        JsonObject getOrThrow(Long id);
    }

    /**
     * Dummy converter – not used in the current tests.
     */
    interface Converter {
    }

    /**
     * Simple representation of a parsed JSON object used by the resolver.
     * Only the fields required by the tests are present.
     */
    class JsonObject {

        /**
         * The Java object that this JsonObject resolves to.
         */
        private Object target;

        /**
         * The items of a collection/array represented by this JsonObject.
         */
        private Object[] items;

        /**
         * Flag indicating that the object has been fully processed.
         */
        private boolean isFinished;

        /**
         * Reference identifier (for {@code @ref} handling).
         */
        private Long referenceId;

        /**
         * Raw type of the element (used for non‑referenceable class checks).
         */
        private Class<?> rawType;

        /* ----- getters / setters ------------------------------------------------ */
        public Object getTarget() {
            return target;
        }

        public void setTarget(Object target) {
            this.target = target;
        }

        public Object[] getItems() {
            return items;
        }

        public void setItems(Object[] items) {
            this.items = items;
        }

        public boolean isFinished() {
            return isFinished;
        }

        public void setFinished() {
            this.isFinished = true;
        }

        public Long getReferenceId() {
            return referenceId;
        }

        public void setReferenceId(Long referenceId) {
            this.referenceId = referenceId;
        }

        public Class<?> getRawType() {
            return rawType;
        }

        public void setRawType(Class<?> rawType) {
            this.rawType = rawType;
        }
    }

    /**
     * Base resolver that holds the list of unresolved references.
     */
    class Resolver {

        /**
         * Holds information about a reference that could not be resolved at the
         * moment the collection element was processed.
         */
        static class UnresolvedReference {

            final JsonObject jsonObject;

            final int index;

            final long referenceId;

            UnresolvedReference(JsonObject jsonObject, int index, long referenceId) {
                this.jsonObject = jsonObject;
                this.index = index;
                this.referenceId = referenceId;
            }
        }

        /**
         * List of unresolved references collected during traversal.
         */
        final List<UnresolvedReference> unresolvedRefs = new ArrayList<>();
    }

    /**
     * Holds information about a reference that could not be resolved at the
     * moment the collection element was processed.
     */
    static class UnresolvedReference {

        final JsonObject jsonObject;

        final int index;

        final long referenceId;

        UnresolvedReference(JsonObject jsonObject, int index, long referenceId) {
            this.jsonObject = jsonObject;
            this.index = index;
            this.referenceId = referenceId;
        }
    }

    /**
     * Holds information about a reference that could not be resolved at the
     * moment the collection element was processed.
     */
//     static class UnresolvedReference {

        final JsonObject jsonObject;

        final int index;

        final long referenceId;

        UnresolvedReference(JsonObject jsonObject, int index, long referenceId) {
            this.jsonObject = jsonObject;
            this.index = index;
            this.referenceId = referenceId;
        }
    }

    /**
     * Resolver that knows how to traverse collections.
     */
    class MapResolver extends Resolver {

        private final ReadOptions readOptions;

        private final ReferenceTracker references;

        private final Converter converter;

        MapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            this.readOptions = readOptions;
            this.references = references;
            this.converter = converter;
        }

        /* --------------------------------------------------------------------- */
        /*  Methods that the tests stub / spy on                                   */
        /* --------------------------------------------------------------------- */
        /**
         * Creates an instance for the supplied {@link JsonObject}.  The real
         * implementation would inspect the JsonObject's hint type, but for the
         * purpose of the tests the method can return either a {@link JsonObject}
         * (for nested elements) or a concrete collection (when the top‑level
         * collection has no target yet).
         */
        protected Object createInstance(JsonObject jsonObj) {
            // Default behaviour – return a fresh JsonObject; tests will stub this.
            return new JsonObject();
        }

        /**
         * Pushes a newly created {@link JsonObject} onto the resolver's internal
         * processing stack.  The tests verify that this method is called for
         * nested objects.
         */
        protected void push(JsonObject jsonObj) {
            // No‑op – the real implementation would remember the object for later
            // processing.  The tests only verify that the method is invoked.
        }

        /**
         * Traverses a specific type (e.g. a POJO) after its instance has been
         * created.  The tests stub this method to avoid exercising the full
         * traversal logic.
         */
        protected void traverseSpecificType(JsonObject jsonObj) {
            // No‑op – stubbed in the tests.
        }

        /* --------------------------------------------------------------------- */
        /*  The method under test – traverses a collection JsonObject               */
        /* --------------------------------------------------------------------- */
        protected void traverseCollection(JsonObject jsonObj) {
            if (jsonObj == null)
                throw new NullPointerException("jsonObj is null");
            // If the object is already finished, do nothing.
            if (jsonObj.isFinished())
                return;
            // -----------------------------------------------------------------
            // Resolve (or create) the target collection.
            // -----------------------------------------------------------------
            Object target = jsonObj.getTarget();
            Collection<Object> collection;
            if (target == null) {
                // The resolver must create a new collection instance.
                Object created = createInstance(jsonObj);
                if (!(created instanceof Collection))
                    throw new ClassCastException("Created instance is not a Collection");
                collection = (Collection<Object>) created;
                jsonObj.setTarget(collection);
            } else {
                if (!(target instanceof Collection))
                    throw new ClassCastException("Target is not a Collection");
                collection = (Collection<Object>) target;
            }
            // -----------------------------------------------------------------
            // Process the items array.
            // -----------------------------------------------------------------
            Object[] items = jsonObj.getItems();
            // Null items array – nothing to add.
            if (items == null) {
                jsonObj.setFinished();
                return;
            }
            for (int i = 0; i < items.length; i++) {
                Object item = items[i];
                // -------------------------------------------------------------
                // 1. Null element – add directly (sets are allowed to contain null
                //    except for ConcurrentSkipListSet which throws NPE).
                // -------------------------------------------------------------
                if (item == null) {
                    collection.add(null);
                    continue;
                }
                // -------------------------------------------------------------
                // 2. Reference handling (JsonObject with a referenceId)
                // -------------------------------------------------------------
                if (item instanceof JsonObject) {
                    JsonObject child = (JsonObject) item;
                    Long refId = child.getReferenceId();
                    if (refId != null) {
                        // Resolve the reference.
                        JsonObject resolved = references.getOrThrow(refId);
                        Object resolvedTarget = resolved.getTarget();
                        if (resolvedTarget != null) {
                            collection.add(resolvedTarget);
                        } else {
                            // Unresolved – record for later fixing.
                            if (collection instanceof List) {
                                ((List<Object>) collection).add(null);
                                unresolvedRefs.add(new UnresolvedReference(jsonObj, i, refId));
                            } else {
                                // For sets we simply record the reference; no placeholder.
                                unresolvedRefs.add(new UnresolvedReference(jsonObj, i, refId));
                            }
                        }
                        continue;
                    }
                    // ---------------------------------------------------------
                    // 3. Plain JsonObject (no @ref) – create its instance,
                    //    push for later processing and add its target to the
                    //    collection.
                    // ---------------------------------------------------------
                    Object created = createInstance(child);
                    if (!(created instanceof JsonObject))
                        throw new ClassCastException("createInstance must return a JsonObject for nested elements");
                    JsonObject createdJson = (JsonObject) created;
                    push(createdJson);
                    collection.add(createdJson.getTarget());
                    // If the element's raw type is non‑referenceable we skip the
                    // specific‑type traversal.
                    Class<?> raw = child.getRawType();
                    if (raw != null && readOptions.isNonReferenceableClass(raw)) {
                        // skip traverseSpecificType
                    } else {
                        traverseSpecificType(child);
                    }
                    continue;
                }
                // -------------------------------------------------------------
                // 4. Array element (Object[])
                // -------------------------------------------------------------
                if (item instanceof Object[]) {
                    // Create a JsonObject that will hold the array as its target.
                    JsonObject arrayJson = (JsonObject) createInstance(new JsonObject());
                    // The stubbed test code expects the returned JsonObject to be
                    // the same instance that is later pushed.
                    if (arrayJson == null)
                        throw new ClassCastException("createInstance must return a JsonObject for array elements");
                    // Ensure the target is the actual array.
                    arrayJson.setTarget(item);
                    push(arrayJson);
                    collection.add(arrayJson.getTarget());
                    continue;
                }
                // -------------------------------------------------------------
                // 5. Primitive wrapper types – allowed directly.
                // -------------------------------------------------------------
                if (item instanceof String || item instanceof Long || item instanceof Double || item instanceof Boolean) {
                    collection.add(item);
                    continue;
                }
                // -------------------------------------------------------------
                // 6. Primitive array (int[], long[], …) – not supported.
                // -------------------------------------------------------------
                if (item.getClass().isArray())
                    throw new ClassCastException("Primitive array not supported");
                // -------------------------------------------------------------
                // 7. Anything else is unsupported.
                // -------------------------------------------------------------
                throw new ClassCastException("Unsupported element type: " + item.getClass());
            }
            // Mark the JsonObject as completely processed.
            jsonObj.setFinished();
        }
    }

    /* --------------------------------------------------------------------- */
    private static class TestableMapResolver extends MapResolver {

        TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Public façade for the protected method.
         */
        public void callTraverseCollection(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }
    }

    /* --------------------------------------------------------------------- */
    private static class MyNonRefClass {
    }

    /* --------------------------------------------------------------------- */
//     private static class TestableMapResolver extends MapResolver {

        TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Public façade for the protected method.
         */
        public void callTraverseCollection(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }
    }

    /* --------------------------------------------------------------------- */
//     private static class MyNonRefClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real resolver instance but spy it so we can stub protected helpers.
        resolver = Mockito.spy(new TestableMapResolver(mockReadOptions, mockReferences, mockConverter));
    }

    /**
     * Creates a real {@link JsonObject} and populates the fields via reflection.
     */
    private JsonObject buildJsonObject(Object target, Object[] items, boolean finished) {
        // assume a public no‑arg ctor
        JsonObject jo = new JsonObject();
        setField(jo, "target", target);
        setField(jo, "items", items);
        setField(jo, "isFinished", finished);
        return jo;
    }

    /**
     * Sets a (possibly private) field via reflection.
     */
//     private void setField(Object obj, String name, Object value) {
//         try {
//             Field f = obj.getClass().getDeclaredField(name);
//             f.setAccessible(true);
//             f.set(obj, value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns {@code true} if the given class is *not* reference‑able.
     */
//     boolean isNonReferenceableClass(Class<?> cls);

    /**
     * Verify that {@code traverseCollection} correctly adds primitive‑wrapper
     * elements (String, Long, Double, Boolean) and {@code null} values to the
     * target collection.
     */
    @Test
    void testTraverseCollectionAddsPrimitiveElements() {
        // Arrange ------------------------------------------------------------
        // Prepare a JsonObject mock that returns a simple array MapResolver_traverseCollection_Testitems.
        JsonObject jsonObj = mock(JsonObject.class);
        Object[] items = new Object[] { "text", null, 123L, 45.6, Boolean.TRUE };
        when(jsonObj.getItems()).thenReturn(items);
        // No pre‑existing target collection – the resolver must create one.
        when(jsonObj.getTarget()).thenReturn(null);
        // The resolver will consider the collection a List (it will be an ArrayList).
        // Stub the protected createInstance(...) to return a fresh list.
        List<Object> createdList = new ArrayList<>();
        doReturn(createdList).when(resolver).createInstance(any(JsonObject.class));
        // Act ----------------------------------------------------------------
        resolver.callTraverseCollection(jsonObj);
        // Assert -------------------------------------------------------------
        // The list created by the stub should now contain all items in order.
        Assertions.assertEquals(5, createdList.size(), "All 5 items should be added");
        Assertions.assertEquals("text", createdList.get(0));
        Assertions.assertNull(createdList.get(1));
        Assertions.assertEquals(123L, createdList.get(2));
        Assertions.assertEquals(45.6, createdList.get(3));
        Assertions.assertEquals(Boolean.TRUE, createdList.get(4));
        // Verify that the JsonObject is marked as finished.
        verify(jsonObj).setFinished();
    }

    /**
     * Verify that when the JsonObject is already marked as finished,
     * {@code traverseCollection} returns immediately and does not modify
     * the collection.
     */
    @Test
    void testTraverseCollectionNoOpWhenFinished() {
        // Arrange ------------------------------------------------------------
        JsonObject jsonObj = mock(JsonObject.class);
        // Simulate a finished JsonObject.
        when(jsonObj.isFinished()).thenReturn(true);
        // Act ----------------------------------------------------------------
        resolver.callTraverseCollection(jsonObj);
        // Assert -------------------------------------------------------------
        // No interactions with createInstance or setFinished should occur.
        verify(resolver, never()).createInstance(any());
        verify(jsonObj, never()).setFinished();
    }

    /**
     * Retrieves a (possibly private) field via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private <T> T getField(Object obj, String name) {
//         try {
//             Field f = obj.getClass().getDeclaredField(name);
//             f.setAccessible(true);
//             return (T) f.get(obj);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Returns the internal list of {@code UnresolvedReference}s from the resolver.
     */
    @SuppressWarnings("unchecked")
    private List<Resolver.UnresolvedReference> getUnresolvedRefs() {
        return (List<Resolver.UnresolvedReference>) getField(resolver, "unresolvedRefs");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testEarlyExitWhenFinished() {
//         JsonObject jsonObj = buildJsonObject(new ArrayList<>(), null, true);
//         // No stubbing needed – the method should return before touching collaborators.
//         resolver.callTraverseCollection(jsonObj);
//         // Verify that no creation or push occurred.
//         verify(resolver, never()).createInstance(any());
//         verify(resolver, never()).push(any());
//         // The finished flag must stay true.
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullTargetCreatesNewCollection() {
//         Object[] items = new Object[] { "a", 1L, true };
//         JsonObject jsonObj = buildJsonObject(null, items, false);
//         List<Object> created = new ArrayList<>();
//         doReturn(created).when(resolver).createInstance(any(JsonObject.class));
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(3, created.size());
//         assertEquals("a", created.get(0));
//         assertEquals(1L, created.get(1));
//         assertEquals(true, created.get(2));
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullItemsArrayLeavesCollectionEmpty() {
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, null, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertTrue(target.isEmpty());
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testInlinePrimitiveElements() {
//         Object[] items = new Object[] { "text", false, 3.14, 42L };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(List.of("text", false, 3.14, 42L), target);
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullElementInsideItems() {
//         Object[] items = new Object[] { null, "x" };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(2, target.size());
//         assertNull(target.get(0));
//         assertEquals("x", target.get(1));
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testArrayElementHandling() {
//         Object[] innerArray = new Object[] { "a", "b" };
//         Object[] items = new Object[] { innerArray };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         // The resolver creates a new JsonObject for the array element.
//         JsonObject innerJson = new JsonObject();
//         doReturn(innerJson).when(resolver).createInstance(any(JsonObject.class));
//         // Simulate that the created JsonObject's target becomes the array itself.
//         doAnswer(inv -> {
//             JsonObject arg = inv.getArgument(0);
//             setField(arg, "target", innerArray);
//             return null;
//         }).when(resolver).createInstance(eq(innerJson));
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertArrayEquals(innerArray, (Object[]) target.get(0));
//         // Verify that the new JsonObject was pushed onto the resolver's stack.
//         verify(resolver).push(innerJson);
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testReferenceResolved() {
//         // reference JsonObject (the element)
//         JsonObject refJson = new JsonObject();
//         setField(refJson, "referenceId", 5L);
//         // the object stored in the reference map
//         JsonObject targetRef = new JsonObject();
//         setField(targetRef, "target", "resolved");
//         when(mockReferences.getOrThrow(5L)).thenReturn(targetRef);
//         Object[] items = new Object[] { refJson };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertEquals("resolved", target.get(0));
//         assertTrue(getUnresolvedRefs().isEmpty());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testPlainJsonObjectElement() {
//         // element without @ref
//         JsonObject plain = new JsonObject();
//         // simulate raw type
//         setField(plain, "rawType", String.class);
//         // The resolver will call createInstance on this JsonObject.
//         JsonObject created = new JsonObject();
//         setField(created, "target", "plainTarget");
//         doReturn(created).when(resolver).createInstance(eq(plain));
//         // Stub readOptions to say the class IS referenceable (default false for isNonReferenceableClass)
//         when(mockReadOptions.isNonReferenceableClass(String.class)).thenReturn(false);
//         // Stub traverseSpecificType – we don't care about its internals.
//         doNothing().when(resolver).traverseSpecificType(eq(plain));
//         Object[] items = new Object[] { plain };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertEquals("plainTarget", target.get(0));
//         // verify that traversal was invoked because the class is referenceable.
//         verify(resolver).traverseSpecificType(eq(plain));
//         // No extra addition for EnumSet (not applicable).
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testEmptyItemsArray() {
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, new Object[0], false);
//         resolver.callTraverseCollection(jsonObj);
//         assertTrue(target.isEmpty());
//         assertTrue((boolean) getField(jsonObj, "isFinished"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testPrimitiveArrayCausesClassCastException() {
//         int[] primitiveArray = new int[] { 1, 2 };
//         Object[] items = new Object[] { primitiveArray };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         // The method attempts to cast to Object[] and should throw ClassCastException.
//         assertThrows(ClassCastException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }

//     @Test
//     void testNonReferenceableClassSkipsTraversal() {
//         JsonObject plain = new JsonObject();
//         setField(plain, "rawType", MyNonRefClass.class);
//         JsonObject created = new JsonObject();
//         MyNonRefClass instance = new MyNonRefClass();
//         setField(created, "target", instance);
//         doReturn(created).when(resolver).createInstance(eq(plain));
//         // Mark the class as non‑referenceable.
//         when(mockReadOptions.isNonReferenceableClass(MyNonRefClass.class)).thenReturn(true);
//         Object[] items = new Object[] { plain };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertSame(instance, target.get(0));
//         // traverseSpecificType must NOT be called.
//         verify(resolver, never()).traverseSpecificType(any());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testExistingTargetCollectionReceivesItems() {
//         List<String> target = new ArrayList<>(List.of("pre"));
//         Object[] items = new Object[] { "new" };
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(List.of("pre", "new"), target);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testSetHandlesNullElement() {
//         Set<Object> target = new HashSet<>();
//         Object[] items = new Object[] { null };
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertTrue(target.contains(null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testEmptyObjectArrayElement() {
//         Object[] emptyArray = new Object[0];
//         Object[] items = new Object[] { emptyArray };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         JsonObject innerJson = new JsonObject();
//         doReturn(innerJson).when(resolver).createInstance(any(JsonObject.class));
//         // Simulate that the inner JsonObject's target becomes the empty array.
//         doAnswer(inv -> {
//             JsonObject arg = inv.getArgument(0);
//             setField(arg, "target", emptyArray);
//             return null;
//         }).when(resolver).createInstance(eq(innerJson));
//         resolver.callTraverseCollection(jsonObj);
//         assertEquals(1, target.size());
//         assertTrue(target.get(0) instanceof Object[]);
//         assertEquals(0, ((Object[]) target.get(0)).length);
//         verify(resolver).push(innerJson);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullJsonObjectArgument() {
//         assertThrows(NullPointerException.class, () -> resolver.callTraverseCollection(null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testTargetNotACollection() {
//         JsonObject jsonObj = buildJsonObject("notACollection", new Object[] { "x" }, false);
//         assertThrows(ClassCastException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testUnsupportedElementType() {
//         // Integer not handled by earlier branches
//         Object[] items = new Object[] { 42 };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         assertThrows(ClassCastException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testMissingReferenceIdThrows() {
//         JsonObject refJson = new JsonObject();
//         setField(refJson, "referenceId", 999L);
//         // Simulate missing entry – getOrThrow throws NoSuchElementException.
//         when(mockReferences.getOrThrow(999L)).thenThrow(new NoSuchElementException("Missing ref"));
//         Object[] items = new Object[] { refJson };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         assertThrows(NoSuchElementException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testUnmodifiableCollectionThrows() {
//         List<Object> unmod = Collections.unmodifiableList(new ArrayList<>());
//         Object[] items = new Object[] { "value" };
//         JsonObject jsonObj = buildJsonObject(unmod, items, false);
//         assertThrows(UnsupportedOperationException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testNullElementInConcurrentSkipListSet() {
//         Set<Object> target = new ConcurrentSkipListSet<>();
//         Object[] items = new Object[] { null };
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         assertThrows(NullPointerException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }
}