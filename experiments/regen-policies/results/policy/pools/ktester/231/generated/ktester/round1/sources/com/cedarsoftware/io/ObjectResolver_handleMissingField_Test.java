package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.lang.reflect.Type;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- correct Converter type
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_handleMissingField_Test {

    /**
     * Mocks and objects used by all tests **
     */
    @Mock
    static ReadOptions mockReadOptions;

    @Mock
    static ReferenceTracker mockReferenceTracker;

    @Mock
    static Converter mockConverter;

    static TestObjectResolver resolver;

    /**
     * Simple target object used only to identify the instance that receives a field value.
     */
    static class DummyTarget {
        // no fields – we only need the instance reference
    }

    /**
     * Subclass of ObjectResolver that makes the protected method visible and overrides
     *  the collaborators that are not needed for the unit‑tests.
     */
    static class TestObjectResolver extends ObjectResolver {

        /**
         * map that mimics the effect of {@code storeMissingField}. key = field name, value = stored value
         */
        final Map<String, Object> stored = new HashMap<>();

        TestObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
            // intercept the MissingFieldCallback used by ObjectResolver so we can capture the stored values
//             when(readOptions.getMissingFieldCallback()).thenReturn((MissingFieldCallback) (target, missingField, value) -> stored.put(missingField, value));
        }

        /**
         * expose the protected method for testing
         */
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            handleMissingField(jsonObj, rhs, missingField);
        }

        /**
         * default implementation – tests that need a special return override this method
         */
        protected Object readWithFactoryIfExists(Object o, Type inferredType) {
            // default: no factory handling
            return null;
        }

        /**
         * default implementation – not used in the current tests
         */
        @Override
        protected Object createInstance(JsonObject jObj) {
            // dummy instance
            return new Object();
        }

        /**
         * default implementation – not used in the current tests
         */
