package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Type;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseArray_Test {

    @Mock
    ReadOptions readOptionsMock;

    @Mock
    ReferenceTracker referenceTrackerMock;

    // not used in the current tests
    @Mock
    Converter converterMock;

    private TestObjectResolver resolver;

    /**
     * Concrete resolver that delegates to the real implementation but
     * overrides a few protected helpers so that we can control their behaviour
     * without touching private state.
     */
    static class TestObjectResolver extends ObjectResolver {

        /**
         * Used only for enum test – may be {@code null}.
         */
        private Type forcedComponentType;

        /**
         * Cached mocks supplied by the outer test class.
         */
        private final ReadOptions readOptions;

        private final ReferenceTracker referenceTracker;

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
            this.readOptions = ro;
            this.referenceTracker = rt;
            this.forcedComponentType = null;
        }

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv, Type forcedComponentType) {
            this(ro, rt, cv);
            this.forcedComponentType = forcedComponentType;
        }

        /**
         * Expose the protected method under test.
         */
        public void invokeTraverseArray(JsonObject jsonObj) {
            traverseArray(jsonObj);
        }

        /**
         * Stub: just return the object unchanged – except for the enum test
         * where we want the factory to return the raw {@code String}.
         */
        @Override
        protected Object readWithFactoryIfExists(Object o, Type inferredType) {
            // For the enum test we force the factory to “return” the string value.
            if (forcedComponentType != null && forcedComponentType instanceof Class && ((Class<?>) forcedComponentType).isEnum() && o instanceof String) {
                // simulate factory returning the raw string
                return o;
            }
            // default – no factory handling
            return null;
        }

        /**
         * Stub: the resolver never treats any class as non‑referenceable for our tests.
         */
        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        /**
         * Stub: reference tracker is not needed for the exercised branches.
         */
        @Override
        public ReferenceTracker getReferences() {
            return referenceTracker;
        }

        /**
         * The real implementation of {@code setArrayElement} uses reflection
         * (Array.set).  We can safely delegate to the super implementation.
         */
        @Override
        protected void setArrayElement(Object array, int index, Object value) {
            super.setArrayElement(array, index, value);
        }

        /**
         * The real implementation of {@code createInstance} is not required for
         * the current test scenarios (no nested {@code JsonObject} creation).
         */
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            return super.createInstance(jsonObj);
        }

        /**
         * No stack handling is required for the simple cases; override with a no‑op.
         */
        @Override
        public void push(JsonObject jsonObj) {
            // no‑op for tests
        }
    }

    static class MyNonRefClass {
    }

    static class MyRefClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the resolver does not need any special stubbing.
        resolver = new TestObjectResolver(readOptionsMock, referenceTrackerMock, converterMock);
        // isNonReferenceableClass is consulted only for JsonObject elements;
        // returning false keeps the flow simple.
        when(readOptionsMock.isNonReferenceableClass(any())).thenReturn(false);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(readOptionsMock, referenceTrackerMock);
    }

    @Test
    void traverseArray_assignsSimpleValues() {
        Integer[] target = new Integer[3];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { 1, 2, 3 });
        json.setType(Integer[].class);
        resolver.invokeTraverseArray(json);
        assertArrayEquals(new Integer[] { 1, 2, 3 }, target);
        assertTrue(json.isFinished);
    }

    @Test
    void traverseArray_handlesNullElements() {
        String[] target = new String[2];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "hello", null });
        json.setType(String[].class);
        resolver.invokeTraverseArray(json);
        assertArrayEquals(new String[] { "hello", null }, target);
    }

    @Test
    void traverseArray_convertsEmptyStringToNullWhenComponentIsNotString() {
        Integer[] target = new Integer[2];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "   ", 42 });
        json.setType(Integer[].class);
        resolver.invokeTraverseArray(json);
        assertArrayEquals(new Integer[] { null, 42 }, target);
    }

