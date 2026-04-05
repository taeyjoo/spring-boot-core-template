package com.github.taey.web.parameter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.taey.exceptions.BaseException;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static com.github.taey.web.utils.WebUtil.isJsonType;

/**
 * Request Parameter를 {@link ParameterWrapper} 로 변환 <br>
 * GET 요청 시에만 정상 동작함
 *
 * @author ty.joo
 * @since 2022. 8. 29.
 */
public class RequestParameterAdapter {

	private static final String DATA = "data";

	/**
	 * Request Parameter를 Map으로 변환
	 *
	 * @return Map<String, Object>
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Object> convert(HttpServletRequest nativeRequest) {

		Map<String, String[]> map = nativeRequest.getParameterMap();
		final Map<String, Object> returnMap = new HashMap<>();
		map.forEach((key,values) -> {
			if(key != null && !"".equals(key)){
				setReturnMap(returnMap, key, values);
			}
		});
		return (returnMap.containsKey(DATA))? (Map<String, Object>) returnMap.get(DATA) : returnMap;
	}

	/*
	 * Value의 Json 여부 확인 후 파라미터로 넘어온 map에 값을 put함
	 */
	private void setReturnMap(final Map<String, Object> returnMap, final String key, final String[] values) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			String value = StringUtils.arrayToCommaDelimitedString(values);
			if(isJsonType(key) || isJsonType(value)) {
				if(StringUtils.hasText(value)){
					returnMap.put(DATA, mapper.readValue(value, Map.class));
				} else {
					returnMap.put(DATA, mapper.readValue(key, Map.class));
				}
			} else {
				returnMap.put(key,  value);
			}
		} catch (IOException e) {
			throw new BaseException(e);
		}
	}
}
