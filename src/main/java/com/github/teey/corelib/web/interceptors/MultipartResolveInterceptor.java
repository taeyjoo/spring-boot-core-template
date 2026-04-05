package com.github.teey.corelib.web.interceptors;

import com.github.teey.corelib.exceptions.BaseException;
import com.github.teey.corelib.exceptions.MimetypeException;
import org.apache.tika.Tika;
import org.springframework.http.MediaType;
import org.springframework.lang.Nullable;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.multipart.MultipartRequest;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Multipart 요청 시 처리를 위한 Interceptor
 *
 * @author ty.joo
 * @since 2022. 10. 31.
 */
public class MultipartResolveInterceptor implements AsyncHandlerInterceptor {

	private final String[] allowMimetypes;

	public MultipartResolveInterceptor(String[] allowMimetypes) {
		this.allowMimetypes = allowMimetypes;
	}

	/*
	 * This implementation always returns {@code true}.
	 */
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		String contentType = request.getContentType();
		if (contentType != null && contentType.contains(MediaType.MULTIPART_FORM_DATA_VALUE)) {
			Map<String, Object> errorMap = new HashMap<>();
			MultipartRequest multipartRequest = (MultipartRequest) request;
			multipartRequest.getFileMap().forEach((name, file) -> {
				try {
					if (isBlock(new Tika().detect(file.getInputStream()))) {
						errorMap.put(name, file.getOriginalFilename());
					}
				} catch (IOException e) {
					throw new BaseException(e);
				}
			});
			if (!errorMap.isEmpty()) {
				MimetypeException exception = new MimetypeException();
				exception.getErrors().putAll(errorMap);
				throw exception;
			}
		}
		return true;
	}

	/*
	 * This implementation is empty.
	 */
	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable ModelAndView modelAndView) throws Exception {

	}

	/*
	 * 해당 파일의 타입이 Block 되어야 할 것인지 판단함
	 */
	private boolean isBlock(String type) {
		if (allowMimetypes == null) {
			return true;
		}
		AntPathMatcher antPathMatcher = new AntPathMatcher();
		boolean result = true;
		for(String mimetype : allowMimetypes) {
			if (antPathMatcher.match(mimetype, type)) {
				result = false;
				break;
			}
		}
		return result;
	}
}
