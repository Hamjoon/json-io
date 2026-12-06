package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseCollection_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferences;

    @Mock
    private Converter mockConverter;

    private TestableMapResolver resolver;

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
    private void setField(Object obj, String name, Object value) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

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
    @SuppressWarnings("unchecked")
    private <T> T getField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the internal list of {@code UnresolvedReference}s from the resolver.
     */
    @SuppressWarnings("unchecked")
    private List<Resolver.UnresolvedReference> getUnresolvedRefs() {
        return (List<Resolver.UnresolvedReference>) getField(resolver, "unresolvedRefs");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEarlyExitWhenFinished() {
        JsonObject jsonObj = buildJsonObject(new ArrayList<>(), null, true);
        // No stubbing needed – the method should return before touching collaborators.
        resolver.callTraverseCollection(jsonObj);
        // Verify that no creation or push occurred.
        verify(resolver, never()).createInstance(any());
        verify(resolver, never()).push(any());
        // The finished flag must stay true.
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullTargetCreatesNewCollection() {
        Object[] items = new Object[] { "a", 1L, true };
        JsonObject jsonObj = buildJsonObject(null, items, false);
        List<Object> created = new ArrayList<>();
        doReturn(created).when(resolver).createInstance(any(JsonObject.class));
        resolver.callTraverseCollection(jsonObj);
        assertEquals(3, created.size());
        assertEquals("a", created.get(0));
        assertEquals(1L, created.get(1));
        assertEquals(true, created.get(2));
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullItemsArrayLeavesCollectionEmpty() {
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, null, false);
        resolver.callTraverseCollection(jsonObj);
        assertTrue(target.isEmpty());
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testInlinePrimitiveElements() {
        Object[] items = new Object[] { "text", false, 3.14, 42L };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(List.of("text", false, 3.14, 42L), target);
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullElementInsideItems() {
        Object[] items = new Object[] { null, "x" };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(2, target.size());
        assertNull(target.get(0));
        assertEquals("x", target.get(1));
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testArrayElementHandling() {
        Object[] innerArray = new Object[] { "a", "b" };
        Object[] items = new Object[] { innerArray };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        // The resolver creates a new JsonObject for the array element.
        JsonObject innerJson = new JsonObject();
        doReturn(innerJson).when(resolver).createInstance(any(JsonObject.class));
        // Simulate that the created JsonObject's target becomes the array itself.
        doAnswer(inv -> {
            JsonObject arg = inv.getArgument(0);
            setField(arg, "target", innerArray);
            return null;
        }).when(resolver).createInstance(eq(innerJson));
        resolver.callTraverseCollection(jsonObj);
        assertEquals(1, target.size());
        assertArrayEquals(innerArray, (Object[]) target.get(0));
        // Verify that the new JsonObject was pushed onto the resolver's stack.
        verify(resolver).push(innerJson);
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testReferenceResolved() {
        // reference JsonObject (the element)
        JsonObject refJson = new JsonObject();
        setField(refJson, "referenceId", 5L);
        // the object stored in the reference map
        JsonObject targetRef = new JsonObject();
        setField(targetRef, "target", "resolved");
        when(mockReferences.getOrThrow(5L)).thenReturn(targetRef);
        Object[] items = new Object[] { refJson };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(1, target.size());
        assertEquals("resolved", target.get(0));
        assertTrue(getUnresolvedRefs().isEmpty());
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testReferenceUnresolvedList() {
//         JsonObject refJson = new JsonObject();
//         setField(refJson, "referenceId", 7L);
//         // target == null
//         JsonObject emptyRef = new JsonObject();
//         when(mockReferences.getOrThrow(7L)).thenReturn(emptyRef);
//         Object[] items = new Object[] { refJson };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         // List receives a null placeholder.
//         assertEquals(1, target.size());
//         assertNull(target.get(0));
//         // One unresolved reference recorded with index 0.
//         List<Resolver.UnresolvedReference> unresolved = getUnresolvedRefs();
//         assertEquals(1, unresolved.size());
//         assertEquals(jsonObj, getField(unresolved.get(0), "jsonObject"));
//         assertEquals(0, getField(unresolved.get(0), "index"));
//         assertEquals(7L, getField(unresolved.get(0), "referenceId"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testReferenceUnresolvedSet() {
//         JsonObject refJson = new JsonObject();
//         setField(refJson, "referenceId", 9L);
//         // target == null
//         JsonObject emptyRef = new JsonObject();
//         when(mockReferences.getOrThrow(9L)).thenReturn(emptyRef);
//         Object[] items = new Object[] { refJson };
//         Set<Object> target = new HashSet<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         // Set must NOT receive a null placeholder.
//         assertTrue(target.isEmpty());
//         // Unresolved reference recorded.
//         List<Resolver.UnresolvedReference> unresolved = getUnresolvedRefs();
//         assertEquals(1, unresolved.size());
//         assertEquals(jsonObj, getField(unresolved.get(0), "jsonObject"));
//         assertEquals(0, getField(unresolved.get(0), "index"));
//         assertEquals(9L, getField(unresolved.get(0), "referenceId"));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testPlainJsonObjectElement() {
        // element without @ref
        JsonObject plain = new JsonObject();
        // simulate raw type
        setField(plain, "rawType", String.class);
        // The resolver will call createInstance on this JsonObject.
        JsonObject created = new JsonObject();
        setField(created, "target", "plainTarget");
        doReturn(created).when(resolver).createInstance(eq(plain));
        // Stub readOptions to say the class IS referenceable (default false for isNonReferenceableClass)
        when(mockReadOptions.isNonReferenceableClass(String.class)).thenReturn(false);
        // Stub traverseSpecificType – we don't care about its internals.
        doNothing().when(resolver).traverseSpecificType(eq(plain));
        Object[] items = new Object[] { plain };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(1, target.size());
        assertEquals("plainTarget", target.get(0));
        // verify that traversal was invoked because the class is referenceable.
        verify(resolver).traverseSpecificType(eq(plain));
        // No extra addition for EnumSet (not applicable).
    }

//     @Test
//     void testEnumSetHandling() {
//         JsonObject plain = new JsonObject();
//         setField(plain, "rawType", MyEnum.class);
//         JsonObject created = new JsonObject();
//         setField(created, "target", MyEnum.A);
//         doReturn(created).when(resolver).createInstance(eq(plain));
//         Object[] items = new Object[] { plain };
//         EnumSet<MyEnum> enumSet = EnumSet.of(MyEnum.A);
//         JsonObject jsonObj = buildJsonObject(enumSet, items, false);
//         resolver.callTraverseCollection(jsonObj);
//         // The element should be added only once (no duplicate add after traverseSpecificType).
//         assertEquals(1, enumSet.size());
//         assertTrue(enumSet.contains(MyEnum.A));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testEmptyItemsArray() {
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, new Object[0], false);
        resolver.callTraverseCollection(jsonObj);
        assertTrue(target.isEmpty());
        assertTrue((boolean) getField(jsonObj, "isFinished"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testPrimitiveArrayCausesClassCastException() {
        int[] primitiveArray = new int[] { 1, 2 };
        Object[] items = new Object[] { primitiveArray };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        // The method attempts to cast to Object[] and should throw ClassCastException.
        assertThrows(ClassCastException.class, () -> resolver.callTraverseCollection(jsonObj));
    }

    @Test
    void testNonReferenceableClassSkipsTraversal() {
        JsonObject plain = new JsonObject();
        setField(plain, "rawType", MyNonRefClass.class);
        JsonObject created = new JsonObject();
        MyNonRefClass instance = new MyNonRefClass();
        setField(created, "target", instance);
        doReturn(created).when(resolver).createInstance(eq(plain));
        // Mark the class as non‑referenceable.
        when(mockReadOptions.isNonReferenceableClass(MyNonRefClass.class)).thenReturn(true);
        Object[] items = new Object[] { plain };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(1, target.size());
        assertSame(instance, target.get(0));
        // traverseSpecificType must NOT be called.
        verify(resolver, never()).traverseSpecificType(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testExistingTargetCollectionReceivesItems() {
        List<String> target = new ArrayList<>(List.of("pre"));
        Object[] items = new Object[] { "new" };
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(List.of("pre", "new"), target);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetHandlesNullElement() {
        Set<Object> target = new HashSet<>();
        Object[] items = new Object[] { null };
        JsonObject jsonObj = buildJsonObject(target, items, false);
        resolver.callTraverseCollection(jsonObj);
        assertEquals(1, target.size());
        assertTrue(target.contains(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testEmptyObjectArrayElement() {
        Object[] emptyArray = new Object[0];
        Object[] items = new Object[] { emptyArray };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        JsonObject innerJson = new JsonObject();
        doReturn(innerJson).when(resolver).createInstance(any(JsonObject.class));
        // Simulate that the inner JsonObject's target becomes the empty array.
        doAnswer(inv -> {
            JsonObject arg = inv.getArgument(0);
            setField(arg, "target", emptyArray);
            return null;
        }).when(resolver).createInstance(eq(innerJson));
        resolver.callTraverseCollection(jsonObj);
        assertEquals(1, target.size());
        assertTrue(target.get(0) instanceof Object[]);
        assertEquals(0, ((Object[]) target.get(0)).length);
        verify(resolver).push(innerJson);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testMixedElementsOrderPreservation() {
//         // primitive string
//         String str = "str";
//         // array element
//         Object[] arr = new Object[] { "arr" };
//         // unresolved reference JsonObject
//         JsonObject refJson = new JsonObject();
//         setField(refJson, "referenceId", 99L);
//         // target == null
//         JsonObject emptyRef = new JsonObject();
//         when(mockReferences.getOrThrow(99L)).thenReturn(emptyRef);
//         // plain JsonObject (no @ref)
//         JsonObject plain = new JsonObject();
//         setField(plain, "rawType", Integer.class);
//         JsonObject plainCreated = new JsonObject();
//         Integer plainInstance = 123;
//         setField(plainCreated, "target", plainInstance);
//         doReturn(plainCreated).when(resolver).createInstance(eq(plain));
//         when(mockReadOptions.isNonReferenceableClass(Integer.class)).thenReturn(false);
//         doNothing().when(resolver).traverseSpecificType(eq(plain));
//         // explicit null
//         Object explicitNull = null;
//         Object[] items = new Object[] { str, arr, refJson, plain, explicitNull };
//         List<Object> target = new ArrayList<>();
//         JsonObject jsonObj = buildJsonObject(target, items, false);
//         // Stub array handling for `arr`
//         JsonObject arrJson = new JsonObject();
//         doReturn(arrJson).when(resolver).createInstance(any(JsonObject.class));
//         doAnswer(inv -> {
//             JsonObject arg = inv.getArgument(0);
//             setField(arg, "target", arr);
//             return null;
//         }).when(resolver).createInstance(eq(arrJson));
//         resolver.callTraverseCollection(jsonObj);
//         // Expected order:
//         // 0: "str"
//         // 1: Object[]{"arr"}
//         // 2: null placeholder (unresolved reference)
//         // 3: 123 (plain object)
//         // 4: null (explicit)
//         assertEquals(5, target.size());
//         assertEquals("str", target.get(0));
//         assertArrayEquals(arr, (Object[]) target.get(1));
//         assertNull(target.get(2));
//         assertEquals(plainInstance, target.get(3));
//         assertNull(target.get(4));
//         // One unresolved reference recorded at index 2.
//         List<Resolver.UnresolvedReference> unresolved = getUnresolvedRefs();
//         assertEquals(1, unresolved.size());
//         assertEquals(jsonObj, getField(unresolved.get(0), "jsonObject"));
//         assertEquals(2, getField(unresolved.get(0), "index"));
//         assertEquals(99L, getField(unresolved.get(0), "referenceId"));
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullJsonObjectArgument() {
        assertThrows(NullPointerException.class, () -> resolver.callTraverseCollection(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testTargetNotACollection() {
        JsonObject jsonObj = buildJsonObject("notACollection", new Object[] { "x" }, false);
        assertThrows(ClassCastException.class, () -> resolver.callTraverseCollection(jsonObj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUnsupportedElementType() {
        // Integer not handled by earlier branches
        Object[] items = new Object[] { 42 };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        assertThrows(ClassCastException.class, () -> resolver.callTraverseCollection(jsonObj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testMissingReferenceIdThrows() {
        JsonObject refJson = new JsonObject();
        setField(refJson, "referenceId", 999L);
        // Simulate missing entry – getOrThrow throws NoSuchElementException.
        when(mockReferences.getOrThrow(999L)).thenThrow(new NoSuchElementException("Missing ref"));
        Object[] items = new Object[] { refJson };
        List<Object> target = new ArrayList<>();
        JsonObject jsonObj = buildJsonObject(target, items, false);
        assertThrows(NoSuchElementException.class, () -> resolver.callTraverseCollection(jsonObj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testUnmodifiableCollectionThrows() {
        List<Object> unmod = Collections.unmodifiableList(new ArrayList<>());
        Object[] items = new Object[] { "value" };
        JsonObject jsonObj = buildJsonObject(unmod, items, false);
        assertThrows(UnsupportedOperationException.class, () -> resolver.callTraverseCollection(jsonObj));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testNullElementInConcurrentSkipListSet() {
        Set<Object> target = new ConcurrentSkipListSet<>();
        Object[] items = new Object[] { null };
        JsonObject jsonObj = buildJsonObject(target, items, false);
        assertThrows(NullPointerException.class, () -> resolver.callTraverseCollection(jsonObj));
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testEnumSetWithNonEnumElementThrows() {
//         JsonObject plain = new JsonObject();
//         setField(plain, "rawType", String.class);
//         JsonObject created = new JsonObject();
//         setField(created, "target", "notAnEnum");
//         doReturn(created).when(resolver).createInstance(eq(plain));
//         Object[] items = new Object[] { plain };
//         EnumSet<MyEnum> enumSet = EnumSet.noneOf(MyEnum.class);
//         JsonObject jsonObj = buildJsonObject(enumSet, items, false);
//         assertThrows(IllegalArgumentException.class, () -> resolver.callTraverseCollection(jsonObj));
//     }
}