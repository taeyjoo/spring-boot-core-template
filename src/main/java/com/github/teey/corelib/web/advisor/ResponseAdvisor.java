package com.github.teey.corelib.web.advisor;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.mybatis.wrappers.PageResult;
import com.github.teey.corelib.utils.FavoriteUtil;
import com.github.teey.corelib.web.properties.WebConfigProperties;
import com.github.teey.corelib.web.response.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.List;

/**
 * ResponseBody(Json) 타입의 응답이 있기 전 실행 클래스
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Slf4j
@ControllerAdvice
public class ResponseAdvisor implements ResponseBodyAdvice<Object> {

	@Value("${server.servlet.context-path:}")
	private String contextPath;

	@Autowired
	private WebConfigProperties webConfigProperties;

	@Override
	public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
			Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request,
			ServerHttpResponse response) {

		String path = FavoriteUtil.removeStartWith(request.getURI().getPath(), contextPath);
		if (isApplyRestServiceContentType(selectedContentType) && isApplyRestServicePattern(path)) {
			if (body == null) {
				return DataViewWrapper.builder()
						.result(CommonResult.REQUEST_SUCCESS)
						.data(body).build();

			} else if (body.getClass() == PageViewWrapper.class || body.getClass() == DataViewWrapper.class
						|| body.getClass() == ErrorViewWrapper.class || body.getClass() == NoDataViewWrapper.class) {
				return body;

			} else if (body.getClass() == PageResult.class) {
				PageResult<?> result = (PageResult<?>) body;
				return PageViewWrapper.builder()
							.result(CommonResult.REQUEST_SUCCESS)
							.data(ListData.builder()
										.pageData(PageData.builder()
														.pageNum(result.getPageNum())
														.pageRows(result.getPageRows())
														.totalCnt(result.getTotalCnt())
														.build())
										.list((List<Object>) result)
										.build()).build();

			} else {
				if(!(body instanceof String)) {
					return DataViewWrapper.builder()
							.result(CommonResult.REQUEST_SUCCESS)
							.data(body).build();
				}
			}
		}
		return body;
	}

	/*
	 * Request URI가 Rest API의 패턴과 일치하는지 여부를 리턴
	 */
	private boolean isApplyRestServicePattern(String path) {
		if (webConfigProperties == null) {
			return false;
		}
		AntPathMatcher antPathMatcher = new AntPathMatcher();
		String[] applyRestPatterns = webConfigProperties.getApplyRestPatterns();
		String[] skipRestPatterns = webConfigProperties.getSkipRestPatterns();
		boolean result = false;
		if (applyRestPatterns != null) {
			for(String pattern : applyRestPatterns) {
				if (antPathMatcher.match(pattern, path)) {
					result = true;
					break;
				}
			}
		}
		if (skipRestPatterns != null) {
			for(String pattern : skipRestPatterns) {
				if (antPathMatcher.match(pattern, path)) {
					result = false;
					break;
				}
			}
		}
		return result;
	}

	private boolean isApplyRestServiceContentType(MediaType selectedContentType) {
		if (selectedContentType == null) {
			return false;
		}

		return selectedContentType.includes(MediaType.APPLICATION_JSON) ||
				selectedContentType.includes(MediaType.TEXT_PLAIN);
	}
}
