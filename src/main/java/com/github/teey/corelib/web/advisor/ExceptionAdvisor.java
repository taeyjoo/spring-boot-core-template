package com.github.teey.corelib.web.advisor;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.exceptions.*;
import com.github.teey.corelib.utils.MessageUtil;
import com.github.teey.corelib.web.properties.WebConfigProperties;
import com.github.teey.corelib.web.response.ErrorViewWrapper;
import com.github.teey.corelib.web.response.ValidErrorData;
import com.github.teey.corelib.web.utils.WebUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Common Exception Handler
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Slf4j
@ControllerAdvice
public class ExceptionAdvisor {

	@Autowired
	private WebConfigProperties webConfigProperties;

	/**
	 * NoSuchKeyException Handler*
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = NoSuchKeyException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> noS3KeyHandler(
			HttpServletRequest request, HttpServletResponse response, NoSuchKeyException exception) {
		log.error("noS3KeyHandler.exception : ", exception);

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.NOT_FOUND,
					webConfigProperties.getDefaultErrorPage());
		}

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.contentType(MediaType.APPLICATION_JSON)
				.body(ErrorViewWrapper.builder()
						.result(CommonResult.STORAGE_NOTFOUND_ERROR)
						.status(HttpStatus.NOT_FOUND.value())
						.error(HttpStatus.NOT_FOUND.getReasonPhrase())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * MethodArgumentNotValidException Handler
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = MethodArgumentNotValidException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> parameterValidHandler(
			HttpServletRequest request, HttpServletResponse response, MethodArgumentNotValidException exception) {
		log.error("parameterValidHandler.exception : {}", exception.getMessage());

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.UNPROCESSABLE_ENTITY,
					webConfigProperties.getDefaultErrorPage());
		}

		List<ValidErrorData> errorData = new ArrayList<>();
		exception.getAllErrors().forEach(error -> {
			errorData.add(ValidErrorData.builder()
					.field(((FieldError) error).getField())
					.cause(error.getDefaultMessage()).build());
		});

		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
				.body(ErrorViewWrapper.<ValidErrorData>builder()
						.result(CommonResult.REQUEST_PARAMETER_VALID_422_ERROR)
						.status(HttpStatus.UNPROCESSABLE_ENTITY.value())
						.error(HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase())
						.timestamp(new Date())
						.path(request.getServletPath())
						.data(errorData)
						.build());
	}

	/**
	 * MimetypeException Handler
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = MimetypeException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> mimetypeValidHandler(
			HttpServletRequest request, HttpServletResponse response, MimetypeException exception) {
		log.error("mimetypeValidHandler.exception : {}", exception.getMessage());

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.UNPROCESSABLE_ENTITY,
					webConfigProperties.getDefaultErrorPage());
		}

		List<ValidErrorData> errorData = new ArrayList<>();
		exception.getErrors().forEach((key, value) -> {
			errorData.add(ValidErrorData.builder()
					.field(key)
					.cause((String) value).build());
		});
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
				.body(ErrorViewWrapper.<ValidErrorData>builder()
						.result(CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR)
						.status(HttpStatus.UNPROCESSABLE_ENTITY.value())
						.error(HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase())
						.timestamp(new Date())
						.path(request.getServletPath())
						.data(errorData)
						.build());
	}

	/**
	 * MimetypeException Handler
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = MaxUploadSizeExceededException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> maxUploadSizeHandler(
			HttpServletRequest request, HttpServletResponse response, MaxUploadSizeExceededException exception) {
		log.error("maxUploadSizeHandler.exception : {}", exception.getMessage());

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.UNPROCESSABLE_ENTITY,
					webConfigProperties.getDefaultErrorPage());
		}

		Object[] objects = { exception.getMaxUploadSize() };
		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
				.body(ErrorViewWrapper.<ValidErrorData>builder()
						.result(CommonResult.FILE_UPLOAD_MAXSIZE_VALID_ERROR)
						.message(MessageUtil.getMessage(
								CommonResult.FILE_UPLOAD_MAXSIZE_VALID_ERROR.getMessageId(), objects))
						.status(HttpStatus.UNPROCESSABLE_ENTITY.value())
						.error(HttpStatus.UNPROCESSABLE_ENTITY.getReasonPhrase())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * NoAuthenticationException Handler
	 *
	 * @param error
	 * @return ResponseEntity<ErrorView>
	 */
	@ExceptionHandler(value = NoAuthenticationException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> noAuthenticationExceptionHandler(
			HttpServletRequest request, HttpServletResponse response, NoAuthenticationException error) {
		log.error("noAuthenticationExceptionHandler.error : ", error);

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.UNAUTHORIZED,
					webConfigProperties.getDefaultErrorPage());
		}

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(ErrorViewWrapper.builder()
						.result(error.getResult())
						.status(HttpStatus.UNAUTHORIZED.value())
						.error(HttpStatus.UNAUTHORIZED.getReasonPhrase())
						.message(error.getMessage())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * NoAuthorizationException Handler
	 *
	 * @param error
	 * @return ResponseEntity<ErrorView>
	 */
	@ExceptionHandler(value = NoAuthorizationException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> noAuthorizationExceptionHandler(
			HttpServletRequest request, HttpServletResponse response, NoAuthorizationException error) {
		log.error("noAuthorizationExceptionHandler.error : ", error);

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.FORBIDDEN,
					webConfigProperties.getDefaultErrorPage());
		}

		return ResponseEntity.status(HttpStatus.FORBIDDEN)
				.body(ErrorViewWrapper.builder()
						.result(error.getResult())
						.status(HttpStatus.FORBIDDEN.value())
						.error(HttpStatus.FORBIDDEN.getReasonPhrase())
						.message(error.getMessage())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * ServiceUnavailableException Handler
	 *
	 * @param error
	 * @return ResponseEntity<ErrorView>
	 */
	@ExceptionHandler(value = ServiceUnavailableException.class)
	@RequestMapping(method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE},
			produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> serviceUnavailableExceptionHandler(
			HttpServletRequest request, HttpServletResponse response, ServiceUnavailableException error) {
		log.error("serviceUnavailableExceptionHandler.error : ", error);

		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
				.body(ErrorViewWrapper.builder()
						.result(error.getResult())
						.status(HttpStatus.SERVICE_UNAVAILABLE.value())
						.error(HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase())
						.message(error.getMessage())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * BaseException Handler*
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = BaseException.class)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> baseHandler(
			HttpServletRequest request, HttpServletResponse response, BaseException exception) throws IOException {
		log.error("baseHandler.exception : ", exception);

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.INTERNAL_SERVER_ERROR,
					webConfigProperties.getDefaultErrorPage());
		}

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ErrorViewWrapper.builder()
						.result(exception.getResult())
						.status(HttpStatus.INTERNAL_SERVER_ERROR.value())
						.error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
						.message(exception.getMessage())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * No Handler Exception Handler*
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = NoHandlerFoundException.class)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> notFoundHandler(
			HttpServletRequest request, HttpServletResponse response, Exception exception) {
		log.error("notFoundHandler.exception : ", exception);

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.NOT_FOUND,
					webConfigProperties.getDefaultErrorPage());
		}

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(ErrorViewWrapper.builder()
						.result(CommonResult.ERROR)
						.status(HttpStatus.NOT_FOUND.value())
						.error(HttpStatus.NOT_FOUND.getReasonPhrase())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

	/**
	 * Default Exception Handler*
	 * @param request
	 * @param exception
	 * @return ResponseBody
	 */
	@ExceptionHandler(value = Exception.class)
	public @ResponseBody ResponseEntity<ErrorViewWrapper> defaultHandler(
			HttpServletRequest request, HttpServletResponse response, Exception exception) {
		log.error("defaultHandler.exception : ", exception);

		if (!WebUtil.isAjaxRequest(request)) {
			WebUtil.resolveErrorPage(request, response, HttpStatus.INTERNAL_SERVER_ERROR,
					webConfigProperties.getDefaultErrorPage());
		}

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ErrorViewWrapper.builder()
						.result(CommonResult.ERROR)
						.status(HttpStatus.INTERNAL_SERVER_ERROR.value())
						.error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
						.timestamp(new Date())
						.path(request.getServletPath())
						.build());
	}

}
