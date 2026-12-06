package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.FieldFilter;
import com.cedarsoftware.io.StaticFieldFilter;
import com.cedarsoftware.io.InjectorFactory;
import com.cedarsoftware.io.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Helper to assert that a collection is unmodifiable
        // Map
        Field aliasMapField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(options);
        try {
            aliasMap.put("test", Object.class);
            fail("aliasTypeNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // ClassValueMap (treated as Map)
        Field coercedTypesField = ReadOptions.class.getDeclaredField("coercedTypes");
        coercedTypesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedTypes = (Map<Class<?>, Class<?>>) coercedTypesField.get(options);
        try {
            coercedTypes.put(String.class, Integer.class);
            fail("coercedTypes map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // Set – notCustomReadClasses
        Field notCustomReadClassesField = ReadOptions.class.getDeclaredField("notCustomReadClasses");
        notCustomReadClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomReadClasses = (Set<Class<?>>) notCustomReadClassesField.get(options);
        try {
            notCustomReadClasses.add(Object.class);
            fail("notCustomReadClasses set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // Map – customReaderClasses
        Field customReaderClassesField = ReadOptions.class.getDeclaredField("customReaderClasses");
        customReaderClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaderClasses =
                (Map<Class<?>, JsonReader.JsonClassReader>) customReaderClassesField.get(options);
        try {
            customReaderClasses.put(Object.class, null);
            fail("customReaderClasses map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // Map – classFactoryMap
        Field classFactoryMapField = ReadOptions.class.getDeclaredField("classFactoryMap");
        classFactoryMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) classFactoryMapField.get(options);
        try {
            classFactoryMap.put(Object.class, null);
            fail("classFactoryMap should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // Set – nonRefClasses
        Field nonRefClassesField = ReadOptions.class.getDeclaredField("nonRefClasses");
        nonRefClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefClassesField.get(options);
        try {
            nonRefClasses.add(Object.class);
            fail("nonRefClasses set should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // ConverterOptions – nested object
        Field converterOptionsField = ReadOptions.class.getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);
        Class<?> convOptClass = converterOptions.getClass();

        // converterOverrides map
        Field converterOverridesField = convOptClass.getDeclaredField("converterOverrides");
        converterOverridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> converterOverrides = (Map<String, Object>) converterOverridesField.get(converterOptions);
        try {
            converterOverrides.put("key", "value");
            fail("converterOverrides map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // customOptions map inside converterOptions
        Field customOptionsField = convOptClass.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptions = (Map<String, Object>) customOptionsField.get(converterOptions);
        try {
            customOptions.put("k", "v");
            fail("converterOptions.customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // excludedFieldNames map
        Field excludedFieldNamesField = ReadOptions.class.getDeclaredField("excludedFieldNames");
        excludedFieldNamesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedFieldNames = (Map<Class<?>, Set<String>>) excludedFieldNamesField.get(options);
        try {
            excludedFieldNames.put(Object.class, Set.of("field"));
            fail("excludedFieldNames map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // fieldsNotImported map
        Field fieldsNotImportedField = ReadOptions.class.getDeclaredField("fieldsNotImported");
        fieldsNotImportedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> fieldsNotImported = (Map<Class<?>, Set<String>>) fieldsNotImportedField.get(options);
        try {
            fieldsNotImported.put(Object.class, Set.of("field"));
            fail("fieldsNotImported map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // fieldFilters list
        Field fieldFiltersField = ReadOptions.class.getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) fieldFiltersField.get(options);
        try {
            fieldFilters.add(new StaticFieldFilter());
            fail("fieldFilters list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // injectorFactories list
        Field injectorFactoriesField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> injectorFactories = (List<InjectorFactory>) injectorFactoriesField.get(options);
        try {
            injectorFactories.add(new MethodInjectorFactory());
            fail("injectorFactories list should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        // customOptions map (top level)
        Field customOptionsTopField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsTopField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> customOptionsTop = (Map<String, Object>) customOptionsTopField.get(options);
        try {
            customOptionsTop.put("k", "v");
            fail("customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
