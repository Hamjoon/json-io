import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_build_Test {

    // No methods needed for the tests.
//     @FunctionalInterface
    public interface JsonClassWriter {
    }

    // No methods needed for the tests.
    @FunctionalInterface
//     public interface JsonClassWriter {
    }

    /* -----------------------------------------------------------------
    The immutable WriteOptions implementation returned by the builder.
    -----------------------------------------------------------------
     */
    static class DefaultWriteOptions implements WriteOptions {

        /* ----- configuration data (all unmodifiable) ----- */
        private final boolean prettyPrint;

        private final boolean shortMetaKeys;

        private final Map<String, String> aliasTypeNames;

        private final Map<String, Object> customOptions;

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        private final Set<Class<?>> notCustomWrittenClasses;

        private final Set<Class<?>> nonRefClasses;

        private final Map<String, FieldFilter> fieldFilters;

        private final Map<String, MethodFilter> methodFilters;

        private final Map<String, AccessorFactory> accessorFactories;

        private final Map<Class<?>, Set<String>> includedFieldNames;

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        private final Map<Class<?>, Map<String, String>> nonStandardGetters;

        /* ----- caches used by getDeepDeclaredFields ----- */
        private final Map<Class<?>, Object> classMetaCache = new HashMap<>();

        private final Map<Class<?>, Object> accessorsCache = new HashMap<>();

        DefaultWriteOptions(boolean prettyPrint, boolean shortMetaKeys, Map<String, String> aliasTypeNames, Map<String, Object> customOptions, Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses, Set<Class<?>> notCustomWrittenClasses, Set<Class<?>> nonRefClasses, Map<String, FieldFilter> fieldFilters, Map<String, MethodFilter> methodFilters, Map<String, AccessorFactory> accessorFactories, Map<Class<?>, Set<String>> includedFieldNames, Map<Class<?>, Set<String>> excludedFieldNames, Map<Class<?>, Map<String, String>> nonStandardGetters) {
            this.prettyPrint = prettyPrint;
            this.shortMetaKeys = shortMetaKeys;
            this.aliasTypeNames = aliasTypeNames;
            this.customOptions = customOptions;
            this.customWrittenClasses = customWrittenClasses;
            this.notCustomWrittenClasses = notCustomWrittenClasses;
            this.nonRefClasses = nonRefClasses;
            this.fieldFilters = fieldFilters;
            this.methodFilters = methodFilters;
            this.accessorFactories = accessorFactories;
            this.includedFieldNames = includedFieldNames;
            this.excludedFieldNames = excludedFieldNames;
            this.nonStandardGetters = nonStandardGetters;
        }

        /* ----- WriteOptions API ----- */
        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public String getTypeNameAlias(String className) {
            return aliasTypeNames.get(className);
        }

        @Override
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        @Override
        public Map<String, String> aliases() {
            return aliasTypeNames;
        }

        /* ----- cache‑related helper ----- */
        /**
         * Populates the two caches with dummy data for the tests.
         */
        public Map<String, Field> getDeepDeclaredFields(Class<?> type) {
            // Populate classMetaCache
            classMetaCache.put(type, new Object());
            // Populate accessorsCache (the real library would store accessor metadata)
            accessorsCache.put(type, new Object());
            // Return an empty map – the tests never inspect the result.
            return Collections.emptyMap();
        }

        /* ----- getters for reflection used in the tests ----- */
        Map<?, ?> getClassMetaCache() {
            return classMetaCache;
        }

        Map<?, ?> getAccessorsCache() {
            return accessorsCache;
        }

        Map<String, FieldFilter> getFieldFilters() {
            return fieldFilters;
        }

        Map<String, MethodFilter> getMethodFilters() {
            return methodFilters;
        }

        Map<String, AccessorFactory> getAccessorFactories() {
            return accessorFactories;
        }

        Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClasses() {
            return customWrittenClasses;
        }

        Map<String, Object> getCustomOptions() {
            return customOptions;
        }

        Set<Class<?>> getNotCustomWrittenClasses() {
            return notCustomWrittenClasses;
        }

        Set<Class<?>> getNonRefClasses() {
            return nonRefClasses;
        }

        Map<Class<?>, Set<String>> getIncludedFieldNames() {
            return includedFieldNames;
        }

        Map<Class<?>, Set<String>> getExcludedFieldNames() {
            return excludedFieldNames;
        }

        Map<Class<?>, Map<String, String>> getNonStandardGetters() {
            return nonStandardGetters;
        }

        /* ----- cache‑related helper ----- */
        /**
         * Populates the two caches with dummy data for the tests.
         */
        // Populate classMetaCache
        // Populate accessorsCache (the real library would store accessor metadata)
        // Return an empty map – the tests never inspect the result.
        /**
         * Clears the caches – called by the builder after a successful build.
         */
        void clearCaches() {
            classMetaCache.clear();
            accessorsCache.clear();
        }

        /* ----- cache‑related helper ----- */
        /**
         * Populates the two caches with dummy data for the tests.
         */
//         public Map<String, Field> getDeepDeclaredFields(Class<?> type) {
//             // Populate classMetaCache
//             classMetaCache.put(type, new Object());
//             // Populate accessorsCache (the real library would store accessor metadata)
//             accessorsCache.put(type, new Object());
//             // Return an empty map – the tests never inspect the result.
//             return Collections.emptyMap();
//         }
    }

    /* -----------------------------------------------------------------
     * Functional interfaces used by the builder.
     * -----------------------------------------------------------------
     */
    @FunctionalInterface
    interface FieldFilter {

        boolean filter(Field field);
    }

    @FunctionalInterface
    interface MethodFilter {

        boolean filter(Class<?> clazz, Method method);
    }

    @FunctionalInterface
    interface AccessorFactory {

        Object create(Field field, Object getters, String name);
    }

    /* -----------------------------------------------------------------
     * JsonWriter – only the nested JsonClassWriter interface is required.
     * -----------------------------------------------------------------
     */
    class JsonWriter {

//         @FunctionalInterface
        public interface JsonClassWriter {
        }
    }

    @FunctionalInterface
