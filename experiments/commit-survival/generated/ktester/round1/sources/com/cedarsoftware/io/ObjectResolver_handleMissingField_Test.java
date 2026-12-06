package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_handleMissingField_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    private TestableObjectResolver resolver;

    /**
     * Simple POJO used as the target of a {@link JsonObject}.
     */
    static class Simple {

        public String name;
    }

    /**
     * POJO with a primitive field used as the target of a {@link JsonObject}.
     */
    static class WithInt {

        public int number;
    }

    /* --------------------------------------------------------------------- */
    static class DummyTarget {

        public Object fieldA;

        public Object fieldB;

        public Object fieldC;

        public Object fieldD;

        public Object fieldE;

        public Object fieldF;

        public Object fieldG;

        public Object fieldH;

        public Object fieldI;

        public Object fieldJ;

        public Object fieldK;

        public Object fieldL;

        public Object fieldM;

        public Object fieldN;

        public Object fieldO;

        public Object fieldP;

        public Object fieldQ;

        public Object fieldR;

        public Object fieldX;

        public Object fieldY;

        public Object fieldZ;

        public Object fieldA1;

        public Object fieldB1;

        public Object fieldC1;

        public Object fieldD1;

        public Object fieldE1;

        public Object fieldF1;

        public Object fieldG1;

        public Object fieldH1;

        public Object fieldI1;
    }

    /* --------------------------------------------------------------------- */
    static class TestableObjectResolver extends ObjectResolver {

        TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /**
         * Public delegate used by the tests.
         */
        public void publicHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real resolver instance wrapped in a Mockito spy so we can
        // stub protected helper methods (e.g., readWithFactoryIfExists) without
        // affecting the logic we want to test.
        resolver = spy(new TestableObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));
        // By default, the factory lookup should return null – the normal path
        // for most of the test cases.
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        resolver = spy(new TestableObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));
        // default: factory does not produce a special object
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        // default: createInstance just returns a new Object (will be overridden per test)
        doAnswer(invocation -> new Object()).when(resolver).createInstance(any());
        // default: push does nothing
        doNothing().when(resolver).push(any());
        // default: reference map is empty
        doReturn(new HashMap<Long, JsonObject>()).when(resolver).getReferences();
        // default: readOptions.isNonReferenceableClass returns false
        doReturn(false).when(mockReadOptions).isNonReferenceableClass(any());
    }

    /**
     * Verifies that a {@code null} RHS value results in the target field being
     * cleared (set to {@code null}). This exercises the early‑return branch.
     */
    @Test
    void handleMissingField_nullRhs_clearsField() {
        // Arrange
        Simple target = new Simple();
        target.name = "original";
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        // Act
        resolver.publicHandleMissingField(jsonObj, null, "name");
        // Assert
        assertNull(target.name, "The field should be cleared (null) when RHS is null");
    }

    /**
     * Verifies that a non‑{@link JsonObject} RHS value is stored directly on the
     * target field. This follows the final {@code else} branch of the method.
     */
    @Test
    void handleMissingField_nonJsonObjectRhs_storesValue() {
        // Arrange
        WithInt target = new WithInt();
        // default value
        target.number = 0;
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Integer rhsValue = 42;
        // Act
        resolver.publicHandleMissingField(jsonObj, rhsValue, "number");
        // Assert
        assertEquals(42, target.number, "The integer field should be set to the RHS value");
    }

    /**
     * Verifies that when the RHS is a {@link JsonObject} that contains a reference
     * id, the resolver looks up the referenced target and stores it.
     *
     * This test exercises the branch where {@code rhs instanceof JsonObject}
     * and {@code jObj.getReferenceId()} is non‑null.
     */
    @Test
    void handleMissingField_jsonObjectWithReference_resolvesReference() {
        // Arrange
        Simple referenced = new Simple();
        referenced.name = "referenced";
        // Mock the referenced JsonObject that will be returned from the ReferenceTracker.
        JsonObject referencedJson = mock(JsonObject.class);
        when(referencedJson.getTarget()).thenReturn(referenced);
        // Mock the incoming JsonObject (rhs) that holds a reference id.
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(123L);
        // not used for this branch
        when(rhsJson.getJavaType()).thenReturn(null);
        // Mock the JsonObject passed as the original container (jsonObj).
        JsonObject containerJson = mock(JsonObject.class);
        Simple containerTarget = new Simple();
        when(containerJson.getTarget()).thenReturn(containerTarget);
        // Stub the ReferenceTracker to return the referenced JsonObject.
        when(mockReferenceTracker.get(123L)).thenReturn(referencedJson);
        // Act
        resolver.publicHandleMissingField(containerJson, rhsJson, "name");
        // Assert
        assertEquals("referenced", containerTarget.name, "The field should be set to the target of the referenced JsonObject");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_factoryReturnsSpecialObject_storesIt() {
        DummyTarget target = new DummyTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        // any non‑null object
        Object special = new Date();
        doReturn(special).when(resolver).readWithFactoryIfExists(any(), any());
        resolver.publicHandleMissingField(jsonObj, new Object(), "fieldB");
        assertSame(special, target.fieldB, "Special object returned by factory should be stored");
        // verify that no other processing (push/createInstance) happened
        verify(resolver, never()).push(any());
        verify(resolver, never()).createInstance(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_arrayRhs_noFactory_storesNull() {
        DummyTarget target = new DummyTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        int[] array = { 1, 2, 3 };
        resolver.publicHandleMissingField(jsonObj, array, "fieldC");
        assertNull(target.fieldC, "Array RHS with no factory result should store null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_jsonObjectWithJavaType_referenceableNotFinished() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        // any referenceable class
        when(rhs.getJavaType()).thenReturn(String.class);
        // simulate not‑finished
        when(rhs.isFinished()).thenReturn(false);
        Object createdInstance = "createdString";
        doReturn(createdInstance).when(resolver).createInstance(rhs);
        // isNonReferenceableClass returns false (default)
        resolver.publicHandleMissingField(container, rhs, "fieldE");
        assertSame(createdInstance, target.fieldE);
        // should be pushed because not finished and referenceable
        verify(resolver).push(rhs);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @CsvSource({ // non‑referenceable
    // finished
    "true,false,fieldF", "false,true,fieldF" })
    void handleMissingField_jsonObjectWithJavaType_nonReferenceableOrFinished(boolean nonRef, boolean finished, String field) {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(Integer.class);
        // simulate isFinished flag
        when(rhs.isFinished()).thenReturn(finished);
        // stub isNonReferenceableClass according to parameter
        doReturn(nonRef).when(mockReadOptions).isNonReferenceableClass(Integer.class);
        Object createdInstance = 123;
        doReturn(createdInstance).when(resolver).createInstance(rhs);
        resolver.publicHandleMissingField(container, rhs, field);
        assertSame(createdInstance, target.fieldF);
        // push must NOT be called
        verify(resolver, never()).push(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_jsonObjectWithoutJavaType_storesNull() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(null);
        resolver.publicHandleMissingField(container, rhs, "fieldG");
        assertNull(target.fieldG);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_plainObject_storesDirectly() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        String rhs = "plain";
        resolver.publicHandleMissingField(container, rhs, "fieldH");
        assertEquals("plain", target.fieldH);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_factoryThrowsJsonIoException_rethrows() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(new DummyTarget());
        JsonIoException ex = new JsonIoException("factory error");
        doThrow(ex).when(resolver).readWithFactoryIfExists(any(), any());
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(jsonObj, new Object(), "fieldJ"));
        assertSame(ex, thrown, "JsonIoException should be propagated without wrapping");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_factoryThrowsRuntimeException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        RuntimeException cause = new RuntimeException("boom");
        doThrow(cause).when(resolver).readWithFactoryIfExists(any(), any());
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(jsonObj, new Object(), "fieldJ"));
        assertTrue(wrapped.getMessage().contains("RuntimeException missing field 'fieldJ'"));
        assertSame(cause, wrapped.getCause());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_factoryOverridesJsonObject_skipsOtherLogic() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        Object special = new HashMap<>();
        doReturn(special).when(resolver).readWithFactoryIfExists(any(), any());
        resolver.publicHandleMissingField(container, rhs, "fieldK");
        assertSame(special, target.fieldK);
        verify(resolver, never()).createInstance(any());
        verify(resolver, never()).push(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_factoryOverridesArray_storesSpecialObject() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        String[] array = { "a", "b" };
        Object special = List.of("special");
        doReturn(special).when(resolver).readWithFactoryIfExists(any(), any());
        resolver.publicHandleMissingField(container, array, "fieldL");
        assertSame(special, target.fieldL);
        // array‑specific fallback (store null) must not be executed
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_nonReferenceableClass_noPush() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(String.class);
        when(rhs.isFinished()).thenReturn(false);
        // non‑referenceable
        doReturn(true).when(mockReadOptions).isNonReferenceableClass(String.class);
        Object created = "inst";
        doReturn(created).when(resolver).createInstance(rhs);
        resolver.publicHandleMissingField(container, rhs, "fieldM");
        assertSame(created, target.fieldM);
        verify(resolver, never()).push(any());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_missingReferenceId_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(99L);
        when(rhs.getJavaType()).thenReturn(null);
        // reference map is empty (default)
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldP"));
        assertTrue(wrapped.getMessage().contains("null missing field 'fieldP'"));
        assertTrue(wrapped.getCause() instanceof NullPointerException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_primitiveWrapper_stored() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        Integer rhs = Integer.valueOf(42);
        resolver.publicHandleMissingField(container, rhs, "fieldQ");
        assertEquals(42, target.fieldQ);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_collection_stored() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        List<String> list = new ArrayList<>(Arrays.asList("x", "y"));
        resolver.publicHandleMissingField(container, list, "fieldR");
        assertSame(list, target.fieldR);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_targetThrowsIllegalStateException_wrapped() {
        JsonObject jsonObj = mock(JsonObject.class);
        doThrow(new IllegalStateException("bad state")).when(jsonObj).getTarget();
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(jsonObj, new Object(), "fieldX"));
        assertTrue(wrapped.getMessage().contains("IllegalStateException missing field 'fieldX'"));
        assertTrue(wrapped.getCause() instanceof IllegalStateException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_storeMissingFieldThrowsIllegalArgumentException_wrapped() throws Exception {
        DummyTarget target = new DummyTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        // Use reflection to replace the private method storeMissingField with a stub that throws
        java.lang.reflect.Method m = ObjectResolver.class.getDeclaredMethod("storeMissingField", Object.class, String.class, Object.class);
        m.setAccessible(true);
        // spy on resolver to intercept the private call via doThrow on the spy's method invocation
        doAnswer(invocation -> {
            throw new IllegalArgumentException("bad arg");
        }).when(resolver).storeMissingField(any(), anyString(), any());
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(jsonObj, "plainString", "fieldY"));
        assertTrue(wrapped.getMessage().contains("IllegalArgumentException missing field 'fieldY'"));
        assertTrue(wrapped.getCause() instanceof IllegalArgumentException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_storeMissingFieldThrowsJsonIoException_propagates() throws Exception {
        DummyTarget target = new DummyTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonIoException original = new JsonIoException("store fail");
        doThrow(original).when(resolver).storeMissingField(any(), anyString(), any());
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(jsonObj, new int[] { 1, 2, 3 }, "fieldZ"));
        assertSame(original, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_getReferenceIdThrowsRuntimeException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        doThrow(new RuntimeException("refId failure")).when(rhs).getReferenceId();
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldA1"));
        assertTrue(wrapped.getMessage().contains("RuntimeException missing field 'fieldA1'"));
        assertTrue(wrapped.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_getReferencesReturnsNull_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(77L);
        when(rhs.getJavaType()).thenReturn(null);
        // simulate null map
        doReturn(null).when(resolver).getReferences();
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldB1"));
        assertTrue(wrapped.getMessage().contains("NullPointerException missing field 'fieldB1'"));
        assertTrue(wrapped.getCause() instanceof NullPointerException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_refObjectGetTargetThrowsJsonIoException_propagates() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(88L);
        when(rhs.getJavaType()).thenReturn(null);
        JsonObject refObj = mock(JsonObject.class);
        JsonIoException ex = new JsonIoException("ref target fail");
        doThrow(ex).when(refObj).getTarget();
        Map<Long, JsonObject> map = new HashMap<>();
        map.put(88L, refObj);
        doReturn(map).when(resolver).getReferences();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldC1"));
        assertSame(ex, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_refObjectGetTargetThrowsIllegalArgumentException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(99L);
        when(rhs.getJavaType()).thenReturn(null);
        JsonObject refObj = mock(JsonObject.class);
        IllegalArgumentException cause = new IllegalArgumentException("bad target");
        doThrow(cause).when(refObj).getTarget();
        Map<Long, JsonObject> map = new HashMap<>();
        map.put(99L, refObj);
        doReturn(map).when(resolver).getReferences();
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldD1"));
        assertTrue(wrapped.getMessage().contains("IllegalArgumentException missing field 'fieldD1'"));
        assertSame(cause, wrapped.getCause());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_getJavaTypeThrowsRuntimeException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        doThrow(new RuntimeException("type failure")).when(rhs).getJavaType();
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldE1"));
        assertTrue(wrapped.getMessage().contains("RuntimeException missing field 'fieldE1'"));
        assertTrue(wrapped.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handleMissingField_createInstanceThrowsJsonIoException_propagates() {
//         DummyTarget target = new DummyTarget();
//         JsonObject container = mock(JsonObject.class);
//         when(container.getTarget()).thenReturn(target);
//         JsonObject rhs = mock(JsonObject.class);
//         when(rhs.getReferenceId()).thenReturn(null);
//         when(rhs.getJavaType()).thenReturn(String.class);
//         when(rhs.isFinished).thenReturn(false);
//         rhs = spy(rhs);
//         doReturn(false).when(rhs).isFinished;
//         JsonIoException ex = new JsonIoException("create fail");
//         doThrow(ex).when(resolver).createInstance(rhs);
//         JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldF1"));
//         assertSame(ex, thrown);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_createInstanceThrowsRuntimeException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(String.class);
        when(rhs.isFinished()).thenReturn(false);
        RuntimeException cause = new RuntimeException("bad create");
        doThrow(cause).when(resolver).createInstance(rhs);
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldG1"));
        assertTrue(wrapped.getMessage().contains("RuntimeException missing field 'fieldG1'"));
        assertSame(cause, wrapped.getCause());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_isNonReferenceableClassThrowsRuntimeException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(String.class);
        when(rhs.isFinished()).thenReturn(false);
        doThrow(new RuntimeException("isNonRef fail")).when(mockReadOptions).isNonReferenceableClass(String.class);
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldH1"));
        assertTrue(wrapped.getMessage().contains("RuntimeException missing field 'fieldH1'"));
        assertTrue(wrapped.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_pushThrowsRuntimeException_wrapped() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(String.class);
        when(rhs.isFinished()).thenReturn(false);
        doThrow(new RuntimeException("push fail")).when(resolver).push(rhs);
        JsonIoException wrapped = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldI1"));
        assertTrue(wrapped.getMessage().contains("RuntimeException missing field 'fieldI1'"));
        assertTrue(wrapped.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_createInstanceThrowsJsonIoException_propagate() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(String.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonIoException ex = new JsonIoException("create fail");
        doThrow(ex).when(resolver).createInstance(rhs);
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldF1"));
        assertSame(ex, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_refObjectGetTargetThrowsJsonIoException_propagate() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(88L);
        when(rhs.getJavaType()).thenReturn(null);
        JsonObject refObj = mock(JsonObject.class);
        JsonIoException ex = new JsonIoException("ref target fail");
        doThrow(ex).when(refObj).getTarget();
        Map<Long, JsonObject> map = new HashMap<>();
        map.put(88L, refObj);
        doReturn(map).when(resolver).getReferences();
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldC1"));
        assertSame(ex, thrown);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void handleMissingField_createInstanceThrowsJsonIoException_propagate_withSpy() {
        DummyTarget target = new DummyTarget();
        JsonObject container = mock(JsonObject.class);
        when(container.getTarget()).thenReturn(target);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn(String.class);
        // Correct stubbing of isFinished()
        when(rhs.isFinished()).thenReturn(false);
        // No need for a spy here; the above stubbing suffices.
        JsonIoException ex = new JsonIoException("create fail");
        doThrow(ex).when(resolver).createInstance(rhs);
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> resolver.publicHandleMissingField(container, rhs, "fieldF1"));
        assertSame(ex, thrown);
    }
}