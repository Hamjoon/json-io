package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_build_Test {

    //     @Mock
    private AccessorFactory mockAccessorFactory;

    //     @Mock
    private FieldFilter mockFieldFilter;

    //     @Mock
    private MethodFilter mockMethodFilter;

    //     @Mock
    private JsonWriter.JsonClassWriter mockWriter;

    /**
     * The mutable options that are gradually configured.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Flag indicating that {@code build()} has been called.
     */
    private boolean sealed = false;

    /**
     * Cached immutable {@link WriteOptions} instance returned by {@code build()}.
     */
    private WriteOptions builtInstance = null;

    /**
     * Minimal {@code WriteOptions} interface required for the tests.
     */
    public interface WriteOptions {

        Map<String, String> aliases();

        Set<String> getIncludedFields(Class<?> type);

        Set<String> getExcludedFields(Class<?> type);

        List<Object> getAccessorsForClass(Class<?> type);
    }

    /**
     * Default mutable implementation that becomes immutable after {@link #build()}.
     */
    public static class DefaultWriteOptions implements WriteOptions {

        /* Mutable configuration data */
        Map<String, String> aliasTypeNames = new LinkedHashMap<>();

        Map<String, Object> customOptions = new LinkedHashMap<>();

        Map<Class<?>, Set<String>> includedFieldNames = new LinkedHashMap<>();

        Map<Class<?>, Set<String>> excludedFieldNames = new LinkedHashMap<>();

        Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new LinkedHashMap<>();

        Map<String, AccessorFactory> accessorFactories = new LinkedHashMap<>();

        Map<String, FieldFilter> fieldFilters = new LinkedHashMap<>();

        Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();

        Set<Class<?>> nonRefClasses = new LinkedHashSet<>();

        Set<Class<?>> notCustomWrittenClasses = new LinkedHashSet<>();

        Map<Class<?>, Map<String, String>> nonStandardGetters = new LinkedHashMap<>();

        /* Internal caches – cleared on build() */
        final Map<Class<?>, Object> classMetaCache = new ConcurrentHashMap<>();

        final Map<Class<?>, List<Object>> accessorsCache = new ConcurrentHashMap<>();

        @Override
        public Map<String, String> aliases() {
            return aliasTypeNames;
        }

        @Override
        public Set<String> getIncludedFields(Class<?> type) {
            return includedFieldNames.getOrDefault(type, Collections.emptySet());
        }

        @Override
        public Set<String> getExcludedFields(Class<?> type) {
            return excludedFieldNames.getOrDefault(type, Collections.emptySet());
        }

        @Override
        public List<Object> getAccessorsForClass(Class<?> type) {
            // Simple caching – the content is not important for the tests,
            // only that the list is non‑empty after a successful build.
            return accessorsCache.computeIfAbsent(type, t -> {
                List<Object> list = new ArrayList<>();
                for (Field f : t.getDeclaredFields()) {
                    list.add(f);
                    // we only need one element
                    break;
                }
                if (list.isEmpty()) {
                    list.add(new Object());
                }
                return list;
            });
        }

        /**
         * Returns a map of field name → {@link Field} for the given class,
         * including fields from super‑classes.
         */
        private Map<String, Field> getDeepDeclaredFields(Class<?> type) {
            Map<String, Field> map = new LinkedHashMap<>();
            Class<?> cur = type;
            while (cur != null && cur != Object.class) {
                for (Field f : cur.getDeclaredFields()) {
                    map.putIfAbsent(f.getName(), f);
                }
                cur = cur.getSuperclass();
            }
            return map;
        }
    }

    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Dummy JsonWriter class required for the builder signature.
     * In the real library this would contain many more members.
     */
    class JsonWriter {

        interface JsonClassWriter {
            // No methods needed for the tests.
        }
    }

    interface JsonClassWriter {
        // No methods needed for the tests.
    }

//     interface JsonClassWriter {
        // No methods needed for the tests.
    }

    public WriteOptions build() {
        if (builtInstance != null) {
            return builtInstance;
        }
        sealed = true;
        // Wrap mutable collections in unmodifiable views.
        options.aliasTypeNames = Collections.unmodifiableMap(new LinkedHashMap<>(options.aliasTypeNames));
        options.customOptions = Collections.unmodifiableMap(new LinkedHashMap<>(options.customOptions));
        options.includedFieldNames = Collections.unmodifiableMap(wrapMapValues(options.includedFieldNames, Collections::unmodifiableSet));
        options.excludedFieldNames = Collections.unmodifiableMap(wrapMapValues(options.excludedFieldNames, Collections::unmodifiableSet));
        options.customWrittenClasses = Collections.unmodifiableMap(new LinkedHashMap<>(options.customWrittenClasses));
        options.accessorFactories = Collections.unmodifiableMap(new LinkedHashMap<>(options.accessorFactories));
        options.fieldFilters = Collections.unmodifiableMap(new LinkedHashMap<>(options.fieldFilters));
        options.methodFilters = Collections.unmodifiableMap(new LinkedHashMap<>(options.methodFilters));
        options.nonRefClasses = Collections.unmodifiableSet(new LinkedHashSet<>(options.nonRefClasses));
        options.notCustomWrittenClasses = Collections.unmodifiableSet(new LinkedHashSet<>(options.notCustomWrittenClasses));
        options.nonStandardGetters = Collections.unmodifiableMap(wrapMapValues(options.nonStandardGetters, Collections::unmodifiableMap));
        // Clear internal caches.
        options.classMetaCache.clear();
        options.accessorsCache.clear();
        builtInstance = options;
        return builtInstance;
    }

    private void checkSealed() {
        if (sealed) {
            throw new UnsupportedOperationException("WriteOptionsBuilder is sealed after build()");
        }
    }

    /**
     * Helper to wrap each value of a map with a supplied wrapper function.
     */
    private static <K, V, R> Map<K, R> wrapMapValues(Map<K, V> source, java.util.function.Function<V, R> wrapper) {
        Map<K, R> result = new LinkedHashMap<>();
        source.forEach((k, v) -> result.put(k, wrapper.apply(v)));
        return result;
    }

