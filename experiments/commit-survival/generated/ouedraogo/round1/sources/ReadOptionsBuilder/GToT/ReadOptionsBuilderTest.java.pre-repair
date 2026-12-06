package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.converter.Convert;
import com.cedarsoftware.io.converter.ConverterOptions;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;

import org.junit.Before;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /** Simple class used throughout the tests */
    public static class DummyClass {}

    /** Dummy JsonClassReader implementation */
    public static class DummyReader implements JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return null;
        }
    }

    /** Dummy ClassFactory implementation */
    public static class DummyFactory implements ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return null;
        }
    }

    /** Dummy Convert implementation (identity conversion) */
    public static class IdentityConvert implements Convert<Object> {
        @Override
        public Object convert(Object src) {
            return src;
        }
    }

    @Before
    public void cleanStaticState() {
        // Ensure static maps are in a clean state for each test where possible.
        // The library does not expose a clear method, so we use unique aliases / classes to avoid collisions.
    }

    /* ----------------------------------------------------------------------
     *  Basic builder and default options
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDefaultReadOptions() {
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(def);
        // default return type should be JAVA_OBJECTS
        assertTrue(def.isReturningJavaObjects());
        // default floating point handling should be DOUBLE
        assertTrue(def.isFloatingPointDouble());
        // default integer handling should be LONG
        assertTrue(def.isIntegerTypeLong());
    }

    @Test
    public void testBuilderDefaultValues() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions ro = builder.build();

        assertTrue(ro.isReturningJavaObjects());
        assertTrue(ro.isFloatingPointDouble());
        assertTrue(ro.isIntegerTypeLong());
        assertFalse(ro.isAllowNanAndInfinity());
        assertTrue(ro.isCloseStream());
        assertEquals(1000, ro.getMaxDepth());
        assertEquals(1000, ro.getLruSize());
    }

    /* ----------------------------------------------------------------------
     *  Alias handling (permanent & instance scoped)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddPermanentAliasAndBuilderCopiesIt() {
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, "PermAlias");
        ReadOptions ro = new ReadOptionsBuilder().build();
        assertEquals("PermAlias", ro.getTypeNameAlias(DummyClass.getName()));
    }

    @Test
    public void testBuilderInstanceAliasOverridesPermanent() {
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, "PermAlias");
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(DummyClass.class, "InstAlias");
        ReadOptions ro = builder.build();
        assertEquals("InstAlias", ro.getTypeNameAlias(DummyClass.getName()));
    }

    @Test
    public void testRemoveAliasTypeNameMatching() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(DummyClass.class, "TmpAlias")
                .removeAliasTypeNameMatching("com.cedarsoftware.io.ReadOptionsBuilderTest$Dummy*");
        ReadOptions ro = builder.build();
        assertEquals(DummyClass.getName(), ro.getTypeNameAlias(DummyClass.getName()));
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, "PermAlias");
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*Perm*");
        ReadOptions ro = new ReadOptionsBuilder().build();
        // Alias should have been removed, fallback to class name
        assertEquals(DummyClass.getName(), ro.getTypeNameAlias(DummyClass.getName()));
    }

    /* ----------------------------------------------------------------------
     *  Coercion handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddPermanentCoercedType() {
        ReadOptionsBuilder.addPermanentCoercedType(DummyClass.class, String.class);
        ReadOptions ro = new ReadOptionsBuilder().build();
        assertTrue(ro.isClassCoerced(DummyClass.getName()));
        assertEquals(String.class, ro.getCoercedClass(DummyClass.class));
    }

    @Test
    public void testInstanceCoerceClassMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass(DummyClass.getName(), String.class);
        ReadOptions ro = builder.build();
        assertTrue(ro.isClassCoerced(DummyClass.getName()));
        assertEquals(String.class, ro.getCoercedClass(DummyClass.class));
    }

    /* ----------------------------------------------------------------------
     *  Non‑referenceable handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddPermanentNonReferenceableClass() {
        ReadOptionsBuilder.addPermanentNonReferenceableClass(DummyClass.class);
        ReadOptions ro = new ReadOptionsBuilder().build();
        assertTrue(ro.isNonReferenceableClass(DummyClass.class));
    }

    @Test
    public void testAddInstanceNonReferenceableClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(DummyClass.class);
        ReadOptions ro = builder.build();
        assertTrue(ro.isNonReferenceableClass(DummyClass.class));
    }

    /* ----------------------------------------------------------------------
     *  Not‑imported fields & non‑standard setters
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddPermanentNotImportedField() {
        ReadOptionsBuilder.addPermanentNotImportedField(DummyClass.class, "hidden");
        ReadOptions ro = new ReadOptionsBuilder().build();
        // The field list is not directly exposed, but we can verify that the field is ignored
        // by attempting to retrieve declared fields – hidden field does not exist in DummyClass,
        // so we simply ensure no exception is thrown.
        assertNotNull(ro.getDeepDeclaredFields(DummyClass.class));
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyClass.class, "value", "setValue");
        ReadOptions ro = new ReadOptionsBuilder().build();
        // Verify that the non‑standard setter map contains the entry via reflection
        try {
            java.lang.reflect.Field mapField = ro.getClass().getDeclaredField("nonStandardSetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) mapField.get(ro);
            assertTrue(map.containsKey(DummyClass.class));
            assertEquals("setValue", map.get(DummyClass.class).get("value"));
        } catch (Exception e) {
            fail("Reflection on nonStandardSetters failed: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     *  Custom readers / factories / not‑custom lists
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomReaderClass() {
        DummyReader reader = new DummyReader();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(DummyClass.class, reader);
        ReadOptions ro = builder.build();
        assertTrue(ro.isCustomReaderClass(DummyClass.class));
        assertEquals(reader, ro.getCustomReader(DummyClass.class));
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        Map<Class<?>, JsonClassReader> map = new HashMap<>();
        map.put(DummyClass.class, new DummyReader());
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceCustomReaderClasses(map);
        ReadOptions ro = builder.build();
        assertTrue(ro.isCustomReaderClass(DummyClass.class));
        assertEquals(1, ro.getCustomReader(DummyClass.class) != null ? 1 : 0);
    }

    @Test
    public void testAddClassFactory() {
        DummyFactory factory = new DummyFactory();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addClassFactory(DummyClass.class, factory);
        ReadOptions ro = builder.build();
        assertEquals(factory, ro.getClassFactory(DummyClass.class));
    }

    @Test
    public void testReplaceClassFactories() {
        Map<Class<?>, ClassFactory> factories = new HashMap<>();
        factories.put(DummyClass.class, new DummyFactory());
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceClassFactories(factories);
        ReadOptions ro = builder.build();
        assertEquals(factories.get(DummyClass.class), ro.getClassFactory(DummyClass.class));
    }

    @Test
    public void testAddNotCustomReaderClassAndReplace() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(DummyClass.class);
        ReadOptions ro = builder.build();
        assertTrue(ro.isNotCustomReaderClass(DummyClass.class));

        List<Class<?>> list = Collections.singletonList(String.class);
        builder.replaceNotCustomReaderClasses(list);
        ro = builder.build();
        assertFalse(ro.isNotCustomReaderClass(DummyClass.class));
        assertTrue(ro.isNotCustomReaderClass(String.class));
    }

    /* ----------------------------------------------------------------------
     *  Injector factories & field filters (fluent API)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddInjectorFactory() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(factory);
        // The builder should return itself (fluent)
        assertSame(builder, builder.addInjectorFactory(factory));
        // After build, the injector list should contain the factory (checked via reflection)
        ReadOptions ro = builder.build();
        try {
            java.lang.reflect.Field listField = ro.getClass().getDeclaredField("injectorFactories");
            listField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<InjectorFactory> list = (List<InjectorFactory>) listField.get(ro);
            assertTrue(list.contains(factory));
        } catch (Exception e) {
            fail("Unable to verify injector factories via reflection: " + e);
        }
    }

    @Test
    public void testAddFieldFilter() {
        FieldFilter filter = new StaticFieldFilter();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addFieldFilter(filter);
        ReadOptions ro = builder.build();
        try {
            java.lang.reflect.Field listField = ro.getClass().getDeclaredField("fieldFilters");
            listField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FieldFilter> list = (List<FieldFilter>) listField.get(ro);
            assertTrue(list.contains(filter));
        } catch (Exception e) {
            fail("Reflection on fieldFilters failed: " + e);
        }
    }

    @Test
    public void testAddStandardFiltersArePresentByDefault() {
        ReadOptions ro = new ReadOptionsBuilder().build();
        // The default builder adds StaticFieldFilter and EnumFieldFilter
        try {
            java.lang.reflect.Field listField = ro.getClass().getDeclaredField("fieldFilters");
            listField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FieldFilter> list = (List<FieldFilter>) listField.get(ro);
            boolean hasStatic = list.stream().anyMatch(f -> f instanceof StaticFieldFilter);
            boolean hasEnum = list.stream().anyMatch(f -> f instanceof EnumFieldFilter);
            assertTrue(hasStatic);
            assertTrue(hasEnum);
        } catch (Exception e) {
            fail("Reflection on default fieldFilters failed: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     *  Return type selectors
     * ---------------------------------------------------------------------- */

    @Test
    public void testReturnAsNativeJsonObjects() {
        ReadOptions ro = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects()
                .build();
        assertTrue(ro.isReturningJsonObjects());
        assertFalse(ro.isReturningJavaObjects());
    }

    @Test
    public void testReturnAsJavaObjects() {
        ReadOptions ro = new ReadOptionsBuilder()
                .returnAsJavaObjects()
                .build();
        assertTrue(ro.isReturningJavaObjects());
        assertFalse(ro.isReturningJsonObjects());
    }

    /* ----------------------------------------------------------------------
     *  Floating‑point and integer handling selectors
     * ---------------------------------------------------------------------- */

    @Test
    public void testFloatPointBigDecimal() {
        ReadOptions ro = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();
        assertTrue(ro.isFloatingPointBigDecimal());
        assertFalse(ro.isFloatingPointDouble());
        assertFalse(ro.isFloatingPointBoth());
    }

    @Test
    public void testFloatPointBoth() {
        ReadOptions ro = new ReadOptionsBuilder()
                .floatPointBoth()
                .build();
        assertTrue(ro.isFloatingPointBoth());
        assertFalse(ro.isFloatingPointDouble());
        assertFalse(ro.isFloatingPointBigDecimal());
    }

    @Test
    public void testIntegerTypeBigInteger() {
        ReadOptions ro = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();
        assertTrue(ro.isIntegerTypeBigInteger());
        assertFalse(ro.isIntegerTypeLong());
        assertFalse(ro.isIntegerTypeBoth());
    }

    @Test
    public void testIntegerTypeBoth() {
        ReadOptions ro = new ReadOptionsBuilder()
                .integerTypeBoth()
                .build();
        assertTrue(ro.isIntegerTypeBoth());
        assertFalse(ro.isIntegerTypeLong());
        assertFalse(ro.isIntegerTypeBigInteger());
    }

    /* ----------------------------------------------------------------------
     *  Miscellaneous simple setters
     * ---------------------------------------------------------------------- */

    @Test
    public void testClassLoaderSetterAndNullCheck() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ReadOptions ro = new ReadOptionsBuilder()
                .classLoader(cl)
                .build();
        assertEquals(cl, ro.getClassLoader());

        try {
            new ReadOptionsBuilder().classLoader(null);
            fail("Expected JsonIoException for null classloader");
        } catch (JsonIoException e) {
            // expected
        }
    }

    @Test
    public void testFailOnUnknownType() {
        ReadOptions ro = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .build();
        assertFalse(ro.isFailOnUnknownType());
    }

    @Test
    public void testUnknownTypeClass() {
        ReadOptions ro = new ReadOptionsBuilder()
                .unknownTypeClass(String.class)
                .build();
        assertEquals(String.class, ro.getUnknownTypeClass());
    }

    @Test
    public void testCloseStreamSetter() {
        ReadOptions ro = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse(ro.isCloseStream());
    }

    @Test
    public void testMaxDepthSetter() {
        ReadOptions ro = new ReadOptionsBuilder()
                .maxDepth(42)
                .build();
        assertEquals(42, ro.getMaxDepth());
    }

    @Test
    public void testLruSizeSetter() {
        ReadOptions ro = new ReadOptionsBuilder()
                .lruSize(256)
                .build();
        assertEquals(256, ro.getLruSize());
    }

    @Test
    public void testAllowNanAndInfinitySetter() {
        ReadOptions ro = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue(ro.isAllowNanAndInfinity());
    }

    /* ----------------------------------------------------------------------
     *  Converter options (locale, charset, zoneId, true/false chars)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConverterOptionSetters() {
        Locale locale = Locale.GERMAN;
        Charset charset = StandardCharsets.ISO_8859_1;
        ZoneId zoneId = ZoneId.of("UTC");
        Character trueChar = 'Y';
        Character falseChar = 'N';

        ReadOptions ro = new ReadOptionsBuilder()
                .setLocale(locale)
                .setCharset(charset)
                .setZoneId(zoneId)
                .setTrueCharacter(trueChar)
                .setFalseCharacter(falseChar)
                .build();

        ConverterOptions co = ro.getConverterOptions();
        assertEquals(locale, co.getLocale());
        assertEquals(charset, co.getCharset());
        assertEquals(zoneId, co.getZoneId());
        assertEquals(trueChar, co.trueChar());
        assertEquals(falseChar, co.falseChar());
    }

    /* ----------------------------------------------------------------------
     *  Custom options handling (addCustomOption)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomOptionAddsAndRemoves() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);
        ReadOptions ro = builder.build();
        assertEquals("value1", ro.getCustomOption("key1"));
        assertEquals(123, ro.getCustomOption("key2"));

        // Setting a value to null should remove the key
        builder.addCustomOption("key1", null);
        ro = builder.build();
        assertNull(ro.getCustomOption("key1"));
        assertEquals(123, ro.getCustomOption("key2"));
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    /* ----------------------------------------------------------------------
     *  Converter overrides handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddConverterOverride() {
        IdentityConvert conv = new IdentityConvert();
        ReadOptions ro = new ReadOptionsBuilder()
                .addConverterOverride(Integer.class, String.class, conv)
                .build();

        ConverterOptions co = ro.getConverterOptions();
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> map = co.getConverterOverrides();
        assertEquals(1, map.size());
        Map.Entry<Class<?>, Class<?>> key = map.keySet().iterator().next();
        assertEquals(Integer.class, key.getKey());
        assertEquals(String.class, key.getValue());
        assertEquals(conv, map.get(key));
    }

    /* ----------------------------------------------------------------------
     *  Alias map bulk operations
     * ---------------------------------------------------------------------- */

    @Test
    public void testAliasTypeNamesBulkAdd() {
        Map<String, String> bulk = new HashMap<>();
        bulk.put(DummyClass.class.getName(), "BulkAlias");
        ReadOptions ro = new ReadOptionsBuilder()
                .aliasTypeNames(bulk)
                .build();
        assertEquals("BulkAlias", ro.getTypeNameAlias(DummyClass.getName()));
    }

    /* ----------------------------------------------------------------------
     *  Alias removal with wildcard (instance scoped)
     * ---------------------------------------------------------------------- */

    @Test
    public void testRemoveAliasTypeNameMatchingWildcard() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(DummyClass.class, "WildcardAlias")
                .removeAliasTypeNameMatching("com.cedarsoftware.io.ReadOptionsBuilderTest$Dummy*");
        ReadOptions ro = builder.build();
        assertEquals(DummyClass.getName(), ro.getTypeNameAlias(DummyClass.getName()));
    }

    /* ----------------------------------------------------------------------
     *  Builder copy constructor behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testCopyConstructorCopiesAllSettings() {
        ReadOptionsBuilder original = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .allowNanAndInfinity(true)
                .maxDepth(123)
                .lruSize(321)
                .failOnUnknownType(false)
                .unknownTypeClass(String.class)
                .closeStream(false)
                .addCustomOption("opt", "val");

        ReadOptions copy = original.build();
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(copy);
        ReadOptions ro = copyBuilder.build();

        assertTrue(ro.isFloatingPointBigDecimal());
        assertTrue(ro.isIntegerTypeBigInteger());
        assertTrue(ro.isAllowNanAndInfinity());
        assertEquals(123, ro.getMaxDepth());
        assertEquals(321, ro.getLruSize());
        assertFalse(ro.isFailOnUnknownType());
        assertEquals(String.class, ro.getUnknownTypeClass());
        assertFalse(ro.isCloseStream());
        assertEquals("val", ro.getCustomOption("opt"));
    }

    @Test
    public void testCopyConstructorWithNullUsesDefault() {
        ReadOptions ro = new ReadOptionsBuilder((ReadOptions) null).build();
        // Should be equivalent to a fresh builder
        assertTrue(ro.isFloatingPointDouble());
        assertTrue(ro.isIntegerTypeLong());
    }
}
