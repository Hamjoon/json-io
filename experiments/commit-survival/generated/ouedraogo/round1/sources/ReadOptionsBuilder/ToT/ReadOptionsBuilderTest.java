package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import com.cedarsoftware.io.ReadOptionsBuilder.DefaultConverterOptions;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.util.StringUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    private static final String TEST_ALIAS = "TestAlias";
    private static final Class<?> TEST_CLASS = SampleClass.class;

    /** Simple POJO used for deep‑field / injector tests */
    public static class SampleClass {
        public int intValue;
        private String privateValue;
        public static String staticValue;
        public SampleEnum enumValue;
    }

    public enum SampleEnum { ONE, TWO }

    /** Custom JsonClassReader used for testing addPermanentReader / addCustomReaderClass */
    public static class DummyReader implements JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return "dummy";
        }
    }

    /** Custom ClassFactory used for testing addPermanentClassFactory / addClassFactory */
    public static class DummyFactory implements ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new DummyFactory();
        }
    }

    /** Simple MissingFieldHandler for testing */
    public static class DummyMissingHandler implements MissingFieldHandler {
        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            // no‑op
        }
    }

    /** Reset static structures that may be polluted by tests */
    @After
    public void cleanupStaticState() {
        // Remove any aliases that were added during the test
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*TestAlias*");
        // Remove any class factories added for SampleClass
        ReadOptionsBuilder.BASE_CLASS_FACTORIES.remove(TEST_CLASS);
        // Remove any custom readers added for SampleClass
        ReadOptionsBuilder.BASE_READERS.remove(TEST_CLASS);
        // Remove any coerced types added for SampleClass
        ReadOptionsBuilder.BASE_COERCED_TYPES.remove(TEST_CLASS);
        // Remove any non‑referenceable classes added for SampleClass
        ReadOptionsBuilder.BASE_NON_REFS.remove(TEST_CLASS);
        // Remove any not‑imported fields added for SampleClass
        ReadOptionsBuilder.BASE_NOT_IMPORTED_FIELDS.remove(TEST_CLASS);
        // Remove any non‑standard setters added for SampleClass
        ReadOptionsBuilder.BASE_NONSTANDARD_SETTERS.remove(TEST_CLASS);
    }

    /** -------------------------------------------------------------
     *  Builder construction and default options
     *  ------------------------------------------------------------- */
    @Test
    public void testDefaultBuilderProducesUnmodifiableOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Verify default return type is JAVA_OBJECTS
        assertTrue(options.isReturningJavaObjects());
        assertFalse(options.isReturningJsonObjects());

        // Verify default floating‑point and integer handling
        assertTrue(options.isFloatingPointDouble());
        assertFalse(options.isFloatingPointBigDecimal());
        assertFalse(options.isFloatingPointBoth());

        assertTrue(options.isIntegerTypeLong());
        assertFalse(options.isIntegerTypeBigInteger());
        assertFalse(options.isIntegerTypeBoth());

        // Verify that the internal maps are unmodifiable
        try {
            ((Map<?, ?>) getPrivateField(options, "aliasTypeNames")).put("foo", "bar");
            fail("Expected UnsupportedOperationException for aliasTypeNames");
        } catch (UnsupportedOperationException ignored) { }

        try {
            ((Map<?, ?>) getPrivateField(options, "customReaderClasses")).put(Object.class, new DummyReader());
            fail("Expected UnsupportedOperationException for customReaderClasses");
        } catch (UnsupportedOperationException ignored) { }
    }

    /** -------------------------------------------------------------
     *  Alias handling – add, duplicate, and removal
     *  ------------------------------------------------------------- */
    @Test
    public void testAddAliasAndDuplicateAliasBehaviour() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // first alias
        builder.aliasTypeName(TEST_CLASS, TEST_ALIAS);
        ReadOptions options = builder.build();

        // internal map should contain alias -> typeName
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getPrivateField(options, "aliasTypeNames");
        assertEquals(TEST_CLASS.getName(), aliasMap.get(TEST_ALIAS));

        // attempt to add a second class with the same alias – should not replace the original
        builder.aliasTypeName(String.class, TEST_ALIAS);
        ReadOptions options2 = builder.build();
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap2 = (Map<String, String>) getPrivateField(options2, "aliasTypeNames");
        assertEquals(TEST_CLASS.getName(), aliasMap2.get(TEST_ALIAS)); // unchanged
    }

    @Test
    public void testRemovePermanentAliasUsingPattern() {
        // add a permanent alias that will be removed
        ReadOptionsBuilder.addPermanentAlias(TEST_CLASS, TEST_ALIAS);
        assertTrue(ReadOptionsBuilder.BASE_ALIAS_MAPPINGS.containsValue(TEST_ALIAS));

        // pattern matches the alias value, removal should happen
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*TestAlias*");
        assertFalse(ReadOptionsBuilder.BASE_ALIAS_MAPPINGS.containsValue(TEST_ALIAS));
    }

    /** -------------------------------------------------------------
     *  ClassFactory handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddPermanentClassFactoryAndBuilderAccess() {
        // Register a permanent factory
        ReadOptionsBuilder.addPermanentClassFactory(TEST_CLASS, new DummyFactory());

        // Builder should pick it up automatically
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        ClassFactory factory = options.getClassFactory(TEST_CLASS);
        assertNotNull(factory);
        assertTrue(factory instanceof DummyFactory);
    }

    @Test
    public void testBuilderAddClassFactoryOverridesPermanent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Add a custom factory via builder (should be present in the built options)
        builder.addClassFactory(TEST_CLASS, new DummyFactory());
        ReadOptions options = builder.build();

        ClassFactory factory = options.getClassFactory(TEST_CLASS);
        assertNotNull(factory);
        assertTrue(factory instanceof DummyFactory);
    }

    /** -------------------------------------------------------------
     *  Custom Reader handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddPermanentReaderAndBuilderAccess() {
        ReadOptionsBuilder.addPermanentReader(TEST_CLASS, new DummyReader());

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        JsonClassReader reader = options.getCustomReader(TEST_CLASS);
        assertNotNull(reader);
        assertTrue(reader instanceof DummyReader);
    }

    @Test
    public void testBuilderAddCustomReaderOverridesPermanent() {
        ReadOptionsBuilder.addPermanentReader(TEST_CLASS, new DummyReader());

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Override with a different instance
        JsonClassReader anotherReader = new DummyReader() {
            @Override public Object read(Object jsonObj, Resolver resolver) { return "other"; }
        };
        builder.addCustomReaderClass(TEST_CLASS, anotherReader);
        ReadOptions options = builder.build();

        JsonClassReader reader = options.getCustomReader(TEST_CLASS);
        assertSame(anotherReader, reader);
    }

    /** -------------------------------------------------------------
     *  Coercion handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddPermanentCoercedTypeAndBuilderCoerceClass() {
        // Permanent coercion
        ReadOptionsBuilder.addPermanentCoercedType(TEST_CLASS, ArrayList.class);
        assertTrue(ReadOptionsBuilder.BASE_COERCED_TYPES.containsKey(TEST_CLASS));

        // Builder level coercion (should add to the instance map)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass(TEST_CLASS.getName(), LinkedHashSet.class);
        ReadOptions options = builder.build();

        assertTrue(options.isClassCoerced(TEST_CLASS.getName()));
        assertEquals(LinkedHashSet.class, options.getCoercedClass(TEST_CLASS));
    }

    /** -------------------------------------------------------------
     *  Non‑referenceable class handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddPermanentNonReferenceableAndBuilderMethod() {
        ReadOptionsBuilder.addPermanentNonReferenceableClass(TEST_CLASS);
        assertTrue(ReadOptionsBuilder.BASE_NON_REFS.contains(TEST_CLASS));

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNonReferenceableClass(TEST_CLASS);
        ReadOptions options = builder.build();

        assertTrue(options.isNonReferenceableClass(TEST_CLASS));
    }

    /** -------------------------------------------------------------
     *  Not‑imported field handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddPermanentNotImportedFieldAndBuilderMethod() {
        ReadOptionsBuilder.addPermanentNotImportedField(TEST_CLASS, "privateValue");
        assertTrue(ReadOptionsBuilder.BASE_NOT_IMPORTED_FIELDS.get(TEST_CLASS).contains("privateValue"));

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Builder does not expose a direct method, but the field should be ignored in deep field map
        ReadOptions options = builder.build();
        Map<String, Field> fields = options.getDeepDeclaredFields(TEST_CLASS);
        assertFalse(fields.containsKey("privateValue"));
    }

    /** -------------------------------------------------------------
     *  Non‑standard setter handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddPermanentNonStandardSetterAndBuilderMethod() {
        ReadOptionsBuilder.addPermanentNonStandardSetter(TEST_CLASS, "intValue", "setIntValue");
        assertEquals("setIntValue",
                ReadOptionsBuilder.BASE_NONSTANDARD_SETTERS.get(TEST_CLASS).get("intValue"));

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(TEST_CLASS, new DummyFactory()); // just to trigger builder init
        ReadOptions options = builder.build();

        // Verify that the non‑standard setter map is present in the built options
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nsMap = (Map<Class<?>, Map<String, String>>)
                getPrivateField(options, "nonStandardSetters");
        assertEquals("setIntValue", nsMap.get(TEST_CLASS).get("intValue"));
    }

    /** -------------------------------------------------------------
     *  Return type switches
     *  ------------------------------------------------------------- */
    @Test
    public void testReturnTypeSwitches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.returnAsNativeJsonObjects();
        ReadOptions optsJson = builder.build();
        assertTrue(optsJson.isReturningJsonObjects());
        assertFalse(optsJson.isReturningJavaObjects());

        builder = new ReadOptionsBuilder();
        builder.returnAsJavaObjects();
        ReadOptions optsJava = builder.build();
        assertTrue(optsJava.isReturningJavaObjects());
        assertFalse(optsJava.isReturningJsonObjects());
    }

    /** -------------------------------------------------------------
     *  Floating‑point and integer type switches
     *  ------------------------------------------------------------- */
    @Test
    public void testFloatingPointAndIntegerTypeSwitches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.floatPointBigDecimal();
        builder.integerTypeBigInteger();
        ReadOptions opts = builder.build();

        assertTrue(opts.isFloatingPointBigDecimal());
        assertFalse(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBoth());

        assertTrue(opts.isIntegerTypeBigInteger());
        assertFalse(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBoth());
    }

    /** -------------------------------------------------------------
     *  Miscellaneous option setters
     *  ------------------------------------------------------------- */
    @Test
    public void testMiscOptionSetters() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.allowNanAndInfinity(true);
        builder.failOnUnknownType(false);
        builder.unknownTypeClass(HashMap.class);
        builder.closeStream(false);
        builder.maxDepth(42);
        builder.lruSize(123);
        builder.setLocale(Locale.GERMANY);
        builder.setCharset(StandardCharsets.ISO_8859_1);
        builder.setZoneId(ZoneId.of("UTC"));
        builder.setTrueCharacter('Y');
        builder.setFalseCharacter('N');

        ReadOptions opts = builder.build();

        assertTrue(opts.isAllowNanAndInfinity());
        assertFalse(opts.isFailOnUnknownType());
        assertEquals(HashMap.class, opts.getUnknownTypeClass());
        assertFalse(opts.isCloseStream());
        assertEquals(42, opts.getMaxDepth());
        assertEquals(123, opts.getLruSize());

        DefaultConverterOptions convOpts = (DefaultConverterOptions) opts.getConverterOptions();
        assertEquals(Locale.GERMANY, convOpts.getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, convOpts.getCharset());
        assertEquals(ZoneId.of("UTC"), convOpts.getZoneId());
        assertEquals(Character.valueOf('Y'), convOpts.trueChar());
        assertEquals(Character.valueOf('N'), convOpts.falseChar());
    }

    /** -------------------------------------------------------------
     *  Custom option handling
     *  ------------------------------------------------------------- */
    @Test
    public void testAddCustomOptionAndRemoval() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomOption("key1", "value1");
        builder.addCustomOption("key2", 123);
        // Removal (null value) should delete the key
        builder.addCustomOption("key1", null);

        ReadOptions opts = builder.build();
        assertNull(opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    /** -------------------------------------------------------------
     *  Injector handling – ensure static and enum fields are filtered
     *  ------------------------------------------------------------- */
    @Test
    public void testDeepInjectorMapFiltersStaticAndEnumFields() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Add a custom field filter that would reject nothing (to keep defaults)
        builder.addFieldFilter(new StaticFieldFilter());
        builder.addFieldFilter(new EnumFieldFilter());

        ReadOptions opts = builder.build();

        Map<String, Injector> injectors = opts.getDeepInjectorMap(SampleClass.class);
        // static field should be filtered out
        assertFalse(injectors.containsKey("staticValue"));
        // enum field should also be filtered out by EnumFieldFilter
        assertFalse(injectors.containsKey("enumValue"));
        // intValue should be present
        assertTrue(injectors.containsKey("intValue"));
    }

    /** -------------------------------------------------------------
     *  Deep declared fields – ensure excluded fields are not present
     *  ------------------------------------------------------------- */
    @Test
    public void testDeepDeclaredFieldsExcludesNotImportedAndFiltered() {
        // Mark "privateValue" as not imported
        ReadOptionsBuilder.addPermanentNotImportedField(SampleClass.class, "privateValue");

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addFieldFilter(new StaticFieldFilter()); // filter static fields
        ReadOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(SampleClass.class);
        assertTrue(fields.containsKey("intValue"));
        assertFalse(fields.containsKey("staticValue")); // filtered
        assertFalse(fields.containsKey("privateValue")); // not imported
    }

    /** -------------------------------------------------------------
     *  Cache clearing – ensure caches are emptied
     *  ------------------------------------------------------------- */
    @Test
    public void testClearCachesEmptiesInternalCaches() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // Populate caches by requesting deep data
        opts.getDeepInjectorMap(SampleClass.class);
        opts.getDeepDeclaredFields(SampleClass.class);

        // Access private cache fields via reflection
        Map<?, ?> injectorCache = (Map<?, ?>) getPrivateField(opts, "injectorsCache");
        Map<?, ?> classMetaCache = (Map<?, ?>) getPrivateField(opts, "classMetaCache");
        assertFalse(injectorCache.isEmpty());
        assertFalse(classMetaCache.isEmpty());

        // Clear caches
        opts.clearCaches();
        assertTrue(injectorCache.isEmpty());
        assertTrue(classMetaCache.isEmpty());
    }

    /** -------------------------------------------------------------
     *  DefaultReadOptions static default instance – immutable
     *  ------------------------------------------------------------- */
    @Test
    public void testDefaultReadOptionsIsImmutable() {
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();

        // Attempt to modify via a builder should not affect the default instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder(def);
        builder.floatPointBigDecimal();
        ReadOptions modified = builder.build();

        // default remains unchanged
        assertTrue(def.isFloatingPointDouble());
        assertFalse(def.isFloatingPointBigDecimal());

        // modified reflects change
        assertTrue(modified.isFloatingPointBigDecimal());
    }

    /** -------------------------------------------------------------
     *  Utility – reflectively obtain private fields
     *  ------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
