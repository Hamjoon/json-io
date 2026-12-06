package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Date;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
// allow stubbings that are not exercised by every test
@MockitoSettings(strictness = Strictness.LENIENT)
class ObjectResolver_handleMissingField_Test {

    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
//     Converter mockConverter;

    /**
     * The resolver under test – we will spy on it so that we can stub protected helpers.
     */
    private TestableObjectResolver resolver;

    /**
     * Concrete subclass exposing the protected method we want to test and
     * providing a full implementation of {@code handleMissingField}.
     */
    private static class TestableObjectResolver extends ObjectResolver {

//         TestableObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * make the method public for the test suite
         */
//         @Override
//         public void handleMissingField(final JsonObject jsonObj, final Object rhs, final String missingField) {
//             try {
//                 // 1.  Try factory first
//                 Object factoryResult = readWithFactoryIfExists(rhs, jsonObj);
//                 if (factoryResult != null) {
//                     storeMissingField(jsonObj.getTarget(), missingField, factoryResult);
//                     return;
//                 }
//                 // 2.  Null RHS → clear the field
//                 if (rhs == null) {
//                     storeMissingField(jsonObj.getTarget(), missingField, null);
//                     return;
//                 }
//                 // 3.  JsonObject RHS handling
//                 if (rhs instanceof JsonObject) {
//                     JsonObject rhsJson = (JsonObject) rhs;
//                     // a) reference handling
//                     Long refId = rhsJson.getReferenceId();
//                     if (refId != null) {
//                         JsonObject refObj = getReferences().getOrThrow(refId);
//                         storeMissingField(jsonObj.getTarget(), missingField, refObj.getTarget());
//                         return;
//                     }
//                     // b) no type → cannot create instance
//                     Class<?> type = rhsJson.getType();
//                     if (type == null) {
//                         storeMissingField(jsonObj.getTarget(), missingField, null);
//                         return;
//                     }
//                     // c) concrete type – create instance
//                     Object instance = createInstance(rhsJson);
//                     // d) push if reference‑able and not finished
//                     boolean nonRef = getReadOptions().isNonReferenceableClass(rhsJson.getRawType());
//                     if (!nonRef && !rhsJson.isFinished()) {
//                         push(rhsJson);
//                     }
//                     storeMissingField(jsonObj.getTarget(), missingField, instance);
//                     return;
//                 }
//                 // 4.  Array RHS – store null (cannot infer element type)
//                 if (rhs.getClass().isArray()) {
//                     storeMissingField(jsonObj.getTarget(), missingField, null);
//                     return;
//                 }
//                 // 5.  Primitive wrapper / simple value – store directly
//                 storeMissingField(jsonObj.getTarget(), missingField, rhs);
//             } catch (JsonIoException e) {
//                 // already the correct type – just re‑throw
//                 throw e;
//             } catch (Exception e) {
//                 // wrap any unexpected exception
//                 throw new JsonIoException("Error handling missing field '" + missingField + "'", e);
//             }
//         }

        /**
         * Helper that mirrors the library's behaviour of setting a field via
         * reflection.  If the field does not exist an {@link IllegalArgumentException}
         * is thrown – the test expects this to be wrapped in {@link JsonIoException}.
         */
        private void storeMissingField(Object target, String fieldName, Object value) {
            try {
                Field f = target.getClass().getField(fieldName);
                f.set(target, value);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new IllegalArgumentException(e);
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper classes used as the *target* objects of a JsonObject.
     *  --------------------------------------------------------------------- */
    public static class SimpleTarget {

        // generic field to hold any value
        public Object myField;
    }

    /**
     * Target without the expected field – used to provoke a storeMissingField failure.
     */
    public static class NoSuchFieldTarget {
    }

    /* --------------------------------------------------------------------- *
     *  Helper class used in non‑referenceable test case.
     *  --------------------------------------------------------------------- */
    public static final class NonRefClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a real instance and then spy it – this lets us call the real method
        // while still being able to stub the protected helpers that would otherwise be null.
        resolver = spy(new TestableObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));
        // By default, the factory lookup should return null (i.e. “no factory found”).
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        // The other helpers used by handleMissingField are not needed for the
        // scenarios we test, but we stub them to avoid NPEs if they are reached.
        doNothing().when(resolver).push(any());
        doReturn(null).when(resolver).createInstance(any());
        // Return the mocked ReadOptions from the resolver.
        doReturn(mockReadOptions).when(resolver).getReadOptions();
        // By default a class is considered reference‑able
        when(mockReadOptions.isNonReferenceableClass(any())).thenReturn(false);
    }