//         @Override
//         protected void push(JsonObject jObj) {
//             // must be public to match super
//             // no‑op for tests
//         }

        /**
         * expose readOptions for the test (the super class already has a protected getter)
         */
        // not overriding – just exposing the protected getter
        public ReadOptions getReadOptions() {
            // must be public to match super
            return super.getReadOptions();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // initialise the resolver once – the same mocks are reused for simplicity
        resolver = new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @BeforeEach
    void setupBeforeEach() {
        // start each test with an empty store
        resolver.stored.clear();
        // reset mock interactions between tests
        reset(mockReadOptions, mockReferenceTracker);
    }

    @Test
    void whenRhsIsNull_thenStoreNull() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        resolver.invokeHandleMissingField(jsonObj, null, "missing");
        assertTrue(resolver.stored.containsKey("missing"));
        assertNull(resolver.stored.get("missing"));
    }

    @Test
    void whenRhsIsArray_thenStoreNull() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        int[] array = new int[] { 1, 2, 3 };
        resolver.invokeHandleMissingField(jsonObj, array, "arrField");
        assertEquals(null, resolver.stored.get("arrField"));
    }

    @Test
    void whenRhsIsJsonObjectWithReference_thenResolveReference() {
        // ---- prepare the referenced JsonObject (the one that the @ref points to) ----
        JsonObject referenced = mock(JsonObject.class);
        DummyTarget refTarget = new DummyTarget();
        when(referenced.getTarget()).thenReturn(refTarget);
        // ---- mock the ReferenceTracker to return the referenced object ----
        when(mockReferenceTracker.getOrThrow(42L)).thenReturn(referenced);
        // ---- prepare the rhs JsonObject that contains the reference id ----
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(42L);
        // other methods not needed for this path
        when(rhs.getType()).thenReturn(null);
        when(rhs.getRawType()).thenReturn(null);
        when(rhs.isFinished()).thenReturn(false);
        // ---- jsonObj that holds the real target ----
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        resolver.invokeHandleMissingField(jsonObj, rhs, "refField");
        // the stored value must be the target of the referenced JsonObject
        assertSame(refTarget, resolver.stored.get("refField"));
    }

    @Test
    void whenRhsIsJsonObjectWithType_thenCreateInstanceAndStore() {
        JsonObject rhs = mock(JsonObject.class);
        // no reference id
        when(rhs.getReferenceId()).thenReturn(null);
        // simulate a type being present
        when(rhs.getType()).thenReturn((Type) String.class);
        when(rhs.getRawType()).thenReturn((Class) Object.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        // make createInstance return a recognisable object
        Object created = new String("createdInstance");
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doReturn(created).when(spyResolver).createInstance(rhs);
        spyResolver.invokeHandleMissingField(jsonObj, rhs, "typedField");
        assertSame(created, spyResolver.stored.get("typedField"));
    }

    @Test
    void whenRhsIsJsonObjectWithNoType_thenStoreNull() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        // no type information
        when(rhs.getType()).thenReturn(null);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        resolver.invokeHandleMissingField(jsonObj, rhs, "noTypeField");
        assertNull(resolver.stored.get("noTypeField"));
    }

    @Test
    void whenRhsIsRegularObject_thenStoreValueDirectly() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        String rhs = "plainString";
        resolver.invokeHandleMissingField(jsonObj, rhs, "plainField");
        assertEquals(rhs, resolver.stored.get("plainField"));
    }

    @Test
    void whenExceptionOccurs_thenWrapInJsonIoException() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        // make readWithFactoryIfExists throw a RuntimeException
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doThrow(new IllegalStateException("boom")).when(spyResolver).readWithFactoryIfExists(any(), any());
        IllegalStateException cause = (IllegalStateException) assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, new Object(), "badField")).getCause();
        assertTrue(cause instanceof IllegalStateException);
        assertTrue(cause.getMessage().contains("boom"));
    }

    @Test
    void whenFactoryReturnsSpecialObject_thenStoreSpecial() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        // factory returns a special marker object
        doReturn("SPECIAL").when(spyResolver).readWithFactoryIfExists(any(), any());
        spyResolver.invokeHandleMissingField(jsonObj, new Object(), "fieldB");
        assertEquals("SPECIAL", spyResolver.stored.get("fieldB"));
    }

    @Test
    void whenJsonObjectHasType_nonReferenceableFalse_notFinished_thenPushAndStore() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        // a valid Type (Class)
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) String.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        // isNonReferenceableClass returns false
        when(mockReadOptions.isNonReferenceableClass(String.class)).thenReturn(false);
        Object created = "instance";
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doReturn(created).when(spyResolver).createInstance(rhs);
        spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldE");
        // verify push was called
        verify(spyResolver, times(1)).push(rhs);
        // verify stored value
        assertSame(created, spyResolver.stored.get("fieldE"));
    }

    @Test
    void whenJsonObjectHasType_nonReferenceableTrue_thenDoNotPush() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) Integer.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        // isNonReferenceableClass returns true
        when(mockReadOptions.isNonReferenceableClass(Integer.class)).thenReturn(true);
        Object created = 123;
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doReturn(created).when(spyResolver).createInstance(rhs);
        spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldF");
        // push must NOT be invoked
        verify(spyResolver, never()).push(rhs);
        assertSame(created, spyResolver.stored.get("fieldF"));
    }

    @Test
    void whenJsonObjectHasFinishedTrue_thenDoNotPush() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) Long.class);
        when(rhs.isFinished()).thenReturn(true);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        when(mockReadOptions.isNonReferenceableClass(Long.class)).thenReturn(false);
        Object created = 99L;
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doReturn(created).when(spyResolver).createInstance(rhs);
        spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldK");
        verify(spyResolver, never()).push(rhs);
        assertSame(created, spyResolver.stored.get("fieldK"));
    }

    @Test
    void whenJsonObjGetTargetThrowsRuntimeException_thenWrapInJsonIoException() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenThrow(new RuntimeException("target failure"));
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.invokeHandleMissingField(jsonObj, new Object(), "fieldI"));
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertTrue(ex.getMessage().contains("missing field 'fieldI'"));
    }

    @Test
    void whenJsonObjGetTargetThrowsJsonIoException_thenPropagate() {
        JsonIoException original = new JsonIoException("original");
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenThrow(original);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.invokeHandleMissingField(jsonObj, new Object(), "fieldJ"));
        assertSame(original, ex);
    }

    @Test
    void whenReadWithFactoryIfExistsThrowsNonJsonIoException_thenWrap() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doThrow(new IllegalStateException("factory boom")).when(spyResolver).readWithFactoryIfExists(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, new Object(), "fieldL"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertTrue(ex.getMessage().contains("missing field 'fieldL'"));
    }

    @Test
    void whenReadWithFactoryIfExistsThrowsJsonIoException_thenPropagate() {
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        JsonIoException original = new JsonIoException("factory error");
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doThrow(original).when(spyResolver).readWithFactoryIfExists(any(), any());
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, new Object(), "fieldM"));
        assertSame(original, ex);
    }