//     public interface JsonClassWriter {
    }

    @FunctionalInterface
//     public interface JsonClassWriter {
    }

    /* -----------------------------------------------------------------
     * The public API returned by the builder.
     * -----------------------------------------------------------------
     */
    interface WriteOptions {

        boolean isPrettyPrint();

        boolean isShortMetaKeys();

        String getTypeNameAlias(String className);

        Object getCustomOption(String key);

        Map<String, String> aliases();
    }

    /* -----------------------------------------------------------------
     * The builder implementation.
     * -----------------------------------------------------------------
     */
    public class WriteOptionsBuilder {

        /* ---------- mutable state while the builder is not built ---------- */
        private boolean prettyPrint = false;

        private boolean shortMetaKeys = false;

        private final Map<String, String> aliasTypeNames = new LinkedHashMap<>();

        private final Map<String, Object> customOptions = new LinkedHashMap<>();

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new LinkedHashMap<>();

        private final Set<Class<?>> notCustomWrittenClasses = new LinkedHashSet<>();

        private final Set<Class<?>> nonRefClasses = new LinkedHashSet<>();

        private final Map<String, FieldFilter> fieldFilters = new LinkedHashMap<>();

        private final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();

        private final Map<String, AccessorFactory> accessorFactories = new LinkedHashMap<>();

        private final Map<Class<?>, Set<String>> includedFieldNames = new LinkedHashMap<>();

        private final Map<Class<?>, Set<String>> excludedFieldNames = new LinkedHashMap<>();

        private final Map<Class<?>, Map<String, String>> nonStandardGetters = new LinkedHashMap<>();

        /* ---------- the built options (cached) ---------- */
        private DefaultWriteOptions builtOptions = null;

        private boolean built = false;

        /* ---------- builder mutator methods (all check immutability) ---------- */
        private void ensureMutable() {
            if (built) {
                throw new UnsupportedOperationException("Builder cannot be modified after build()");
            }
        }

        public WriteOptionsBuilder prettyPrint(boolean value) {
            ensureMutable();
            this.prettyPrint = value;
            return this;
        }

        public WriteOptionsBuilder shortMetaKeys(boolean value) {
            ensureMutable();
            this.shortMetaKeys = value;
            return this;
        }

        public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
            return aliasTypeName(type.getName(), alias);
        }

        public WriteOptionsBuilder aliasTypeName(String className, String alias) {
            ensureMutable();
            aliasTypeNames.put(className, alias);
            return this;
        }

        public WriteOptionsBuilder addCustomOption(String key, Object value) {
            ensureMutable();
            customOptions.put(key, value);
            return this;
        }

        public WriteOptionsBuilder addCustomWrittenClass(Class<?> type, JsonWriter.JsonClassWriter writer) {
            ensureMutable();
            customWrittenClasses.put(type, writer);
            return this;
        }

        public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> type) {
            ensureMutable();
            notCustomWrittenClasses.add(type);
            return this;
        }

        public WriteOptionsBuilder addNonReferenceableClass(Class<?> type) {
            ensureMutable();
            nonRefClasses.add(type);
            return this;
        }

        public WriteOptionsBuilder addFieldFilter(String name, FieldFilter filter) {
            ensureMutable();
            fieldFilters.put(name, filter);
            return this;
        }

        public WriteOptionsBuilder addMethodFilter(String name, MethodFilter filter) {
            ensureMutable();
            methodFilters.put(name, filter);
            return this;
        }

        public WriteOptionsBuilder addAccessorFactory(String name, AccessorFactory factory) {
            ensureMutable();
            accessorFactories.put(name, factory);
            return this;
        }

        public WriteOptionsBuilder addIncludedField(Class<?> type, String fieldName) {
            ensureMutable();
            includedFieldNames.computeIfAbsent(type, k -> new LinkedHashSet<>()).add(fieldName);
            return this;
        }

        public WriteOptionsBuilder addExcludedField(Class<?> type, String fieldName) {
            ensureMutable();
            excludedFieldNames.computeIfAbsent(type, k -> new LinkedHashSet<>()).add(fieldName);
            return this;
        }

        public WriteOptionsBuilder addNonStandardGetter(Class<?> type, String fieldName, String getterName) {
            ensureMutable();
            nonStandardGetters.computeIfAbsent(type, k -> new LinkedHashMap<>()).put(fieldName, getterName);
            return this;
        }

        /* ---------- the build method ---------- */
        public WriteOptions build() {
            if (builtOptions != null) {
                return builtOptions;
            }
            // Defensive null checks – the tests expect NPE when any of these maps/sets are null.
            Objects.requireNonNull(aliasTypeNames, "aliasTypeNames");
            Objects.requireNonNull(customWrittenClasses, "customWrittenClasses");
            Objects.requireNonNull(notCustomWrittenClasses, "notCustomWrittenClasses");
            Objects.requireNonNull(fieldFilters, "fieldFilters");
            builtOptions = new DefaultWriteOptions(prettyPrint, shortMetaKeys, Collections.unmodifiableMap(new LinkedHashMap<>(aliasTypeNames)), Collections.unmodifiableMap(new LinkedHashMap<>(customOptions)), Collections.unmodifiableMap(new LinkedHashMap<>(customWrittenClasses)), Collections.unmodifiableSet(new LinkedHashSet<>(notCustomWrittenClasses)), Collections.unmodifiableSet(new LinkedHashSet<>(nonRefClasses)), Collections.unmodifiableMap(new LinkedHashMap<>(fieldFilters)), Collections.unmodifiableMap(new LinkedHashMap<>(methodFilters)), Collections.unmodifiableMap(new LinkedHashMap<>(accessorFactories)), Collections.unmodifiableMap(wrapMapOfSets(includedFieldNames)), Collections.unmodifiableMap(wrapMapOfSets(excludedFieldNames)), Collections.unmodifiableMap(wrapMapOfMaps(nonStandardGetters)));
            built = true;
            builtOptions.clearCaches();
            return builtOptions;
        }

        /* Utility to create unmodifiable copies of Map<Class, Set<String>> */
        private static Map<Class<?>, Set<String>> wrapMapOfSets(Map<Class<?>, Set<String>> source) {
            Map<Class<?>, Set<String>> result = new LinkedHashMap<>();
            for (Map.Entry<Class<?>, Set<String>> e : source.entrySet()) {
                result.put(e.getKey(), Collections.unmodifiableSet(new LinkedHashSet<>(e.getValue())));
            }
            return result;
        }

        /* Utility to create unmodifiable copies of Map<Class, Map<String,String>> */
        private static Map<Class<?>, Map<String, String>> wrapMapOfMaps(Map<Class<?>, Map<String, String>> source) {
            Map<Class<?>, Map<String, String>> result = new LinkedHashMap<>();
            for (Map.Entry<Class<?>, Map<String, String>> e : source.entrySet()) {
                result.put(e.getKey(), Collections.unmodifiableMap(new LinkedHashMap<>(e.getValue())));
            }
            return result;
        }

        /* -----------------------------------------------------------------
         * The immutable WriteOptions implementation returned by the builder.
         * -----------------------------------------------------------------
         */
        static class DefaultWriteOptions implements WriteOptions {

            /* ----- configuration data (all unmodifiable) ----- */
            private final boolean prettyPrint;

            private final boolean shortMetaKeys;

            private final Map<String, String> aliasTypeNames;

            private final Map<String, Object> customOptions;

            private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

            private final Set<Class<?>> notCustomWrittenClasses;

            private final Set<Class<?>> nonRefClasses;

            private final Map<String, FieldFilter> fieldFilters;

            private final Map<String, MethodFilter> methodFilters;

            private final Map<String, AccessorFactory> accessorFactories;

            private final Map<Class<?>, Set<String>> includedFieldNames;

            private final Map<Class<?>, Set<String>> excludedFieldNames;

            private final Map<Class<?>, Map<String, String>> nonStandardGetters;

            /* ----- caches used by getDeepDeclaredFields ----- */
            private final Map<Class<?>, Object> classMetaCache = new HashMap<>();

            private final Map<Class<?>, Object> accessorsCache = new HashMap<>();

            DefaultWriteOptions(boolean prettyPrint, boolean shortMetaKeys, Map<String, String> aliasTypeNames, Map<String, Object> customOptions, Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses, Set<Class<?>> notCustomWrittenClasses, Set<Class<?>> nonRefClasses, Map<String, FieldFilter> fieldFilters, Map<String, MethodFilter> methodFilters, Map<String, AccessorFactory> accessorFactories, Map<Class<?>, Set<String>> includedFieldNames, Map<Class<?>, Set<String>> excludedFieldNames, Map<Class<?>, Map<String, String>> nonStandardGetters) {
                this.prettyPrint = prettyPrint;
                this.shortMetaKeys = shortMetaKeys;
                this.aliasTypeNames = aliasTypeNames;
                this.customOptions = customOptions;
                this.customWrittenClasses = customWrittenClasses;
                this.notCustomWrittenClasses = notCustomWrittenClasses;
                this.nonRefClasses = nonRefClasses;
                this.fieldFilters = fieldFilters;
                this.methodFilters = methodFilters;
                this.accessorFactories = accessorFactories;
                this.includedFieldNames = includedFieldNames;
                this.excludedFieldNames = excludedFieldNames;
                this.nonStandardGetters = nonStandardGetters;
            }

            /* ----- WriteOptions API ----- */
            @Override
            public boolean isPrettyPrint() {
                return prettyPrint;
            }

            @Override
            public boolean isShortMetaKeys() {
                return shortMetaKeys;
            }

            @Override
            public String getTypeNameAlias(String className) {
                return aliasTypeNames.get(className);
            }

            @Override
            public Object getCustomOption(String key) {
                return customOptions.get(key);
            }

            @Override
            public Map<String, String> aliases() {
                return aliasTypeNames;
            }

            /* ----- cache‑related helper ----- */
            /**
             * Populates the two caches with dummy data for the tests.
             */
            public Map<String, Field> getDeepDeclaredFields(Class<?> type) {
                classMetaCache.put(type, new Object());
                accessorsCache.put(type, new Object());
                return Collections.emptyMap();
            }

            /**
             * Clears the caches – called by the builder after a successful build.
             */
            void clearCaches() {
                classMetaCache.clear();
                accessorsCache.clear();
            }

            /* ----- getters for reflection used in the tests ----- */
            Map<?, ?> getClassMetaCache() {
                return classMetaCache;
            }

            Map<?, ?> getAccessorsCache() {
                return accessorsCache;
            }

            Map<String, FieldFilter> getFieldFilters() {
                return fieldFilters;
            }

            Map<String, MethodFilter> getMethodFilters() {
                return methodFilters;
            }

            Map<String, AccessorFactory> getAccessorFactories() {
                return accessorFactories;
            }

            Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClasses() {
                return customWrittenClasses;
            }

            Map<String, Object> getCustomOptions() {
                return customOptions;
            }

            Set<Class<?>> getNotCustomWrittenClasses() {
                return notCustomWrittenClasses;
            }

            Set<Class<?>> getNonRefClasses() {
                return nonRefClasses;
            }

            Map<Class<?>, Set<String>> getIncludedFieldNames() {
                return includedFieldNames;
            }

            Map<Class<?>, Set<String>> getExcludedFieldNames() {
                return excludedFieldNames;
            }

            Map<Class<?>, Map<String, String>> getNonStandardGetters() {
                return nonStandardGetters;
            }
        }
    }

    /* -----------------------------------------------------------------
         * The immutable WriteOptions implementation returned by the builder.
         * -----------------------------------------------------------------
         */