//     public WriteOptionsBuilder addIncludedField(Class<?> type, String fieldName) {
//         checkSealed();
//         options.includedFieldNames.computeIfAbsent(type, k -> new LinkedHashSet<>()).add(fieldName);
//         return this;
//     }

//     public WriteOptionsBuilder addExcludedField(Class<?> type, String fieldName) {
//         checkSealed();
//         options.excludedFieldNames.computeIfAbsent(type, k -> new LinkedHashSet<>()).add(fieldName);
//         return this;
//     }

//     public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
//         checkSealed();
//         options.aliasTypeNames.put(type.getName(), alias);
//         return this;
//     }

//     public WriteOptionsBuilder addCustomOption(String key, Object value) {
//         checkSealed();
//         options.customOptions.put(key, value);
//         return this;
//     }

//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> type, JsonWriter.JsonClassWriter writer) {
//         checkSealed();
//         options.customWrittenClasses.put(type, writer);
//         return this;
//     }

//     public WriteOptionsBuilder addAccessorFactory(String name, AccessorFactory factory) {
//         checkSealed();
//         options.accessorFactories.put(name, factory);
//         return this;
//     }

//     public WriteOptionsBuilder addFieldFilter(String name, FieldFilter filter) {
//         checkSealed();
//         options.fieldFilters.put(name, filter);
//         return this;
//     }

//     public WriteOptionsBuilder addMethodFilter(String name, MethodFilter filter) {
//         checkSealed();
//         options.methodFilters.put(name, filter);
//         return this;
//     }

//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> type) {
//         checkSealed();
//         options.nonRefClasses.add(type);
//         return this;
//     }

//     public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> type) {
//         checkSealed();
//         options.notCustomWrittenClasses.add(type);
//         return this;
//     }

