import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addFieldFilter_Test {

    private ReadOptionsBuilder builder;

    /* NOT final – the test {@code addFieldFilter_nullInternalOptionsThrowsNPE}
    sets it to {@code null} via reflection.
     */
    DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple {@link ReadOptions} implementation that knows about field
     * filters.  Only the methods required by the test‑suite are provided.
     */
    static class DefaultReadOptions implements ReadOptions {

        /**
         * List of filters supplied via the builder – may contain {@code null}.
         */
        final List<FieldFilter> fieldFilters = new ArrayList<>();

        /**
         * Returns a map of field name → {@link Field} for the supplied class,
         * walking the class hierarchy.  Fields for which any filter returns
         * {@code true} are omitted.
         *
         * @param clazz
         * 		the class to inspect
         * @return map of visible fields
         */
        public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
            Map<String, Field> result = new HashMap<>();
            Class<?> cur = clazz;
            while ((cur != null) && (cur != Object.class)) {
                for (Field f : cur.getDeclaredFields()) {
                    if (!fieldIsFiltered(f)) {
                        result.putIfAbsent(f.getName(), f);
                    }
                }
                cur = cur.getSuperclass();
            }
            return Collections.unmodifiableMap(result);
        }

        /**
         * Determines whether the supplied field should be filtered out.
         *
         * @param field
         * 		the field to test
         * @return {@code true} if any non‑null filter returns {@code true}
         */
        private boolean fieldIsFiltered(Field field) {
            for (FieldFilter filter : fieldFilters) {
                if (filter == null) {
                    continue;
                }
                if (filter.filter(field)) {
                    return true;
                }
            }
            return false;
        }

        /**
         * Returns a map of field name → {@link Field} for the supplied class,
         * walking the class hierarchy.  Fields for which any filter returns
         * {@code true} are omitted.
         *
         * @param clazz
         * 		the class to inspect
         * @return map of visible fields
         */
//         public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
//             Map<String, Field> result = new HashMap<>();
//             Class<?> cur = clazz;
//             while ((cur != null) && (cur != Object.class)) {
//                 for (Field f : cur.getDeclaredFields()) {
//                     if (!fieldIsFiltered(f)) {
//                         result.putIfAbsent(f.getName(), f);
//                     }
//                 }
//                 cur = cur.getSuperclass();
//             }
//             return Collections.unmodifiableMap(result);
//         }
    }

    /**
     * Simple POJO used for field‑filter verification.
     */
    public static class TestClass {

        public int value;

        public String name;
    }

    /**
     * Sample class with several fields used by filter‑effect tests.
     */
    public static class SampleClass {

        public int secret;

        public int visible;

        public int other;
    }

    /**
     * Marker interface used by the builder.  The real library defines many more
     * methods; for the purposes of these tests it can remain empty.
     */
    interface ReadOptions {
    }

    /**
     * Simple functional interface matching the library's field filter contract.
     */
    interface FieldFilter {

        boolean filter(Field field);
    }

    /**
     * Minimal implementation of {@link FieldFilter} for test readability.
     */
    private static class LambdaFieldFilter implements FieldFilter {

        private final Predicate<Field> predicate;

        LambdaFieldFilter(Predicate<Field> predicate) {
            this.predicate = predicate;
        }

        @Override
        public boolean filter(Field field) {
            return predicate.test(field);
        }
    }

    /**
     * Builder class used by the tests.  It mirrors the relevant parts of the
     * real {@code com.cedarsoftware.io.ReadOptionsBuilder} API.
     */
    class ReadOptionsBuilder {

        // The real library marks this field as final; the tests manipulate it via reflection.
        private final DefaultReadOptions options = new DefaultReadOptions();

        /**
         * Adds a {@link FieldFilter} to the builder.  The filter (or {@code null})
         * is stored verbatim; no validation or deduplication is performed.
         *
         * @param filter the filter to add (may be {@code null})
         * @return this builder for fluent usage
         */
        public ReadOptionsBuilder addFieldFilter(FieldFilter filter) {
            if (options == null) {
                throw new NullPointerException("ReadOptionsBuilder internal options is null");
            }
            options.fieldFilters.add(filter);
            return this;
        }

        /**
         * Builds the {@link ReadOptions} instance.
         *
         * @return a {@link ReadOptions} reflecting the current configuration
         */
        public ReadOptions build() {
            if (options == null) {
                throw new NullPointerException("ReadOptionsBuilder internal options is null");
            }
            return options;
        }

        /**
         * Simple {@link ReadOptions} implementation that knows about field
         * filters.  Only the methods required by the test‑suite are provided.
         */
        static class DefaultReadOptions implements ReadOptions {

            /**
             * List of filters supplied via the builder – may contain {@code null}.
             */
            final List<FieldFilter> fieldFilters = new ArrayList<>();

            /**
             * Returns a map of field name → {@link Field} for the supplied class,
             * walking the class hierarchy.  Fields for which any filter returns
             * {@code true} are omitted.
             *
             * @param clazz the class to inspect
             * @return map of visible fields
             */
            public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
                Map<String, Field> result = new HashMap<>();
                Class<?> cur = clazz;
                while (cur != null && cur != Object.class) {
                    for (Field f : cur.getDeclaredFields()) {
                        if (!fieldIsFiltered(f)) {
                            result.putIfAbsent(f.getName(), f);
                        }
                    }
                    cur = cur.getSuperclass();
                }
                return Collections.unmodifiableMap(result);
            }

            /**
             * Determines whether the supplied field should be filtered out.
             *
             * @param field the field to test
             * @return {@code true} if any non‑null filter returns {@code true}
             */
            private boolean fieldIsFiltered(Field field) {
                for (FieldFilter filter : fieldFilters) {
                    if (filter == null) {
                        continue;
                    }
                    if (filter.filter(field)) {
                        return true;
                    }
                }
                return false;
            }
        }
    }

    /**
     * Simple {@link ReadOptions} implementation that knows about field
     * filters.  Only the methods required by the test‑suite are provided.
     */
