package com.github.taey.web.parameter;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.github.taey.exceptions.BaseException;

import lombok.Builder;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NonNull;

/**
 * Request parameter에 대한 wrapper class
 *
 * @author ty.joo
 * @since 2022. 8. 29.
 */
@Builder
public final class ParameterWrapper {

	@Default
	@NonNull
	@Getter
	private Map<String, Object> map = new HashMap<>();

	public <T> T transform(Class<T> targetType) {
		try {
			T targetObject = targetType.getDeclaredConstructor().newInstance();
			Field[] fields = targetType.getDeclaredFields();

			for (Field field : fields) {
				String key = field.getName();
				if (map.containsKey(key)) {
					Object obj = map.get(key);
					if (obj == null) {
						continue;
					}
					field.setAccessible(true);
					if (int.class == field.getType()) {
						if (obj instanceof Integer) {
							field.setInt(targetObject, (Integer) obj);
						} else {
							field.setInt(targetObject, Integer.parseInt((String) obj));
						}
					} else if (byte.class == field.getType()) {
						if (obj instanceof Byte) {
							field.setByte(targetObject, (Byte) obj);
						} else {
							field.setByte(targetObject, Byte.parseByte((String) obj));
						}
					} else if (long.class == field.getType()) {
						if (obj instanceof Long) {
							field.setLong(targetObject, (Long) obj);
						} else {
							field.setLong(targetObject, Long.parseLong((String) obj));
						}
					} else if (double.class == field.getType()) {
						if (obj instanceof Double) {
							field.setDouble(targetObject, (Double) obj);
						} else {
							field.setDouble(targetObject, Double.parseDouble((String) obj));
						}
					} else if (float.class == field.getType()) {
						if (obj instanceof Float) {
							field.setFloat(targetObject, (Float) obj);
						} else {
							field.setFloat(targetObject, Float.parseFloat((String) obj));
						}
					} else if (char.class == field.getType()) {
						field.setChar(targetObject, (Character) obj);
					} else if (Date.class == field.getType()) {
						field.set(targetObject, new Date(Long.parseLong((String) obj)));
					} else if (String.class == field.getType()) {
						field.set(targetObject, (String) obj);
					} else {
						field.set(targetObject, map.get(key));
					}
				}
			}
			return targetObject;
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException |
				InvocationTargetException | NoSuchMethodException | SecurityException e) {
			throw new BaseException(e);
		}
	}

	public String toString() {
		return new StringBuilder().append(map.toString()).toString();
	}

	/**
	 * @return
	 * @see Map#size()
	 */
	public int size() {
		return map.size();
	}

	/**
	 * @return
	 * @see Map#isEmpty()
	 */
	public boolean isEmpty() {
		return map.isEmpty();
	}

	/**
	 * @param key
	 * @return
	 * @see Map#containsKey(Object)
	 */
	public boolean containsKey(Object key) {
		return map.containsKey(key);
	}

	/**
	 * @param value
	 * @return
	 * @see Map#containsValue(Object)
	 */
	public boolean containsValue(Object value) {
		return map.containsValue(value);
	}

	/**
	 * @param key
	 * @return
	 * @see Map#get(Object)
	 */
	public Object get(Object key) {
		return map.get(key);
	}

	/**
	 * @param key
	 * @param value
	 * @return
	 * @see Map#put(Object, Object)
	 */
	public Object put(String key, Object value) {
		return map.put(key, value);
	}

	/**
	 * @param key
	 * @return
	 * @see Map#remove(Object)
	 */
	public Object remove(Object key) {
		return map.remove(key);
	}

	/**
	 * @param m
	 * @see Map#putAll(Map)
	 */
	public void putAll(Map<? extends String, ? extends Object> m) {
		map.putAll(m);
	}

	/**
	 *
	 * @see Map#clear()
	 */
	public void clear() {
		map.clear();
	}

	/**
	 * @return
	 * @see Map#keySet()
	 */
	public Set<String> keySet() {
		return map.keySet();
	}

	/**
	 * @return
	 * @see Map#values()
	 */
	public Collection<Object> values() {
		return map.values();
	}

	/**
	 * @return
	 * @see Map#entrySet()
	 */
	public Set<Entry<String, Object>> entrySet() {
		return map.entrySet();
	}

	/**
	 * @param o
	 * @return
	 * @see Map#equals(Object)
	 */
	public boolean equals(Object o) {
		return map.equals(o);
	}

	/**
	 * @return
	 * @see Map#hashCode()
	 */
	public int hashCode() {
		return map.hashCode();
	}

	/**
	 * @param key
	 * @param defaultValue
	 * @return
	 * @see Map#getOrDefault(Object, Object)
	 */
	public Object getOrDefault(Object key, Object defaultValue) {
		return map.getOrDefault(key, defaultValue);
	}

	/**
	 * @param action
	 * @see Map#forEach(BiConsumer)
	 */
	public void forEach(BiConsumer<? super String, ? super Object> action) {
		map.forEach(action);
	}

	/**
	 * @param function
	 * @see Map#replaceAll(BiFunction)
	 */
	public void replaceAll(BiFunction<? super String, ? super Object, ? extends Object> function) {
		map.replaceAll(function);
	}

	/**
	 * @param key
	 * @param value
	 * @return
	 * @see Map#putIfAbsent(Object, Object)
	 */
	public Object putIfAbsent(String key, Object value) {
		return map.putIfAbsent(key, value);
	}

	/**
	 * @param key
	 * @param value
	 * @return
	 * @see Map#remove(Object, Object)
	 */
	public boolean remove(Object key, Object value) {
		return map.remove(key, value);
	}

	/**
	 * @param key
	 * @param oldValue
	 * @param newValue
	 * @return
	 * @see Map#replace(Object, Object,
	 *      Object)
	 */
	public boolean replace(String key, Object oldValue, Object newValue) {
		return map.replace(key, oldValue, newValue);
	}

	/**
	 * @param key
	 * @param value
	 * @return
	 * @see Map#replace(Object, Object)
	 */
	public Object replace(String key, Object value) {
		return map.replace(key, value);
	}

	/**
	 * @param key
	 * @param mappingFunction
	 * @return
	 * @see Map#computeIfAbsent(Object,
	 *      Function)
	 */
	public Object computeIfAbsent(String key, Function<? super String, ? extends Object> mappingFunction) {
		return map.computeIfAbsent(key, mappingFunction);
	}

	/**
	 * @param key
	 * @param remappingFunction
	 * @return
	 * @see Map#computeIfPresent(Object,
	 *      BiFunction)
	 */
	public Object computeIfPresent(String key,
			BiFunction<? super String, ? super Object, ? extends Object> remappingFunction) {
		return map.computeIfPresent(key, remappingFunction);
	}

	/**
	 * @param key
	 * @param remappingFunction
	 * @return
	 * @see Map#compute(Object, BiFunction)
	 */
	public Object compute(String key, BiFunction<? super String, ? super Object, ? extends Object> remappingFunction) {
		return map.compute(key, remappingFunction);
	}

	/**
	 * @param key
	 * @param value
	 * @param remappingFunction
	 * @return
	 * @see Map#merge(Object, Object,
	 *      BiFunction)
	 */
	public Object merge(String key, Object value,
			BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
		return map.merge(key, value, remappingFunction);
	}
}