//     @Test
//     void traverseArray_convertsStringToEnumWhenFactoryReturnsString() {
//         // Force the resolver to treat the component type as an enum.
//         resolver = new TestObjectResolver(readOptionsMock, referenceTrackerMock, converterMock, SampleEnum.class);
//         SampleEnum[] target = new SampleEnum[1];
//         JsonObject json = new JsonObject();
//         json.setTarget(target);
//         json.setItems(new Object[] { "TWO" });
//         json.setType(SampleEnum[].class);
//         resolver.invokeTraverseArray(json);
//         assertEquals(SampleEnum.TWO, target[0]);
//     }

    /**
     * Helper to retrieve the protected {@code unresolvedRefs} collection via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<ObjectResolver.UnresolvedReference> getUnresolvedRefs(ObjectResolver r) throws Exception {
        Field f = ObjectResolver.class.getDeclaredField("unresolvedRefs");
        f.setAccessible(true);
        return (List<ObjectResolver.UnresolvedReference>) f.get(r);
    }

    @Test
    void earlyExit_whenJsonObjectAlreadyFinished() {
        JsonObject json = new JsonObject();
        // mark as finished
        json.setFinished();
        int[] target = new int[5];
        json.setTarget(target);
        // size 5, but should be ignored
        json.setItems(new Object[5]);
        json.setType(int[].class);
        // spy to ensure no helper methods are called
        TestObjectResolver spyResolver = spy(resolver);
        spyResolver.invokeTraverseArray(json);
        // array must stay at default values
        assertArrayEquals(new int[5], target);
        // finished flag stays true
        assertTrue(json.isFinished);
        // verify that readWithFactoryIfExists was never invoked
        verify(spyResolver, never()).readWithFactoryIfExists(any(), any());
    }

    @Test
    void earlyExit_whenArrayLengthIsZero() {
        JsonObject json = new JsonObject();
        // json.isFinished defaults to false – no need to set it explicitly
        String[] target = new String[0];
        json.setTarget(target);
        // zero length
        json.setItems(new Object[0]);
        json.setType(String[].class);
        resolver.invokeTraverseArray(json);
        assertTrue(json.isFinished);
        assertEquals(0, target.length);
    }

    @Test
    void factorySpecialHandling_nonEnum() {
        // spy to stub readWithFactoryIfExists for a specific input
        TestObjectResolver spyResolver = spy(resolver);
        Date expectedDate = new Date(1672531200000L);
        doReturn(expectedDate).when(spyResolver).readWithFactoryIfExists(eq("2023-01-01"), any());
        Date[] target = new Date[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "2023-01-01" });
        json.setType(Date[].class);
        spyResolver.invokeTraverseArray(json);
        assertEquals(expectedDate, target[0]);
    }

    @Test
    void charArrayHandling_emptyNestedArray() {
        char[][] target = new char[1][];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        // nested empty array
        json.setItems(new Object[] { new Object[0] });
        json.setType(char[][].class);
        resolver.invokeTraverseArray(json);
        assertNotNull(target[0]);
        assertEquals(0, target[0].length);
    }

    @Test
    void charArrayHandling_stringNestedArray() {
        char[][] target = new char[1][];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        // nested array with a single string
        json.setItems(new Object[] { new Object[] { "abc" } });
        json.setType(char[][].class);
        resolver.invokeTraverseArray(json);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, target[0]);
    }

    @Test
    void nestedNonCharArrayHandling_createsInstanceAndPushes() throws Exception {
        // spy to verify createInstance and push interactions
        TestObjectResolver spyResolver = spy(resolver);
        Object nestedInstance = "nested";
        doReturn(nestedInstance).when(spyResolver).createInstance(any());
        Object[] target = new Object[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { new Object[] { 1, 2, 3 } });
        json.setType(Object[].class);
        spyResolver.invokeTraverseArray(json);
        assertEquals(nestedInstance, target[0]);
        // verify that push was called once with a JsonObject wrapping the nested array
        verify(spyResolver, times(1)).push(any(JsonObject.class));
    }

    @Test
    void jsonObjectElement_withReferenceId_targetPresent() {
        String[] target = new String[1];
        JsonObject refJson = new JsonObject();
        refJson.setTarget("referenced");
        when(referenceTrackerMock.getOrThrow(42L)).thenReturn(refJson);
        JsonObject element = new JsonObject();
        element.setReferenceId(42L);
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { element });
        json.setType(String[].class);
        resolver.invokeTraverseArray(json);
        assertEquals("referenced", target[0]);
    }

    @Test
    void jsonObjectElement_withReferenceId_targetMissing_unresolvedReferenceRecorded() throws Exception {
        Object[] target = new Object[1];
        // target stays null
        JsonObject refJson = new JsonObject();
        when(referenceTrackerMock.getOrThrow(99L)).thenReturn(refJson);
        JsonObject element = new JsonObject();
        element.setReferenceId(99L);
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { element });
        json.setType(Object[].class);
        resolver.invokeTraverseArray(json);
        List<ObjectResolver.UnresolvedReference> unresolved = getUnresolvedRefs(resolver);
        assertEquals(1, unresolved.size());
        ObjectResolver.UnresolvedReference ur = unresolved.get(0);
        // Use reflection to access the private fields of UnresolvedReference
        Field jsonObjField = ObjectResolver.UnresolvedReference.class.getDeclaredField("jsonObj");
        jsonObjField.setAccessible(true);
        JsonObject jsonObjVal = (JsonObject) jsonObjField.get(ur);
        assertSame(json, jsonObjVal);
        Field indexField = ObjectResolver.UnresolvedReference.class.getDeclaredField("index");
        indexField.setAccessible(true);
        int indexVal = (int) indexField.get(ur);
        assertEquals(0, indexVal);
        Field refIdField = ObjectResolver.UnresolvedReference.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        long refIdVal = (long) refIdField.get(ur);
        assertEquals(99L, refIdVal);
    }

    @Test
    void jsonObjectElement_withoutReferenceId_nonReferenceableClass_noPush() throws Exception {
        // make the resolver think MyNonRefClass is non‑referenceable
        when(readOptionsMock.isNonReferenceableClass(MyNonRefClass.class)).thenReturn(true);
        TestObjectResolver spyResolver = spy(resolver);
        MyNonRefClass instance = new MyNonRefClass();
        doReturn(instance).when(spyResolver).createInstance(any());
        MyNonRefClass[] target = new MyNonRefClass[1];
        JsonObject element = new JsonObject();
        element.setType(MyNonRefClass.class);
        // element is not finished – default is false
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { element });
        json.setType(MyNonRefClass[].class);
        spyResolver.invokeTraverseArray(json);
        assertSame(instance, target[0]);
        verify(spyResolver, never()).push(any());
    }

    @Test
    void jsonObjectElement_withoutReferenceId_referenceableClass_pushes() throws Exception {
        // isNonReferenceableClass returns false (default behavior)
        TestObjectResolver spyResolver = spy(resolver);
        MyRefClass instance = new MyRefClass();
        doReturn(instance).when(spyResolver).createInstance(any());
        MyRefClass[] target = new MyRefClass[1];
        JsonObject element = new JsonObject();
        element.setType(MyRefClass.class);
        // element not finished
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { element });
        json.setType(MyRefClass[].class);
        spyResolver.invokeTraverseArray(json);
        assertSame(instance, target[0]);
        verify(spyResolver, times(1)).push(element);
    }

    @Test
    void jsonObjectElement_alreadyFinished_noPush() throws Exception {
        TestObjectResolver spyResolver = spy(resolver);
        MyRefClass instance = new MyRefClass();
        doReturn(instance).when(spyResolver).createInstance(any());
        MyRefClass[] target = new MyRefClass[1];
        JsonObject element = new JsonObject();
        element.setType(MyRefClass.class);
        // already finished
        element.setFinished();
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { element });
        json.setType(MyRefClass[].class);
        spyResolver.invokeTraverseArray(json);
        assertSame(instance, target[0]);
        verify(spyResolver, never()).push(any());
    }

    @Test
    void effectiveComponentTypeFallbackWhenExtractionReturnsNull() {
        // JsonObject type is Object.class – TypeUtilities.extractArrayComponentType will return null.
        Integer[] target = new Integer[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { 42 });
        // generic Object type
        json.setType(Object.class);
        resolver.invokeTraverseArray(json);
        // fallback to raw component type (Integer) – value is stored unchanged.
        assertArrayEquals(new Integer[] { 42 }, target);
    }

    @Test
    void whitespaceStringWithStringComponentType_noNullConversion() {
        String[] target = new String[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "   " });
        json.setType(String[].class);
        resolver.invokeTraverseArray(json);
        assertEquals("   ", target[0]);
    }

    @Test
    void whitespaceStringWithObjectComponentType_noNullConversion() {
        Object[] target = new Object[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "   " });
        json.setType(Object[].class);
        resolver.invokeTraverseArray(json);
        assertEquals("   ", target[0]);
    }

    @Test
    void nonEmptyStringWithNonStringComponentType_noConversion() {
        Integer[] target = new Integer[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "123" });
        json.setType(Integer[].class);
        resolver.invokeTraverseArray(json);
        // The string is copied verbatim because only whitespace strings are coerced.
        assertEquals("123", target[0]);
    }

    @Test
    void nullJsonObjectArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(null));
    }

    @Test
    void nullTargetArray_throwsNPE() {
        JsonObject json = new JsonObject();
        // target is null
        json.setTarget(null);
        json.setItems(new Object[] { 42 });
        json.setType(Integer[].class);
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(json));
    }

    @Test
    void nonArrayTargetObject_throwsException() {
        JsonObject json = new JsonObject();
        // not an array
        json.setTarget(new ArrayList<>());
        json.setItems(new Object[] { "test" });
        json.setType(Object[].class);
        // The reflective Array.set will raise an IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> resolver.invokeTraverseArray(json));
    }

    @Test
    void nullItemsArray_throwsNPE() {
        JsonObject json = new JsonObject();
        json.setTarget(new String[1]);
        // items array is null
        json.setItems(null);
        json.setType(String[].class);
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(json));
    }

    @Test
    void charArrayHandling_nonStringNestedElement_throwsClassCastException() {
        char[][] target = new char[1][];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        // integer instead of String
        json.setItems(new Object[] { new Object[] { 123 } });
        json.setType(char[][].class);
        assertThrows(ClassCastException.class, () -> resolver.invokeTraverseArray(json));
    }

    @Test
    void referenceIdNotFound_propagatesException() {
        JsonObject element = new JsonObject();
        element.setReferenceId(777L);
        when(referenceTrackerMock.getOrThrow(777L)).thenThrow(new RuntimeException("not found"));
        JsonObject json = new JsonObject();
        json.setTarget(new Object[1]);
        json.setItems(new Object[] { element });
        json.setType(Object[].class);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.invokeTraverseArray(json));
        assertEquals("not found", ex.getMessage());
    }

    @Test
    void arrayStoreExceptionDueToTypeMismatch() {
        int[] target = new int[1];
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[] { "notAnInt" });
        json.setType(int[].class);
        assertThrows(ArrayStoreException.class, () -> resolver.invokeTraverseArray(json));
    }
}