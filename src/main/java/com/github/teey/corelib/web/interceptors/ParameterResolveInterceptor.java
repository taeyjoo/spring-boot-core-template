package com.github.teey.corelib.web.interceptors;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.Nullable;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import com.github.teey.corelib.utils.FavoriteUtil;
import com.github.teey.corelib.web.context.RequestParameterPlaceHolder;

/**
 * 글로벌 스코프의 Parameter를 처리하기 위한 Interceptor
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
public class ParameterResolveInterceptor implements AsyncHandlerInterceptor {

	/*
	 * This implementation always returns {@code true}.
	 */
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {

		Integer pageNum = FavoriteUtil.ifNotNumericToZero(request.getParameter(RequestParameterPlaceHolder.PAGE_NUM));
		Integer pageRows = FavoriteUtil.ifNotNumericToZero(request.getParameter(RequestParameterPlaceHolder.PAGE_ROWS));
		String clientIp = request.getHeader("X-FORWARDED-FOR") == null? request.getRemoteAddr() : request.getHeader("X-FORWARDED-FOR");

		Map<String, Object> globalParameterMap = new ConcurrentHashMap<>();
		globalParameterMap.put(RequestParameterPlaceHolder.PAGE_NUM, pageNum);
		globalParameterMap.put(RequestParameterPlaceHolder.PAGE_ROWS, pageRows);
		globalParameterMap.put(RequestParameterPlaceHolder.CLIENT_IP, clientIp);
		RequestParameterPlaceHolder.set(globalParameterMap);

		return true;
	}

	/*
	 * This implementation is empty.
	 */
	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable ModelAndView modelAndView) throws Exception {

		RequestParameterPlaceHolder.remove();
	}

}
