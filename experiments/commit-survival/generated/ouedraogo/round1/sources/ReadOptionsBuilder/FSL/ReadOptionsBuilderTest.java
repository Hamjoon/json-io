package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder.DefaultReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ConvertableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by several tests
     * ---------------------------------------------------------------------- */

    /** Simple JsonClassReader that returns a constant string. */
    public static class SimpleJsonClassReader implements JsonReader.JsonClassReader {
        private final String value;

        public SimpleJsonClassReader(String value) {
            this.value = value;
        }

        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return value;
        }
    }

    /** Simple JsonReader.ClassFactory that always creates a new HashMap. */
    public static class SimpleClassFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
            return new HashMap<>();
        }

        @Override
        public boolean isObjectFinal() {
            return false;
        }

        @Override
        public void gatherRemainingValues(Resolver resolver, JsonObject jObj, List<Object> arguments, Set<String> excludedFields) {
            // no‑op
        }
    }

    /** Simple MissingFieldHandler that records the last missing field. */
    public static class RecordingMissingFieldHandler implements JsonReader.MissingFieldHandler {
        String lastFieldName;
        Object lastValue;
        Object lastObject;

        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            this.lastObject = object;
            this.lastFieldName = fieldName;
            this.lastValue = value;
        }
    }

    /** Simple POJO used to test injector creation. */
    public static class SamplePojo {
        private int number;
        private String text;

        public void setNumber(int number) {
            this.number = number;
        }

        public void setText(String text) {
            this.text = text;
        }
    }

    /* ----------------------------------------------------------------------
     * Basic default options
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultReadOptions() {
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(defaults.isFloatingPointDouble());
        assertFalse(defaults.isFloatingPointBigDecimal());
        assertFalse(defaults.isFloatingPointBoth());

        assertTrue(defaults.isIntegerTypeLong());
        assertFalse(defaults.isIntegerTypeBigInteger());
        assertFalse(defaults.isIntegerTypeBoth());

        assertFalse(defaults.isAllowNanAndInfinity());
        assertTrue(defaults.isFailOnUnknownType());
        assertTrue(defaults.isCloseStream());

        // default return type is JAVA_OBJECTS
        assertTrue(defaults.isReturningJavaObjects());
        assertFalse(defaults.isReturningJsonObjects());
    }

    /* ----------------------------------------------------------------------
     * Builder configuration and copy constructor
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuilderConfigurationAndCopy() {
        // configure a builder with many options
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .integerTypeBigInteger()
                .allowNanAndInfinity(true)
                .failOnUnknownType(false)
                .closeStream(false)
                .maxDepth(42)
                .lruSize(128)
                .unknownTypeClass(ArrayList.class)
                .addCustomOption("myOption", "value")
                .addCustomOption("toBeRemoved", 123)
                .addCustomOption("toBeRemoved", null) // should delete the key
                .addNotCustomReaderClass(String.class)
                .addClassFactory(Date.class, new SimpleClassFactory())
                .addCustomReaderClass(Integer.class, new SimpleJsonClassReader("intReader"))
                .addInjectorFactory(new MethodInjectorFactory())
                .addFieldFilter(new StaticFieldFilter())
                .addFieldFilter(new EnumFieldFilter())
                .aliasTypeName(String.class, "Str")
                .coerceClass("java.util.Collections$EmptyList", ArrayList.class);

        // add a converter override (String -> Integer)
        builder.addConverterOverride(String.class, Integer.class, src -> Integer.valueOf((String) src));

        ReadOptions built = builder.build();

        // verify the built options reflect the configuration
        assertTrue(built.isFloatingPointBigDecimal());
        assertTrue(built.isIntegerTypeBigInteger());
        assertTrue(built.isAllowNanAndInfinity());
        assertFalse(built.isFailOnUnknownType());
        assertFalse(built.isCloseStream());
        assertEquals(42, built.getMaxDepth());
        assertEquals(128, built.getLruSize());
        assertEquals(ArrayList.class, built.getUnknownTypeClass());

        // custom option
        assertEquals("value", built.getCustomOption("myOption"));
        assertNull(built.getCustomOption("toBeRemoved"));

        // not‑custom reader class
        assertTrue(built.isNotCustomReaderClass(String.class));
        assertFalse(built.isNotCustomReaderClass(Integer.class));

        // class factory and custom reader
        assertNotNull(built.getClassFactory(Date.class));
        assertTrue(built.isCustomReaderClass(Integer.class));
        assertEquals("intReader", built.getCustomReader(Integer.class));

        // alias
        assertEquals("Str", built.getTypeNameAlias(String.class.getName()));

        // coercion
        assertTrue(built.isClassCoerced("java.util.Collections$EmptyList"));
        assertEquals(ArrayList.class, built.getCoercedClass(java.util.Collections.emptyList().getClass()));

        // converter override
        Convert<?> conv = built.getConverterOptions().getConverterOverrides()
                .get(new AbstractMap.SimpleImmutableEntry<>(String.class, Integer.class));
        assertNotNull(conv);
        assertEquals(123, conv.convert("123"));

        // copy constructor creates an equivalent ReadOptions
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(built);
        ReadOptions copy = copyBuilder.build();

        assertEquals(built.isFloatingPointBigDecimal(), copy.isFloatingPointBigDecimal());
        assertEquals(built.isIntegerTypeBigInteger(), copy.isIntegerTypeBigInteger());
        assertEquals(built.isAllowNanAndInfinity(), copy.isAllowNanAndInfinity());
        assertEquals(built.isFailOnUnknownType(), copy.isFailOnUnknownType());
        assertEquals(built.isCloseStream(), copy.isCloseStream());
        assertEquals(built.getMaxDepth(), copy.getMaxDepth());
        assertEquals(built.getLruSize(), copy.getLruSize());
        assertEquals(built.getUnknownTypeClass(), copy.getUnknownTypeClass());
        assertEquals(built.getCustomOption("myOption"), copy.getCustomOption("myOption"));
        assertTrue(copy.isNotCustomReaderClass(String.class));
        assertTrue(copy.isCustomReaderClass(Integer.class));
        assertEquals("intReader", copy.getCustomReader(Integer.class));
        assertEquals("Str", copy.getTypeNameAlias(String.class.getName()));
        assertTrue(copy.isClassCoerced("java.util.Collections$EmptyList"));
        assertEquals(ArrayList.class, copy.getCoercedClass(java.util.Collections.emptyList().getClass()));
    }

    /* ----------------------------------------------------------------------
     * Alias handling (add, remove, pattern)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAliasAddAndRemove() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName("java.lang.String", "Str")
                .aliasTypeName("java.util.List", "Lst")
                .aliasTypeName("java.util.ArrayList", "ArrLst");

        ReadOptions opts = builder.build();

        assertEquals("Str", opts.getTypeNameAlias("java.lang.String"));
        assertEquals("Lst", opts.getTypeNameAlias("java.util.List"));
        assertEquals("ArrLst", opts.getTypeNameAlias("java.util.ArrayList"));

        // remove aliases that match pattern "*List"
        builder.removeAliasTypeNameMatching("*List");
        ReadOptions afterRemoval = builder.build();

        assertEquals("java.util.List", afterRemoval.getTypeNameAlias("java.util.List"));
        assertEquals("java.util.ArrayList", afterRemoval.getTypeNameAlias("java.util.ArrayList"));
        // String alias remains
        assertEquals("Str", afterRemoval.getTypeNameAlias("java.lang.String"));
    }

    @Test
    public void testRemovePermanentAliasPattern() {
        // Ensure that a permanent alias can be removed via the static method.
        // First add a permanent alias.
        ReadOptionsBuilder.addPermanentAlias(String.class, "Str");
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "Int");

        // Verify they exist in the default options.
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertEquals("Str", defaults.getTypeNameAlias(String.class.getName()));
        assertEquals("Int", defaults.getTypeNameAlias(Integer.class.getName()));

        // Remove all aliases ending with "t".
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*t");
        ReadOptions after = ReadOptionsBuilder.getDefaultReadOptions();

        // The String alias should be gone, Integer alias stays because it ends with "Int".
        assertEquals(String.class.getName(), after.getTypeNameAlias(String.class.getName()));
        assertEquals("Int", after.getTypeNameAlias(Integer.class.getName()));
    }

    /* ----------------------------------------------------------------------
     * Coercion handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testCoerceClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .coerceClass("java.util.ArrayList", LinkedHashSet.class);

        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced("java.util.ArrayList"));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));
    }

    /* ----------------------------------------------------------------------
     * Missing field handler
     * ---------------------------------------------------------------------- */

    @Test
    public void testMissingFieldHandler() {
        RecordingMissingFieldHandler handler = new RecordingMissingFieldHandler();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);

        ReadOptions opts = builder.build();

        assertSame(handler, opts.getMissingFieldHandler());

        // Simulate a missing field call.
        handler.fieldMissing(new Object(), "foo", 123);
        assertEquals("foo", handler.lastFieldName);
        assertEquals(123, handler.lastValue);
    }

    /* ----------------------------------------------------------------------
     * Non‑referenceable class handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testNonReferenceableClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNonReferenceableClass(SamplePojo.class);

        ReadOptions opts = builder.build();

        assertTrue(opts.isNonReferenceableClass(SamplePojo.class));
        // Primitive wrapper should be non‑referenceable by default
        assertTrue(opts.isNonReferenceableClass(Integer.class));
        // Normal class not added should be false
        assertFalse(opts.isNonReferenceableClass(Date.class));
    }

    /* ----------------------------------------------------------------------
     * Custom Reader and ClassFactory registration
     * ---------------------------------------------------------------------- */

    @Test
    public void testCustomReaderAndClassFactoryRegistration() {
        SimpleJsonClassReader reader = new SimpleJsonClassReader("custom");
        SimpleClassFactory factory = new SimpleClassFactory();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(String.class, reader)
                .addClassFactory(Date.class, factory);

        ReadOptions opts = builder.build();

        assertTrue(opts.isCustomReaderClass(String.class));
        assertEquals(reader, opts.getCustomReader(String.class));

        assertEquals(factory, opts.getClassFactory(Date.class));
    }

    @Test
    public void testReplaceCustomReaderAndFactoryMaps() {
        SimpleJsonClassReader r1 = new SimpleJsonClassReader("one");
        SimpleJsonClassReader r2 = new SimpleJsonClassReader("two");
        SimpleClassFactory f1 = new SimpleClassFactory();
        SimpleClassFactory f2 = new SimpleClassFactory();

        Map<Class<?>, JsonReader.JsonClassReader> map1 = new HashMap<>();
        map1.put(Integer.class, r1);
        Map<Class<?>, JsonReader.JsonClassReader> map2 = new HashMap<>();
        map2.put(Integer.class, r2);

        Map<Class<?>, JsonReader.ClassFactory> fac1 = new HashMap<>();
        fac1.put(String.class, f1);
        Map<Class<?>, JsonReader.ClassFactory> fac2 = new HashMap<>();
        fac2.put(String.class, f2);

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .replaceCustomReaderClasses(map1)
                .replaceClassFactories(fac1);

        ReadOptions first = builder.build();
        assertEquals(r1, first.getCustomReader(Integer.class));
        assertEquals(f1, first.getClassFactory(String.class));

        // Replace with second collections
        builder.replaceCustomReaderClasses(map2)
               .replaceClassFactories(fac2);
        ReadOptions second = builder.build();

        assertEquals(r2, second.getCustomReader(Integer.class));
        assertEquals(f2, second.getClassFactory(String.class));
    }

    /* ----------------------------------------------------------------------
     * Return type configuration
     * ---------------------------------------------------------------------- */

    @Test
    public void testReturnTypeSwitching() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects();

        ReadOptions opts = builder.build();
        assertTrue(opts.isReturningJsonObjects());
        assertFalse(opts.isReturningJavaObjects());

        // Switch back to Java objects
        builder.returnAsJavaObjects();
        ReadOptions javaOpts = builder.build();
        assertTrue(javaOpts.isReturningJavaObjects());
        assertFalse(javaOpts.isReturningJsonObjects());
    }

    /* ----------------------------------------------------------------------
     * Numeric type configuration
     * ---------------------------------------------------------------------- */

    @Test
    public void testNumericTypeConfiguration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .floatPointBoth()
                .integerTypeBoth();

        ReadOptions opts = builder.build();

        assertTrue(opts.isFloatingPointBoth());
        assertFalse(opts.isFloatingPointDouble());
        assertFalse(opts.isFloatingPointBigDecimal());

        assertTrue(opts.isIntegerTypeBoth());
        assertFalse(opts.isIntegerTypeLong());
        assertFalse(opts.isIntegerTypeBigInteger());
    }

    /* ----------------------------------------------------------------------
     * Locale, Charset, ZoneId, and char options
     * ---------------------------------------------------------------------- */

    @Test
    public void testConverterOptionSettings() {
        Locale locale = Locale.GERMAN;
        ZoneId zone = ZoneId.of("Europe/Paris");
        Charset charset = StandardCharsets.ISO_8859_1;
        char trueChar = 'Y';
        char falseChar = 'N';

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setLocale(locale)
                .setZoneId(zone)
                .setCharset(charset)
                .setTrueCharacter(trueChar)
                .setFalseCharacter(falseChar);

        ReadOptions opts = builder.build();
        ReadOptionsBuilder.DefaultConverterOptions conv = (ReadOptionsBuilder.DefaultConverterOptions) opts.getConverterOptions();

        assertEquals(locale, conv.getLocale());
        assertEquals(zone, conv.getZoneId());
        assertEquals(charset, conv.getCharset());
        assertEquals(Character.valueOf(trueChar), conv.trueChar());
        assertEquals(Character.valueOf(falseChar), conv.falseChar());
    }

    /* ----------------------------------------------------------------------
     * ClassLoader handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testCustomClassLoader() {
        ClassLoader customCL = Thread.currentThread().getContextClassLoader();

        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .classLoader(customCL);

        ReadOptions opts = builder.build();
        assertSame(customCL, opts.getClassLoader());
    }

    /* ----------------------------------------------------------------------
     * LRU size and cache clearing
     * ---------------------------------------------------------------------- */

    @Test
    public void testLruSizeAdjustmentAndCacheClearing() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .lruSize(10);

        ReadOptions opts = builder.build();
        assertEquals(10, opts.getLruSize());

        // Ensure caches are cleared after build
        Map<String, Injector> injectorsBefore = opts.getDeepInjectorMap(SamplePojo.class);
        assertNotNull(injectorsBefore);
        opts.clearCaches();
        Map<String, Injector> injectorsAfter = opts.getDeepInjectorMap(SamplePojo.class);
        assertNotNull(injectorsAfter);
        // after clearing, a new map instance is expected (not the same reference)
        assertNotSame(injectorsBefore, injectorsAfter);
    }

    /* ----------------------------------------------------------------------
     * Deep field discovery and injector creation
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeepDeclaredFieldsAndInjectors() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(new MethodInjectorFactory())
                .addFieldFilter(new StaticFieldFilter())
                .addFieldFilter(new EnumFieldFilter());

        ReadOptions opts = builder.build();

        // Verify deep fields contain both private fields of SamplePojo
        Map<String, Field> fields = opts.getDeepDeclaredFields(SamplePojo.class);
        assertTrue(fields.containsKey("number"));
        assertTrue(fields.containsKey("text"));

        // Verify injector map contains entries for the fields (using MethodInjectorFactory)
        Map<String, Injector> injectorMap = opts.getDeepInjectorMap(SamplePojo.class);
        assertTrue(injectorMap.containsKey("number"));
        assertTrue(injectorMap.containsKey("text"));
        // Ensure injectors can actually set values
        SamplePojo pojo = new SamplePojo();
        injectorMap.get("number").inject(pojo, 77);
        injectorMap.get("text").inject(pojo, "hello");

        // Use reflection to verify the fields were set
        try {
            Field fNum = SamplePojo.class.getDeclaredField("number");
            fNum.setAccessible(true);
            assertEquals(77, fNum.getInt(pojo));

            Field fText = SamplePojo.class.getDeclaredField("text");
            fText.setAccessible(true);
            assertEquals("hello", fText.get(pojo));
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * Custom option addition and removal (null handling)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddCustomOptionNullHandling() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 42)
                .addCustomOption("key2", null); // should remove key2

        ReadOptions opts = builder.build();

        assertEquals("value1", opts.getCustomOption("key1"));
        assertNull(opts.getCustomOption("key2"));
    }

    /* ----------------------------------------------------------------------
     * addNotCustomReaderClass and replaceNotCustomReaderClasses
     * ---------------------------------------------------------------------- */

    @Test
    public void testNotCustomReaderClassManagement() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addNotCustomReaderClass(String.class)
                .addNotCustomReaderClass(Integer.class);

        ReadOptions opts = builder.build();
        assertTrue(opts.isNotCustomReaderClass(String.class));
        assertTrue(opts.isNotCustomReaderClass(Integer.class));

        // replace with a new collection
        Collection<Class<?>> newSet = Arrays.asList(Double.class, Float.class);
        builder.replaceNotCustomReaderClasses(newSet);
        ReadOptions afterReplace = builder.build();
        assertFalse(afterReplace.isNotCustomReaderClass(String.class));
        assertFalse(afterReplace.isNotCustomReaderClass(Integer.class));
        assertTrue(afterReplace.isNotCustomReaderClass(Double.class));
        assertTrue(afterReplace.isNotCustomReaderClass(Float.class));
    }

    /* ----------------------------------------------------------------------
     * addPermanent* static utilities – simple sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddPermanentAliasAndRemovalStatic() {
        // Add a permanent alias for java.util.HashMap
        ReadOptionsBuilder.addPermanentAlias(HashMap.class, "HM");
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertEquals("HM", defaults.getTypeNameAlias(HashMap.class.getName()));

        // Remove it using the pattern
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("HM");
        ReadOptions afterRemoval = ReadOptionsBuilder.getDefaultReadOptions();
        assertEquals(HashMap.class.getName(), afterRemoval.getTypeNameAlias(HashMap.class.getName()));
    }

    @Test
    public void testAddPermanentCoercedTypeStatic() {
        // Coerce java.util.LinkedList to ArrayList
        ReadOptionsBuilder.addPermanentCoercedType(LinkedList.class, ArrayList.class);
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(defaults.isClassCoerced(LinkedList.class.getName()));
        assertEquals(ArrayList.class, defaults.getCoercedClass(LinkedList.class));
    }

    @Test
    public void testAddPermanentNonReferenceableClassStatic() {
        // Add a dummy non‑referenceable class
        ReadOptionsBuilder.addPermanentNonReferenceableClass(SamplePojo.class);
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();
        assertTrue(defaults.isNonReferenceableClass(SamplePojo.class));
    }

    @Test
    public void testAddPermanentNotImportedFieldStatic() {
        // Add a field that should be ignored during import
        ReadOptionsBuilder.addPermanentNotImportedField(SamplePojo.class, "number");
        ReadOptions defaults = ReadOptionsBuilder.getDefaultReadOptions();

        // The field "number" should be filtered out from the deep field map
        Map<String, Field> fields = defaults.getDeepDeclaredFields(SamplePojo.class);
        assertFalse(fields.containsKey("number"));
        assertTrue(fields.containsKey("text"));
    }

    @Test
    public void testAddPermanentNonStandardSetterStatic() {
        // Register a non‑standard setter for SamplePojo's "text" field
        ReadOptionsBuilder.addPermanentNonStandardSetter(SamplePojo.class, "text", "setTextCustom");
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addInjectorFactory(new MethodInjectorFactory());

        ReadOptions opts = builder.build();

        // The MethodInjectorFactory should locate the custom setter name
        Map<String, Injector> injectors = opts.getDeepInjectorMap(SamplePojo.class);
        assertTrue(injectors.containsKey("text"));
        // The injector's display name should reflect the custom method name
        Injector textInjector = injectors.get("text");
        assertTrue(textInjector.getDisplayName().contains("setTextCustom"));
    }
}