//     @Test
//     void whenStoreMissingFieldThrowsNonJsonIoException_thenWrap() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         DummyTarget target = new DummyTarget();
//         when(jsonObj.getTarget()).thenReturn(target);
//         TestObjectResolver spyResolver = Mockito.spy(resolver);
//         doThrow(new IllegalStateException("store fail")).when(spyResolver).storeMissingField(any(), anyString(), any());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, null, "fieldN"));
//         assertTrue(ex.getCause() instanceof IllegalStateException);
//         assertTrue(ex.getMessage().contains("missing field 'fieldN'"));
//     }

//     @Test
//     void whenStoreMissingFieldThrowsJsonIoException_thenPropagate() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         DummyTarget target = new DummyTarget();
//         when(jsonObj.getTarget()).thenReturn(target);
//         JsonIoException original = new JsonIoException("store error");
//         TestObjectResolver spyResolver = Mockito.spy(resolver);
//         doThrow(original).when(spyResolver).storeMissingField(any(), anyString(), any());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, null, "fieldO"));
//         assertSame(original, ex);
//     }

    @Test
    void whenCreateInstanceThrowsNonJsonIoException_thenWrap() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) Double.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        when(mockReadOptions.isNonReferenceableClass(Double.class)).thenReturn(false);
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doThrow(new InstantiationException("cannot instantiate")).when(spyResolver).createInstance(rhs);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldP"));
        assertTrue(ex.getCause() instanceof InstantiationException);
        assertTrue(ex.getMessage().contains("missing field 'fieldP'"));
    }

    @Test
    void whenCreateInstanceThrowsJsonIoException_thenPropagate() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) Float.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        when(mockReadOptions.isNonReferenceableClass(Float.class)).thenReturn(false);
        JsonIoException original = new JsonIoException("creation error");
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doThrow(original).when(spyResolver).createInstance(rhs);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldQ"));
        assertSame(original, ex);
    }

    @Test
    void whenIsNonReferenceableClassThrowsNonJsonIoException_thenWrap() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) Byte.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        // make isNonReferenceableClass throw
        when(mockReadOptions.isNonReferenceableClass(Byte.class)).thenThrow(new IllegalArgumentException("bad class"));
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doReturn(new Object()).when(spyResolver).createInstance(rhs);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldR"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertTrue(ex.getMessage().contains("missing field 'fieldR'"));
    }

    @Test
    void whenPushThrowsNonJsonIoException_thenWrap() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getType()).thenReturn((Type) "type".getClass());
        when(rhs.getRawType()).thenReturn((Class) Short.class);
        when(rhs.isFinished()).thenReturn(false);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        when(mockReadOptions.isNonReferenceableClass(Short.class)).thenReturn(false);
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        doReturn(new Object()).when(spyResolver).createInstance(rhs);
        doThrow(new IllegalStateException("push fail")).when(spyResolver).push(rhs);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> spyResolver.invokeHandleMissingField(jsonObj, rhs, "fieldS"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
        assertTrue(ex.getMessage().contains("missing field 'fieldS'"));
    }

    @Test
    void whenReferenceLookupThrowsJsonIoException_thenPropagate() {
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(99L);
        when(rhs.getType()).thenReturn(null);
        when(rhs.isFinished()).thenReturn(false);
        JsonIoException original = new JsonIoException("ref missing");
        when(mockReferenceTracker.getOrThrow(99L)).thenThrow(original);
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.invokeHandleMissingField(jsonObj, rhs, "fieldT"));
        assertSame(original, ex);
    }
}