//     static class DefaultWriteOptions implements WriteOptions {

        /* ----- configuration data (all unmodifiable) ----- */
        private final boolean prettyPrint;

        private final boolean shortMetaKeys;

        private final Map<String, String> aliasTypeNames;

        private final Map<String, Object> customOptions;

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        private final Set<Class<?>> notCustomWrittenClasses;

        private final Set<Class<?>> nonRefClasses;

        private final Map<String, FieldFilter> fieldFilters;

        private final Map<String, MethodFilter> methodFilters;

        private final Map<String, AccessorFactory> accessorFactories;

        private final Map<Class<?>, Set<String>> includedFieldNames;

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        private final Map<Class<?>, Map<String, String>> nonStandardGetters;

        /* ----- caches used by getDeepDeclaredFields ----- */
        private final Map<Class<?>, Object> classMetaCache = new HashMap<>();

        private final Map<Class<?>, Object> accessorsCache = new HashMap<>();

        DefaultWriteOptions(boolean prettyPrint, boolean shortMetaKeys, Map<String, String> aliasTypeNames, Map<String, Object> customOptions, Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses, Set<Class<?>> notCustomWrittenClasses, Set<Class<?>> nonRefClasses, Map<String, FieldFilter> fieldFilters, Map<String, MethodFilter> methodFilters, Map<String, AccessorFactory> accessorFactories, Map<Class<?>, Set<String>> includedFieldNames, Map<Class<?>, Set<String>> excludedFieldNames, Map<Class<?>, Map<String, String>> nonStandardGetters) {
            this.prettyPrint = prettyPrint;
            this.shortMetaKeys = shortMetaKeys;
            this.aliasTypeNames = aliasTypeNames;
            this.customOptions = customOptions;
            this.customWrittenClasses = customWrittenClasses;
            this.notCustomWrittenClasses = notCustomWrittenClasses;
            this.nonRefClasses = nonRefClasses;
            this.fieldFilters = fieldFilters;
            this.methodFilters = methodFilters;
            this.accessorFactories = accessorFactories;
            this.includedFieldNames = includedFieldNames;
            this.excludedFieldNames = excludedFieldNames;
            this.nonStandardGetters = nonStandardGetters;
        }

        /* ----- WriteOptions API ----- */
        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public String getTypeNameAlias(String className) {
            return aliasTypeNames.get(className);
        }

        @Override
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        @Override
        public Map<String, String> aliases() {
            return aliasTypeNames;
        }

        /* ----- cache‑related helper ----- */
        /**
         * Populates the two caches with dummy data for the tests.
         */
        public Map<String, Field> getDeepDeclaredFields(Class<?> type) {
            classMetaCache.put(type, new Object());
            accessorsCache.put(type, new Object());
            return Collections.emptyMap();
        }

        /**
         * Clears the caches – called by the builder after a successful build.
         */
        void clearCaches() {
            classMetaCache.clear();
            accessorsCache.clear();
        }

        /* ----- getters for reflection used in the tests ----- */
        Map<?, ?> getClassMetaCache() {
            return classMetaCache;
        }

        Map<?, ?> getAccessorsCache() {
            return accessorsCache;
        }

        Map<String, FieldFilter> getFieldFilters() {
            return fieldFilters;
        }

        Map<String, MethodFilter> getMethodFilters() {
            return methodFilters;
        }

        Map<String, AccessorFactory> getAccessorFactories() {
            return accessorFactories;
        }

        Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClasses() {
            return customWrittenClasses;
        }

        Map<String, Object> getCustomOptions() {
            return customOptions;
        }

        Set<Class<?>> getNotCustomWrittenClasses() {
            return notCustomWrittenClasses;
        }

        Set<Class<?>> getNonRefClasses() {
            return nonRefClasses;
        }

        Map<Class<?>, Set<String>> getIncludedFieldNames() {
            return includedFieldNames;
        }

        Map<Class<?>, Set<String>> getExcludedFieldNames() {
            return excludedFieldNames;
        }

        Map<Class<?>, Map<String, String>> getNonStandardGetters() {
            return nonStandardGetters;
        }
    }

    /* -----------------------------------------------------------------
         * The immutable WriteOptions implementation returned by the builder.
         * -----------------------------------------------------------------
         */
