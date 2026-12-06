package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addExcludedFields_Test {

    /**
     * Fresh builder for each test.
     */
    private WriteOptionsBuilder builder;

    /**
     * Simple POJO used only as a key for the excluded‑field map.
     */
    static class Sample {

        public String keepMe;

        public String dropMe;
    }

    /**
     * Dummy classes used in several test scenarios.
     */
    static class DummyClass {
    }

    static class AnotherDummyClass {
    }

    /**
     * Collection implementation that throws when iterated.
     */
    static class ThrowingCollection implements Collection<String> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<String> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public String next() {
                    throw new IllegalStateException("Iterator failure");
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(String s) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends String> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper to retrieve the (unmodifiable) excluded set from the built options.
     */
    private static Set<String> getExcludedSet(WriteOptions built, Class<?> clazz) {
        return ((WriteOptionsBuilder.DefaultWriteOptions) built).getExcludedFields(clazz);
    }

    private static Stream<Arguments> duplicateAndNullScenarios() {
        return Stream.of(Arguments.of(List.of("a", "a", "b"), Set.of("a", "b")), Arguments.of(List.of(null, null, "x"), Set.of(null, "x")));
    }

    @Test
    void addExcludedFieldsAddsAllProvidedNames() {
        // given
        Collection<String> toExclude = Arrays.asList("dropMe", "anotherField");
        // when
        builder.addExcludedFields(Sample.class, toExclude);
        WriteOptions built = builder.build();
        // then
        Set<String> excluded = ((WriteOptionsBuilder.DefaultWriteOptions) built).getExcludedFields(Sample.class);
        assertNotNull(excluded, "Excluded set should not be null");
        assertEquals(new HashSet<>(toExclude), excluded, "The excluded set must contain exactly the supplied field names");
    }

    @Test
    void addExcludedFieldsMergesWithExistingEntries() {
        // given
        builder.addExcludedFields(Sample.class, Collections.singleton("first"));
        // when – add a second collection for the same class
        builder.addExcludedFields(Sample.class, Arrays.asList("second", "third"));
        WriteOptions built = builder.build();
        // then
        Set<String> excluded = ((WriteOptionsBuilder.DefaultWriteOptions) built).getExcludedFields(Sample.class);
        Set<String> expected = new HashSet<>(Arrays.asList("first", "second", "third"));
        assertEquals(expected, excluded, "Subsequent calls must merge with previously stored excluded field names");
    }

    @Test
    void addExcludedFieldsWithEmptyCollectionLeavesMapUnchanged() {
        // given – a class already has an entry
        builder.addExcludedFields(Sample.class, Collections.singleton("only"));
        // when – we add an empty collection
        builder.addExcludedFields(Sample.class, Collections.emptyList());
        WriteOptions built = builder.build();
        // then
        Set<String> excluded = ((WriteOptionsBuilder.DefaultWriteOptions) built).getExcludedFields(Sample.class);
        assertEquals(Set.of("only"), excluded, "Adding an empty collection must not remove or alter existing entries");
    }

    @Test
    void addExcludedFieldsRejectsNullClass() {
        // given
        Collection<String> fields = Collections.singleton("any");
        // when / then
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null, fields), "Passing a null class should result in NPE (ConcurrentHashMap does not permit null keys)");
    }

    @Test
    void addExcludedFieldsRejectsNullCollection() {
        // given
        // when / then
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(Sample.class, null), "Passing a null collection should result in NPE (computeIfAbsent returns a set, then addAll throws)");
    }

    @Test
    void addExcludedFieldsBasicFirstCallCreatesSet() {
        // first call for a class that has no prior excluded fields
        Collection<String> fields = Arrays.asList("field1", "field2");
        WriteOptionsBuilder returned = builder.addExcludedFields(DummyClass.class, fields);
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(Set.of("field1", "field2"), excluded, "Initial call must create a set containing the supplied field names");
    }

    @Test
    void addExcludedFieldsSecondCallMergesWithoutDuplicates() {
        // pre‑populate with first call
        builder.addExcludedFields(DummyClass.class, Arrays.asList("field1", "field2"));
        // second call adds overlapping and new names
        builder.addExcludedFields(DummyClass.class, Arrays.asList("field2", "field3"));
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(Set.of("field1", "field2", "field3"), excluded, "Second call must merge and ignore duplicate entries");
    }

    @Test
    void addExcludedFieldsWithEmptyCollectionDoesNotAlterExistingSet() {
        builder.addExcludedFields(DummyClass.class, Arrays.asList("field1", "field2"));
        builder.addExcludedFields(DummyClass.class, Collections.emptyList());
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(Set.of("field1", "field2"), excluded, "Empty collection must leave the existing set unchanged");
    }

    @Test
    void addExcludedFieldsNullCollectionPropagatesNPE() {
        builder.addExcludedFields(DummyClass.class, Arrays.asList("field1"));
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(DummyClass.class, null), "Null collection should cause NPE and leave existing entries untouched");
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(Set.of("field1"), excluded, "Existing entries must remain after exception");
    }

    @Test
    void addExcludedFieldsNullClassPropagatesNPE() {
        assertThrows(NullPointerException.class, () -> builder.addExcludedFields(null, List.of("anyField")), "Null class key should cause NPE from ConcurrentHashMap");
    }

    @Test
    void addExcludedFieldsMultipleClassesMaintainSeparateEntries() {
        builder.addExcludedFields(DummyClass.class, Arrays.asList("alpha", "beta"));
        builder.addExcludedFields(AnotherDummyClass.class, List.of("gamma"));
        WriteOptions built = builder.build();
        Set<String> dummySet = getExcludedSet(built, DummyClass.class);
        Set<String> anotherSet = getExcludedSet(built, AnotherDummyClass.class);
        assertEquals(Set.of("alpha", "beta"), dummySet, "DummyClass should have its own excluded set");
        assertEquals(Set.of("gamma"), anotherSet, "AnotherDummyClass should have its own excluded set");
    }

    @Test
    void addExcludedFieldsDuplicateNamesInCollectionResultInUniqueSet() {
        builder.addExcludedFields(DummyClass.class, Arrays.asList("dup", "dup", "unique"));
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(Set.of("dup", "unique"), excluded, "Set must contain each name only once, even if collection had duplicates");
    }

    @Test
    void addExcludedFieldsCollectionWithNullElementStoresNull() {
        builder.addExcludedFields(DummyClass.class, Arrays.asList(null, "validField"));
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertTrue(excluded.contains(null), "Set should contain the null element");
        assertTrue(excluded.contains("validField"), "Set should contain the valid field name");
        assertEquals(2, excluded.size(), "Set size should be 2 (null + valid)");
    }

    @Test
    void addExcludedFieldsDefensiveCopyPreventsSideEffects() {
        List<String> mutable = new ArrayList<>(List.of("temp"));
        builder.addExcludedFields(DummyClass.class, mutable);
        // mutate after the call
        mutable.add("newField");
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(Set.of("temp"), excluded, "Builder must have copied the collection; later mutations must not affect stored set");
    }

    @Test
    void addExcludedFieldsUnmodifiableUnderlyingSetThrows() throws Exception {
        // Prepare an unmodifiable set for DummyClass via reflection
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field excludedMapField = defaultOptions.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) excludedMapField.get(defaultOptions);
        map.put(DummyClass.class, Collections.unmodifiableSet(new LinkedHashSet<>()));
        // The call should now attempt to addAll to an unmodifiable set and throw
        assertThrows(UnsupportedOperationException.class, () -> builder.addExcludedFields(DummyClass.class, List.of("newField")), "Adding to an unmodifiable set must propagate UnsupportedOperationException");
        // Verify that the map entry is still the empty unmodifiable set
        Set<String> excluded = getExcludedSet(builder.build(), DummyClass.class);
        assertTrue(excluded.isEmpty(), "No new entries should have been added after exception");
    }

    @Test
    void addExcludedFieldsCollectionThatThrowsPropagatesException() {
        ThrowingCollection bad = new ThrowingCollection();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> builder.addExcludedFields(DummyClass.class, bad), "Exception from the collection should propagate");
        assertEquals("Iterator failure", thrown.getMessage());
        // Ensure no entry was added
        assertNull(((WriteOptionsBuilder.DefaultWriteOptions) builder.build()).getExcludedFields(DummyClass.class), "Map entry must not be created when collection iteration fails");
    }

    @ParameterizedTest
    @MethodSource("duplicateAndNullScenarios")
    void addExcludedFieldsHandlesDuplicatesAndNulls(List<String> input, Set<String> expected) {
        builder.addExcludedFields(DummyClass.class, input);
        Set<String> actual = getExcludedSet(builder.build(), DummyClass.class);
        assertEquals(expected, actual);
    }
}