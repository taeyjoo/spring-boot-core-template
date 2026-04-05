package com.github.taey.web.parameter;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * ParameterMapArgumentResolver
 *
 * @author ty.joo
 * @since 2022. 8. 29.
 */
public class ParameterArgumentResolver implements HandlerMethodArgumentResolver {

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return ParameterWrapper.class.isAssignableFrom(parameter.getParameterType());
	}

	@Override
	public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
			NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
		Class<?> parameterType = parameter.getParameterType();

        if (parameterType.equals(ParameterWrapper.class)) {
    		RequestParameterAdapter reqAdapter = new RequestParameterAdapter();
    		return ParameterWrapper.builder()
    			.map(reqAdapter.convert((HttpServletRequest) webRequest.getNativeRequest())).build();
        }

		return ParameterWrapper.builder().build();
	}

}
