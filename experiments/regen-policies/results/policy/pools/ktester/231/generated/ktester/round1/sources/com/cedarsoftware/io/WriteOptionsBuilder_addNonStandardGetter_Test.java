package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

class WriteOptionsBuilder_addNonStandardGetter_Test {

    /**
     * Simple POJO used for accessor testing.
     */
    static class Sample {

        private int value;

        // Non‑standard getter name – the builder will map the field "value" to this method.
        public int getValueCustom() {
            return value;
        }
    }

    /**
     * Additional classes used for map‑independence tests.
     */
    static class SampleClass {

        private String field;
    }

    static class AnotherClass {

        private String other;
    }

    @Test
    void addNonStandardGetter_usesMethodAccessor() {
        // Build options without any non‑standard getter mapping – accessor should be a field accessor.
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        List<Accessor> defaultAccessors = defaultOpts.getAccessorsForClass(Sample.class);
        Accessor fieldAccessor = defaultAccessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found"));
        assertFalse(fieldAccessor.isMethod(), "Without mapping the accessor should be a field accessor");
        // Build options with the non‑standard getter mapping – accessor should become a method accessor.
        WriteOptions mappedOpts = new WriteOptionsBuilder().addNonStandardGetter(Sample.class, "value", "getValueCustom").build();
        List<Accessor> mappedAccessors = mappedOpts.getAccessorsForClass(Sample.class);
        Accessor methodAccessor = mappedAccessors.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst().orElseThrow(() -> new AssertionError("Accessor for 'value' not found after mapping"));
        assertTrue(methodAccessor.isMethod(), "With mapping the accessor should be a method accessor");
    }

    @Test
    void addNonStandardGetter_nullClass_throwsException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(null, "field", "method"));
    }

    @Test
    void addNonStandardGetter_nullFieldName_throwsException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(Sample.class, null, "method"));
    }

    @Test
    void addNonStandardGetter_nullMethodName_throwsException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.addNonStandardGetter(Sample.class, "field", null));
    }

    /**
     * Helper that extracts the internal nonStandardGetters map from a builder
     * via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getNonStandardGettersFromBuilder(WriteOptionsBuilder builder) throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field mapField = defaultOptions.getClass().getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) mapField.get(defaultOptions);
    }

    /**
     * Helper that extracts the internal nonStandardGetters map from a built
     * WriteOptions instance (which is actually DefaultWriteOptions) via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Map<String, String>> getNonStandardGettersFromOptions(WriteOptions opts) throws Exception {
        Field mapField = opts.getClass().getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        return (Map<Class<?>, Map<String, String>>) mapField.get(opts);
    }

    @Test
    void addNonStandardGetter_basicAddition_storesMapping() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonStandardGetter(SampleClass.class, "myField", "getMyField");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersFromBuilder(builder);
        assertTrue(map.containsKey(SampleClass.class), "Map should contain entry for SampleClass");
        assertEquals("getMyField", map.get(SampleClass.class).get("myField"), "Method name should be stored correctly");
    }

    @Test
    void addNonStandardGetter_multipleFieldsSameClass_accumulatesMappings() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonStandardGetter(SampleClass.class, "firstField", "getFirstField").addNonStandardGetter(SampleClass.class, "secondField", "obtainSecondField");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersFromBuilder(builder);
        Map<String, String> inner = map.get(SampleClass.class);
        assertNotNull(inner, "Inner map must exist");
        assertEquals("getFirstField", inner.get("firstField"));
        assertEquals("obtainSecondField", inner.get("secondField"));
    }

    @Test
    void addNonStandardGetter_overrideExistingField_replacesValue() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonStandardGetter(SampleClass.class, "dupField", "originalGetter").addNonStandardGetter(SampleClass.class, "dupField", "newGetter");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersFromBuilder(builder);
        Map<String, String> inner = map.get(SampleClass.class);
        assertNotNull(inner, "Inner map must exist");
        assertEquals(1, inner.size(), "Only one entry should be present after override");
        assertEquals("newGetter", inner.get("dupField"), "Method name should be replaced by the new one");
    }

    @Test
    void addNonStandardGetter_fluentInterface_returnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addNonStandardGetter(SampleClass.class, "fluentField", "getFluentField");
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
    }

    @Test
    void addNonStandardGetter_emptyStrings_allowed() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonStandardGetter(SampleClass.class, "", "");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersFromBuilder(builder);
        Map<String, String> inner = map.get(SampleClass.class);
        assertNotNull(inner, "Inner map must exist");
        assertTrue(inner.containsKey(""), "Empty string key should be present");
        assertEquals("", inner.get(""), "Empty string value should be stored");
    }

    @Test
    void addNonStandardGetter_separateClasses_maintainIndependentMaps() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonStandardGetter(SampleClass.class, "fieldA", "getA").addNonStandardGetter(AnotherClass.class, "fieldB", "retrieveB");
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersFromBuilder(builder);
        assertTrue(map.containsKey(SampleClass.class), "Map should contain SampleClass entry");
        assertTrue(map.containsKey(AnotherClass.class), "Map should contain AnotherClass entry");
        assertEquals("getA", map.get(SampleClass.class).get("fieldA"));
        assertEquals("retrieveB", map.get(AnotherClass.class).get("fieldB"));
        // Ensure the two inner maps are distinct objects
        assertNotSame(map.get(SampleClass.class), map.get(AnotherClass.class), "Inner maps for different classes must be independent");
    }

    @Test
    void addNonStandardGetter_effectOnBuiltOptions_isReflected() throws Exception {
        // Build with a mapping, then inspect the resulting WriteOptions instance.
        WriteOptions opts = new WriteOptionsBuilder().addNonStandardGetter(SampleClass.class, "builtField", "getBuilt").build();
        Map<Class<?>, Map<String, String>> map = getNonStandardGettersFromOptions(opts);
        assertTrue(map.containsKey(SampleClass.class));
        assertEquals("getBuilt", map.get(SampleClass.class).get("builtField"));
    }
}
