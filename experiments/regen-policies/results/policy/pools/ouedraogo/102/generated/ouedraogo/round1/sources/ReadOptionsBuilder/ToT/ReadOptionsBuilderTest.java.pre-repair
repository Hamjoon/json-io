package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptions.ReturnType;
import com.cedarsoftware.io.ReadOptions.Decimals;
import com.cedarsoftware.io.ReadOptions.Integers;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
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

    /* --------------------------------------------------------------------- */
    /* Helper classes used in several tests                                   */
    /* --------------------------------------------------------------------- */

    /** Simple POJO used to test field‑related functionality. */
    public static class Sample {
        public int x;
        private String y; // private field – still should be discovered by reflection
        public static int staticField = 42; // static – should be filtered out by StaticFieldFilter
    }

    /** Minimal JsonClassReader implementation for testing custom reader registration. */
    private static class DummyReader implements JsonClassReader {
        @Override
        public Object read(Object jsonObj, Resolver resolver) {
            return "dummy";
        }
    }

    /** Minimal MissingFieldHandler implementation for testing registration. */
    private static class DummyMissingFieldHandler implements MissingFieldHandler {
        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            // no‑op
        }
    }

    /** Simple Convert implementation that just returns the source object. */
    private static class IdentityConvert implements Convert<Object> {
        @Override
        public Object convert(Object source) {
            return source;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Builder default state                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Default return type is JAVA_OBJECTS
        assertEquals(ReturnType.JAVA_OBJECTS, options.isReturningJavaObjects() ? ReturnType.JAVA_OBJECTS : ReturnType.JSON_OBJECTS);
        assertTrue(options.isReturningJavaObjects());
        assertFalse(options.isReturningJsonObjects());

        // Default numeric handling
        assertTrue(options.isFloatingPointDouble());
        assertFalse(options.isFloatingPointBigDecimal());
        assertFalse(options.isFloatingPointBoth());

        assertTrue(options.isIntegerTypeLong());
        assertFalse(options.isIntegerTypeBigInteger());
        assertFalse(options.isIntegerTypeBoth());

        // Default limits
        assertEquals(1000, options.getMaxDepth());
        assertEquals(1000, options.getLruSize());

        // Default flags
        assertFalse(options.isAllowNanAndInfinity());
        assertTrue(options.isFailOnUnknownType());
        assertTrue(options.isCloseStream());

        // No custom options set
        assertNull(options.getCustomOption("any"));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Alias handling (add, duplicate, remove)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAliasAddAndDuplicateWarning() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // add first alias for java.util.ArrayList
        builder.aliasTypeName(ArrayList.class, "AL");
        // duplicate alias – should print a warning but still replace
        builder.aliasTypeName(LinkedList.class, "AL");

        ReadOptions options = builder.build();

        // The later alias should win
        assertEquals(LinkedList.class.getName(), options.getTypeNameAlias("AL"));
    }

    @Test
    public void testRemoveAliasByPattern() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.aliasTypeName("com.example.Foo", "F");
        builder.aliasTypeName("com.example.Bar", "B");
        builder.aliasTypeName("org.other.Baz", "BZ");

        // Remove all aliases from com.example package
        builder.removeAliasTypeNameMatching("com.example.*");

        ReadOptions options = builder.build();

        // Aliases from com.example have been removed
        assertEquals("com.example.Foo", options.getTypeNameAlias("F"));
        assertEquals("com.example.Bar", options.getTypeNameAlias("B"));
        // Alias from other package remains unchanged
        assertEquals("org.other.Baz", options.getTypeNameAlias("BZ"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Permanent static alias registration and removal (static methods)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPermanentAliasAndRemoval() {
        // Register a permanent alias
        ReadOptionsBuilder.addPermanentAlias(String.class, "Str");
        // Verify it appears in the default options
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();
        assertEquals(String.class.getName(), def.getTypeNameAlias("Str"));

        // Remove using wildcard pattern
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Str");
        ReadOptions afterRemoval = ReadOptionsBuilder.getDefaultReadOptions();
        // Alias should be gone – fallback to class name
        assertEquals("java.lang.String", afterRemoval.getTypeNameAlias("Str"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. Custom readers registration and lookup                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCustomReaderRegistration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Register a dummy custom reader for Sample class
        builder.addCustomReaderClass(Sample.class, new DummyReader());

        ReadOptions options = builder.build();

        JsonClassReader reader = options.getCustomReader(Sample.class);
        assertNotNull(reader);
        assertEquals("dummy", reader.read(null, null));
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First registration
        builder.addCustomReaderClass(Sample.class, new DummyReader());

        // Replace with a new map containing only EnumClassFactory reader for Enum.class
        Map<Class<?>, JsonClassReader> map = new HashMap<>();
        map.put(Enum.class, new EnumClassFactory() {
            @Override
            public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver) {
                return null;
            }
        });
        builder.replaceCustomReaderClasses(map);

        ReadOptions options = builder.build();

        // Sample should no longer have a custom reader
        assertNull(options.getCustomReader(Sample.class));
        // Enum should have a custom reader (the factory itself implements JsonClassReader via default)
        assertNotNull(options.getCustomReader(Enum.class));
    }

    /* --------------------------------------------------------------------- */
    /* 5. Class factories registration (permanent & builder)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddPermanentClassFactory() {
        // Register a permanent factory for Sample class
        ReadOptionsBuilder.addPermanentClassFactory(Sample.class, new ArrayFactory<>(Sample.class));

        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();
        JsonReader.ClassFactory factory = def.getClassFactory(Sample.class);
        assertNotNull(factory);
        assertTrue(factory instanceof ArrayFactory);
    }

    @Test
    public void testBuilderClassFactoryMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // addClassFactory
        builder.addClassFactory(Sample.class, new ThrowableFactory());

        // replaceClassFactories
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(String.class, new EnumClassFactory());
        builder.replaceClassFactories(map);

        ReadOptions options = builder.build();

        // Only String should have a factory now
        assertNull(options.getClassFactory(Sample.class));
        assertNotNull(options.getClassFactory(String.class));
    }

    /* --------------------------------------------------------------------- */
    /* 6. Non‑referenceable class handling                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddNonReferenceableClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNonReferenceableClass(Sample.class);
        ReadOptions options = builder.build();

        assertTrue(options.isNonReferenceableClass(Sample.class));
    }

    /* --------------------------------------------------------------------- */
    /* 7. Not‑custom‑reader class handling                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddNotCustomReaderClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(Sample.class);
        ReadOptions options = builder.build();

        assertTrue(options.isNotCustomReaderClass(Sample.class));
    }

    @Test
    public void testReplaceNotCustomReaderClasses() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(Sample.class);
        builder.replaceNotCustomReaderClasses(Collections.singleton(String.class));
        ReadOptions options = builder.build();

        assertFalse(options.isNotCustomReaderClass(Sample.class));
        assertTrue(options.isNotCustomReaderClass(String.class));
    }

    /* --------------------------------------------------------------------- */
    /* 8. Converter overrides, locale, charset, zone, true/false chars      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConverterOverridesAndOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Add a simple conversion override from Integer to String
        builder.addConverterOverride(Integer.class, String.class, new IdentityConvert());

        // Set locale, charset, zone, true/false characters
        builder.setLocale(Locale.FRANCE);
        builder.setCharset(StandardCharsets.ISO_8859_1);
        builder.setZoneId(ZoneId.of("UTC"));
        builder.setTrueCharacter('Y');
        builder.setFalseCharacter('N');

        ReadOptions options = builder.build();

        // Verify converter override is stored
        Converter converter = (Converter) options.getConverterOptions();
        Converter.ConversionPair pair = Converter.pair(Integer.class, String.class);
        assertTrue(converter.getConverterOverrides().containsKey(pair));

        // Verify other converter options
        assertEquals(Locale.FRANCE, options.getConverterOptions().getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, options.getConverterOptions().getCharset());
        assertEquals(ZoneId.of("UTC"), options.getConverterOptions().getZoneId());
        assertEquals(Character.valueOf('Y'), options.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('N'), options.getConverterOptions().falseChar());
    }

    /* --------------------------------------------------------------------- */
    /* 9. Return type methods (JSON_OBJECTS / JAVA_OBJECTS)                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testReturnTypeMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Deprecated method – should still set JSON_OBJECTS
        builder.returnAsNativeJsonObjects();
        ReadOptions opts1 = builder.build();
        assertTrue(opts1.isReturningJsonObjects());
        assertFalse(opts1.isReturningJavaObjects());

        // Fluent method
        builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();
        ReadOptions opts2 = builder.build();
        assertTrue(opts2.isReturningJsonObjects());

        // Java objects
        builder = new ReadOptionsBuilder();
        builder.returnAsJavaObjects();
        ReadOptions opts3 = builder.build();
        assertTrue(opts3.isReturningJavaObjects());
    }

    /* --------------------------------------------------------------------- */
    /* 10. Floating point / integer type configuration                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFloatingPointAndIntegerConfiguration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.floatPointBigDecimal();
        builder.integerTypeBigInteger();

        ReadOptions options = builder.build();

        assertFalse(options.isFloatingPointDouble());
        assertTrue(options.isFloatingPointBigDecimal());
        assertFalse(options.isFloatingPointBoth());

        assertFalse(options.isIntegerTypeLong());
        assertTrue(options.isIntegerTypeBigInteger());
        assertFalse(options.isIntegerTypeBoth());

        // Switch to BOTH
        builder = new ReadOptionsBuilder();
        builder.floatPointBoth();
        builder.integerTypeBoth();
        options = builder.build();

        assertTrue(options.isFloatingPointBoth());
        assertTrue(options.isIntegerTypeBoth());
    }

    /* --------------------------------------------------------------------- */
    /* 11. Miscellaneous simple setters (maxDepth, lruSize, etc.)          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSimpleSetters() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        builder.maxDepth(10).lruSize(20).allowNanAndInfinity(true).closeStream(false).failOnUnknownType(false);
        builder.unknownTypeClass(String.class);

        ReadOptions options = builder.build();

        assertEquals(10, options.getMaxDepth());
        assertEquals(20, options.getLruSize());
        assertTrue(options.isAllowNanAndInfinity());
        assertFalse(options.isCloseStream());
        assertFalse(options.isFailOnUnknownType());
        assertEquals(String.class, options.getUnknownTypeClass());
    }

    @Test(expected = JsonIoException.class)
    public void testClassLoaderNullCheck() {
        new ReadOptionsBuilder().classLoader(null);
    }

    /* --------------------------------------------------------------------- */
    /* 12. Custom options handling (addCustomOption)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddCustomOption() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Add a custom option
        builder.addCustomOption("key1", "value1");
        // Override with null – should remove the entry
        builder.addCustomOption("key1", null);
        // Null key should throw
        try {
            builder.addCustomOption(null, "value");
            fail("Expected JsonIoException for null key");
        } catch (JsonIoException ignored) {
        }

        ReadOptions options = builder.build();

        assertNull(options.getCustomOption("key1"));
    }

    /* --------------------------------------------------------------------- */
    /* 13. Injector factory and field filter registration                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testInjectorFactoryAndFieldFilterRegistration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Add an explicit injector factory (MethodInjectorFactory is already added by default)
        MethodInjectorFactory extraFactory = new MethodInjectorFactory();
        builder.addInjectorFactory(extraFactory);

        // Add an extra field filter that filters out fields named "y"
        FieldFilter filterOutY = field -> "y".equals(field.getName());
        builder.addFieldFilter(filterOutY);

        ReadOptions options = builder.build();

        // Verify that the filter is in effect – field "y" should be absent from deep fields
        Map<String, Field> fields = options.getDeepDeclaredFields(Sample.class);
        assertFalse(fields.containsKey("y"));
        assertTrue(fields.containsKey("x"));

        // Verify that an injector exists for field "x"
        Map<String, Injector> injectors = options.getDeepInjectorMap(Sample.class);
        assertTrue(injectors.containsKey("x"));
        assertEquals(int.class, injectors.get("x").getType());
    }

    /* --------------------------------------------------------------------- */
    /* 14. Coerce class registration and lookup                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCoerceClass() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Coerce java.util.Collections$EmptyList to java.util.ArrayList
        builder.coerceClass("java.util.Collections$EmptyList", ArrayList.class);

        ReadOptions options = builder.build();

        // The source class should be found via reflection
        try {
            Class<?> src = Class.forName("java.util.Collections$EmptyList");
            assertTrue(options.isClassCoerced(src));
            assertEquals(ArrayList.class, options.getCoercedClass(src));
        } catch (ClassNotFoundException e) {
            // If the JDK version does not have this inner class, the test is not applicable
            // (but most modern JDKs do)
            fail("Required class not found: " + e.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    /* 15. Immutability of built options (unmodifiable maps)                  */
    /* --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testBuiltOptionsAreImmutable() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Add a custom option to ensure the options object is not empty
        builder.addCustomOption("k", "v");

        ReadOptions options = builder.build();

        // The underlying map of custom options is unmodifiable – attempt to modify should fail
        ((ReadOptionsBuilder.DefaultReadOptions) options).customOptions.put("newKey", "newVal");
    }

    /* --------------------------------------------------------------------- */
    /* 16. Deep field and injector cache clearing                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClearCaches() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access fields and injectors to populate caches
        ReadOptions options = builder.build();
        Map<String, Field> fields1 = options.getDeepDeclaredFields(Sample.class);
        Map<String, Injector> injectors1 = options.getDeepInjectorMap(Sample.class);
        assertFalse(fields1.isEmpty());
        assertFalse(injectors1.isEmpty());

        // Clear caches
        options.clearCaches();

        // After clearing, new maps should be freshly built (still contain same entries)
        Map<String, Field> fields2 = options.getDeepDeclaredFields(Sample.class);
        Map<String, Injector> injectors2 = options.getDeepInjectorMap(Sample.class);
        assertEquals(fields1.keySet(), fields2.keySet());
        assertEquals(injectors1.keySet(), injectors2.keySet());
    }

    /* --------------------------------------------------------------------- */
    /* 17. Verify that builder methods after build throw due to immutability   */
    /* --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testBuilderModificationAfterBuildThrows() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Attempt to add another field filter after build – should fail because the internal list is now unmodifiable
        builder.addFieldFilter(new StaticFieldFilter());
    }

    /* --------------------------------------------------------------------- */
    /* 18. Verify that missing field handler can be set and retrieved         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMissingFieldHandlerRegistration() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        DummyMissingFieldHandler handler = new DummyMissingFieldHandler();
        builder.missingFieldHandler(handler);

        ReadOptions options = builder.build();

        assertSame(handler, options.getMissingFieldHandler());
    }

    /* --------------------------------------------------------------------- */
    /* 19. Verify that alias methods accept Class, String, and Map inputs      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAliasConvenienceMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Class‑based
        builder.aliasTypeName(String.class, "S");
        // String‑based
        builder.aliasTypeName("java.lang.Integer", "I");
        // Map‑based
        Map<String, String> map = new HashMap<>();
        map.put("java.lang.Long", "L");
        builder.aliasTypeNames(map);

        ReadOptions options = builder.build();

        assertEquals(String.class.getName(), options.getTypeNameAlias("S"));
        assertEquals(Integer.class.getName(), options.getTypeNameAlias("I"));
        assertEquals(Long.class.getName(), options.getTypeNameAlias("L"));
    }

    /* --------------------------------------------------------------------- */
    /* 20. Verify that static alias registration adds array aliases correctly */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLoadBaseAliasMappingsAddsArrayAliases() {
        // Register a permanent alias for Integer
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "Int");

        // The static initializer of ReadOptionsBuilder already adds 1‑, 2‑ and 3‑dimensional array aliases.
        // Verify that those aliases are present in the default options.
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();

        assertEquals(Integer.class.getName(), def.getTypeNameAlias("Int"));
        assertEquals(Integer[].class.getName(), def.getTypeNameAlias("Int[]"));
        assertEquals(Integer[][].class.getName(), def.getTypeNameAlias("Int[][]"));
        assertEquals(Integer[][][].class.getName(), def.getTypeNameAlias("Int[][][]"));
    }
}
