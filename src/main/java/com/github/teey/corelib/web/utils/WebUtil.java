package com.github.taey.web.utils;

import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Web 관련 Util
 *
 * @author ty.joo
 * @since 2022. 08. 29.
 */
@Slf4j
public class WebUtil {

	public static final String XML_HTTP_REQUEST = "XMLHttpRequest";
	public static final String X_REQUESTED_WITH = "x-requested-with";
	public static final String ACCEPT = "accept";

	private WebUtil() {
		throw new IllegalStateException("Utility class");
	}

	/**
	 * file 명에 따라 MediaType을 리턴함
	 *
	 * @param request
	 * @param fileName
	 * @return
	 */
	public static MediaType getMimeTypeByFileName(HttpServletRequest request, String fileName) {
		String mineType = request.getServletContext().getMimeType(fileName);

		if (mineType == null) {
			return MediaType.APPLICATION_OCTET_STREAM;
		} else {
			return MediaType.parseMediaType(mineType);
		}
	}

	/**
	 * Request Header를 확인하여 AJAX 호출 여부 리턴
	 *
	 * @param request
	 * @return Boolean
	 */
	public static Boolean isAjaxRequest(HttpServletRequest request) {
		String accept = request.getHeader(ACCEPT);
		return XML_HTTP_REQUEST.equals(request.getHeader(X_REQUESTED_WITH))
				|| accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE);
	}

	/**
	 * value의 Json 여부를 확인함
	 *
	 * @param value
	 * @return
	 */
	public static boolean isJsonType(String value) {
		try {
			Object json = new JSONTokener(value).nextValue();
			return (json instanceof JSONObject || json instanceof JSONArray);
		} catch (JSONException e) {
			return false;
		}
	}

	/**
	 * 파일 다운로드를 위한 ResponseEntity 생성
	 *
	 * @param request
	 * @param fileName
	 * @param inputStream
	 * @return
	 */
	public static ResponseEntity<InputStreamResource> createBinaryResponseEntity(HttpServletRequest request,
																				 String fileName, ResponseInputStream<GetObjectResponse> inputStream) {

		return ResponseEntity.ok().contentType(getMimeTypeByFileName(request, fileName))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
				.header(HttpHeaders.CONTENT_ENCODING, "binary").body(new InputStreamResource(inputStream));
	}

	/**
	 * 화면 에러 시 로직 처리
	 *
	 * @param response
	 * @param targetPage
	 */
	public static void resolveErrorPage(HttpServletRequest request, HttpServletResponse response,
										HttpStatus status, String targetPage) {
		try {
			String contextPath = request.getContextPath();
			if (StringUtils.hasText(targetPage)) {
				response.sendRedirect(contextPath + targetPage);
			} else {
				response.sendError(status.value(), status.getReasonPhrase());
			}
		} catch (IOException e) {
			log.error("An IOException occurred while processing resolveErrorPage method.");
		}
	}
}
