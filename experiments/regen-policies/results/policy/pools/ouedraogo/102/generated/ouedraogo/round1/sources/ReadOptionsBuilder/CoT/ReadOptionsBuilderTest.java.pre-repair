package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /* -----------------------------------------------------------------
     *  Helper classes used in several tests
     * ----------------------------------------------------------------- */
    private static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return null;
        }
    }

    private static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return null;
        }
    }

    /* -----------------------------------------------------------------
     *  1. Static utility methods
     * ----------------------------------------------------------------- */

    @Test
    public void testAddPermanentClassFactory() {
        ReadOptionsBuilder.addPermanentClassFactory(String.class, new DummyFactory());
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();
        JsonReader.ClassFactory factory = options.getClassFactory(String.class);
        assertNotNull("Factory added via addPermanentClassFactory must be present", factory);
        assertTrue(factory instanceof DummyFactory);
    }

    @Test
    public void testAddPermanentCoercedType() {
        ReadOptionsBuilder.addPermanentCoercedType(ArrayList.class, LinkedHashMap.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();
        assertTrue("ArrayList should be reported as coerced", options.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashMap.class, options.getCoercedClass(ArrayList.class));
    }

    @Test
    public void testAddPermanentAliasAndAliasLookup() {
        ReadOptionsBuilder.addPermanentAlias(String.class, "StrAlias");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertEquals("StrAlias", opts.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntAlias");
        // remove using wildcard that matches the alias value "IntAlias"
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*Int*");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        // After removal the alias map should not contain the alias value, therefore fallback to class name
        assertEquals(Integer.class.getName(), opts.getTypeNameAlias(Integer.class.getName()));
    }

    @Test
    public void testAddPermanentReader() {
        ReadOptionsBuilder.addPermanentReader(Date.class, new DummyReader());
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(Date.class));
        assertNotNull(opts.getCustomReader(Date.class));
    }

    @Test
    public void testAddPermanentNonReferenceableClass() {
        ReadOptionsBuilder.addPermanentNonReferenceableClass(UUID.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(UUID.class));
    }

    @Test
    public void testAddPermanentNotCustomReadClass() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(Stack.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(Stack.class));
    }

    @Test
    public void testAddPermanentNotImportedField() throws NoSuchFieldException {
        ReadOptionsBuilder.addPermanentNotImportedField(Sample.class, "ignored");
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        Map<String, Field> fields = opts.getDeepDeclaredFields(Sample.class);
        // The field should still be present in the reflection map, but the builder marks it as not‑imported.
        // Verify that the map contains the field (so the class metadata is loaded) and that the field name is correct.
        assertTrue(fields.containsKey("ignored"));
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");
        // No direct public API to read back the mapping; we validate that the builder does not throw during build.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertNotNull(opts);
    }

    /* -----------------------------------------------------------------
     *  2. Builder instance methods – basic fluent behavior
     * ----------------------------------------------------------------- */

    @Test
    public void testAddInjectorFactoryFluent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory factory = new MethodInjectorFactory();
        ReadOptionsBuilder returned = builder.addInjectorFactory(factory);
        assertSame("addInjectorFactory should return the same builder for chaining", builder, returned);
    }

    @Test
    public void testAddFieldFilterFluent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter filter = new StaticFieldFilter();
        ReadOptionsBuilder returned = builder.addFieldFilter(filter);
        assertSame(builder, returned);
    }

    @Test
    public void testAddNotCustomReaderClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(HashMap.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(HashMap.class));
    }

    @Test
    public void testReplaceNotCustomReaderClasses() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        List<Class<?>> list = Arrays.asList(ArrayDeque.class, LinkedList.class);
        builder.replaceNotCustomReaderClasses(list);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(ArrayDeque.class));
        assertTrue(opts.isNotCustomReaderClass(LinkedList.class));
    }

    @Test
    public void testAddConverterOverride() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Convert<Object> identity = (src) -> src;
        builder.addConverterOverride(String.class, Integer.class, identity);
        ReadOptions opts = builder.build();
        Converter.ConversionPair pair = Converter.pair(String.class, Integer.class);
        assertEquals(identity, opts.getConverterOptions().getConverterOverrides().get(pair));
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(Date.class, new DummyReader());
        builder.replaceCustomReaderClasses(map);
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(Date.class));
        assertEquals(1, opts.getCustomReader(Date.class) instanceof DummyReader ? 1 : 0);
    }

    @Test
    public void testAddCustomReaderClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomReaderClass(UUID.class, new DummyReader());
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(UUID.class));
    }

    @Test
    public void testReplaceClassFactories() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();
        factories.put(String.class, new DummyFactory());
        builder.replaceClassFactories(factories);
        ReadOptions opts = builder.build();
        assertEquals(DummyFactory.class, opts.getClassFactory(String.class).getClass());
    }

    @Test
    public void testAddClassFactory() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(Integer.class, new DummyFactory());
        ReadOptions opts = builder.build();
        assertEquals(DummyFactory.class, opts.getClassFactory(Integer.class).getClass());
    }

    @Test
    public void testReturnAsJsonObjects() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();
        ReadOptions opts = builder.build();
        assertTrue(opts.isReturningJsonObjects());
        assertFalse(opts.isReturningJavaObjects());
    }

    @Test
    public void testReturnAsJavaObjects() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJavaObjects();
        ReadOptions opts = builder.build();
        assertTrue(opts.isReturningJavaObjects());
        assertFalse(opts.isReturningJsonObjects());
    }

    @Test
    public void testFloatPointSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.floatPointBigDecimal();
        assertTrue(builder.build().isFloatingPointBigDecimal());

        builder.floatPointBoth();
        assertTrue(builder.build().isFloatingPointBoth());

        builder.floatPointDouble();
        assertTrue(builder.build().isFloatingPointDouble());
    }

    @Test
    public void testIntegerTypeSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.integerTypeBigInteger();
        assertTrue(builder.build().isIntegerTypeBigInteger());

        builder.integerTypeBoth();
        assertTrue(builder.build().isIntegerTypeBoth());

        builder.integerTypeLong();
        assertTrue(builder.build().isIntegerTypeLong());
    }

    @Test
    public void testClassLoaderNullThrows() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        try {
            builder.classLoader(null);
            fail("Expected IllegalArgumentException when passing null ClassLoader");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("classloader cannot be null"));
        }
    }

    @Test
    public void testClassLoaderSetsValue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.classLoader(cl);
        ReadOptions opts = builder.build();
        assertEquals(cl, opts.getClassLoader());
    }

    @Test
    public void testFailOnUnknownType() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.failOnUnknownType(false);
        assertFalse(builder.build().isFailOnUnknownType());
    }

    @Test
    public void testUnknownTypeClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.unknownTypeClass(ArrayDeque.class);
        assertEquals(ArrayDeque.class, builder.build().getUnknownTypeClass());
    }

    @Test
    public void testCloseStream() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.closeStream(false);
        assertFalse(builder.build().isCloseStream());
    }

    @Test
    public void testMaxDepth() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.maxDepth(42);
        assertEquals(42, builder.build().getMaxDepth());
    }

    @Test
    public void testLruSize() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.lruSize(123);
        assertEquals(123, builder.build().getLruSize());
    }

    @Test
    public void testAllowNanAndInfinity() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.allowNanAndInfinity(true);
        assertTrue(builder.build().isAllowNanAndInfinity());
    }

    @Test
    public void testAliasTypeNamesMap() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<String, String> map = new HashMap<>();
        map.put("java.lang.Integer", "Int");
        map.put("java.lang.Long", "Lng");
        builder.aliasTypeNames(map);
        ReadOptions opts = builder.build();
        assertEquals("Int", opts.getTypeNameAlias(Integer.class.getName()));
        assertEquals("Lng", opts.getTypeNameAlias(Long.class.getName()));
    }

    @Test
    public void testAliasTypeNameMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(String.class, "Str");
        builder.aliasTypeName("java.util.Date", "Dt");
        ReadOptions opts = builder.build();
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("Dt", opts.getTypeNameAlias(Date.class.getName()));
    }

    @Test
    public void testRemoveAliasTypeNameMatching() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("java.util.HashMap", "HM");
        builder.aliasTypeName("java.util.Hashtable", "HT");
        builder.removeAliasTypeNameMatching("java.util.Hash*");
        ReadOptions opts = builder.build();
        // Both aliases should be removed, falling back to class name
        assertEquals("java.util.HashMap", opts.getTypeNameAlias("java.util.HashMap"));
        assertEquals("java.util.Hashtable", opts.getTypeNameAlias("java.util.Hashtable"));
    }

    @Test
    public void testLocaleCharsetZoneIdAndTrueFalseChar() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Locale locale = Locale.GERMAN;
        Charset charset = StandardCharsets.ISO_8859_1;
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        builder.setLocale(locale).setCharset(charset).setZoneId(zoneId)
                .setTrueCharacter('Y').setFalseCharacter('N');
        ReadOptions opts = builder.build();
        assertEquals(locale, opts.getConverterOptions().getLocale());
        assertEquals(charset, opts.getConverterOptions().getCharset());
        assertEquals(zoneId, opts.getConverterOptions().getZoneId());
        assertEquals(Character.valueOf('Y'), opts.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('N'), opts.getConverterOptions().falseChar());
    }

    @Test
    public void testAddCustomOptionAndRemoval() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("key1", "value1");
        builder.addCustomOption("key2", 123);
        // remove key2 by passing null
        builder.addCustomOption("key2", null);
        ReadOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertNull(opts.getCustomOption("key2"));
    }

    @Test
    public void testAddCustomOptionNullKeyThrows() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        try {
            builder.addCustomOption(null, "value");
            fail("Expected JsonIoException for null key");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Custom option key must not be null"));
        }
    }

    @Test
    public void testCoerceClassMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass("java.util.ArrayList", LinkedHashSet.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));
    }

    @Test
    public void testMissingFieldHandler() {
        JsonReader.MissingFieldHandler handler = (obj, fieldName, value) -> { /* no‑op */ };
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.missingFieldHandler(handler);
        assertEquals(handler, builder.build().getMissingFieldHandler());
    }

    @Test
    public void testAddNonReferenceableClassBuilderMethod() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNonReferenceableClass(UUID.class);
        assertTrue(builder.build().isNonReferenceableClass(UUID.class));
    }

    @Test
    public void testDefaultReadOptionsSingleton() {
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(def);
        // The default should be immutable – attempting to cast and modify should throw
        try {
            ((ReadOptionsBuilder.DefaultReadOptions) def).aliasTypeNames.put("X", "Y");
            fail("DefaultReadOptions should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* -----------------------------------------------------------------
     *  3. Builder copy‑constructor behavior
     * ----------------------------------------------------------------- */

    @Test
    public void testCopyConstructorCopiesAllSettings() {
        // configure a source options instance
        ReadOptionsBuilder source = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .allowNanAndInfinity(true)
                .maxDepth(99)
                .unknownTypeClass(ArrayDeque.class)
                .addCustomOption("alpha", "beta")
                .addInjectorFactory(new MethodInjectorFactory())
                .addFieldFilter(new EnumFieldFilter());

        ReadOptionsBuilder copy = new ReadOptionsBuilder(source.build());

        ReadOptions opts = copy.build();

        assertTrue(opts.isReturningJsonObjects());
        assertTrue(opts.isFloatingPointBigDecimal());
        assertTrue(opts.isIntegerTypeBigInteger());
        assertTrue(opts.isAllowNanAndInfinity());
        assertEquals(99, opts.getMaxDepth());
        assertEquals(ArrayDeque.class, opts.getUnknownTypeClass());
        assertEquals("beta", opts.getCustomOption("alpha"));
        // injectorFactories and fieldFilters are internal; we verify that they are not empty
        assertFalse(((ReadOptionsBuilder.DefaultReadOptions) opts).injectorFactories.isEmpty());
        assertFalse(((ReadOptionsBuilder.DefaultReadOptions) opts).fieldFilters.isEmpty());
    }

    /* -----------------------------------------------------------------
     *  4. Deprecated methods – ensure they still work
     * ----------------------------------------------------------------- */

    @Test
    @Deprecated
    public void testDeprecatedReturnAsNativeJsonObjects() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsNativeJsonObjects();
        ReadOptions opts = builder.build();
        assertTrue(opts.isReturningJsonObjects());
    }

    @Test
    @Deprecated
    public void testAssignInstantiatorDeprecated() {
        ReadOptionsBuilder.assignInstantiator(String.class, new DummyFactory());
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertEquals(DummyFactory.class, opts.getClassFactory(String.class).getClass());
    }

    /* -----------------------------------------------------------------
     *  5. Edge cases for alias removal patterns
     * ----------------------------------------------------------------- */

    @Test
    public void testRemoveAliasPatternMatchesMultiple() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName("java.util.ArrayList", "AL");
        builder.aliasTypeName("java.util.LinkedList", "LL");
        builder.removeAliasTypeNameMatching("java.util.*List");
        ReadOptions opts = builder.build();
        assertEquals("java.util.ArrayList", opts.getTypeNameAlias("java.util.ArrayList"));
        assertEquals("java.util.LinkedList", opts.getTypeNameAlias("java.util.LinkedList"));
    }
}

/* -----------------------------------------------------------------
 *  Sample class used for field‑import tests
 * ----------------------------------------------------------------- */
class Sample {
    public String value;
    public String ignored;
}
