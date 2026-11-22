package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseCollection_Test {

    /**
     * Mocks and test fixtures **
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    TestableObjectResolver resolver;

    // a spy so we can stub protected helpers
    TestableObjectResolver spyResolver;

    /**
     * The resolver under test – a concrete subclass that exposes the protected method.
     */
    static class TestableObjectResolver extends ObjectResolver {

        TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        /**
         * expose the protected method for the test
         */
        void invokeTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    /**
     * Simple bean used in a few tests
     */
    static class DummyBean {

        String name = "dummy";
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a real resolver instance and then spy it
        resolver = new TestableObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        spyResolver = Mockito.spy(resolver);
        // default stubs for helpers used inside traverseCollection
        // 1. No factory conversion
        doReturn(null).when(spyResolver).readWithFactoryIfExists(any(), any());
        // 2. createInstance does nothing (it would normally set the target on a JsonObject)
        doNothing().when(spyResolver).createInstance(any());
        // 3. traverseSpecificType does nothing
        doNothing().when(spyResolver).traverseSpecificType(any());
        // 4. getReadOptions returns the mock (already injected)
        doReturn(mockReadOptions).when(spyResolver).getReadOptions();
        // 5. By default, no class is considered non‑referenceable
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
        // 6. References map – empty by default; individual tests can override
        doReturn(new HashMap<>()).when(spyResolver).getReferences();
    }

    /**
     * Helper to create a JsonObject with a target collection and a JSON array **
     */
    private JsonObject makeJsonObject(Collection<Object> target, Object[] jsonArray) {
        JsonObject jo = new JsonObject();
        jo.setTarget(target);
        jo.setJsonArray(jsonArray);
        return jo;
    }

    /**
     * 1. Simple values (String, Long) are added unchanged **
     */
    @Test
    void traverseCollection_addsSimpleValues() {
        List<Object> target = new ArrayList<>();
        JsonObject jo = makeJsonObject(target, new Object[] { "hello", 42L });
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(2, target.size());
        assertEquals("hello", target.get(0));
        assertEquals(42L, target.get(1));
        // jsonObj should be cleared after processing
        assertNull(jo.getJsonArray());
    }

//     @Test
//     void traverseCollection_convertsEnumValuesWhenEnumClassProvided() {
//         List<Object> target = new ArrayList<>();
//         JsonObject jo = makeJsonObject(target, new Object[] { "A", "B" });
//         // supply the enum class name via the special "@enum" entry
//         jo.put("@enum", TestEnum.class.getName());
//         spyResolver.invokeTraverseCollection(jo);
//         assertEquals(2, target.size());
//         assertEquals(TestEnum.A, target.get(0));
//         assertEquals(TestEnum.B, target.get(1));
//     }

    /**
     * 3. Reference handling – known reference resolves to its target **
     */
    @Test
    void traverseCollection_resolvesKnownReference() {
        List<Object> target = new ArrayList<>();
        // the referenced object (the one that the @ref points to)
        JsonObject referenced = new JsonObject();
        referenced.setTarget("resolved-value");
        // id 1 -> referenced object
        Map<Long, JsonObject> refMap = new HashMap<>();
        refMap.put(1L, referenced);
        // the JsonObject that appears in the array and contains @ref = 1
        JsonObject refHolder = new JsonObject();
        refHolder.put("@ref", 1L);
        // simulate that getReferenceId() returns the id
        when(refHolder.getReferenceId()).thenReturn(1L);
        JsonObject jo = makeJsonObject(target, new Object[] { refHolder });
        // stub getReferences() to return our map
        doReturn(refMap).when(spyResolver).getReferences();
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(1, target.size());
        assertEquals("resolved-value", target.get(0));
    }

    /**
     * 4. Unresolved reference in a List results in a temporary null placeholder **
     */
    @Test
    void traverseCollection_unresolvedReferenceAddsNullPlaceholderForList() {
        List<Object> target = new ArrayList<>();
        JsonObject refHolder = mock(JsonObject.class);
        when(refHolder.getReferenceId()).thenReturn(99L);
        when(refHolder.get("@ref")).thenReturn(99L);
        JsonObject jo = makeJsonObject(target, new Object[] { refHolder });
        // empty references map – the id 99 cannot be found
        doReturn(new HashMap<Long, JsonObject>()).when(spyResolver).getReferences();
        spyResolver.invokeTraverseCollection(jo);
        // because the collection is a List, a null placeholder should be added
        assertEquals(1, target.size());
        assertNull(target.get(0));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void itemsNull_NoChange() {
        List<Object> target = new ArrayList<>();
        // jsonArray = null
        JsonObject jo = makeJsonObject(target, null);
        spyResolver.invokeTraverseCollection(jo);
        assertTrue(target.isEmpty(), "Target collection must stay empty");
        assertNull(jo.getJsonArray(), "JsonObject must be cleared (jsonArray becomes null)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullElementAdded() {
        LinkedList<Object> target = new LinkedList<>();
        JsonObject jo = makeJsonObject(target, new Object[] { null });
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(1, target.size());
        assertNull(target.getFirst(), "The null element should be present");
        assertNull(jo.getJsonArray(), "JsonObject should be cleared");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void factoryCreatesSpecialObject() {
        HashSet<Object> target = new HashSet<>();
        JsonObject jo = makeJsonObject(target, new Object[] { "factoryKey" });
        // stub factory conversion
        Object special = new Object();
        doReturn(special).when(spyResolver).readWithFactoryIfExists(eq("factoryKey"), any());
        spyResolver.invokeTraverseCollection(jo);
        assertTrue(target.contains(special), "Special object returned by factory must be added");
        assertNull(jo.getJsonArray(), "JsonObject should be cleared");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void primitiveValuesWithoutEnum() {
        ArrayList<Object> target = new ArrayList<>();
        JsonObject jo = makeJsonObject(target, new Object[] { "text", true, 3.14, 42L });
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(Arrays.asList("text", true, 3.14, 42L), target);
        assertNull(jo.getJsonArray());
    }

//     @Test
//     void primitiveValuesWithEnumConversion() {
//         ArrayList<Object> target = new ArrayList<>();
//         JsonObject jo = makeJsonObject(target, new Object[] { "RED", "GREEN" });
//         // supply enum class name
//         jo.put("@enum", Color.class.getName());
//         spyResolver.invokeTraverseCollection(jo);
//         assertEquals(Arrays.asList(Color.RED, Color.GREEN), target);
//         assertNull(jo.getJsonArray());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void arrayElementCreatesNestedJsonObject() {
        List<Object> target = new ArrayList<>();
        String[] innerArray = new String[] { "a", "b" };
        JsonObject jo = makeJsonObject(target, new Object[] { innerArray });
        // capture the JsonObject created for the array element
        ArgumentCaptor<JsonObject> captor = ArgumentCaptor.forClass(JsonObject.class);
        doAnswer(invocation -> {
            JsonObject nested = invocation.getArgument(0);
            // simulate createInstance populating the target with a List of the array contents
            List<String> list = Arrays.asList((String[]) nested.getJsonArray());
            nested.setTarget(list);
            return null;
        }).when(spyResolver).createInstance(captor.capture());
        // spy on push to verify it is called once
        doNothing().when(spyResolver).push(any());
        spyResolver.invokeTraverseCollection(jo);
        // after processing, the collection should contain the List created above
        assertEquals(1, target.size());
        assertTrue(target.get(0) instanceof List);
        assertEquals(Arrays.asList("a", "b"), target.get(0));
        // verify push was called with the nested JsonObject
        verify(spyResolver, times(1)).push(any());
        assertNull(jo.getJsonArray());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void referenceIdResolved() {
        List<Object> target = new LinkedList<>();
        // referenced object with id 1
        JsonObject referenced = new JsonObject();
        referenced.setTarget("resolved-value");
        Map<Long, JsonObject> refMap = new HashMap<>();
        refMap.put(1L, referenced);
        // JsonObject that holds the @ref
        JsonObject refHolder = mock(JsonObject.class);
        when(refHolder.getReferenceId()).thenReturn(1L);
        when(refHolder.get("@ref")).thenReturn(1L);
        JsonObject jo = makeJsonObject(target, new Object[] { refHolder });
        doReturn(refMap).when(spyResolver).getReferences();
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(1, target.size());
        assertEquals("resolved-value", target.get(0));
        assertNull(jo.getJsonArray());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void referenceIdUnresolvedListAddsNullPlaceholder() {
        List<Object> target = new ArrayList<>();
        JsonObject refHolder = mock(JsonObject.class);
        when(refHolder.getReferenceId()).thenReturn(99L);
        when(refHolder.get("@ref")).thenReturn(99L);
        JsonObject jo = makeJsonObject(target, new Object[] { refHolder });
        doReturn(new HashMap<Long, JsonObject>()).when(spyResolver).getReferences();
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(1, target.size());
        assertNull(target.get(0), "Placeholder null should be added for unresolved reference");
        assertNull(jo.getJsonArray());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void referenceIdUnresolvedNonListNoPlaceholder() {
        Set<Object> target = new HashSet<>();
        JsonObject refHolder = mock(JsonObject.class);
        when(refHolder.getReferenceId()).thenReturn(3L);
        when(refHolder.get("@ref")).thenReturn(3L);
        JsonObject jo = makeJsonObject(target, new Object[] { refHolder });
        doReturn(new HashMap<Long, JsonObject>()).when(spyResolver).getReferences();
        spyResolver.invokeTraverseCollection(jo);
        assertTrue(target.isEmpty(), "Non‑list collection must not receive a placeholder");
        assertNull(jo.getJsonArray());
    }

    @Test
    void jsonObjectWithoutReferenceCreatesInstanceAndTraverses() {
        Set<Object> target = new HashSet<>();
        // element JsonObject without @ref
        JsonObject element = new JsonObject();
        element.put("@type", DummyBean.class.getName());
        // stub createInstance to set the target to a DummyBean instance
        doAnswer(invocation -> {
            JsonObject arg = invocation.getArgument(0);
            arg.setTarget(new DummyBean());
            return null;
        }).when(spyResolver).createInstance(eq(element));
        JsonObject jo = makeJsonObject(target, new Object[] { element });
        spyResolver.invokeTraverseCollection(jo);
        assertEquals(1, target.size());
        assertTrue(target.iterator().next() instanceof DummyBean);
        assertNull(jo.getJsonArray());
    }

//     @Test
//     void enumSetSkipsAddingElementsFromJsonObject() {
//         EnumSet<Day> target = EnumSet.noneOf(Day.class);
//         JsonObject element = new JsonObject();
//         element.put("@type", Day.class.getName());
//         // createInstance will set target to Day.MONDAY
//         doAnswer(invocation -> {
//             JsonObject arg = invocation.getArgument(0);
//             arg.setTarget(Day.MONDAY);
//             return null;
//         }).when(spyResolver).createInstance(eq(element));
//         JsonObject jo = makeJsonObject(target, new Object[] { element });
//         spyResolver.invokeTraverseCollection(jo);
//         // EnumSet should still be empty because the method skips adding for EnumSet
//         assertTrue(target.isEmpty(), "EnumSet must not have element added by traverseCollection");
//         assertNull(jo.getJsonArray());
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void invalidEnumClassName_throwsClassNotFoundException() {
        List<Object> target = new ArrayList<>();
        JsonObject jo = makeJsonObject(target, new Object[] { "VALUE" });
        // non‑existent class
        jo.put("@enum", "com.nonexistent.MissingEnum");
        // The method should propagate the ClassNotFoundException
        assertThrows(ClassNotFoundException.class, () -> spyResolver.invokeTraverseCollection(jo), "ClassUtilities.forName should throw ClassNotFoundException for unknown enum class");
    }
}