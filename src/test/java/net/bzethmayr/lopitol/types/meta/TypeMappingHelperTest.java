package net.bzethmayr.lopitol.types.meta;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.Collections.emptyMap;
import static net.bzethmayr.lopitol.types.meta.TypeMappingHelper.*;
import static net.zethmayr.fungu.CoalescenceHelper.coalesce;
import static net.zethmayr.fungu.UponHelper.upon;
import static net.zethmayr.fungu.test.TestHelper.invokeDefaultConstructor;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TypeMappingHelperTest {

    private static class Generic<T> {}

    private static class SoftBounded<T extends Generic<T>> {}

    private static class HardBounded<T extends CharSequence> {}

    private static Type firstTypeVariable(final Class<?> target) {
        return coalesce(target.getTypeParameters());
    }

    private static Stream<Arguments> vs(final Collection<Type> some, final Function<Type, Arguments> expect) {
        return some.stream().map(expect);
    }

    private static Stream<Arguments> cross(Collection<Type> from, Collection<Type> to, boolean expected) {
        return from.stream().flatMap(l -> vs(to,r -> args(l, r, expected)));
    }

    private static Type wcSuper(final Type lowerBound) {
        return wildcard(new Type[]{}, new Type[]{lowerBound});
    }

    private static Type wcExtends(final Type upperBound) {
        return wildcard(new Type[]{upperBound}, new Type[]{});
    }

    private static Arguments args(final Type left, final Type right, final boolean expected) {
        return Arguments.of(left, right, expected);
    }

    @Test
    void typeMappingHelper_whenInstantiated_throwsInstead() {

        assertThrows(UnsupportedOperationException.class, () ->
                invokeDefaultConstructor(TypeMappingHelper.class));
    }

    @Test
    void rawFromType_givenConcrete_returnsSame() {
        final Type original = String.class;

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(String.class), sameInstance(original)));
    }

    @Test
    void rawFromType_givenParameterizedClass_returnsRaw() {
        final Type original = (new TypeToken.TypeReference<List<String>>() {}).getType();

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(List.class), not(original)));
    }

    @Test
    void rawFromType_givenUnboundedTypeVariable_returnsObject() {
        final Type original = firstTypeVariable(Generic.class);

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(Object.class), not(original)));
    }

    @Test
    void rawFromType_givenSoftBoundedTypeVariable_returnsBound() {
        final Type original = firstTypeVariable(SoftBounded.class);

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(Generic.class), not(original)));
    }

    @Test
    void rawFromType_givenHardBoundedTypeVariable_returnsBound() {
        final Type original = firstTypeVariable(HardBounded.class);

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(CharSequence.class), not(original)));
    }

    @Test
    void rawFromType_givenSuperType_returnsObject() {
        final Type original = wcSuper(CharSequence.class);

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(Object.class), not(original)));
    }

    @Test
    void rawFromType_givenSubType_returnsCommonType() {
        final Type original = wcExtends(CharSequence.class);

        final Class<?> result = rawFromType(original);

        assertThat(result, allOf(is(CharSequence.class), not(original)));
    }

    @Test
    void rawFromType_givenMadeUpType_throws() {
        final Type original = mock();

        assertThrows(IllegalArgumentException.class, () -> rawFromType(original));
    }

    @Test
    void substituteTypeParameters_givenRaw_whenMapEmpty_returnsRaw() {
        final Type original = List.class;

        final Type result = TypeMappingHelper.substituteTypeParameters(original, emptyMap());

        assertThat(result, allOf(is(List.class), sameInstance(original)));
    }

    @Test
    void substituteTypeParameters_givenParameterized_whenMapEmpty_returnsParameterized() {
        final Type original = (new TypeToken.TypeReference<List<String>>() {}).getType();

        final Type result = substituteTypeParameters(original, emptyMap());

        assertThat(result, equalTo(original));
    }

    @Test
    void addTypeBindings_givenParameterized_populatesTypeMap() {
        final Type original = (new TypeToken.TypeReference<List<String>>() {}).getType();
        final Map<VarKey, Type> map = new HashMap<>();

        addTypeBindings(rawFromType(original), (ParameterizedType) original, map);

        assertThat(map, allOf(
                aMapWithSize(1),
                hasEntry(any(VarKey.class), is(String.class))
        ));
    }

    @Test
    void pickParentHop_whenNoInterfaces_picksSuperclass() {
        class Plain {}
        class Derived extends Plain {}

        assertThat(pickParentHop(Derived.class, Object.class), is(Plain.class));
        assertThat(pickParentHop(Plain.class, Object.class), is(Object.class));
    }

    @Test
    void pickParentHop_whenAnyInterface_picksInterface() {
        interface Marker {}
        class Marked implements Marker {}
        class Derived extends Marked {}
        class Remarked extends Derived implements Marker {}

        assertThat(pickParentHop(Derived.class, Marker.class), is(Marked.class));
        assertThat(pickParentHop(Marked.class, Marker.class), is(Marker.class));
        assertThat(pickParentHop(Remarked.class, Marker.class), is(Marker.class));
    }

    private static <T> ParameterizedType listOf(final Class<T> elementType) {
        return parameterized(List.class, null, elementType);
    }

    @Test
    void parameterized_producesDistinctResults() {

        final ParameterizedType listString = listOf(String.class);
        final ParameterizedType listInteger = listOf(Object.class);

        final HashSet<ParameterizedType> uniqueSet = upon(new HashSet<>(),
                s -> s.add(listString),
                s -> s.add(listInteger));
        assertThat(uniqueSet, containsInAnyOrder(listString, listInteger));
        assertThat(uniqueSet, hasSize(2));
    }

    @Test
    void wildcard_producesDistinctResults() {

        final WildcardType extendsList = wildcard(new Type[]{List.class}, new Type[]{});
        final WildcardType superList = wildcard(new Type[]{}, new Type[]{List.class});

        final HashSet<WildcardType> uniqueSet = upon(new HashSet<>(),
                s -> s.add(extendsList),
                s -> s.add(superList));
        assertThat(uniqueSet, containsInAnyOrder(extendsList, superList));
        assertThat(uniqueSet, hasSize(2));
    }

    @Test
    void genericArray_producesDistinctResults() {

        final GenericArrayType arrayListString = genericArray(listOf(String.class));
        final GenericArrayType arrayListInteger = genericArray(listOf(Integer.class));

        final HashSet<GenericArrayType> uniqueSet = upon(new HashSet<>(),
                s -> s.add(arrayListString),
                s -> s.add(arrayListInteger));
        assertThat(uniqueSet, containsInAnyOrder(arrayListString, arrayListInteger));
        assertThat(uniqueSet, hasSize(2));
    }

    @Test
    void isAssignable_nontransitiveForRaw() {
        final Type rawCollection = Collection.class;
        final Type rawSet = Set.class;
        final Type rawList = List.class;

        assertTrue(isAssignable(rawCollection, rawSet));
        assertFalse(isAssignable(rawSet, rawCollection));
        assertTrue(isAssignable(rawCollection, rawList));
        assertFalse(isAssignable(rawList, rawCollection));
        assertFalse(isAssignable(rawList, rawSet));
        assertFalse(isAssignable(rawSet, rawList));
    }

    @Test
    void isAssignable_nontransitiveForParameterized() {
        final Type rawList = List.class;
        final Type listObject = listOf(Object.class);
        final Type listString = listOf(String.class);
        final Type listInteger = listOf(Integer.class);

        assertTrue(isAssignable(rawList, listObject));
        assertTrue(isAssignable(listObject, rawList));
        assertTrue(isAssignable(rawList, listString));
        assertTrue(isAssignable(listString, rawList));
        assertTrue(isAssignable(rawList, listInteger));
        assertTrue(isAssignable(listInteger, rawList));
        assertTrue(isAssignable(listObject, listString));
        assertFalse(isAssignable(listString, listObject));
        assertTrue(isAssignable(listObject, listInteger));
        assertFalse(isAssignable(listInteger, listObject));
        assertFalse(isAssignable(listString, listInteger));
        assertFalse(isAssignable(listInteger, listString));
    }

    @Test
    void isAssignable_nontransitiveForGenericArray() {
        final GenericArrayType arraySetObject = genericArray(parameterized(Set.class, null, Object.class));
        final GenericArrayType arrayListObject = genericArray(listOf(Object.class));
        final GenericArrayType arrayListString = genericArray(listOf(String.class));
        final GenericArrayType arrayListInteger = genericArray(listOf(Integer.class));

        assertFalse(isAssignable(arraySetObject, arrayListObject));
        assertTrue(isAssignable(arrayListObject, arrayListString));
        assertFalse(isAssignable(arrayListString, arrayListObject));
        assertTrue(isAssignable(arrayListObject, arrayListInteger));
        assertFalse(isAssignable(arrayListInteger, arrayListObject));
        assertFalse(isAssignable(arrayListString, arrayListInteger));
        assertFalse(isAssignable(arrayListInteger, arrayListString));
    }

    @Test
    void isAssignable_nontransitiveForWildcard() {
        final ParameterizedType arrayListString = parameterized(ArrayList.class, null, String.class);
        final ParameterizedType collectionString = parameterized(Collection.class, null, String.class);
        final WildcardType extendsList = wildcard(new Type[]{listOf(String.class)}, new Type[]{});
        final WildcardType superList = wildcard(new Type[]{}, new Type[]{listOf(String.class)});

        assertTrue(isAssignable(extendsList, arrayListString));
        assertFalse(isAssignable(arrayListString, extendsList));
        assertTrue(isAssignable(superList, arrayListString));
        assertFalse(isAssignable(arrayListString, superList));
        assertFalse(isAssignable(extendsList, collectionString));
        assertTrue(isAssignable(collectionString, extendsList));
        assertTrue(isAssignable(extendsList, ArrayList.class));
        assertTrue(isAssignable(extendsList, List.class));
        assertFalse(isAssignable(extendsList, Collection.class));
        assertFalse(isAssignable(superList, ArrayList.class));
        assertFalse(isAssignable(superList, List.class));
        assertFalse(isAssignable(superList, Collection.class));
        assertTrue(isAssignable(superList, extendsList));
        assertFalse(isAssignable(extendsList, superList));
    }

    @Test
    void isAssignable_eitherParameterNull_throws() {
        assertThrows(NullPointerException.class, () -> isAssignable(null, Object.class));
        assertThrows(NullPointerException.class, () -> isAssignable(Object.class, null));
        assertThrows(NullPointerException.class, () -> isAssignable(null, null));
    }

    private static Stream<Arguments> mixedAssignabilityMatrix() {
        final List<Type> all = new ArrayList<>();
        final List<Type> stringAncestry = new ArrayList<>();
        final List<Type> allArrays = new ArrayList<>();
        final List<Type> fromListString = new ArrayList<>();
        final List<Type> toListString = new ArrayList<>();
        final List<Type> toArrColl = new ArrayList<>();
        final List<Type> toColl = new ArrayList<>();
        final List<Type> fromColl = new ArrayList<>();
        final List<Type> untyped = new ArrayList<>();
        final Type rawObject = upon(Object.class, all::add, untyped::add);
        final Type rawCharSequence = upon(CharSequence.class, all::add, stringAncestry::add);
        final Type rawString = upon(String.class, all::add, stringAncestry::add);
        final Type rawInteger = upon(Integer.class, all::add);
        final Type arrayObject = upon(Object[].class, all::add, allArrays::add);
        final Type arrayString = upon(String[].class, all::add, allArrays::add);
        final Type arrayInteger = upon(Integer[].class, all::add, allArrays::add);
        final Type rawCollection = upon(Collection.class, all::add, fromListString::add, toColl::add, fromColl::add);
        final Type collString = upon(parameterized(Collection.class, null, String.class), all::add, fromListString::add, toColl::add);
        final Type rawList = upon(List.class, all::add, fromListString::add, toColl::add);
        final Type listString = upon(listOf(String.class), all::add, fromListString::add, toListString::add, toColl::add);
        final Type listInteger = upon(listOf(Integer.class), all::add, toColl::add);
        final Type concreteListString = upon(parameterized(ArrayList.class, null, String.class), all::add, toListString::add, toColl::add);
        final Type setString = upon(parameterized(Set.class, null, String.class), all::add, toColl::add);
        final Type arrColl = upon(genericArray(rawCollection), all::add, allArrays::add);
        final Type arrCollString = upon(genericArray(collString), all::add, allArrays::add, toArrColl::add);
        final Type arrListString = upon(genericArray(listString), allArrays::add, toArrColl::add);
        final Type arrSetString = upon(genericArray(setString), allArrays::add, toArrColl::add);
        final Type superList = upon(wcSuper(rawList), all::add, fromListString::add);
        final Type superListString = upon(wcSuper(listString), all::add, fromListString::add, toListString::add);
        final Type superColl = upon(wcSuper(rawCollection), all::add, fromListString::add, toColl::add, fromColl::add);
        final Type superCollString = upon(wcSuper(collString), all::add, fromListString::add);
        final Type collSuperString = upon(parameterized(Collection.class, null, wcSuper(String.class)), all::add, toColl::add, fromListString::add);
        final Type superSetString = upon(wcSuper(setString), all::add);
        final Type extendsColl = upon(wcExtends(rawCollection), all::add, fromListString::add, toColl::add, fromColl::add);
        final Type extendsCharSeq = upon(wcExtends(rawCharSequence), all::add, stringAncestry::add);
        final Type extendsCollString = upon(wcExtends(collString), all::add, fromListString::add, toColl::add);
        final Type collExtendsString = upon(parameterized(Collection.class, null, wcExtends(String.class)), all::add, fromListString::add);
        final Type extendsListString = upon(wcExtends(listString), all::add, fromListString::add, toListString::add, toColl::add);
        final Type unboundedTv = upon(firstTypeVariable(Generic.class), all::add, untyped::add);
        final Type softTv = upon(firstTypeVariable(SoftBounded.class), all::add);
        final Type hardTv = upon(firstTypeVariable(HardBounded.class), all::add, stringAncestry::add);
        final Type collHardTv = upon(parameterized(Collection.class, null, hardTv), all::add, fromListString::add);
        final Type collUnbounded = upon(parameterized(Collection.class, null, unboundedTv), all::add, toColl::add, fromColl::add);
        final Type collBounded = upon(parameterized(Collection.class, null, softTv), all::add, toColl::add);
        final Type nope = upon(Void.class, all::add);
        final Type collNope = upon(parameterized(Collection.class, null, nope), all::add, toColl::add);
        final Set<Type> nonArrays = upon(new HashSet<>(all), s -> allArrays.forEach(s::remove));
        final Set<Type> nonStringys = upon(new HashSet<>(all), s -> stringAncestry.forEach(s::remove));
        final Set<Type> typed = upon(new HashSet<>(all), s -> untyped.forEach(s::remove));
        return Stream.of(
                vs(all, r -> args(rawObject, r, true)),
                vs(stringAncestry, r -> args(nope, r, false)),
                vs(toColl, r -> args(nope, r, false)),
                vs(all, t -> args(t, t, true)),
                vs(all, r -> args(unboundedTv, r, true)),
                vs(typed, r -> args(r, rawObject, false)),
                all.stream().filter(o -> o != softTv).map(r -> args(softTv, r, false)),
                vs(toListString, r -> args(collNope, r, false)),
                vs(toListString, r -> args(collBounded, r, false)),
                cross(allArrays, toColl, false),
                cross(toColl, allArrays, false),
                Stream.of(
                        args(collUnbounded, collBounded, true),
                        args(collBounded, collUnbounded, false),
                        args(collSuperString, collExtendsString, true),
                        args(collExtendsString, collSuperString, true),
                        args(collHardTv, collExtendsString, true),
                        args(collExtendsString, collHardTv, false),
                        args(collString, collSuperString, false),
                        args(collSuperString, collString, true)
                ),
                Stream.of(
                        args(rawInteger, rawString, false),
                        args(rawString, rawInteger, false),
                        args(arrayString, arrayInteger, false),
                        args(arrayInteger, arrayString, false),
                        args(arrCollString, arrListString, true),
                        args(arrListString, arrCollString, false),
                        args(arrCollString, arrSetString, true),
                        args(arrSetString, arrCollString, false)
                ),
                vs(fromListString, left -> args(left, listString, true)),
                vs(fromListString, left -> args(left, concreteListString, true)),
                vs(toListString, r -> args(listString, r, true)),
                vs(toListString,r -> args(listInteger, r, false)),
                vs(toArrColl,r -> args(arrColl, r, true)),
                vs(toColl, r -> args(rawCollection, r, true)),
                vs(toColl, left -> args(left, rawObject, false)),
                vs(fromColl,left -> args(left, rawCollection, true)),
                Stream.of(
                        args(superListString, extendsListString, true),
                        args(extendsListString, superListString, false),
                        args(superColl, superList, false),
                        args(superList, superColl, true),
                        args(superCollString, superListString, false),
                        args(superListString, superCollString, true),
                        args(superSetString, superCollString, true),
                        args(superCollString, superSetString, false),
                        args(superColl, extendsColl, true),
                        args(extendsColl, superColl, false),
                        args(superCollString, extendsCollString, true),
                        args(extendsCollString, superCollString, false)
                ),
                vs(stringAncestry, left -> args(left, rawString, true)),
                vs(stringAncestry, r -> args(softTv, r, false)),
                vs(stringAncestry, r -> args(extendsCharSeq, r, true)),
                vs(List.of(rawString, StringBuilder.class, CharSequence.class), r -> args(extendsCharSeq, r, true)),
                vs(List.of(rawString, StringBuilder.class, StringBuffer.class), left -> args(left, extendsCharSeq, false)),
                Stream.of(
                        args(extendsCharSeq, CharSequence.class, true),
                        args(extendsCharSeq, StringBuilder.class, true),
                        args(StringBuilder.class, extendsCharSeq, false),
                        args(extendsCharSeq, StringBuffer.class, true)
                ),
                vs(nonStringys, r -> args(extendsCharSeq, r, false)),
                vs(nonStringys, r -> args(hardTv, r, false)),
                vs(nonStringys, r -> args(String.class, r, false)),
                vs(allArrays, a -> args(arrayObject, a, true)),
                vs(allArrays, a -> args(a, rawObject, false)),
                vs(nonArrays, a -> args(arrayObject, a, false)),
                vs(nonArrays, a -> args(arrCollString, a, false))
        ).flatMap(s -> s);
    }

    @ParameterizedTest
    @MethodSource("mixedAssignabilityMatrix")
    void isAssignable_regressionMatrix(final Type left, final Type right, final boolean expected) {
        assertThat(isAssignable(left, right), is(expected));
    }

    @ParameterizedTest
    @MethodSource("mixedAssignabilityMatrix")
    void isAssignable_transitiveMatrix(final Type right, final Type left, final boolean speculated) {
        assertDoesNotThrow(() -> isAssignable(left, right) == speculated);
    }
}
