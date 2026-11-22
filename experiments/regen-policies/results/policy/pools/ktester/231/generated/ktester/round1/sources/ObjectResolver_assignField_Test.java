package com.cedarsoftware.io;

import com.cedarsoftware.util.TypeUtilities;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Type;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.ParameterizedType;
import java.time.LocalDate;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_assignField_Test {

    @Mock
    ReadOptions readOptions;

    @Mock
    ReferenceTracker referenceTracker;

    @Mock
    Converter converter;

    /**
     * The resolver under test – created as a spy so that protected helper methods can be stubbed.
     */
    TestObjectResolver resolver;

    /**
     * Mocks used in each test case.
     */
    @Mock
    JsonObject jsonObject;

    @Mock
    Injector injector;

    /**
     * The concrete target object that {@code JsonObject#getTarget()} will return.
     */
    SimpleHolder target;

    /**
     * A concrete subclass of {@link ObjectResolver} that simply forwards the constructor.
     */
    static class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }
    }

    /**
     * Simple holder used as the injection target in many tests.
     */
    static class SimpleHolder {

        public String text;

        public int number;

        public Object other;
    }

    static class Person {
    }

    static class Address {
    }

    static final class ImmutableValue {

        private final String value;

        ImmutableValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh target for every test.
        target = new SimpleHolder();
        // Mock JsonObject to return the target.
        when(jsonObject.getTarget()).thenReturn(target);
        // Build the resolver and spy it – we will stub protected methods where needed.
        resolver = spy(new TestObjectResolver(readOptions, referenceTracker, converter));
        // By default, the resolver’s helper methods do nothing.
        // createInstance returns the JsonObject it receives (it is not a void method).
        doAnswer(invocation -> invocation.getArgument(0)).when(resolver).createInstance(any(JsonObject.class));
        doNothing().when(resolver).push(any(JsonObject.class));
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        doReturn(readOptions).when(resolver).getReadOptions();
        doReturn(referenceTracker).when(resolver).getReferences();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(jsonObject, injector, resolver, converter, readOptions, referenceTracker);
    }

    /**
     * When {@code rhs} is {@code null} and the field type is a reference type,
     * the resolver should inject {@code null} directly.
     */
    @Test
    void assignField_nullReferenceType_injectsNull() {
        // ----- GIVEN ---------------------------------------------------------
        // Field type = String (non‑primitive)
        when(injector.getGenericType()).thenReturn(String.class);
        // No custom factory should be used.
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        // ----- WHEN ----------------------------------------------------------
        resolver.assignField(jsonObject, injector, null);
        // ----- THEN ----------------------------------------------------------
        // Verify that the injector received a null value.
        verify(injector, times(1)).inject(target, null);
    }

    /**
     * When {@code rhs} is {@code null} and the field type is a primitive,
     * the resolver must convert {@code null} to the primitive default using the
     * {@link Converter} and inject that value.
     */
    @Test
    void assignField_nullPrimitiveType_injectsConvertedDefault() {
        // ----- GIVEN ---------------------------------------------------------
        // Field type = int (primitive)
        when(injector.getGenericType()).thenReturn(int.class);
        // Stub the converter to return the default int value (0).
        when(converter.convert(null, int.class)).thenReturn(0);
        // The resolver's protected getConverter() should return our mock.
        doReturn(converter).when(resolver).getConverter();
        // No custom factory should be used.
        doReturn(null).when(resolver).readWithFactoryIfExists(any(), any());
        // ----- WHEN ----------------------------------------------------------
        resolver.assignField(jsonObject, injector, null);
        // ----- THEN ----------------------------------------------------------
        // Verify that the injector received the converted primitive value.
        verify(injector, times(1)).inject(target, 0);
    }

    @Test
    void assignField_jsonObjectWithExplicitType_keepsTypeAndInjectsTarget() {
        // ----- GIVEN ---------------------------------------------------------
        // Field generic type = List<String> (raw type List.class)
        when(injector.getGenericType()).thenReturn(List.class);
        // RHS JsonObject with an explicit type already set (ArrayList.class)
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getType()).thenReturn(ArrayList.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(Arrays.asList("a", "b"));
        // ----- WHEN ----------------------------------------------------------
        resolver.assignField(jsonObject, injector, rhs);
        // ----- THEN ----------------------------------------------------------
        // Verify that the explicit type is preserved.
        verify(rhs, times(1)).setType(ArrayList.class);
        // Verify injection of the underlying target.
        verify(injector, times(1)).inject(target, rhs.getTarget());
        // No further processing (push) because referenceId is null and object is not non‑referenceable.
        verify(resolver, never()).push(any());
    }

    @Test
    void assignField_jsonObjectWithoutExplicitType_resolvesAndSetsType() {
        // ----- GIVEN ---------------------------------------------------------
        // Field generic type = Map<String,Integer>
        when(injector.getGenericType()).thenReturn(Map.class);
        // RHS JsonObject without an explicit type.
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getType()).thenReturn(null);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(new HashMap<String, Integer>());
        // ----- WHEN ----------------------------------------------------------
        resolver.assignField(jsonObject, injector, rhs);
        // ----- THEN ----------------------------------------------------------
        // The resolver should resolve the generic type against the target (which yields Map.class)
        verify(rhs, times(1)).setType(Map.class);
        verify(injector, times(1)).inject(target, rhs.getTarget());
    }

    @Test
    void assignField_unresolvedReference_recordsUnresolvedReference() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        when(injector.getGenericType()).thenReturn(Address.class);
        when(injector.getName()).thenReturn("address");
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(99L);
        when(rhs.getTarget()).thenReturn(null);
        // Referenced object not yet created – getOrThrow returns a JsonObject with null target.
        JsonObject referenced = mock(JsonObject.class);
        when(referenced.getTarget()).thenReturn(null);
        when(referenceTracker.getOrThrow(99L)).thenReturn(referenced);
        // ----- WHEN ----------------------------------------------------------
        resolver.assignField(jsonObject, injector, rhs);
        // ----- THEN ----------------------------------------------------------
        // No injection should happen.
        verify(injector, never()).inject(any(), any());
        // An UnresolvedReference should be added.
        Collection<?> unresolved = getUnresolvedRefs();
        assertEquals(1, unresolved.size(), "One unresolved reference expected");
        Object ur = unresolved.iterator().next();
        assertNotNull(ur);
    }

    @Test
    void assignField_arrayRhs_wrapsInJsonObjectAndPushes() {
        // ----- GIVEN ---------------------------------------------------------
        when(injector.getGenericType()).thenReturn(String[].class);
        Object[] array = new Object[] { "a", "b", "c" };
        // ----- WHEN ----------------------------------------------------------
        resolver.assignField(jsonObject, injector, array);
        // ----- THEN ----------------------------------------------------------
        // Verify that a new JsonObject was created, stamped with the field type,
        // instantiated, injected and pushed.
        ArgumentCaptor<JsonObject> jsonCaptor = ArgumentCaptor.forClass(JsonObject.class);
        verify(resolver, times(1)).createInstance(jsonCaptor.capture());
        JsonObject created = jsonCaptor.getValue();
        assertEquals(String[].class, created.getType(), "JsonObject type should be the field generic type");
        assertArrayEquals(array, created.getItems(), "Items should match the original array");
        verify(injector, times(1)).inject(target, created.getTarget());
        verify(resolver, times(1)).push(created);
    }

    @Test
    void assignField_emptyStringForNonString_injectsNull() {
        when(injector.getGenericType()).thenReturn(Integer.class);
        resolver.assignField(jsonObject, injector, "   ");
        verify(injector, times(1)).inject(target, null);
    }

    @Test
    void assignField_emptyStringForString_injectsEmptyString() {
        when(injector.getGenericType()).thenReturn(String.class);
        resolver.assignField(jsonObject, injector, "");
        verify(injector, times(1)).inject(target, "");
    }

    @Test
    void assignField_customFactoryConversion_usedResultInjected() {
        when(injector.getGenericType()).thenReturn(LocalDate.class);
        // Simulate a factory that converts the string to a LocalDate.
        LocalDate expected = LocalDate.of(2023, 1, 1);
        doReturn(expected).when(resolver).readWithFactoryIfExists("2023-01-01", LocalDate.class);
        resolver.assignField(jsonObject, injector, "2023-01-01");
        verify(injector, times(1)).inject(target, expected);
        // No further processing should occur.
        verify(resolver, never()).push(any());
    }

    @Test
    void assignField_directPrimitiveWrapper_injectsValue() {
        when(injector.getGenericType()).thenReturn(int.class);
        // rhs is Integer
        resolver.assignField(jsonObject, injector, 42);
        verify(injector, times(1)).inject(target, 42);
    }

    @Test
    void assignField_nonReferenceableClass_skipsPush() {
        when(injector.getGenericType()).thenReturn(ImmutableValue.class);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(null);
        when(rhs.getTarget()).thenReturn(new ImmutableValue("val"));
        // Use a raw cast to avoid generic capture issues with Mockito.
        when(rhs.getRawType()).thenReturn((Class) ImmutableValue.class);
        when(readOptions.isNonReferenceableClass(ImmutableValue.class)).thenReturn(true);
        resolver.assignField(jsonObject, injector, rhs);
        verify(injector, times(1)).inject(target, rhs.getTarget());
        verify(resolver, never()).push(any());
    }

    @Test
    void assignField_nullJsonObject_throwsNPE() {
        when(injector.getGenericType()).thenReturn(String.class);
        assertThrows(NullPointerException.class, () -> resolver.assignField(null, injector, "value"));
    }

    @Test
    void assignField_nullInjector_throwsNPE() {
        assertThrows(NullPointerException.class, () -> resolver.assignField(jsonObject, null, "value"));
    }

    @Test
    void assignField_missingGenericType_throwsNPE() {
        when(injector.getGenericType()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.assignField(jsonObject, injector, "any"));
    }

    @Test
    void assignField_primitiveArrayCausesClassCastException() {
        when(injector.getGenericType()).thenReturn(String[].class);
        int[] primitiveArray = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> resolver.assignField(jsonObject, injector, primitiveArray));
    }

    @Test
    void assignField_missingReference_throwsNoSuchElementException() {
        when(injector.getGenericType()).thenReturn(Person.class);
        JsonObject rhs = mock(JsonObject.class);
        when(rhs.getReferenceId()).thenReturn(999L);
        when(rhs.getTarget()).thenReturn(null);
        // Simulate the reference tracker throwing when the id is absent.
        when(referenceTracker.getOrThrow(999L)).thenThrow(new NoSuchElementException("ref not found"));
        assertThrows(NoSuchElementException.class, () -> resolver.assignField(jsonObject, injector, rhs));
    }

    @SuppressWarnings("unchecked")
    private Collection<Object> getUnresolvedRefs() throws Exception {
        java.lang.reflect.Field f = ObjectResolver.class.getDeclaredField("unresolvedRefs");
        f.setAccessible(true);
        return (Collection<Object>) f.get(resolver);
    }
}