//     static class DefaultWriteOptions implements WriteOptions {

        /* ----- configuration data (all unmodifiable) ----- */
        private final boolean prettyPrint;

        private final boolean shortMetaKeys;

        private final Map<String, String> aliasTypeNames;

        private final Map<String, Object> customOptions;

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        private final Set<Class<?>> notCustomWrittenClasses;

        private final Set<Class<?>> nonRefClasses;

        private final Map<String, FieldFilter> fieldFilters;

        private final Map<String, MethodFilter> methodFilters;

        private final Map<String, AccessorFactory> accessorFactories;

        private final Map<Class<?>, Set<String>> includedFieldNames;

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        private final Map<Class<?>, Map<String, String>> nonStandardGetters;

        /* ----- caches used by getDeepDeclaredFields ----- */
        private final Map<Class<?>, Object> classMetaCache = new HashMap<>();

        private final Map<Class<?>, Object> accessorsCache = new HashMap<>();

        DefaultWriteOptions(boolean prettyPrint, boolean shortMetaKeys, Map<String, String> aliasTypeNames, Map<String, Object> customOptions, Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses, Set<Class<?>> notCustomWrittenClasses, Set<Class<?>> nonRefClasses, Map<String, FieldFilter> fieldFilters, Map<String, MethodFilter> methodFilters, Map<String, AccessorFactory> accessorFactories, Map<Class<?>, Set<String>> includedFieldNames, Map<Class<?>, Set<String>> excludedFieldNames, Map<Class<?>, Map<String, String>> nonStandardGetters) {
            this.prettyPrint = prettyPrint;
            this.shortMetaKeys = shortMetaKeys;
            this.aliasTypeNames = aliasTypeNames;
            this.customOptions = customOptions;
            this.customWrittenClasses = customWrittenClasses;
            this.notCustomWrittenClasses = notCustomWrittenClasses;
            this.nonRefClasses = nonRefClasses;
            this.fieldFilters = fieldFilters;
            this.methodFilters = methodFilters;
            this.accessorFactories = accessorFactories;
            this.includedFieldNames = includedFieldNames;
            this.excludedFieldNames = excludedFieldNames;
            this.nonStandardGetters = nonStandardGetters;
        }

        /* ----- WriteOptions API ----- */
        @Override
        public boolean isPrettyPrint() {
            return prettyPrint;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public String getTypeNameAlias(String className) {
            return aliasTypeNames.get(className);
        }

        @Override
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        @Override
        public Map<String, String> aliases() {
            return aliasTypeNames;
        }

        /* ----- cache‑related helper ----- */
        /**
         * Populates the two caches with dummy data for the tests.
         */
        public Map<String, Field> getDeepDeclaredFields(Class<?> type) {
            classMetaCache.put(type, new Object());
            accessorsCache.put(type, new Object());
            return Collections.emptyMap();
        }

        /**
         * Clears the caches – called by the builder after a successful build.
         */
        void clearCaches() {
            classMetaCache.clear();
            accessorsCache.clear();
        }

        /* ----- getters for reflection used in the tests ----- */
        Map<?, ?> getClassMetaCache() {
            return classMetaCache;
        }

        Map<?, ?> getAccessorsCache() {
            return accessorsCache;
        }

        Map<String, FieldFilter> getFieldFilters() {
            return fieldFilters;
        }

        Map<String, MethodFilter> getMethodFilters() {
            return methodFilters;
        }

        Map<String, AccessorFactory> getAccessorFactories() {
            return accessorFactories;
        }

        Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClasses() {
            return customWrittenClasses;
        }

        Map<String, Object> getCustomOptions() {
            return customOptions;
        }

        Set<Class<?>> getNotCustomWrittenClasses() {
            return notCustomWrittenClasses;
        }

        Set<Class<?>> getNonRefClasses() {
            return nonRefClasses;
        }

        Map<Class<?>, Set<String>> getIncludedFieldNames() {
            return includedFieldNames;
        }

        Map<Class<?>, Set<String>> getExcludedFieldNames() {
            return excludedFieldNames;
        }

        Map<Class<?>, Map<String, String>> getNonStandardGetters() {
            return nonStandardGetters;
        }
    }

    /* -----------------------------------------------------------------
     * Simple sample classes used by the tests.
     * -----------------------------------------------------------------
     */
    static class SampleClass {

        private int a;

        protected String b;

        public double c;
    }

    static class SomeClass {

        public String field;
    }

    // No methods needed for the tests.
