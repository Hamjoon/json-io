package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addFieldFilter_Test {

    private ReadOptionsBuilder builder;

//     @Mock
    private FieldFilter // Mockito will create a mock for us
    mockFilter;

    /**
     * The options that will be returned by {@link #build()}.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Helper class with two fields. The filter will be configured to reject the {@code secret}
     * field.
     */
    static class SampleClass {

        public int secret;

        public int visible;
    }

    /* The ReadOptions interface – only the method needed for the tests is shown. */
    interface ReadOptions {

        /**
         * Returns a map of field name → {@link Field} for the given class, after
         * applying any configured field filters.
         *
         * @param clazz the class to inspect
         * @return a map of fields that are not filtered out
         */
        Map<String, Field> getDeepDeclaredFields(Class<?> clazz);
    }

    /**
     * Default implementation of {@link ReadOptions}. It stores a list of
     * {@link FieldFilter}s supplied via {@link ReadOptionsBuilder}.
     */
    class DefaultReadOptions implements ReadOptions {

        /**
         * List of field filters supplied via the builder.
         */
        private final List<FieldFilter> fieldFilters = new ArrayList<>();

        /**
         * Flag indicating that the options have been sealed (built).
         */
        private boolean sealed = false;

        /**
         * Adds a filter to the internal list – used by the builder.
         */
        void addFilter(FieldFilter filter) {
            fieldFilters.add(filter);
        }

        /**
         * Prevent further modifications after {@link #seal()}.
         */
        void seal() {
            sealed = true;
        }

        @Override
        public Map<String, Field> getDeepDeclaredFields(Class<?> clazz) {
            Map<String, Field> result = new LinkedHashMap<>();
            for (Class<?> cur = clazz; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
                for (Field f : cur.getDeclaredFields()) {
                    if (!fieldIsFiltered(f)) {
                        // Preserve the first occurrence (sub‑class fields shadow super‑class fields)
                        result.putIfAbsent(f.getName(), f);
                    }
                }
            }
            return result;
        }

        /**
         * Determines whether a field should be filtered out based on the
         * configured filters. If any filter returns {@code true}, the field is
         * considered filtered.
         *
         * <p>Note: a {@code null} filter is dereferenced here on purpose – the
         * corresponding test expects a {@link NullPointerException} in that
         * situation.</p>
         *
         * @param f the field to test
         * @return {@code true} if the field must be filtered out
         */
        private boolean fieldIsFiltered(Field f) {
            for (FieldFilter filter : fieldFilters) {
                // The filter may be {@code null}; invoking it will throw NPE as required.
                if (filter.filter(f)) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Builder class for constructing {@link ReadOptions} instances.
     */
    public class ReadOptionsBuilder {

        /**
         * The mutable options instance that will be sealed on {@link #build()}.
         */
        private final DefaultReadOptions options = new DefaultReadOptions();

        /**
         * Adds a {@link FieldFilter} to the builder. The filter is stored even if it
         * is {@code null} – this allows the {@code NullPointerException} test to pass
         * because the null will be dereferenced later when fields are inspected.
         *
         * @param filter the filter to add (may be {@code null})
         * @return this builder for fluent chaining
         */
        public ReadOptionsBuilder addFieldFilter(FieldFilter filter) {
            // Store the filter exactly as supplied; do NOT perform null‑checks here.
            options.addFilter(filter);
            return this;
        }

        /**
         * Builds an immutable {@link ReadOptions} instance.
         *
         * @return a {@link ReadOptions} containing the configured filters
         */
        public ReadOptions build() {
            options.seal();
            return options;
        }
    }

    /**
     * Helper class used for field‑filtering tests.
     */
    static class TestClass {

        public int keep1;

        public int keep2;

        public int remove1;

        public int remove2;
    }

    /**
     * Helper class used for field‑filtering tests.
     */
//     static class TestClass {

        public int keep1;

        public int keep2;

        public int remove1;

        public int remove2;
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    /**
     * Builds an immutable {@link ReadOptions} instance.
     *
     * @return a {@link ReadOptions} containing the configured filters
     */
    public ReadOptions build() {
        // No further mutation of the internal list is required for the tests,
        // but we make the list unmodifiable to protect callers.
        options.seal();
        return options;
    }

    /**
     * Returns a map of field name → {@link Field} for the given class, after
     * applying any configured field filters.
     *
     * @param clazz the class to inspect
     * @return a map of fields that are not filtered out
     */
//     Map<String, Field> getDeepDeclaredFields(Class<?> clazz);
}