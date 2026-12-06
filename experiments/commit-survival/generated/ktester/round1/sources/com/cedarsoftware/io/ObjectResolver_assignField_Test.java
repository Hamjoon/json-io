package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
/* Import the inner class used for unresolved references */
import com.cedarsoftware.io.Resolver.UnresolvedReference;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_assignField_Test {

    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    TestObjectResolver resolver;

    /**
     * A concrete subclass that exposes the protected behaviour we need to verify.
     */
    private static class TestObjectResolver extends ObjectResolver {

        final Map<Long, JsonObject> referenceMap = new HashMap<>();

        final Deque<JsonObject> pushed = new ArrayDeque<>();

        final List<UnresolvedReference> unresolved = new ArrayList<>();

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
        }

        // NOTE: the method in the superclass is protected – we keep the same
        // signature but omit the @Override annotation to avoid compilation
        // issues if the exact signature differs slightly.
        protected Object readWithFactoryIfExists(Object o, Class<?> inferredType) {
            // force the normal flow – tests will spy this method when needed
            return null;
        }

        @Override
        protected void handleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            // not used in these tests
        }

//         @Override
//         protected void markUntypedObjects(java.lang.reflect.Type type, Object rhs, Class<?> fieldType) {
//             // no‑op – we only need to ensure the method can be called without NPE
//         }

        /* The original method in Resolver/ObjectResolver is protected, keep the same visibility */
        @Override
        public void push(JsonObject obj) {
            // capture pushes for verification
            pushed.push(obj);
        }

        /* expose the internal reference map for the tests – do NOT override the
           original getReferences() method (its return type is different) */
        Map<Long, JsonObject> getReferenceMap() {
            return referenceMap;
        }

        /* expose the internal unresolved list – again, do NOT override the original
           method from Resolver (different return type) */
        List<UnresolvedReference> getUnresolvedList() {
            return unresolved;
        }
    }

    /**
     * Simple POJO used as a dummy target for JsonObject.
     */
    private static class DummyTarget {
        // no fields needed
    }

    /**
     * Dummy class used for factory and reference tests.
     */
    private static class MyClass {
        // empty placeholder
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /**
     * Helper to create a simple JsonObject mock with a given target.
     */
    private JsonObject jsonObjectWithTarget(Object target) {
        JsonObject jo = mock(JsonObject.class);
        when(jo.getTarget()).thenReturn(target);
        return jo;
    }

    @Test
    void assignField_nullPrimitive() {
        // Arrange
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) int.class);
        when(injector.getName()).thenReturn("intField");
        when(mockConverter.convert(null, int.class)).thenReturn(0);
        // Act
        resolver.assignField(jsonObj, injector, null);
        // Assert
        verify(injector).inject(any(), eq(0));
    }

    @Test
    void assignField_nullNonPrimitive() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        when(injector.getName()).thenReturn("strField");
        resolver.assignField(jsonObj, injector, null);
        verify(injector).inject(any(), isNull());
    }

    @Test
    void assignField_jsonObjectSetsJavaTypeWhenMissing() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getJavaType()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        when(injector.getGenericType()).thenReturn(null);
        when(injector.getName()).thenReturn("field");
        // Act
        resolver.assignField(jsonObj, injector, rhs);
        // Verify that setJavaType was called with the field type
        verify(rhs).setJavaType(String.class);
        // Verify normal injection
        verify(injector).inject(any(), eq(rhs.getTarget()));
    }

    @Test
    void assignField_jsonObjectReferenceResolved() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        // RHS JsonObject that contains a reference id
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(42L);
        // not used here
        when(rhs.getJavaType()).thenReturn((Class) String.class);
        // The referenced object (already read)
        JsonObject referenced = mock(JsonObject.class);
        Object referencedTarget = new DummyTarget();
        when(referenced.getTarget()).thenReturn(referencedTarget);
        resolver.referenceMap.put(42L, referenced);
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        when(injector.getName()).thenReturn("field");
        when(injector.getGenericType()).thenReturn(null);
        resolver.assignField(jsonObj, injector, rhs);
        // The injector should receive the target of the referenced JsonObject
        verify(injector).inject(any(), eq(referencedTarget));
        // No unresolved references should be recorded
        assertTrue(resolver.unresolved.isEmpty());
    }

