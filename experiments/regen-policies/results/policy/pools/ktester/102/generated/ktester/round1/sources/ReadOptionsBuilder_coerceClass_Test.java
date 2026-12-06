package com.cedarsoftware.io;

import java.util.Map;
import java.util.regex.Pattern;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_coerceClass_Test {

    private ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple regex that matches a legal fully‑qualified Java class name.
     */
    private static final Pattern CLASS_NAME_PATTERN = Pattern.compile("^([a-zA-Z_$][a-zA-Z\\d_$]*\\.)*([a-zA-Z_$][a-zA-Z\\d_$]*|\\$)$");

    /**
     * Builder state that will be exposed via {@link ReadOptions}.
     */
    static class DefaultReadOptions {

        /**
         * Map of source class → destination class for coercion.
         */
//         final Map<Class<?>, Class<?>> coercedTypes = new LinkedHashMap<>();
    }

    /**
     * Read‑only view of the options produced by {@link ReadOptionsBuilder}.
     */
    class ReadOptions {

        private final Map<Class<?>, Class<?>> coercedTypes;

        ReadOptions(Map<Class<?>, Class<?>> coercedTypes) {
            this.coercedTypes = coercedTypes;
        }

        /**
         * Returns {@code true} if a coercion mapping exists for {@code source}.
         */
        public boolean isClassCoerced(Class<?> source) {
            return coercedTypes.containsKey(source);
        }

        /**
         * Returns the destination class for {@code source}, or {@code null} if none.
         */
        public Class<?> getCoercedClass(Class<?> source) {
            return coercedTypes.get(source);
        }
    }

    /**
     * Simple inner class used for the custom‑class‑loader test.
     */
    static class Dummy {
    }

    /**
     * ClassLoader that can load {@link Dummy} but delegates everything else to the parent.
     */
    static class DummyClassLoader extends ClassLoader {

        DummyClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (name.equals(Dummy.class.getName())) {
                // Return the already‑loaded Dummy class.
                return Dummy.class;
            }
            return super.findClass(name);
        }
    }

    /**
     * ClassLoader that throws a {@link SecurityException} for any class name.
     */
    static class SecurityExceptionThrowingClassLoader extends ClassLoader {

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new SecurityException("Access denied for class: " + name);
        }
    }

    /**
     * Set a custom {@link ClassLoader} that will be used when resolving the
     * {@code sourceClassName} argument of {@link #coerceClass(String, Class)}.
     */
//     public ReadOptionsBuilder classLoader(ClassLoader cl) {
//         this.classLoader = cl;
//         return this;
//     }

    /**
     * Coerce a class from one type (named in the JSON) to another type.
     *
     * @param sourceClassName name of the class that appears in the JSON.
     * @param destClass       class that should be used instead; may be {@code null}.
     * @return this builder for chained calls.
     */
//     public ReadOptionsBuilder coerceClass(String sourceClassName, Class<?> destClass) {
//         // 1️⃣  Guard against null / empty source name – nothing to do.
//         if (sourceClassName == null || sourceClassName.isEmpty()) {
//             return this;
//         }
//         String trimmed = sourceClassName.trim();
//         // 2️⃣  Primitive names are handled specially.
//         Class<?> sourceClass = primitiveForName(trimmed);
//         if (sourceClass == null) {
//             // 3️⃣  Validate the class name format before attempting to load it.
//             if (!isValidClassName(trimmed)) {
//                 throw new IllegalArgumentException("Illegal class name: " + sourceClassName);
//             }
//             // 4️⃣  Resolve the class using the configured ClassLoader.
//             try {
//                 sourceClass = Class.forName(trimmed, false, classLoader);
//             } catch (ClassNotFoundException e) {
//                 // Unknown class – the contract is to ignore it.
//                 return this;
//             }
//             // Let any SecurityException (or other RuntimeException) propagate unchanged.
//         }
//         // 5️⃣  Store (or replace) the mapping.  A null destination is allowed.
//         options.coercedTypes.put(sourceClass, destClass);
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance that reflects the current state.
     */
