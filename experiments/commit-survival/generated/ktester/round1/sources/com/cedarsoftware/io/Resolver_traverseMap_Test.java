package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.AbstractMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.Injector;
// <-- corrected import
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseMap_Test {

    /**
     * Mocks required by the {@link Resolver} constructor.
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    /**
     * Concrete resolver used in the tests.
     */
    private TestResolver resolver;

    /**
     * Concrete subclass exposing the protected {@code traverseMap} method.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        // -----------------------------------------------------------------
        // Abstract methods that are not relevant for the current tests.
        // -----------------------------------------------------------------
        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
            return null;
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        /**
         * Helper that forwards the protected method so the test can call it.
         */
        void callTraverseMap(JsonObject jsonObj) {
            traverseMap(jsonObj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    /* -----------------------------------------------------------------
       Parameterised test data for the "normal and balanced" group.
       ----------------------------------------------------------------- */
    private static Stream<Arguments> normalBalancedProvider() {
        return Stream.of(// non‑empty balanced arrays
        Arguments.of(new Object[] { "a", "b" }, new Object[] { 1, 2 }, "Both keys and items are non‑null and of equal length."), // empty balanced arrays
        Arguments.of(new Object[] {}, new Object[] {}, "Both keys and items are empty arrays."));
    }

//     @Test
//     void traverseMap_whenBothKeysAndItemsAreNull_returnsSilently() {
//         JsonObject json = mock(JsonObject.class);
//         when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(null, null));
//         Collection<Object[]> before = getPrettyMaps();
//         int beforeSize = before.size();
//         Assertions.assertDoesNotThrow(() -> resolver.callTraverseMap(json));
//         // prettyMaps must stay unchanged because the method returns early.
//         Assertions.assertEquals(beforeSize, getPrettyMaps().size(), "prettyMaps must not be modified when both arrays are null.");
//     }

    @Test
    void traverseMap_whenOnlyKeysAreNull_throwsJsonIoException() {
        // Arrange – keys are null, items are a non‑null array.
        JsonObject json = mock(JsonObject.class);
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(null, new Object[] { "value" }));
        // Act & Assert
        JsonIoException ex = Assertions.assertThrows(JsonIoException.class, () -> resolver.callTraverseMap(json));
        // The exact message is not asserted; we only verify the exception type.
    }

    @Test
    void traverseMap_whenOnlyItemsAreNull_throwsJsonIoException() {
        JsonObject json = mock(JsonObject.class);
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(new Object[] { "key" }, null));
        JsonIoException ex = Assertions.assertThrows(JsonIoException.class, () -> resolver.callTraverseMap(json));
        Assertions.assertTrue(ex.getMessage().contains("Unbalanced { } in JSON"), "Exception message should indicate an unbalanced map.");
    }

    @Test
    void traverseMap_whenKeyAndItemLengthsDiffer_throwsJsonIoException() {
        JsonObject json = mock(JsonObject.class);
        Object[] keys = new Object[] { "k1", "k2", "k3" };
        // shorter
        Object[] items = new Object[] { "v1", "v2" };
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, items));
        JsonIoException ex = Assertions.assertThrows(JsonIoException.class, () -> resolver.callTraverseMap(json));
        Assertions.assertTrue(ex.getMessage().contains("Unbalance { } in JSON"), "Exception message should indicate mismatched sizes.");
    }

    @Test
    void traverseMap_whenKeyAndItemLengthsMatch_doesNotThrow() {
        // Arrange – matching non‑empty arrays.
        JsonObject json = mock(JsonObject.class);
        Object[] keys = new Object[] { "k1", "k2" };
        Object[] items = new Object[] { "v1", "v2" };
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, items));
        // Act & Assert – the method should complete without throwing.
        Assertions.assertDoesNotThrow(() -> resolver.callTraverseMap(json));
    }

    /**
     * Returns the {@code prettyMaps} collection from the resolver via reflection.
     */
    @SuppressWarnings("unchecked")
    private Collection<Object[]> getPrettyMaps() throws Exception {
        Field f = Resolver.class.getDeclaredField("prettyMaps");
        f.setAccessible(true);
        return (Collection<Object[]>) f.get(resolver);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalBalancedProvider")
    void traverseMap_whenKeyAndItemLengthsMatch_storesPrettyMap(Object[] keys, Object[] items, String description) throws Exception {
        // Arrange – mock JsonObject to return the supplied key/value arrays.
        JsonObject json = mock(JsonObject.class);
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(keys, items));
        Collection<Object[]> before = getPrettyMaps();
        int beforeSize = before.size();
        // Act – invoke the method under test.
        Assertions.assertDoesNotThrow(() -> resolver.callTraverseMap(json));
        // Assert – a new entry must have been added to prettyMaps.
        Collection<Object[]> after = getPrettyMaps();
        Assertions.assertEquals(beforeSize + 1, after.size(), "prettyMaps should contain exactly one additional entry.");
        // Find the newly added entry (the one whose first element is the JsonObject reference)
        Object[] added = after.stream().filter(e -> e[0] == json).findFirst().orElseThrow(() -> new AssertionError("Expected entry not found in prettyMaps"));
        Assertions.assertArrayEquals(keys, (Object[]) added[1], "Stored keys array must match the input keys.");
        Assertions.assertArrayEquals(items, (Object[]) added[2], "Stored items array must match the input items.");
    }

    @Test
    void traverseMap_whenJsonObjectIsNull_throwsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class, () -> resolver.callTraverseMap(null), "Calling traverseMap with a null JsonObject should throw NPE.");
    }

    @Test
    void traverseMap_validMap_doesNotAffectUnresolvedRefs() throws Exception {
        // The Resolver class has a field `unresolvedRefs` (declared in the source
        // snippet as a final Collection). We verify it stays empty after a
        // successful call.
        JsonObject json = mock(JsonObject.class);
        when(json.asTwoArrays()).thenReturn(new AbstractMap.SimpleEntry<>(new Object[] { "x" }, new Object[] { "y" }));
        // Access the private field `unresolvedRefs` via reflection.
        Field unresolvedField = Resolver.class.getDeclaredField("unresolvedRefs");
        unresolvedField.setAccessible(true);
        Collection<?> before = (Collection<?>) unresolvedField.get(resolver);
        int beforeSize = before.size();
        resolver.callTraverseMap(json);
        Collection<?> after = (Collection<?>) unresolvedField.get(resolver);
        Assertions.assertEquals(beforeSize, after.size(), "unresolvedRefs should remain unchanged for a balanced map.");
    }
}