//     @Test
//     void assignField_jsonObjectReferenceUnresolved() {
//         JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
//         JsonObject rhs = mock(JsonObject.class);
//         when(rhs.getReferenceId()).thenReturn(99L);
//         when(rhs.getJavaType()).thenReturn((Class) String.class);
//         // Reference exists but its target is not yet created
//         JsonObject placeholder = mock(JsonObject.class);
//         when(placeholder.getTarget()).thenReturn(null);
//         resolver.referenceMap.put(99L, placeholder);
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn((Class) String.class);
//         when(injector.getName()).thenReturn("field");
//         when(injector.getGenericType()).thenReturn(null);
//         resolver.assignField(jsonObj, injector, rhs);
//         // No injection should happen
//         verify(injector, never()).inject(any(), any());
//         // An UnresolvedReference must have been added
//         assertEquals(1, resolver.unresolved.size());
//         UnresolvedReference ur = resolver.unresolved.get(0);
//         // fields are package‑private or accessible via accessor methods
//         assertSame(jsonObj, ur.jsonObject());
//         assertEquals("field", ur.fieldName());
//         assertEquals(99L, ur.referenceId());
//     }

    @Test
    void assignField_arrayCreatesJsonArrayAndPushes() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Object[] array = new Object[] { "a", "b" };
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Object[].class);
        when(injector.getName()).thenReturn("arrayField");
        when(injector.getGenericType()).thenReturn(null);
        resolver.assignField(jsonObj, injector, array);
        // The resolver should have pushed one JsonObject onto its stack
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.peek();
        assertNotNull(pushed);
        // The pushed JsonObject must contain the original array as its jsonArray
        assertArrayEquals(array, pushed.getJsonArray());
        // The injector should receive the target of the newly created JsonObject
        verify(injector).inject(any(), eq(pushed.getTarget()));
    }

    @Test
    void assignField_emptyStringConvertsToNullForNonStringField() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Integer.class);
        when(injector.getName()).thenReturn("intField");
        when(injector.getGenericType()).thenReturn(null);
        resolver.assignField(jsonObj, injector, "   ");
        verify(injector).inject(any(), isNull());
    }

    @Test
    void assignField_defaultSimpleValue() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        when(injector.getName()).thenReturn("field");
        when(injector.getGenericType()).thenReturn(null);
        resolver.assignField(jsonObj, injector, "simple");
        verify(injector).inject(any(), eq("simple"));
    }

    @Test
    void assignField_factorySpecialHandling() {
        // Arrange
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) MyClass.class);
        when(injector.getName()).thenReturn("myField");
        MyClass rhs = new MyClass();
        // Spy the resolver so we can stub the protected factory method
        TestObjectResolver spyResolver = spy(resolver);
        // object returned by the factory
        MyClass special = new MyClass();
        doReturn(special).when(spyResolver).readWithFactoryIfExists(rhs, MyClass.class);
        // Act
        spyResolver.assignField(jsonObj, injector, rhs);
        // Assert – the special object is injected and no further processing occurs
        verify(spyResolver, never()).markUntypedObjects(any(), any(), any());
        verify(injector).inject(any(), eq(special));
    }

    @Test
    void assignField_jsonObjectWithParameterizedGeneric_callsMarkUntypedObjects() {
        // Arrange
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getJavaType()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(new DummyTarget());
        ParameterizedType pType = mock(ParameterizedType.class);
        Injector injector = mock(Injector.class);
        when(injector.getGenericType()).thenReturn(pType);
        when(injector.getType()).thenReturn((Class) Map.class);
        when(injector.getName()).thenReturn("mapField");
        TestObjectResolver spyResolver = spy(resolver);
        // let markUntypedObjects run without side‑effects
        doNothing().when(spyResolver).markUntypedObjects(pType, rhs, Map.class);
        // Act
        spyResolver.assignField(jsonObj, injector, rhs);
        // Verify that markUntypedObjects was invoked and java type was set
        verify(spyResolver).markUntypedObjects(pType, rhs, Map.class);
        verify(rhs).setJavaType(Map.class);
        verify(injector).inject(any(), eq(rhs.getTarget()));
    }

    @Test
    void assignField_jsonObjectWithNonParameterizedGeneric_skipsMarkUntypedObjects() {
        // Arrange
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getJavaType()).thenReturn((Class) List.class);
        when(rhs.getTarget()).thenReturn(new DummyTarget());
        Injector injector = mock(Injector.class);
        // not a ParameterizedType
        when(injector.getGenericType()).thenReturn(List.class);
        when(injector.getType()).thenReturn((Class) List.class);
        when(injector.getName()).thenReturn("listField");
        TestObjectResolver spyResolver = spy(resolver);
        // Ensure markUntypedObjects would throw if called (to prove it is NOT called)
        doThrow(new IllegalStateException("should not be called")).when(spyResolver).markUntypedObjects(any(), any(), any());
        // Act
        spyResolver.assignField(jsonObj, injector, rhs);
        // Verify setJavaType NOT called because java type already present
        verify(rhs, never()).setJavaType(any());
        // Verify injection occurs
        verify(injector).inject(any(), eq(rhs.getTarget()));
    }

    @Test
    void assignField_jsonObjectReferenceNonReferenceableClass() {
        // Arrange
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        MyClass instance = new MyClass();
        when(rhs.getTarget()).thenReturn(instance);
        when(rhs.getJavaType()).thenReturn((Class) MyClass.class);
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) MyClass.class);
        when(injector.getName()).thenReturn("objField");
        when(injector.getGenericType()).thenReturn(null);
        // Simulate non‑referenceable class
        when(mockReadOptions.isNonReferenceableClass(MyClass.class)).thenReturn(true);
        resolver.assignField(jsonObj, injector, rhs);
        // Verify injection and that push was NOT called
        verify(injector).inject(any(), eq(instance));
        assertTrue(resolver.pushed.isEmpty());
    }

    @Test
    void assignField_jsonObjectReferenceReferenceableClass() {
        // Arrange
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        MyClass instance = new MyClass();
        when(rhs.getTarget()).thenReturn(instance);
        when(rhs.getJavaType()).thenReturn((Class) MyClass.class);
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) MyClass.class);
        when(injector.getName()).thenReturn("objField");
        when(injector.getGenericType()).thenReturn(null);
        // Class is referenceable
        when(mockReadOptions.isNonReferenceableClass(MyClass.class)).thenReturn(false);
        resolver.assignField(jsonObj, injector, rhs);
        verify(injector).inject(any(), eq(instance));
        assertEquals(1, resolver.pushed.size());
        assertSame(rhs, resolver.pushed.peek());
    }

    @Test
    void assignField_emptyStringForStringField_isInjectedAsEmpty() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        when(injector.getName()).thenReturn("stringField");
        when(injector.getGenericType()).thenReturn(null);
        resolver.assignField(jsonObj, injector, "");
        verify(injector).inject(any(), eq(""));
    }

    @Test
    void assignField_jsonObjectNullTargetInjection() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(null);
        when(rhs.getJavaType()).thenReturn((Class) MyClass.class);
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) MyClass.class);
        when(injector.getName()).thenReturn("objField");
        when(injector.getGenericType()).thenReturn(null);
        when(mockReadOptions.isNonReferenceableClass(MyClass.class)).thenReturn(false);
        resolver.assignField(jsonObj, injector, rhs);
        // Null is injected, then the JsonObject is pushed for later processing
        verify(injector).inject(any(), isNull());
        assertEquals(1, resolver.pushed.size());
        assertSame(rhs, resolver.pushed.peek());
    }

    @Test
    void assignField_primitiveArrayCausesClassCastException() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        int[] primitiveArray = new int[] { 1, 2, 3 };
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Object[].class);
        when(injector.getName()).thenReturn("arrayField");
        when(injector.getGenericType()).thenReturn(null);
        assertThrows(ClassCastException.class, () -> resolver.assignField(jsonObj, injector, primitiveArray));
    }

    @Test
    void assignField_nullJsonObjectThrowsNPE() {
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) String.class);
        assertThrows(NullPointerException.class, () -> resolver.assignField(null, injector, "value"));
    }

    @Test
    void assignField_nullInjectorThrowsNPE() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        assertThrows(NullPointerException.class, () -> resolver.assignField(jsonObj, null, "any"));
    }

    @Test
    void assignField_missingReferenceObjectThrowsNPE() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(123L);
        when(rhs.getJavaType()).thenReturn((Class) MyClass.class);
        // No entry in resolver.referenceMap for 123L -> get returns null
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) MyClass.class);
        when(injector.getName()).thenReturn("refField");
        when(injector.getGenericType()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.assignField(jsonObj, injector, rhs));
    }

    @Test
    void assignField_factoryMethodExceptionPropagates() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        MyClass rhs = new MyClass();
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) MyClass.class);
        when(injector.getName()).thenReturn("myField");
        TestObjectResolver spyResolver = spy(resolver);
        doThrow(new IllegalStateException("factory failure")).when(spyResolver).readWithFactoryIfExists(rhs, MyClass.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.assignField(jsonObj, injector, rhs));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void assignField_markUntypedObjectsExceptionPropagates() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getJavaType()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(new DummyTarget());
        ParameterizedType pType = mock(ParameterizedType.class);
        Injector injector = mock(Injector.class);
        when(injector.getGenericType()).thenReturn(pType);
        when(injector.getType()).thenReturn((Class) Map.class);
        when(injector.getName()).thenReturn("mapField");
        TestObjectResolver spyResolver = spy(resolver);
        doThrow(new IllegalArgumentException("mark failure")).when(spyResolver).markUntypedObjects(pType, rhs, Map.class);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> spyResolver.assignField(jsonObj, injector, rhs));
        assertEquals("mark failure", ex.getMessage());
    }

    @Test
    void assignField_createInstanceExceptionPropagates() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Object[] array = new Object[] { "x", "y" };
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Object[].class);
        when(injector.getName()).thenReturn("arrayField");
        when(injector.getGenericType()).thenReturn(null);
        TestObjectResolver spyResolver = spy(resolver);
        doThrow(new InstantiationException("creation failure")).when(spyResolver).createInstance(any(JsonObject.class));
        InstantiationException ex = assertThrows(InstantiationException.class, () -> spyResolver.assignField(jsonObj, injector, array));
        assertEquals("creation failure", ex.getMessage());
    }

    @Test
    void assignField_pushExceptionPropagates() {
        JsonObject jsonObj = jsonObjectWithTarget(new DummyTarget());
        Object[] array = new Object[] { "a", "b" };
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn((Class) Object[].class);
        when(injector.getName()).thenReturn("arrayField");
        when(injector.getGenericType()).thenReturn(null);
        TestObjectResolver spyResolver = spy(resolver);
        // Let createInstance succeed (default behaviour)
        doThrow(new IllegalStateException("push failure")).when(spyResolver).push(any(JsonObject.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyResolver.assignField(jsonObj, injector, array));
        assertEquals("push failure", ex.getMessage());
    }
}