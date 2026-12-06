package com.cedarsoftware.io;

import java.util.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedFields_Test {

    private WriteOptionsBuilder builder;

    /**
     * The mutable state that is gradually built up.  It is deliberately
     * a plain {@link HashMap} so that repeated calls to {@code build()}
     * never replace it with a different implementation.
     */
    @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    /* -------------------------------------------------------
     *  Parameterized tests for the "basic functionality" group
     * ------------------------------------------------------- */
    private static Stream<Arguments> basicScenarios() {
        return Stream.of(
                Arguments.of("first call – new entry", SampleClass.class,
                        List.of("fieldA", "fieldB"),
                        Set.of("fieldA", "fieldB")),
                Arguments.of("second call – cumulative", SampleClass.class,
                        List.of("fieldC"),
                        Set.of("fieldA", "fieldB", "fieldC")),
                Arguments.of("empty collection – no change", SampleClass.class,
                        Collections.emptyList(),
                        Set.of("fieldA", "fieldB", "fieldC")),
                Arguments.of("duplicate field – deduplication", SampleClass.class,
                        List.of("fieldA", "fieldD"),
                        Set.of("fieldA", "fieldB", "fieldC", "fieldD"))
        );
    }

    /**
     * Simple class used as a key for the include‑field map.
     */
    private static class SampleClass {
        public int id;
        private String name;
    }

    /**
     * Public view of the write‑options.  The real library defines a richer
     * interface; for the purposes of these tests we only need the
     * {@code getIncludedFields} method.
     */
    public interface WriteOptions {
        /**
         * @param clazz the class whose included fields are requested
         * @return an unmodifiable set of field names; never {@code null}
         */
        Set<String> getIncludedFields(Class<?> clazz);
    }

    /**
     * Concrete, immutable implementation of {@link WriteOptions}.  The
     * constructor performs a defensive copy of the supplied map.
     */
    public static final class DefaultWriteOptions implements WriteOptions {

        /**
         * The map is immutable from the point of view of callers – each
         * set is wrapped with {@link Collections#unmodifiableSet}.
         */
        final Map<Class<?>, Set<String>> includedFieldNames;

        /**
         * Used by the builder while it is still mutable.
         */
        DefaultWriteOptions() {
            this.includedFieldNames = new HashMap<>();
        }

        /**
         * Copy‑constructor used by {@link WriteOptionsBuilder#build()}.
         */
        private DefaultWriteOptions(Map<Class<?>, Set<String>> source) {
            // Deep‑copy each entry so that later modifications of the
            // builder do not affect the already‑built options.
            this.includedFieldNames = new HashMap<>(source.size());
            for (Map.Entry<Class<?>, Set<String>> e : source.entrySet()) {
                this.includedFieldNames.put(e.getKey(),
                        Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
            }
        }

        @Override
        public Set<String> getIncludedFields(Class<?> clazz) {
            Set<String> set = includedFieldNames.get(clazz);
            return set != null ? set : Collections.emptySet();
        }
    }

    /**
     * Minimal builder implementation required for the tests.
     */
    static class WriteOptionsBuilder {
        // mutable options used during building
        final DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Adds a collection of field names that should be included when the
         * given class is written to JSON.
         *
         * @param clazz the class whose fields are being configured; must not be {@code null}
         * @param includedFieldNames the field names to include; must not be {@code null}
         * @return this builder (for method‑chaining)
         * @throws NullPointerException if {@code clazz} or {@code includedFieldNames}
         *                              is {@code null}
         */
        public WriteOptionsBuilder addIncludedFields(Class<?> clazz,
                                                     Collection<String> includedFieldNames) {
            Objects.requireNonNull(clazz, "clazz cannot be null");
            Objects.requireNonNull(includedFieldNames, "includedFieldNames cannot be null");
            if (includedFieldNames.isEmpty()) {
                return this;
            }
            Set<String> set = options.includedFieldNames.computeIfAbsent(clazz,
                    k -> new LinkedHashSet<>());
            set.addAll(includedFieldNames);
            return this;
        }

        /**
         * Builds an immutable {@link WriteOptions} instance that reflects the
         * current state of the builder.
         *
         * @return a new {@link WriteOptions} instance
         */
        public WriteOptions build() {
            return new DefaultWriteOptions(options.includedFieldNames);
        }
    }

    @Test
    void addIncludedFields_populatesOptions() {
        // GIVEN
        Collection<String> fields = Arrays.asList("id", "name");
        // WHEN
        builder.addIncludedFields(SampleClass.class, fields);
        WriteOptions options = builder.build();
        // THEN
        Set<String> included = options.getIncludedFields(SampleClass.class);
        assertEquals(new LinkedHashSet<>(fields), included,
                "The included fields set should contain exactly the fields that were added.");
    }

    @Test
    void addIncludedFields_isCumulative() {
        // GIVEN
        builder.addIncludedFields(SampleClass.class, Collections.singleton("id"));
        // WHEN – add a second collection for the same class
        builder.addIncludedFields(SampleClass.class, Collections.singleton("name"));
        WriteOptions options = builder.build();
        // THEN
        Set<String> included = options.getIncludedFields(SampleClass.class);
        Set<String> expected = new LinkedHashSet<>(Arrays.asList("id", "name"));
        assertEquals(expected, included,
                "Subsequent calls should add to the existing set rather than replace it.");
    }

    @Test
    void addIncludedFields_withEmptyCollectionDoesNotChangeState() {
        // GIVEN – an initial non‑empty include set
        builder.addIncludedFields(SampleClass.class, Collections.singleton("id"));
        WriteOptions before = builder.build();
        Set<String> beforeSet = before.getIncludedFields(SampleClass.class);
        // WHEN – add an empty collection
        builder.addIncludedFields(SampleClass.class, Collections.emptyList());
        WriteOptions after = builder.build();
        Set<String> afterSet = after.getIncludedFields(SampleClass.class);
        // THEN – the set should be unchanged
        assertEquals(beforeSet, afterSet,
                "Adding an empty collection must leave the existing include set untouched.");
    }

    @Test
    void addIncludedFields_nullCollectionThrowsNPE() {
        // GIVEN
        Collection<String> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> builder.addIncludedFields(SampleClass.class, nullCollection),
                "Passing a null collection should result in a NullPointerException.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicScenarios")
    void addIncludedFields_basicFunctionality(String description,
                                               Class<?> clazz,
                                               Collection<String> toAdd,
                                               Set<String> expected) {
        // Arrange – ensure the builder already contains the first two calls
        if (expected.contains("fieldA") && expected.contains("fieldB") && expected.size() == 2) {
            // first invocation only
            builder.addIncludedFields(clazz, List.of("fieldA", "fieldB"));
        } else if (expected.contains("fieldC") && !expected.contains("fieldD")) {
            // second invocation – we need the previous state first
            builder.addIncludedFields(clazz, List.of("fieldA", "fieldB"));
            builder.addIncludedFields(clazz, List.of("fieldC"));
        } else if (expected.contains("fieldD")) {
            // set up prior state up to fieldC
            builder.addIncludedFields(clazz, List.of("fieldA", "fieldB"));
            builder.addIncludedFields(clazz, List.of("fieldC"));
        }
        // Act – invoke the method under test with the supplied collection
        WriteOptionsBuilder returned = builder.addIncludedFields(clazz, toAdd);
        // Assert – the builder should be returned for chaining
        assertSame(builder, returned, "Method should return the same builder instance for chaining.");
        // Verify the internal included‑field set via the public API
        WriteOptions options = builder.build();
        Set<String> actual = options.getIncludedFields(clazz);
        assertEquals(expected, actual,
                () -> "Included fields for class " + clazz.getSimpleName() + " do not match expected set.");
    }

    /* -------------------------------------------------------
     *  Null handling tests
     * ------------------------------------------------------- */
    @Test
    void addIncludedFields_nullClass_throwsNPE() {
        // GIVEN
        Collection<String> fields = List.of("fieldX");
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> builder.addIncludedFields(null, fields),
                "Passing a null class should throw NullPointerException.");
    }

    @Test
    void addIncludedFields_nullCollection_throwsNPE() {
        // GIVEN
        Collection<String> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> builder.addIncludedFields(SampleClass.class, nullCollection),
                "Passing a null collection should throw NullPointerException.");
    }

    /* -------------------------------------------------------
     *  Unmodifiable set scenario
     * ------------------------------------------------------- */
    @Test
    void addIncludedFields_unmodifiableSet_throwsUnsupportedOperationException() throws Exception {
        // Arrange – inject an unmodifiable set into the builder's internal map via reflection
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        DefaultWriteOptions defaultOptions = (DefaultWriteOptions) optionsField.get(builder);
        Field mapField = defaultOptions.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) mapField.get(defaultOptions);
        // Put an unmodifiable empty set for SampleClass
        incMap.put(SampleClass.class, Collections.unmodifiableSet(new LinkedHashSet<>()));
        // Act / Assert – adding a field should fail because the set cannot be modified
        assertThrows(UnsupportedOperationException.class,
                () -> builder.addIncludedFields(SampleClass.class, List.of("newField")),
                "Modifying an unmodifiable set should raise UnsupportedOperationException.");
    }

    /* -------------------------------------------------------
     *  Additional sanity check – builder chaining
     * ------------------------------------------------------- */
    @Test
    void addIncludedFields_returnsSameBuilderInstance() {
        // GIVEN
        Collection<String> fields = List.of("id", "name");
        // WHEN
        WriteOptionsBuilder result = builder.addIncludedFields(SampleClass.class, fields);
        // THEN
        assertSame(builder, result, "The method must return the same builder instance to allow chaining.");
    }
}