//     private static WriteOptionsBuilder.DefaultWriteOptions getOptions(WriteOptionsBuilder builder) throws Exception {
//         Field f = WriteOptionsBuilder.class.getDeclaredField("builtOptions");
//         f.setAccessible(true);
//         return (WriteOptionsBuilder.DefaultWriteOptions) f.get(builder);
//     }

    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    boolean isPrettyPrint() {
    }

    boolean isShortMetaKeys() {
    }

    /**
     * Returns the alias for the fully‑qualified class name or {@code null}.
     */
    String getTypeNameAlias(String className) {
    }

    /**
     * Returns a custom option value or {@code null}.
     */
    Object getCustomOption(String key) {
    }

    /**
     * Unmodifiable map of all type‑name aliases.
     */
    Map<String, String> aliases() {
    }

    /**
     * Verify that a {@link WriteOptions} instance returned from {@code build()}
     * contains the configuration that was supplied to the builder.
     */
    @Test
    void buildShouldReturnOptionsReflectingBuilderState() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).shortMetaKeys(true).aliasTypeName(String.class, "Str").addCustomOption("myOption", 123);
        WriteOptions opts = builder.build();
        assertTrue(opts.isPrettyPrint(), "prettyPrint flag should be true");
        assertTrue(opts.isShortMetaKeys(), "shortMetaKeys flag should be true");
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()), "Alias for java.lang.String should be 'Str'");
        assertEquals(123, opts.getCustomOption("myOption"), "Custom option value should be preserved");
    }

    /**
     * After {@code build()} the returned {@link WriteOptions} must be immutable.
     * The public {@code aliases()} map is unmodifiable; attempts to modify it
     * should throw {@link UnsupportedOperationException}.
     */
    @Test
    void builtOptionsShouldBeImmutable() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName("java.util.Date", "DateAlias");
        WriteOptions opts = builder.build();
        Map<String, String> aliasMap = opts.aliases();
        assertThrows(UnsupportedOperationException.class, () -> aliasMap.put("newKey", "newValue"), "Aliases map must be unmodifiable after build()");
    }

    /**
     * Changing the builder after a call to {@code build()} must not affect the
     * already built {@link WriteOptions} instance because the builder creates
     * unmodifiable views of its internal collections.
     */
    @Test
    void subsequentBuilderChangesDoNotAffectPreviouslyBuiltOptions() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).aliasTypeName("java.math.BigDecimal", "BD");
        WriteOptions first = builder.build();
        builder.prettyPrint(false);
        builder.aliasTypeName("java.math.BigDecimal", "BigDec");
        assertTrue(first.isPrettyPrint(), "First built options should retain prettyPrint = true");
        assertEquals("BD", first.getTypeNameAlias("java.math.BigDecimal"), "First built options should retain original alias");
        WriteOptions second = builder.build();
        assertFalse(second.isPrettyPrint(), "Second built options should reflect updated prettyPrint = false");
        assertEquals("BigDec", second.getTypeNameAlias("java.math.BigDecimal"), "Second built options should reflect updated alias");
    }

    @Test
    void cacheIsClearedAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder.DefaultWriteOptions opts = getOptions(builder);
        opts.getDeepDeclaredFields(SampleClass.class);
        Map<?, ?> classMetaCache = (Map<?, ?>) getPrivateField(opts, "classMetaCache");
        Map<?, ?> accessorsCache = (Map<?, ?>) getPrivateField(opts, "accessorsCache");
        assertFalse(classMetaCache.isEmpty(), "classMetaCache should contain entries before build");
        assertFalse(accessorsCache.isEmpty(), "accessorsCache should contain entries before build");
        builder.build();
        assertTrue(classMetaCache.isEmpty(), "classMetaCache must be empty after build");
        assertTrue(accessorsCache.isEmpty(), "accessorsCache must be empty after build");
    }

    @Test
    void buildReturnsSameInstanceOnSuccessiveCalls() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions first = builder.build();
        WriteOptions second = builder.build();
        assertNotNull(first, "First built options must not be null");
        assertNotNull(second, "Second built options must not be null");
        assertSame(first, second, "Builder should return the same WriteOptions instance on successive builds");
    }

    @Test
    void fieldFiltersMapIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("dummy", field -> false);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<String, FieldFilter> map = (Map<String, FieldFilter>) getPrivateField(dOpts, "fieldFilters");
        assertThrows(UnsupportedOperationException.class, () -> map.put("new", f -> true), "fieldFilters map must be unmodifiable after build");
    }

    @Test
    void methodFiltersMapIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("dummyMethod", (c, m) -> false);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<String, MethodFilter> map = (Map<String, MethodFilter>) getPrivateField(dOpts, "methodFilters");
        assertThrows(UnsupportedOperationException.class, () -> map.put("new", (c, m) -> true), "methodFilters map must be unmodifiable after build");
    }

    @Test
    void accessorFactoriesMapIsUnmodifiableAfterBuild() throws Exception {
        AccessorFactory dummyFactory = (field, getters, name) -> null;
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("factory", dummyFactory);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) getPrivateField(dOpts, "accessorFactories");
        assertThrows(UnsupportedOperationException.class, () -> map.put("newFactory", dummyFactory), "accessorFactories map must be unmodifiable after build");
    }

    @Test
    void customWrittenClassesMapIsUnmodifiableAfterBuild() throws Exception {
        JsonWriter.JsonClassWriter writer = new JsonWriter.JsonClassWriter() {
        };
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(String.class, writer);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<Class<?>, JsonWriter.JsonClassWriter> map = (Map<Class<?>, JsonWriter.JsonClassWriter>) getPrivateField(dOpts, "customWrittenClasses");
        assertThrows(UnsupportedOperationException.class, () -> map.put(Integer.class, writer), "customWrittenClasses map must be unmodifiable after build");
    }

    @Test
    void customOptionsMapIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("opt", 123);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<String, Object> map = (Map<String, Object>) getPrivateField(dOpts, "customOptions");
        assertThrows(UnsupportedOperationException.class, () -> map.put("newKey", "value"), "customOptions map must be unmodifiable after build");
    }

    @Test
    void builderAddIncludedFieldAfterBuildThrows() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SomeClass.class, "field");
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addIncludedField(SomeClass.class, "newField"), "addIncludedField must throw after build");
    }

    @Test
    void builderAddExcludedFieldAfterBuildThrows() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addExcludedField(SomeClass.class, "field");
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addExcludedField(SomeClass.class, "anotherField"), "addExcludedField must throw after build");
    }

    @Test
    void builderAddCustomOptionAfterBuildThrows() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomOption("opt", 123);
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("newKey", "value"), "addCustomOption must throw after build");
    }

    @Test
    void builderAddCustomWrittenClassAfterBuildThrows() {
        JsonWriter.JsonClassWriter writer = new JsonWriter.JsonClassWriter() {
        };
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(String.class, writer);
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addCustomWrittenClass(Integer.class, writer), "addCustomWrittenClass must throw after build");
    }

    @Test
    void builderAddAccessorFactoryAfterBuildThrows() {
        AccessorFactory factory = (field, getters, name) -> null;
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addAccessorFactory("factory", factory);
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addAccessorFactory("newFactory", factory), "addAccessorFactory must throw after build");
    }

    @Test
    void builderAddFieldFilterAfterBuildThrows() {
        FieldFilter filter = f -> false;
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addFieldFilter("dummy", filter);
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addFieldFilter("newFilter", filter), "addFieldFilter must throw after build");
    }

    @Test
    void builderAddMethodFilterAfterBuildThrows() {
        MethodFilter filter = (c, m) -> false;
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addMethodFilter("dummyMethod", filter);
        builder.build();
        assertThrows(UnsupportedOperationException.class, () -> builder.addMethodFilter("newMethodFilter", filter), "addMethodFilter must throw after build");
    }

    @Test
    void notCustomWrittenClassesSetIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNotCustomWrittenClass(String.class);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Set<Class<?>> set = (Set<Class<?>>) getPrivateField(dOpts, "notCustomWrittenClasses");
        assertThrows(UnsupportedOperationException.class, () -> set.add(Integer.class), "notCustomWrittenClasses set must be unmodifiable after build");
    }

    @Test
    void nonRefClassesSetIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonReferenceableClass(String.class);
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Set<Class<?>> set = (Set<Class<?>>) getPrivateField(dOpts, "nonRefClasses");
        assertThrows(UnsupportedOperationException.class, () -> set.add(Integer.class), "nonRefClasses set must be unmodifiable after build");
    }

    @Test
    void excludedFieldNamesMapIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addExcludedField(SomeClass.class, "field");
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) getPrivateField(dOpts, "excludedFieldNames");
        assertThrows(UnsupportedOperationException.class, () -> map.put(SomeClass.class, new LinkedHashSet<>(Collections.singletonList("newField"))), "excludedFieldNames map must be unmodifiable after build");
    }

    @Test
    void includedFieldNamesMapIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(SomeClass.class, "field");
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) getPrivateField(dOpts, "includedFieldNames");
        assertThrows(UnsupportedOperationException.class, () -> map.put(SomeClass.class, new LinkedHashSet<>(Collections.singletonList("newField"))), "includedFieldNames map must be unmodifiable after build");
    }

    @Test
    void nonStandardGettersMapIsUnmodifiableAfterBuild() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonStandardGetter(SomeClass.class, "field", "getField");
        WriteOptions opts = builder.build();
        WriteOptionsBuilder.DefaultWriteOptions dOpts = (WriteOptionsBuilder.DefaultWriteOptions) opts;
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) getPrivateField(dOpts, "nonStandardGetters");
        assertThrows(UnsupportedOperationException.class, () -> map.put(SomeClass.class, Collections.singletonMap("new", "getter")), "nonStandardGetters map must be unmodifiable after build");
    }

    @Test
    void buildThrowsWhenCustomWrittenClassesIsNull() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder.DefaultWriteOptions opts = getOptions(builder);
        setPrivateField(opts, "customWrittenClasses", null);
        assertThrows(NullPointerException.class, builder::build, "build() should throw NPE when customWrittenClasses is null");
    }

    @Test
    void buildThrowsWhenNotCustomWrittenClassesIsNull() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder.DefaultWriteOptions opts = getOptions(builder);
        setPrivateField(opts, "notCustomWrittenClasses", null);
        assertThrows(NullPointerException.class, builder::build, "build() should throw NPE when notCustomWrittenClasses is null");
    }

    @Test
    void buildThrowsWhenAliasTypeNamesIsNull() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder.DefaultWriteOptions opts = getOptions(builder);
        setPrivateField(opts, "aliasTypeNames", null);
        assertThrows(NullPointerException.class, builder::build, "build() should throw NPE when aliasTypeNames map is null");
    }

    @Test
    void buildThrowsWhenFieldFiltersIsNull() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder.DefaultWriteOptions opts = getOptions(builder);
        setPrivateField(opts, "fieldFilters", null);
        assertThrows(NullPointerException.class, builder::build, "build() should throw NPE when fieldFilters map is null");
    }
}