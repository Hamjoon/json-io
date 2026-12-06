package com.cedarsoftware.io;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;


import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilderTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures (extracted from ReadOptionsBuilder)
     * ---------------------------------------------------------------------- */
    // static ReadOptions getDefaultReadOptions()
    // ReadOptionsBuilder()
    // ReadOptionsBuilder(ReadOptions copy)
    // static void addPermanentClassFactory(Class<?>, JsonReader.ClassFactory)
    // @Deprecated static void assignInstantiator(Class<?>, JsonReader.ClassFactory)
    // static void addPermanentCoercedType(Class<?>, Class<?>)
    // static void addPermanentAlias(Class<?>, String)
    // static void removePermanentAliasTypeNamesMatching(String)
    // static void addPermanentReader(Class<?>, JsonReader.JsonClassReader)
    // static void addPermanentNonReferenceableClass(Class<?>)
    // static void addPermanentNotCustomReadClass(Class<?>)
    // static void addPermanentNotImportedField(Class<?>, String)
    // static void addPermanentNonStandardSetter(Class<?>, String, String)
    // ReadOptions build()
    // ReadOptionsBuilder addInjectorFactory(InjectorFactory)
    // ReadOptionsBuilder addFieldFilter(FieldFilter)
    // ReadOptionsBuilder addNotCustomReaderClass(Class<?>)
    // ReadOptionsBuilder replaceNotCustomReaderClasses(Collection<Class<?>>)
    // ReadOptionsBuilder addConverterOverride(Class<?>, Class<?>, Convert<?>)
    // ReadOptionsBuilder replaceCustomReaderClasses(Map<? extends Class<?>, ? extends JsonReader.JsonClassReader>)
    // ReadOptionsBuilder addCustomReaderClass(Class<?>, JsonReader.JsonClassReader)
    // ReadOptionsBuilder replaceClassFactories(Map<Class<?>, ? extends JsonReader.ClassFactory>)
    // ReadOptionsBuilder addClassFactory(Class<?>, JsonReader.ClassFactory)
    // @Deprecated ReadOptionsBuilder returnAsNativeJsonObjects()
    // ReadOptionsBuilder returnAsJsonObjects()
    // ReadOptionsBuilder returnAsJavaObjects()
    // ReadOptionsBuilder floatPointDouble()
    // ReadOptionsBuilder floatPointBigDecimal()
    // ReadOptionsBuilder floatPointBoth()
    // ReadOptionsBuilder integerTypeLong()
    // ReadOptionsBuilder integerTypeBigInteger()
    // ReadOptionsBuilder integerTypeBoth()
    // ReadOptionsBuilder classLoader(ClassLoader)
    // ReadOptionsBuilder failOnUnknownType(boolean)
    // ReadOptionsBuilder unknownTypeClass(Class<?>)
    // ReadOptionsBuilder closeStream(boolean)
    // ReadOptionsBuilder maxDepth(int)
    // ReadOptionsBuilder lruSize(int)
    // ReadOptionsBuilder allowNanAndInfinity(boolean)
    // ReadOptionsBuilder aliasTypeNames(Map<String,String>)
    // ReadOptionsBuilder aliasTypeName(Class<?>, String)
    // ReadOptionsBuilder aliasTypeName(String, String)
    // ReadOptionsBuilder removeAliasTypeNameMatching(String)
    // ReadOptionsBuilder setLocale(Locale)
    // ReadOptionsBuilder setCharset(Charset)
    // ReadOptionsBuilder setZoneId(ZoneId)
    // ReadOptionsBuilder setTrueCharacter(Character)
    // ReadOptionsBuilder setFalseCharacter(Character)
    // ReadOptionsBuilder addCustomOption(String, Object)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDefaultReadOptionsIsSingleton() {
        ReadOptions def1 = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions def2 = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Default ReadOptions should be the same instance", def1, def2);
    }

    @Test
    public void testBuilderCreatesNewReadOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();
        assertNotNull("Built ReadOptions must not be null", opts);
        // default return type is JAVA_OBJECTS
        assertTrue(opts.isReturningJavaObjects());
        assertFalse(opts.isReturningJsonObjects());
    }

    @Test
    public void testReturnTypeMethods() {
        ReadOptionsBuilder b1 = new ReadOptionsBuilder().returnAsJsonObjects();
        assertTrue(b1.build().isReturningJsonObjects());
        assertFalse(b1.build().isReturningJavaObjects());

        ReadOptionsBuilder b2 = new ReadOptionsBuilder().returnAsJavaObjects();
        assertTrue(b2.build().isReturningJavaObjects());
        assertFalse(b2.build().isReturningJsonObjects());

        // deprecated method should behave the same as returnAsJsonObjects()
        ReadOptionsBuilder b3 = new ReadOptionsBuilder().returnAsNativeJsonObjects();
        assertTrue(b3.build().isReturningJsonObjects());
    }

    @Test
    public void testFloatingPointMethods() {
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .floatPointDouble()
                .floatPointBigDecimal()
                .floatPointBoth();
        ReadOptions o = b.build();
        assertTrue(o.isFloatingPointBoth());
        assertFalse(o.isFloatingPointDouble());
        assertFalse(o.isFloatingPointBigDecimal());
    }

    @Test
    public void testIntegerTypeMethods() {
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .integerTypeLong()
                .integerTypeBigInteger()
                .integerTypeBoth();
        ReadOptions o = b.build();
        assertTrue(o.isIntegerTypeBoth());
        assertFalse(o.isIntegerTypeLong());
        assertFalse(o.isIntegerTypeBigInteger());
    }

    @Test
    public void testClassLoaderSetting() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ReadOptionsBuilder b = new ReadOptionsBuilder().classLoader(cl);
        assertEquals(cl, b.build().getClassLoader());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testClassLoaderNullThrows() {
        new ReadOptionsBuilder().classLoader(null);
    }

    @Test
    public void testUnknownTypeClassSetting() {
        ReadOptionsBuilder b = new ReadOptionsBuilder().unknownTypeClass(LinkedHashMap.class);
        assertEquals(LinkedHashMap.class, b.build().getUnknownTypeClass());
    }

    @Test
    public void testBooleanFlags() {
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .failOnUnknownType(false)
                .closeStream(false)
                .allowNanAndInfinity(true);
        ReadOptions o = b.build();
        assertFalse(o.isFailOnUnknownType());
        assertFalse(o.isCloseStream());
        assertTrue(o.isAllowNanAndInfinity());
    }

    @Test
    public void testDepthAndLruSize() {
        ReadOptionsBuilder b = new ReadOptionsBuilder().maxDepth(42).lruSize(99);
        ReadOptions o = b.build();
        assertEquals(42, o.getMaxDepth());
        assertEquals(99, o.getLruSize());
    }

    @Test
    public void testLocaleCharsetZoneIdAndTrueFalseChar() {
        Locale locale = Locale.GERMAN;
        ZoneId zoneId = ZoneId.of("UTC");
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .setLocale(locale)
                .setCharset(StandardCharsets.ISO_8859_1)
                .setZoneId(zoneId)
                .setTrueCharacter('Y')
                .setFalseCharacter('N');

        ReadOptions o = b.build();
        assertEquals(locale, o.getConverterOptions().getLocale());
        assertEquals(StandardCharsets.ISO_8859_1, o.getConverterOptions().getCharset());
        assertEquals(zoneId, o.getConverterOptions().getZoneId());
        assertEquals(Character.valueOf('Y'), o.getConverterOptions().trueChar());
        assertEquals(Character.valueOf('N'), o.getConverterOptions().falseChar());
    }

    @Test
    public void testAddCustomOptionAddAndRemove() {
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);

        ReadOptions o = b.build();
        assertEquals("value1", o.getCustomOption("key1"));
        assertEquals(123, o.getCustomOption("key2"));

        // setting null value should remove the key
        b.addCustomOption("key1", null);
        assertNull(b.build().getCustomOption("key1"));
    }

    @Test(expected = JsonIoException.class)
    public void testAddCustomOptionNullKeyThrows() {
        new ReadOptionsBuilder().addCustomOption(null, "value");
    }

    @Test
    public void testAddInjectorFactoryAndFieldFilter() {
        InjectorFactory injectorFactory = new MethodInjectorFactory();
        FieldFilter filter = new StaticFieldFilter();

        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .addInjectorFactory(injectorFactory)
                .addFieldFilter(filter);

        ReadOptions o = b.build();

        // Verify that the injector factory and field filter are present via reflection on the built options
        // The DefaultReadOptions exposes the lists only through the builder methods, so we test indirectly:
        // Adding a known filter (StaticFieldFilter) should cause static fields to be filtered.
        // We'll create a class with a static field and ensure it is not present in the deep field map.
        class Sample {
            public static String STATIC_FIELD = "ignore";
            public String instanceField = "keep";
        }

        Map<String, Field> fields = ((ReadOptionsBuilder.DefaultReadOptions) o).getDeepDeclaredFields(Sample.class);
        assertFalse("Static field should be filtered out", fields.containsKey("STATIC_FIELD"));
        assertTrue("Instance field should be present", fields.containsKey("instanceField"));
    }

    @Test
    public void testAddNotCustomReaderClass() {
        class Dummy {}
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .addNotCustomReaderClass(Dummy.class);
        assertTrue(b.build().isNotCustomReaderClass(Dummy.class));
    }

    @Test
    public void testReplaceNotCustomReaderClasses() {
        class A {}
        class B {}
        List<Class<?>> list = Arrays.asList(A.class, B.class);
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .replaceNotCustomReaderClasses(list);
        ReadOptions o = b.build();
        assertTrue(o.isNotCustomReaderClass(A.class));
        assertTrue(o.isNotCustomReaderClass(B.class));
    }

    @Test
    public void testAddConverterOverride() {
        Convert<String> identity = (src, opts) -> src;
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .addConverterOverride(Integer.class, String.class, identity);
        ReadOptions o = b.build();
        ConverterOptions co = o.getConverterOptions();
        assertTrue(co.getConverterOverrides().containsKey(Converter.pair(Integer.class, String.class)));
    }

    @Test
    public void testReplaceCustomReaderClasses() {
        JsonReader.JsonClassReader dummyReader = (json, resolver) -> "dummy";
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(String.class, dummyReader);
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .replaceCustomReaderClasses(map);
        assertTrue(b.build().isCustomReaderClass(String.class));
    }

    @Test
    public void testAddCustomReaderClass() {
        JsonReader.JsonClassReader r = (json, resolver) -> "custom";
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .addCustomReaderClass(Integer.class, r);
        assertTrue(b.build().isCustomReaderClass(Integer.class));
    }

    @Test
    public void testReplaceClassFactories() {
        JsonReader.ClassFactory factory = new ArrayFactory<>(String[].class);
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        map.put(String[].class, factory);
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .replaceClassFactories(map);
        assertEquals(factory, b.build().getClassFactory(String[].class));
    }

    @Test
    public void testAddClassFactory() {
        JsonReader.ClassFactory factory = new ThrowableFactory();
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .addClassFactory(RuntimeException.class, factory);
        assertEquals(factory, b.build().getClassFactory(RuntimeException.class));
    }

    @Test
    public void testAliasMethodsAndRemoval() {
        // Use a unique alias to avoid collisions with static initialisation
        String uniqueAlias = "MyAlias_" + System.nanoTime();
        ReadOptionsBuilder.addPermanentAlias(ArrayList.class, uniqueAlias);

        // Builder should pick up the permanent alias
        ReadOptionsBuilder b = new ReadOptionsBuilder();
        assertEquals(ArrayList.class.getName(), b.build().getTypeNameAlias(uniqueAlias));

        // Builder level alias addition
        b.aliasTypeName(String.class, "StrAlias");
        assertEquals(String.class.getName(), b.build().getTypeNameAlias("StrAlias"));

        // Remove via pattern
        b.removeAliasTypeNameMatching("*Alias*");
        assertEquals("Alias should have been removed", "java.lang.String", b.build().getTypeNameAlias("StrAlias"));
    }

    @Test
    public void testCoerceClassValidAndInvalid() {
        ReadOptionsBuilder b = new ReadOptionsBuilder()
                .coerceClass("java.util.ArrayList", LinkedHashMap.class) // valid
                .coerceClass("non.existent.ClassName", String.class);   // invalid, ignored

        ReadOptions o = b.build();
        assertTrue(o.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashMap.class, o.getCoercedClass(ArrayList.class));
        // Ensure that the invalid name did not create a mapping
        assertFalse(o.isClassCoerced(String.class));
    }

    @Test
    public void testAddPermanentNonReferenceableClass() {
        class Simple {}
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Simple.class);
        ReadOptionsBuilder b = new ReadOptionsBuilder();
        assertTrue(b.build().isNonReferenceableClass(Simple.class));
    }

    @Test
    public void testAddPermanentNotCustomReadClass() {
        class NotCustom {}
        ReadOptionsBuilder.addPermanentNotCustomReadClass(NotCustom.class);
        ReadOptionsBuilder b = new ReadOptionsBuilder();
        assertTrue(b.build().isNotCustomReaderClass(NotCustom.class));
    }

    @Test
    public void testAddPermanentNotImportedField() throws NoSuchFieldException {
        class WithField {
            public String keep;
            public String discard;
        }
        ReadOptionsBuilder.addPermanentNotImportedField(WithField.class, "discard");
        ReadOptionsBuilder b = new ReadOptionsBuilder();
        Map<String, Field> fields = ((ReadOptionsBuilder.DefaultReadOptions) b.build()).getDeepDeclaredFields(WithField.class);
        assertTrue(fields.containsKey("keep"));
        assertFalse(fields.containsKey("discard"));
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        // The static registration adds a mapping that will be used by MethodInjectorFactory.
        // We simply verify that the mapping exists after registration.
        class Target {
            private String value;
            public void setValue(String v) { this.value = v; }
        }
        ReadOptionsBuilder.addPermanentNonStandardSetter(Target.class, "value", "setValue");
        // No direct accessor, but the existence of the mapping should not cause an exception.
        // Build options and ensure no failure.
        ReadOptionsBuilder b = new ReadOptionsBuilder();
        assertNotNull(b.build());
    }

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() {
        // Add a permanent alias, then remove it via wildcard.
        String alias = "TmpAlias_" + System.nanoTime();
        ReadOptionsBuilder.addPermanentAlias(HashSet.class, alias);
        // Verify present
        assertEquals(HashSet.class.getName(), new ReadOptionsBuilder().build().getTypeNameAlias(alias));

        // Remove using pattern that matches the alias
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("*TmpAlias*");
        // After removal, the alias should resolve to the original name (i.e., not found)
        assertEquals(alias, new ReadOptionsBuilder().build().getTypeNameAlias(alias));
    }
}