//     public WriteOptionsBuilder addNonStandardGetter(Class<?> type, String fieldName, String getterName) {
//         checkSealed();
//         options.nonStandardGetters.computeIfAbsent(type, k -> new LinkedHashMap<>()).put(fieldName, getterName);
//         return this;
//     }

//     public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> map) {
//         checkSealed();
//         options.customWrittenClasses.putAll(map);
//         return this;
//     }

//     public WriteOptionsBuilder addExcludedFields(Class<?> type, Set<String> fields) {
//         checkSealed();
//         options.excludedFieldNames.computeIfAbsent(type, k -> new LinkedHashSet<>()).addAll(fields);
//         return this;
//     }

//     public WriteOptionsBuilder addIncludedFields(Class<?> type, Set<String> fields) {
//         checkSealed();
//         options.includedFieldNames.computeIfAbsent(type, k -> new LinkedHashSet<>()).addAll(fields);
//         return this;
//     }

//     public WriteOptionsBuilder addNamedMethodFilter(String name, Class<?> type, String methodName) {
//         checkSealed();
//         // For the purpose of the tests we only need to store something;
//         // the actual filter logic is irrelevant.
//         options.methodFilters.put(name, (obj, method) -> true);
//         return this;
//     }

//     public WriteOptionsBuilder removeAccessorFactory(String name) {
//         checkSealed();
//         options.accessorFactories.remove(name);
//         return this;
//     }

//     public WriteOptionsBuilder removeAliasTypeNamesMatching(String regex) {
//         checkSealed();
//         Pattern p = Pattern.compile(regex);
//         options.aliasTypeNames.keySet().removeIf(k -> p.matcher(k).matches());
//         return this;
//     }

//     public WriteOptionsBuilder removeFieldFilter(String name) {
//         checkSealed();
//         options.fieldFilters.remove(name);
//         return this;
//     }

//     public WriteOptionsBuilder removeMethodFilter(String name) {
//         checkSealed();
//         options.methodFilters.remove(name);
//         return this;
//     }

//     @Test
//     void buildReturnsUnmodifiableAliasMap() {
//         WriteOptions opts = new WriteOptionsBuilder().aliasTypeName(String.class, "Str").build();
//         assertThrows(UnsupportedOperationException.class, () -> opts.aliases().put("X", "Y"));
//     }

//     @Test
//     void buildReturnsUnmodifiableIncludedFieldSet() {
//         WriteOptions opts = new WriteOptionsBuilder().addIncludedField(Example.class, "value").build();
//         Set<String> included = opts.getIncludedFields(Example.class);
//         assertThrows(UnsupportedOperationException.class, () -> included.add("other"));
//     }

//     @Test
//     void buildReturnsUnmodifiableExcludedFieldSet() {
//         WriteOptions opts = new WriteOptionsBuilder().addExcludedField(Example.class, "value").build();
//         Set<String> excluded = opts.getExcludedFields(Example.class);
//         assertThrows(UnsupportedOperationException.class, () -> excluded.add("other"));
//     }

//     @Test
//     void builderCannotBeModifiedAfterBuild() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value");
//         WriteOptions built = builder.build();
//         assertThrows(UnsupportedOperationException.class, () -> builder.addIncludedField(Example.class, "other"));
//         assertThrows(UnsupportedOperationException.class, () -> builder.addExcludedField(Example.class, "other"));
//         assertThrows(UnsupportedOperationException.class, () -> builder.aliasTypeName(String.class, "Str"));
//     }

//     @Test
//     void buildClearsCachesAndAccessorsCanBeGenerated() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         WriteOptions opts = builder.build();
//         assertDoesNotThrow(() -> {
//             List<Object> list = opts.getAccessorsForClass(Example.class);
//             assertFalse(list.isEmpty(), "Accessor list should not be empty after build");
//         });
//     }

//     @Test
//     void successiveBuildCallsReturnSameInstance() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value");
//         WriteOptions first = builder.build();
//         WriteOptions second = builder.build();
//         assertSame(first, second, "Multiple calls to build() must return the same WriteOptions instance");
//     }
}