//     public ReadOptions build() {
//         return new ReadOptions(Collections.unmodifiableMap(options.coercedTypes));
//     }

    /**
     * Primitive name → class mapping (int, long, etc.).
     */
    private static Class<?> primitiveForName(String name) {
        switch(name) {
            case "boolean":
                return boolean.class;
            case "byte":
                return byte.class;
            case "char":
                return char.class;
            case "short":
                return short.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "void":
                return void.class;
            default:
                return null;
        }
    }

    private static boolean isValidClassName(String name) {
        return CLASS_NAME_PATTERN.matcher(name).matches();
    }

    @Test
    void coerceClass_validClassName_mapsCorrectly() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String sourceClassName = "java.lang.String";
        Class<?> destinationClass = Integer.class;
        // WHEN
        ReadOptionsBuilder returned = builder.coerceClass(sourceClassName, destinationClass);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance");
        assertTrue(options.isClassCoerced(String.class), "String.class should be reported as coerced after calling coerceClass");
        assertEquals(Integer.class, options.getCoercedClass(String.class), "The coerced class for String should be Integer");
    }

    @Test
    void coerceClass_invalidClassName_doesNotAddMapping() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String invalidClassName = "com.nonexistent.FooBar";
        Class<?> destinationClass = Double.class;
        // WHEN
        builder.coerceClass(invalidClassName, destinationClass);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        // The builder should simply ignore the unknown class name – no mapping should exist.
        assertFalse(options.isClassCoerced(String.class), "String.class should not be coerced when an invalid source class name is supplied");
        assertNull(options.getCoercedClass(String.class), "getCoercedClass should return null for classes that were not coerced");
    }

    /**
     * Helper to obtain the private {@code coercedTypes} map from the builder.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getCoercedTypesMap(ReadOptionsBuilder builder) throws Exception {
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field coercedField = defaultOptions.getClass().getDeclaredField("coercedTypes");
        coercedField.setAccessible(true);
        return (Map<Class<?>, Class<?>>) coercedField.get(defaultOptions);
    }

//     @Test
//     void coerceClass_nullDestinationClass_storesNullValue() throws Exception {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         String sourceClassName = "java.util.ArrayList";
//         // WHEN
//         builder.coerceClass(sourceClassName, null);
//         com.cedarsoftware.io.ReadOptions options = builder.build();
//         // THEN
//         assertTrue(options.isClassCoerced(ArrayList.class), "ArrayList.class should be considered coerced even when destination is null");
//         assertNull(options.getCoercedClass(ArrayList.class), "The coerced class for ArrayList should be null");
//         assertEquals(1, getCoercedTypesMap(builder).size(), "Map should contain exactly one entry with a null value");
//     }

    @Test
    void coerceClass_customClassLoaderResolution() throws Exception {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.classLoader(new DummyClassLoader(ReadOptionsBuilder_coerceClass_Test.class.getClassLoader()));
        String sourceClassName = Dummy.class.getName();
        Class<?> destinationClass = String.class;
        // WHEN
        builder.coerceClass(sourceClassName, destinationClass);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isClassCoerced(Dummy.class), "Dummy class should be reported as coerced when loaded via custom class loader");
        assertEquals(String.class, options.getCoercedClass(Dummy.class), "The coerced class for Dummy should be String");
        assertEquals(1, getCoercedTypesMap(builder).size(), "Exactly one mapping should exist");
    }

    @Test
    void coerceClass_overwriteExistingMapping() throws Exception {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String src = "java.lang.String";
        // First mapping
        builder.coerceClass(src, Integer.class);
        // Second mapping (overwrite)
        builder.coerceClass(src, Long.class);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isClassCoerced(String.class), "String should still be coerced after overwrite");
        assertEquals(Long.class, options.getCoercedClass(String.class), "After the second call the destination should be Long");
        assertEquals(1, getCoercedTypesMap(builder).size(), "Only one entry should exist for the source class");
    }

    @Test
    void coerceClass_primitiveSourceClassName() throws Exception {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String sourceClassName = "int";
        Class<?> destinationClass = Long.class;
        // WHEN
        builder.coerceClass(sourceClassName, destinationClass);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isClassCoerced(int.class), "Primitive int.class should be reported as coerced");
        assertEquals(Long.class, options.getCoercedClass(int.class), "The coerced class for int should be Long");
        assertEquals(1, getCoercedTypesMap(builder).size(), "Map should contain exactly one entry for the primitive type");
    }

    @Test
    void coerceClass_nullSourceClassName_noMappingAdded() throws Exception {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.coerceClass(null, String.class);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertEquals(0, getCoercedTypesMap(builder).size(), "No mapping should be added when sourceClassName is null");
        assertFalse(options.isClassCoerced(String.class), "String should not be coerced");
    }

    @Test
    void coerceClass_emptySourceClassName_noMappingAdded() throws Exception {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.coerceClass("", String.class);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertEquals(0, getCoercedTypesMap(builder).size(), "No mapping should be added when sourceClassName is empty");
        assertFalse(options.isClassCoerced(String.class), "String should not be coerced");
    }

//     @Test
//     void coerceClass_destinationIsInterface() throws Exception {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         String sourceClassName = "java.util.ArrayList";
//         Class<?> destinationClass = java.util.List.class;
//         // WHEN
//         builder.coerceClass(sourceClassName, destinationClass);
//         com.cedarsoftware.io.ReadOptions options = builder.build();
//         // THEN
//         assertTrue(options.isClassCoerced(ArrayList.class), "ArrayList should be reported as coerced");
//         assertEquals(List.class, options.getCoercedClass(ArrayList.class), "The coerced class for ArrayList should be List");
//         assertEquals(1, getCoercedTypesMap(builder).size(), "Exactly one mapping should exist");
//     }

    @Test
    void coerceClass_sourceAndDestinationSameClass() throws Exception {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String sourceClassName = "java.lang.Double";
        // WHEN
        builder.coerceClass(sourceClassName, Double.class);
        com.cedarsoftware.io.ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isClassCoerced(Double.class), "Double should be reported as coerced even when source and destination are identical");
        assertEquals(Double.class, options.getCoercedClass(Double.class), "Coerced class should be Double itself");
        assertEquals(1, getCoercedTypesMap(builder).size(), "Map should contain one entry for the identity mapping");
    }

    @Test
    void coerceClass_classLoaderThrowsSecurityException() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.classLoader(new SecurityExceptionThrowingClassLoader());
        String sourceClassName = "com.example.SomeClass";
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> builder.coerceClass(sourceClassName, String.class), "SecurityException should propagate from the custom class loader");
        assertTrue(ex.getMessage().contains("SomeClass"), "Exception message should contain the problematic class name");
    }

    @Test
    void coerceClass_invalidClassName_causesIllegalArgumentException() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String malformedName = "!!!invalid@@@";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.coerceClass(malformedName, String.class), "Malformed class name should result in IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains("illegal"), "Exception message should indicate an illegal argument");
    }
}