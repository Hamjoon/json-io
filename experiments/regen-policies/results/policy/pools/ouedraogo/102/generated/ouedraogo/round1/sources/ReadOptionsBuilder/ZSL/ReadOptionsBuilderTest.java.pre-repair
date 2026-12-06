package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultConverterOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.ClassValueMap;
import com.cedarsoftware.util.ClassValueSet;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /** Simple bean used for injector tests */
    public static class SampleBean {
        public int publicInt;
        private String hidden;
        public static final String STATIC_CONST = "CONST";

        public void setHidden(String hidden) {
            this.hidden = hidden;
        }

        public String getHidden() {
            return hidden;
        }
    }

    /** Simple custom JsonClassReader that returns a constant string */
    public static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return "dummy";
        }
    }

    /** Simple MissingFieldHandler that records the call */
    public static class RecordingMissingFieldHandler implements JsonReader.MissingFieldHandler {
        public Object target;
        public String field;
        public Object value;

        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            this.target = object;
            this.field = fieldName;
            this.value = value;
        }
    }

    private ReadOptionsBuilder builder;

    @Before
    public void setUp() {
        // start each test with a fresh builder
        builder = new ReadOptionsBuilder();
    }

    @Test
    public void testDefaultReadOptionsAreImmutable() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull(defaults);
        // default return type is JAVA_OBJECTS
        assertTrue(defaults.isReturningJavaObjects());
        // default floating point is DOUBLE
        assertTrue(defaults.isFloatingPointDouble());
        // default integer type is LONG
        assertTrue(defaults.isIntegerTypeLong());
        // defaults should be unmodifiable – attempting to modify should throw
        try {
            ((DefaultReadOptions) defaults).customOptions.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testAddAndRemoveAlias() {
        // add a unique alias for java.lang.String
        builder.aliasTypeName(String.class, "Str");
        ReadOptions opts = builder.build();
        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));

        // adding the same alias for another class should not replace the original (duplicate warning printed)
        builder.aliasTypeName(Integer.class, "Str");
        ReadOptions opts2 = builder.build();
        // original mapping stays unchanged
        assertEquals("Str", opts2.getTypeNameAlias(String.class.getName()));
        assertEquals(Integer.class.getName(), opts2.getTypeNameAlias("Str")); // because alias map is reversed internally

        // remove alias using pattern
        builder.removeAliasTypeNameMatching("Str");
        ReadOptions afterRemove = builder.build();
        assertEquals(String.class.getName(), afterRemove.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testAliasMapBulkAddition() {
        Map<String, String> map = new HashMap<>();
        map.put(String.class.getName(), "S");
        map.put(Integer.class.getName(), "I");
        builder.aliasTypeNames(map);
        ReadOptions opts = builder.build();
        assertEquals("S", opts.getTypeNameAlias(String.class.getName()));
        assertEquals("I", opts.getTypeNameAlias(Integer.class.getName()));
    }

    @Test
    public void testClassCoercion() {
        builder.coerceClass("java.util.Collections$EmptyList", ArrayList.class);
        ReadOptions opts = builder.build();
        // The source class should be present after coercion
        Class<?> src = ClassUtilities.forName("java.util.Collections$EmptyList", opts.getClassLoader());
        assertNotNull(src);
        assertTrue(opts.isClassCoerced(src));
        assertEquals(ArrayList.class, opts.getCoercedClass(src));
    }

    @Test
    public void testCustomReaderRegistration() {
        builder.addCustomReaderClass(SampleBean.class, new DummyReader());
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(SampleBean.class));
        assertEquals("dummy", opts.getCustomReader(SampleBean.class));
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(String.class, new DummyReader());
        map.put(Integer.class, new DummyReader());
        builder.replaceCustomReaderClasses(map);
        ReadOptions opts = builder.build();
        assertTrue(opts.isCustomReaderClass(String.class));
        assertTrue(opts.isCustomReaderClass(Integer.class));
        // previous custom readers (if any) are gone
        assertFalse(opts.isCustomReaderClass(SampleBean.class));
    }

    @Test
    public void testClassFactoryRegistration() {
        // Register an ArrayFactory for ArrayList
        builder.addClassFactory(ArrayList.class, new ArrayFactory<>(ArrayList.class));
        ReadOptions opts = builder.build();
        JsonReader.ClassFactory factory = opts.getClassFactory(ArrayList.class);
        assertNotNull(factory);
        assertTrue(factory instanceof ArrayFactory);
    }

    @Test
    public void testReplaceClassFactories() {
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(HashSet.class, new ArrayFactory<>(HashSet.class));
        builder.replaceClassFactories(map);
        ReadOptions opts = builder.build();
        assertTrue(opts.getClassFactory(HashSet.class) instanceof ArrayFactory);
        assertNull(opts.getClassFactory(ArrayList.class));
    }

    @Test
    public void testNotCustomReaderClassHandling() {
        builder.addNotCustomReaderClass(SampleBean.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(SampleBean.class));

        // replace the entire set
        List<Class<?>> newList = Collections.singletonList(String.class);
        builder.replaceNotCustomReaderClasses(newList);
        ReadOptions afterReplace = builder.build();
        assertFalse(afterReplace.isNotCustomReaderClass(SampleBean.class));
        assertTrue(afterReplace.isNotCustomReaderClass(String.class));
    }

    @Test
    public void testReturnTypeSettings() {
        builder.returnAsJsonObjects();
        ReadOptions jsonOpts = builder.build();
        assertTrue(jsonOpts.isReturningJsonObjects());
        assertFalse(jsonOpts.isReturningJavaObjects());

        builder = new ReadOptionsBuilder(); // fresh builder
        builder.returnAsJavaObjects();
        ReadOptions javaOpts = builder.build();
        assertTrue(javaOpts.isReturningJavaObjects());
        assertFalse(javaOpts.isReturningJsonObjects());
    }

    @Test
    public void testFloatingPointAndIntegerSettings() {
        builder.floatPointBigDecimal();
        builder.integerTypeBigInteger();
        ReadOptions opts = builder.build();
        assertTrue(opts.isFloatingPointBigDecimal());
        assertFalse(opts.isFloatingPointDouble());
        assertTrue(opts.isIntegerTypeBigInteger());

        builder = new ReadOptionsBuilder();
        builder.floatPointBoth();
        builder.integerTypeBoth();
        ReadOptions bothOpts = builder.build();
        assertTrue(bothOpts.isFloatingPointBoth());
        assertTrue(bothOpts.isIntegerTypeBoth());
    }

    @Test
    public void testMiscellaneousBooleanAndNumericSettings() {
        builder.failOnUnknownType(false);
        builder.allowNanAndInfinity(true);
        builder.closeStream(false);
        builder.maxDepth(123);
        builder.lruSize(456);
        ReadOptions opts = builder.build();

        assertFalse(opts.isFailOnUnknownType());
        assertTrue(opts.isAllowNanAndInfinity());
        assertFalse(opts.isCloseStream());
        assertEquals(123, opts.getMaxDepth());
        assertEquals(456, opts.getLruSize());
    }

    @Test
    public void testConverterOptionsSettings() {
        builder.setLocale(Locale.FRANCE);
        builder.setCharset(StandardCharsets.ISO_8859_1);
        builder.setZoneId(ZoneId.of("Europe/Paris"));
        builder.setTrueCharacter('Y');
        builder.setFalseCharacter('N');
        ReadOptions opts = builder.build();

        DefaultConverterOptions conv = (DefaultConverterOptions) opts.getConverterOptions();
        assertEquals(Locale.FRANCE, conv.getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, conv.getCharset());
        assertEquals(ZoneId.of("Europe/Paris"), conv.getZoneId());
        assertEquals(Character.valueOf('Y'), conv.trueChar());
        assertEquals(Character.valueOf('N'), conv.falseChar());
    }

    @Test
    public void testAddConverterOverride() {
        builder.addConverterOverride(Integer.class, String.class, (src) -> src.toString());
        ReadOptions opts = builder.build();
        ConverterOptions conv = opts.getConverterOptions();
        Convert<?> conversion = conv.getConverterOverrides()
                .get(Converter.pair(Integer.class, String.class));
        assertNotNull(conversion);
        assertEquals("42", conversion.convert(42));
    }

    @Test
    public void testMissingFieldHandler() {
        RecordingMissingFieldHandler handler = new RecordingMissingFieldHandler();
        builder.missingFieldHandler(handler);
        ReadOptions opts = builder.build();
        assertSame(handler, opts.getMissingFieldHandler());
        // simulate a missing field call
        handler.fieldMissing(new SampleBean(), "nonexistent", 99);
        assertEquals("nonexistent", handler.field);
        assertEquals(99, handler.value);
    }

    @Test
    public void testNonReferenceableClassHandling() {
        // primitive wrapper is already non‑referenceable
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(defaults.isNonReferenceableClass(Integer.class));

        // add a custom class
        builder.addNonReferenceableClass(SampleBean.class);
        ReadOptions opts = builder.build();
        assertTrue(opts.isNonReferenceableClass(SampleBean.class));
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        builder.addCustomOption("key1", "value1");
        builder.addCustomOption("key2", 123);
        ReadOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // remove key2 by passing null as value
        builder.addCustomOption("key2", null);
        ReadOptions afterRemoval = builder.build();
        assertNull(afterRemoval.getCustomOption("key2"));

        // null key should throw JsonIoException
        try {
            builder.addCustomOption(null, "oops");
            fail("Expected JsonIoException for null key");
        } catch (JsonIoException ignored) { }
    }

    @Test
    public void testInjectorFactoryAndDeepInjectorMap() {
        // The default constructor already adds a MethodInjectorFactory
        builder.addInjectorFactory(new MethodInjectorFactory());
        ReadOptions opts = builder.build();

        Map<String, Injector> injectors = opts.getDeepInjectorMap(SampleBean.class);
        // Should contain both fields
        assertTrue(injectors.containsKey("publicInt"));
        assertTrue(injectors.containsKey("hidden"));

        // Verify that injection works
        SampleBean bean = new SampleBean();
        Injector intInjector = injectors.get("publicInt");
        intInjector.inject(bean, 55);
        assertEquals(55, bean.publicInt);

        Injector hiddenInjector = injectors.get("hidden");
        hiddenInjector.inject(bean, "secret");
        assertEquals("secret", bean.getHidden());
    }

    @Test
    public void testDeepDeclaredFieldsExcludesStaticAndFiltered() {
        // Static fields are filtered by the default StaticFieldFilter
        Map<String, Field> fields = builder.build().getDeepDeclaredFields(SampleBean.class);
        assertTrue(fields.containsKey("publicInt"));
        assertTrue(fields.containsKey("hidden"));
        assertFalse(fields.containsKey("STATIC_CONST"));
    }

    @Test
    public void testClassFactoryResolutionForThrowableAndEnum() {
        ReadOptions opts = builder.build();
        // Throwable should resolve to internal ThrowableFactory
        JsonReader.ClassFactory tf = opts.getClassFactory(RuntimeException.class);
        assertNotNull(tf);
        assertTrue(tf instanceof ThrowableFactory);

        // Enum should resolve to internal EnumClassFactory
        JsonReader.ClassFactory ef = opts.getClassFactory(Thread.State.class);
        assertNotNull(ef);
        assertTrue(ef instanceof EnumClassFactory);
    }

    @Test
    public void testClearCachesEffect() {
        ReadOptions opts = builder.build();
        // Populate injector cache
        Map<String, Injector> firstMap = opts.getDeepInjectorMap(SampleBean.class);
        assertFalse(firstMap.isEmpty());

        // Clear caches and request again – a new map instance should be returned
        opts.clearCaches();
        Map<String, Injector> secondMap = opts.getDeepInjectorMap(SampleBean.class);
        assertNotSame(firstMap, secondMap);
        assertFalse(secondMap.isEmpty());
    }

    @Test
    public void testClassLoaderSetting() {
        ClassLoader customLoader = Thread.currentThread().getContextClassLoader();
        builder.classLoader(customLoader);
        ReadOptions opts = builder.build();
        assertSame(customLoader, opts.getClassLoader());
    }

    @Test
    public void testUnknownTypeClassSetting() {
        builder.unknownTypeClass(HashMap.class);
        ReadOptions opts = builder.build();
        assertEquals(HashMap.class, opts.getUnknownTypeClass());
    }

    @Test
    public void testStaticRemovePermanentAlias() {
        // add a permanent alias, then remove via pattern
        ReadOptionsBuilder.addPermanentAlias(String.class, "StrAlias");
        // Verify it exists in default options
        assertEquals("StrAlias", ReadOptionsBuilder.getDefaultReadOptions().getTypeNameAlias(String.class.getName()));

        // Remove using wildcard
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Str*");
        // After removal, default should fallback to class name
        assertEquals(String.class.getName(), ReadOptionsBuilder.getDefaultReadOptions().getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Add a class permanently and verify it appears in new builder instances
        ReadOptionsBuilder.addPermanentNonReferenceableClass(SampleBean.class);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNonReferenceableClass(SampleBean.class));
    }

    @Test
    public void testAddPermanentNotCustomReadClass() {
        ReadOptionsBuilder.addPermanentNotCustomReadClass(SampleBean.class);
        ReadOptions opts = new ReadOptionsBuilder().build();
        assertTrue(opts.isNotCustomReaderClass(SampleBean.class));
    }

    @Test
    public void testAddPermanentNotImportedField() {
        ReadOptionsBuilder.addPermanentNotImportedField(SampleBean.class, "publicInt");
        ReadOptions opts = new ReadOptionsBuilder().build();
        // field should be excluded from deep fields
        Map<String, Field> fields = opts.getDeepDeclaredFields(SampleBean.class);
        assertFalse(fields.containsKey("publicInt"));
        assertTrue(fields.containsKey("hidden"));
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        // Register a non‑standard setter for SampleBean.hidden (real setter is setHidden)
        ReadOptionsBuilder.addPermanentNonStandardSetter(SampleBean.class, "hidden", "setHidden");
        // Build options and verify injector uses the custom name
        ReadOptions opts = new ReadOptionsBuilder().build();
        Map<String, Injector> map = opts.getDeepInjectorMap(SampleBean.class);
        Injector injector = map.get("hidden");
        assertNotNull(injector);
        assertEquals("setHidden", injector.getDisplayName());
    }
}
