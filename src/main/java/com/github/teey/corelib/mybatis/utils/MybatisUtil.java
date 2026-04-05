package com.github.teey.corelib.mybatis.utils;

import java.lang.reflect.Field;
import java.util.Map;

import org.apache.ibatis.mapping.BoundSql;

import com.github.teey.corelib.exceptions.BaseException;

/**
 * Mybatis 관련 Utility
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
public class MybatisUtil {

	private MybatisUtil() {
		throw new IllegalStateException("Utility class");
	}


	/**
	 * Additional parameter를 copy
	 *
	 * @param source
	 * @param target
	 */
	public static void copyAdditionalParameter (BoundSql source, BoundSql target) {
		Map<String, Object> additionalParamMap = getAdditionalParamMap(source);
	    if (additionalParamMap != null) {
	    	additionalParamMap.forEach(target::setAdditionalParameter);
	    }
	}

	/**
	 * Additional parameter를 Map으로 리턴함
	 *
	 * @param source
	 * @return Additional parameter 정보
	 */
	@SuppressWarnings("unchecked")
	public static Map<String, Object> getAdditionalParamMap (BoundSql source) {
		try {
			Field additionalParametersField = BoundSql.class.getDeclaredField("additionalParameters");
	        additionalParametersField.setAccessible(true);

	        return (Map<String, Object>) additionalParametersField.get(source);
		} catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException e) {
			throw new BaseException(e);
		}
	}
}