    /**
     * --------------------------------------------------------------
     *  1️⃣  rhs == null  → the missing field should be cleared (set to null)
     *  --------------------------------------------------------------
     */
    @Test
    void handleMissingField_nullRhs_clearsField() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        resolver.handleMissingField(jsonObj, null, "myField");
        assertNull(target.myField, "Field should be cleared (null) when rhs is null");
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
    }

    /**
     * --------------------------------------------------------------
     *  2️⃣  rhs is a simple value (String) → the field should receive that value
     *  --------------------------------------------------------------
     */
    @Test
    void handleMissingField_simpleValue_assignsField() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        String rhs = "hello world";
        resolver.handleMissingField(jsonObj, rhs, "myField");
        assertEquals("hello world", target.myField, "Field should be set to the supplied RHS value");
    }

    /**
     * --------------------------------------------------------------
     *  3️⃣  rhs is a JsonObject that contains a @ref → the referenced target
     *      should be stored in the missing field.
     *  --------------------------------------------------------------
     */
    @Test
    void handleMissingField_jsonObjectWithReference_resolvesReference() {
        SimpleTarget receivingTarget = new SimpleTarget();
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(42L);
        JsonObject referencedJson = mock(JsonObject.class);
        SimpleTarget referencedTarget = new SimpleTarget();
        referencedTarget.myField = "fromReference";
        when(referencedJson.getTarget()).thenReturn(referencedTarget);
        ReferenceTracker stubTracker = mock(ReferenceTracker.class);
        when(stubTracker.getOrThrow(42L)).thenReturn(referencedJson);
        doReturn(stubTracker).when(resolver).getReferences();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(receivingTarget);
        resolver.handleMissingField(jsonObj, rhsJson, "myField");
        assertEquals("fromReference", receivingTarget.myField, "Field should be assigned the value from the referenced JsonObject");
    }

    /**
     * --------------------------------------------------------------
     *  4️⃣  rhs is a JsonObject without a type and without a @ref →
     *      the method should store a null value (cannot determine what to create)
     *  --------------------------------------------------------------
     */
    @Test
    void handleMissingField_jsonObjectWithoutType_storesNull() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(null);
        when(rhsJson.getType()).thenReturn(null);
        resolver.handleMissingField(jsonObj, rhsJson, "myField");
        assertNull(target.myField, "When a JsonObject has no @ref and no type, the missing field should be set to null");
    }

    /**
     * --------------------------------------------------------------
     *  5️⃣  verify that unexpected exceptions are wrapped in JsonIoException
     *  --------------------------------------------------------------
     */
    @Test
    void handleMissingField_unexpectedException_isWrapped() {
        doThrow(new RuntimeException("boom")).when(resolver).readWithFactoryIfExists(any(), any());
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.handleMissingField(jsonObj, "any", "myField"));
        assertTrue(ex.getMessage().contains("missing field 'myField'"));
        assertTrue(ex.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- *
     *  5️⃣  rhs is a JsonObject with a concrete type, referenceable, not finished
     *      → create instance, push, store instance
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_jsonObjectWithType_pushAndStore() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(null);
        when(rhsJson.getType()).thenReturn(Date.class);
        // cast to raw Class to satisfy Mockito
        when(rhsJson.getRawType()).thenReturn((Class) Date.class);
        when(rhsJson.isFinished()).thenReturn(false);
        Date created = new Date();
        doReturn(created).when(resolver).createInstance(rhsJson);
        resolver.handleMissingField(jsonObj, rhsJson, "myField");
        verify(resolver, times(1)).push(rhsJson);
        assertSame(created, target.myField);
    }

    /* --------------------------------------------------------------------- *
     *  6️⃣  rhs is a JsonObject with a concrete type, marked non‑referenceable
     *      → create instance, do NOT push
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_jsonObjectWithNonReferenceableClass_noPush() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(null);
        when(rhsJson.getType()).thenReturn(NonRefClass.class);
        // raw cast
        when(rhsJson.getRawType()).thenReturn((Class) NonRefClass.class);
        when(rhsJson.isFinished()).thenReturn(true);
        NonRefClass created = new NonRefClass();
        doReturn(created).when(resolver).createInstance(rhsJson);
        when(mockReadOptions.isNonReferenceableClass(NonRefClass.class)).thenReturn(true);
        resolver.handleMissingField(jsonObj, rhsJson, "myField");
        verify(resolver, never()).push(any());
        assertSame(created, target.myField);
    }

    /* --------------------------------------------------------------------- *
     *  7️⃣  rhs is a primitive wrapper (Integer) → store the primitive value
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_primitiveWrapper_assignsValue() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Integer rhs = Integer.valueOf(7);
        resolver.handleMissingField(jsonObj, rhs, "myField");
        assertEquals(7, target.myField);
    }

    /* --------------------------------------------------------------------- *
     *  8️⃣  rhs is a simple array → store null (cannot determine element type)
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_arrayRhs_storesNull() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        int[] array = new int[] { 1, 2, 3 };
        resolver.handleMissingField(jsonObj, array, "myField");
        assertNull(target.myField);
    }

    /* --------------------------------------------------------------------- *
     *  9️⃣  rhs is a special object returned by the factory → store that object
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_factoryReturnsSpecialObject() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        String raw = "rawValue";
        Object special = new Date();
        doReturn(special).when(resolver).readWithFactoryIfExists(eq(raw), any());
        resolver.handleMissingField(jsonObj, raw, "myField");
        assertSame(special, target.myField);
        verify(resolver, never()).push(any());
        verify(resolver, never()).createInstance(any());
    }

    /* --------------------------------------------------------------------- *
     *  🔟  Exception from readWithFactoryIfExists → wrapped in JsonIoException
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_exceptionFromFactory_isWrapped() {
        doThrow(new RuntimeException("boom")).when(resolver).readWithFactoryIfExists(any(), any());
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.handleMissingField(jsonObj, "any", "myField"));
        assertTrue(ex.getMessage().contains("missing field 'myField'"));
        assertTrue(ex.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- *
     *  1️⃣1️⃣  Exception from createInstance → wrapped in JsonIoException
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_exceptionFromCreateInstance_isWrapped() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(null);
        when(rhsJson.getType()).thenReturn(Date.class);
        when(rhsJson.getRawType()).thenReturn((Class) Date.class);
        when(rhsJson.isFinished()).thenReturn(true);
        doThrow(new RuntimeException("factory fail")).when(resolver).createInstance(rhsJson);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.handleMissingField(jsonObj, rhsJson, "myField"));
        assertTrue(ex.getMessage().contains("missing field 'myField'"));
        assertTrue(ex.getCause() instanceof RuntimeException);
    }

    /* --------------------------------------------------------------------- *
     *  1️⃣2️⃣  JsonIoException from getReferences() propagates unchanged
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_getReferencesThrowsJsonIoException_propagates() {
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(9999L);
        JsonIoException original = new JsonIoException("ref not found");
        when(mockReferenceTracker.getOrThrow(9999L)).thenThrow(original);
        doReturn(mockReferenceTracker).when(resolver).getReferences();
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.handleMissingField(jsonObj, rhsJson, "myField"));
        assertSame(original, ex);
    }

    /* --------------------------------------------------------------------- *
     *  1️⃣3️⃣  Exception from push → wrapped in JsonIoException
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_pushThrows_isWrapped() {
        SimpleTarget target = new SimpleTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        JsonObject rhsJson = mock(JsonObject.class);
        when(rhsJson.getReferenceId()).thenReturn(null);
        when(rhsJson.getType()).thenReturn(Date.class);
        when(rhsJson.getRawType()).thenReturn((Class) Date.class);
        when(rhsJson.isFinished()).thenReturn(false);
        Date created = new Date();
        doReturn(created).when(resolver).createInstance(rhsJson);
        doThrow(new IllegalStateException("push fail")).when(resolver).push(rhsJson);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.handleMissingField(jsonObj, rhsJson, "myField"));
        assertTrue(ex.getMessage().contains("missing field 'myField'"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
    }

    /* --------------------------------------------------------------------- *
     *  1️⃣4️⃣  Exception from storeMissingField (field does not exist) → wrapped
     *  --------------------------------------------------------------------- */
    @Test
    void handleMissingField_storeMissingFieldThrows_isWrapped() {
        NoSuchFieldTarget target = new NoSuchFieldTarget();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        String rhs = "simpleValue";
        JsonIoException ex = assertThrows(JsonIoException.class, () -> resolver.handleMissingField(jsonObj, rhs, "missing"));
        assertTrue(ex.getMessage().contains("missing field 'missing'"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }
}