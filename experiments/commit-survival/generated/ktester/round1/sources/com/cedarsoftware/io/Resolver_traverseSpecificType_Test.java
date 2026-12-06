package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import com.cedarsoftware.io.reflect.Injector;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used
@MockitoSettings(strictness = Strictness.LENIENT)
class Resolver_traverseSpecificType_Test {

    /**
     * Mocks for the constructor dependencies
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    /**
     * The Resolver instance under test – a spy Resolver_traverseSpecificType_Testa concrete subclass
     */
    Resolver resolver;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete Resolver with empty implementations for the abstract methods.
        resolver = spy(new Resolver(mockReadOptions, mockReferenceTracker, mockConverter) {

            @Override
            public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
                // no‑op
            }

            @Override
            protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
                // default – individual tests will stub this
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
                // no‑op – verified via Mockito
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
                // no‑op – verified via Mockito
            }

            @Override
            public void traverseFields(final JsonObject jsonObj) {
                // no‑op – verified via Mockito
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
                // no‑op – verified via Mockito
            }
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction bleed‑over between tests
        clearInvocations(resolver);
    }

    @Test
    void whenJsonObjectIsArray_traverseArrayIsInvoked() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        // only the array flag is needed for this test
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseArray(jsonObj);
        verify(resolver, never()).traverseCollection(any());
        verify(resolver, never()).traverseMap(any());
        verify(resolver, never()).traverseFields(any());
        verify(jsonObj, never()).setTarget(any());
    }

    @Test
    void whenJsonObjectIsCollection_traverseCollectionIsInvoked() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseCollection(jsonObj);
        verify(resolver, never()).traverseArray(any());
        verify(resolver, never()).traverseMap(any());
        verify(resolver, never()).traverseFields(any());
        verify(jsonObj, never()).setTarget(any());
    }

    @Test
    void whenJsonObjectIsMap_traverseMapIsInvoked() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseMap(jsonObj);
        verify(resolver, never()).traverseArray(any());
        verify(resolver, never()).traverseCollection(any());
        verify(resolver, never()).traverseFields(any());
        verify(jsonObj, never()).setTarget(any());
    }

    @Test
    void whenJsonObjectIsNoneOfTheAbove_andFactoryReturnsObject_targetIsSet() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(false);
        // Stub the factory method to return a dummy object
        Object factoryResult = new Object();
        doReturn(factoryResult).when(resolver).readWithFactoryIfExists(jsonObj, null);
        resolver.traverseSpecificType(jsonObj);
        // The factory result should be set as the target
        verify(jsonObj, times(1)).setTarget(factoryResult);
        // No further traversal should happen
        verify(resolver, never()).traverseFields(any());
        verify(resolver, never()).traverseArray(any());
        verify(resolver, never()).traverseCollection(any());
        verify(resolver, never()).traverseMap(any());
    }

    @Test
    void whenJsonObjectIsNoneOfTheAbove_andFactoryReturnsNull_traverseFieldsIsInvoked() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(false);
        // Factory returns null → fallback to field traversal
        doReturn(null).when(resolver).readWithFactoryIfExists(jsonObj, null);
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseFields(jsonObj);
        verify(jsonObj, never()).setTarget(any());
        verify(resolver, never()).traverseArray(any());
        verify(resolver, never()).traverseCollection(any());
        verify(resolver, never()).traverseMap(any());
    }

    @ParameterizedTest(name = "[{index}] array={0}, collection={1}, map={2} ⇒ expect {3}")
    @CsvSource({ // isArray, isCollection, isMap, expectedMethod
    "true, true, true, traverseArray", "false, true, true, traverseCollection", "false, false, true, traverseMap" })
    void whenMultipleFlagsTrue_precedenceIsHonoured(boolean isArray, boolean isCollection, boolean isMap, String expectedMethod) {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(isArray);
        when(jsonObj.isCollection()).thenReturn(isCollection);
        when(jsonObj.isMap()).thenReturn(isMap);
        resolver.traverseSpecificType(jsonObj);
        // Verify only the expected branch was invoked
        switch(expectedMethod) {
            case "traverseArray" ->
                verify(resolver, times(1)).traverseArray(jsonObj);
            case "traverseCollection" ->
                verify(resolver, times(1)).traverseCollection(jsonObj);
            case "traverseMap" ->
                verify(resolver, times(1)).traverseMap(jsonObj);
            default ->
                fail("Unexpected expectedMethod: " + expectedMethod);
        }
        // Verify the other branches were NOT invoked
        if (!expectedMethod.equals("traverseArray")) {
            verify(resolver, never()).traverseArray(any());
        }
        if (!expectedMethod.equals("traverseCollection")) {
            verify(resolver, never()).traverseCollection(any());
        }
        if (!expectedMethod.equals("traverseMap")) {
            verify(resolver, never()).traverseMap(any());
        }
        // The factory must not be touched and no target should be set
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(jsonObj, never()).setTarget(any());
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void whenJsonObjectIsNull_thenNullPointerExceptionIsThrown() {
        assertThrows(NullPointerException.class, () -> resolver.traverseSpecificType(null));
    }

    @Test
    void whenFactoryThrowsException_thenItPropagates() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(false);
        RuntimeException factoryError = new RuntimeException("factory error");
        doThrow(factoryError).when(resolver).readWithFactoryIfExists(jsonObj, null);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.traverseSpecificType(jsonObj));
        assertSame(factoryError, thrown);
        assertEquals("factory error", thrown.getMessage());
        // No further processing should happen
        verify(resolver, never()).traverseFields(any());
        verify(jsonObj, never()).setTarget(any());
    }

    @Test
    void arrayBranchDoesNotCallFactoryOrSetTargetOrTraverseFields() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        // other flags are irrelevant – they are ignored by the implementation
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseArray(jsonObj);
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(jsonObj, never()).setTarget(any());
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void collectionBranchDoesNotCallFactoryOrSetTargetOrTraverseFields() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseCollection(jsonObj);
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(jsonObj, never()).setTarget(any());
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void mapBranchDoesNotCallFactoryOrSetTargetOrTraverseFields() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(false);
        when(jsonObj.isCollection()).thenReturn(false);
        when(jsonObj.isMap()).thenReturn(true);
        resolver.traverseSpecificType(jsonObj);
        verify(resolver, times(1)).traverseMap(jsonObj);
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(jsonObj, never()).setTarget(any());
        verify(resolver, never()).traverseFields(any());
    }

    @Test
    void whenTraverseArrayThrowsException_thenItPropagates() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isArray()).thenReturn(true);
        IllegalStateException arrayError = new IllegalStateException("array error");
        doThrow(arrayError).when(resolver).traverseArray(jsonObj);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> resolver.traverseSpecificType(jsonObj));
        assertSame(arrayError, thrown);
        assertEquals("array error", thrown.getMessage());
        // Factory and field traversal must not be touched
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(resolver, never()).traverseFields(any());
        verify(jsonObj, never()).setTarget(any());
    }
}