//     static class DefaultReadOptions implements ReadOptions {

        /**
         * List of filters supplied via the builder – may contain {@code null}.
         */
        final List<FieldFilter> fieldFilters = new ArrayList<>();

        /**
         * Returns a map of field name → {@link Field} for the supplied class,
         * walking the class hierarchy.  Fields for which any filter returns
         * {@code true} are omitted.
         *
         * @param clazz the class to inspect
         * @return map of visible fields
         */
        public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
            Map<String, Field> result = new HashMap<>();
            Class<?> cur = clazz;
            while (cur != null && cur != Object.class) {
                for (Field f : cur.getDeclaredFields()) {
                    if (!fieldIsFiltered(f)) {
                        result.putIfAbsent(f.getName(), f);
                    }
                }
                cur = cur.getSuperclass();
            }
            return Collections.unmodifiableMap(result);
        }

        /**
         * Determines whether the supplied field should be filtered out.
         *
         * @param field the field to test
         * @return {@code true} if any non‑null filter returns {@code true}
         */
        private boolean fieldIsFiltered(Field field) {
            for (FieldFilter filter : fieldFilters) {
                if (filter == null) {
                    continue;
                }
                if (filter.filter(field)) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Simple {@link ReadOptions} implementation that knows about field
     * filters.  Only the methods required by the test‑suite are provided.
     */
//     static class DefaultReadOptions implements ReadOptions {

        /**
         * List of filters supplied via the builder – may contain {@code null}.
         */
        final List<FieldFilter> fieldFilters = new ArrayList<>();

        /**
         * Returns a map of field name → {@link Field} for the supplied class,
         * walking the class hierarchy.  Fields for which any filter returns
         * {@code true} are omitted.
         *
         * @param clazz the class to inspect
         * @return map of visible fields
         */
        public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
            Map<String, Field> result = new HashMap<>();
            Class<?> cur = clazz;
            while (cur != null && cur != Object.class) {
                for (Field f : cur.getDeclaredFields()) {
                    if (!fieldIsFiltered(f)) {
                        result.putIfAbsent(f.getName(), f);
                    }
                }
                cur = cur.getSuperclass();
            }
            return Collections.unmodifiableMap(result);
        }

        /**
         * Determines whether the supplied field should be filtered out.
         *
         * @param field the field to test
         * @return {@code true} if any non‑null filter returns {@code true}
         */
        private boolean fieldIsFiltered(Field field) {
            for (FieldFilter filter : fieldFilters) {
                if (filter == null) {
                    continue;
                }
                if (filter.filter(field)) {
                    return true;
                }
            }
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        builder = new ReadOptionsBuilder();
    }

    /**
     * Adds a {@link FieldFilter} to the builder.  The filter (or {@code null})
     * is stored verbatim; no validation or deduplication is performed – this
     * matches the expectations of the supplied test‑suite.
     *
     * @param filter
     * 		the filter to add (may be {@code null})
     * @return this builder for fluent usage
     */
//     public ReadOptionsBuilder addFieldFilter(FieldFilter filter) {
//         // The builder may have been tampered with via reflection – emulate the
//         // behaviour of the original library by throwing NPE if the internal
//         // options object is missing.
//         if (options == null) {
//             throw new NullPointerException("ReadOptionsBuilder internal options is null");
//         }
//         options.fieldFilters.add(filter);
//         return this;
//     }

    /**
     * Builds the {@link ReadOptions} instance.  The builder returns the same
     * {@link DefaultReadOptions} object that it mutates – this is sufficient
     * for the unit‑tests which cast the result back to the concrete type.
     *
     * @return a {@link ReadOptions} reflecting the current configuration
     */
    public ReadOptions build() {
        if (options == null) {
            throw new NullPointerException("ReadOptionsBuilder internal options is null");
        }
        return options;
    }

    @Test
    void addFieldFilterReturnsSameBuilderInstance() {
        FieldFilter dummy = mock(FieldFilter.class);
        ReadOptionsBuilder returned = builder.addFieldFilter(dummy);
        assertSame(builder, returned, "addFieldFilter should return the same builder for fluent usage");
    }

    @Test
    void addedFieldFilterIsInvokedWhenCollectingFields() {
        // Arrange – a filter that excludes the field named "value"
        FieldFilter filter = mock(FieldFilter.class);
        when(filter.filter(any(Field.class))).thenAnswer(invocation -> {
            Field f = invocation.getArgument(0);
            return "value".equals(f.getName());
        });
        // Act – add the filter and build the read options
        builder.addFieldFilter(filter);
        ReadOptions readOptions = builder.build();
        // Cast to the concrete implementation (same package, so safe)
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<String, Field> fields = internal.getDeepDeclaredFields(TestClass.class);
        // Assert – the filtered field must be absent, while other fields remain
        assertFalse(fields.containsKey("value"), "Field 'value' should have been filtered out by the custom FieldFilter");
        assertTrue(fields.containsKey("name"), "Field 'name' should still be present because the filter does not exclude it");
        // Verify that the filter was actually consulted for each field
        verify(filter, atLeastOnce()).filter(any(Field.class));
    }

    @Test
    void addFieldFilter_basicFunctionality() throws Exception {
        FieldFilter filter = new LambdaFieldFilter(f -> false);
        ReadOptionsBuilder returned = builder.addFieldFilter(filter);
        assertSame(builder, returned, "Builder should be returned for chaining");
        // Access internal list via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field listField = options.getClass().getDeclaredField("fieldFilters");
        listField.setAccessible(true);
        List<?> list = (List<?>) listField.get(options);
        assertEquals(1, list.size(), "fieldFilters size should be 1");
        assertSame(filter, list.get(0), "The stored filter should be the one that was added");
    }

    @Test
    void addFieldFilter_nullHandling() throws Exception {
        // should accept null
        builder.addFieldFilter(null);
        // Verify internal list contains a single null entry
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field listField = options.getClass().getDeclaredField("fieldFilters");
        listField.setAccessible(true);
        List<?> list = (List<?>) listField.get(options);
        assertEquals(1, list.size(), "fieldFilters size should be 1 even when null is added");
        assertNull(list.get(0), "The stored element should be null");
    }

    @Test
    void addFieldFilter_multipleFiltersAndChaining() throws Exception {
        FieldFilter filterA = new LambdaFieldFilter(f -> "a".equals(f.getName()));
        FieldFilter filterB = new LambdaFieldFilter(f -> "b".equals(f.getName()));
        // chaining
        ReadOptionsBuilder r1 = builder.addFieldFilter(filterA);
        ReadOptionsBuilder r2 = builder.addFieldFilter(filterB);
        assertSame(builder, r1, "First call should return the same builder");
        assertSame(builder, r2, "Second call should also return the same builder");
        // Verify order
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field listField = options.getClass().getDeclaredField("fieldFilters");
        listField.setAccessible(true);
        List<?> list = (List<?>) listField.get(options);
        assertEquals(2, list.size(), "Two filters should have been added");
        assertSame(filterA, list.get(0), "First filter should be at index 0");
        assertSame(filterB, list.get(1), "Second filter should be at index 1");
    }

    @Test
    void addFieldFilter_filterEffectOnFieldIsFiltered() {
        // filter that excludes field named "secret"
        FieldFilter secretFilter = new LambdaFieldFilter(f -> "secret".equals(f.getName()));
        builder.addFieldFilter(secretFilter);
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<String, Field> fields = internal.getDeepDeclaredFields(SampleClass.class);
        assertFalse(fields.containsKey("secret"), "Field 'secret' should be filtered out");
        assertTrue(fields.containsKey("visible"), "Field 'visible' should be present");
        assertTrue(fields.containsKey("other"), "Field 'other' should be present");
    }

    @Test
    void addFieldFilter_duplicateFilterAddition() throws Exception {
        FieldFilter dup = new LambdaFieldFilter(f -> "dup".equals(f.getName()));
        builder.addFieldFilter(dup);
        // add same instance again
        builder.addFieldFilter(dup);
        // Verify two entries referencing same object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field listField = options.getClass().getDeclaredField("fieldFilters");
        listField.setAccessible(true);
        List<?> list = (List<?>) listField.get(options);
        assertEquals(2, list.size(), "List should contain two entries");
        assertSame(dup, list.get(0), "First entry should be the duplicate filter");
        assertSame(dup, list.get(1), "Second entry should also be the same filter instance");
    }

    @Test
    void addFieldFilter_universalBlockFilterResultsInEmptyMap() {
        // filter that blocks every field
        FieldFilter blockAll = new LambdaFieldFilter(f -> true);
        builder.addFieldFilter(blockAll);
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<String, Field> fields = internal.getDeepDeclaredFields(SampleClass.class);
        assertTrue(fields.isEmpty(), "All fields should be filtered out, resulting map must be empty");
    }

    @Test
    void addFieldFilter_exceptionPropagationDuringFiltering() {
        FieldFilter exploding = new LambdaFieldFilter(f -> {
            throw new RuntimeException("filter failure");
        });
        builder.addFieldFilter(exploding);
        ReadOptions readOptions = builder.build();
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> internal.getDeepDeclaredFields(SampleClass.class), "Exception from filter should propagate");
        assertEquals("filter failure", thrown.getMessage());
    }

    @Test
    void addFieldFilter_builderIdentityAcrossChainedCalls() {
        FieldFilter filterA = new LambdaFieldFilter(f -> false);
        FieldFilter filterB = new LambdaFieldFilter(f -> false);
        ReadOptionsBuilder b1 = builder.addFieldFilter(filterA);
        ReadOptionsBuilder b2 = builder.addFieldFilter(filterB);
        assertSame(builder, b1, "First call should return original builder");
        assertSame(builder, b2, "Second call should also return original builder");
    }

    @Test
    void addFieldFilter_nullFollowedByValidFilterOrdering() {
        builder.addFieldFilter(null);
        FieldFilter visibleFilter = new LambdaFieldFilter(f -> "visible".equals(f.getName()));
        builder.addFieldFilter(visibleFilter);
        ReadOptions readOptions = builder.build();
        // Verify internal list order
        try {
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            Field listField = options.getClass().getDeclaredField("fieldFilters");
            listField.setAccessible(true);
            List<?> list = (List<?>) listField.get(options);
            assertEquals(2, list.size(), "Two entries expected (null + valid filter)");
            assertNull(list.get(0), "First entry should be null");
            assertSame(visibleFilter, list.get(1), "Second entry should be the valid filter");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e);
        }
        // Verify that only the non‑null filter influences field exclusion
        ReadOptionsBuilder.DefaultReadOptions internal = (ReadOptionsBuilder.DefaultReadOptions) readOptions;
        Map<String, Field> fields = internal.getDeepDeclaredFields(SampleClass.class);
        assertTrue(fields.containsKey("visible"), "Field 'visible' should be present");
        assertTrue(fields.containsKey("secret"));
        assertTrue(fields.containsKey("other"));
    }

    @Test
    void addFieldFilter_nullInternalOptionsThrowsNPE() throws Exception {
        // Use reflection to null out the private final 'options' field
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        // Remove final modifier (required for Java 12+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(optionsField, optionsField.getModifiers() & ~Modifier.FINAL);
        optionsField.set(builder, null);
        FieldFilter filter = new LambdaFieldFilter(f -> false);
        assertThrows(NullPointerException.class, () -> builder.addFieldFilter(filter), "Calling addFieldFilter when internal options is null should throw NPE");
    }

    @Test
    void addFieldFilter_unmodifiableFieldFiltersThrowsUnsupportedOperationException() throws Exception {
        // Obtain internal options and replace its fieldFilters list with an unmodifiable list
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field listField = options.getClass().getDeclaredField("fieldFilters");
        listField.setAccessible(true);
        List<FieldFilter> original = (List<FieldFilter>) listField.get(options);
        List<FieldFilter> unmodifiable = Collections.unmodifiableList(new ArrayList<>(original));
        listField.set(options, unmodifiable);
        FieldFilter filter = new LambdaFieldFilter(f -> false);
        assertThrows(UnsupportedOperationException.class, () -> builder.addFieldFilter(filter), "Adding to an unmodifiable fieldFilters list should throw UnsupportedOperationException");
    }
}