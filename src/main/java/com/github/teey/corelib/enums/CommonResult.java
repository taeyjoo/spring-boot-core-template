package com.github.teey.corelib.enums;

import java.util.function.UnaryOperator;

import lombok.Getter;
import lombok.ToString;

/**
 * 작업 결과에 대한 Enum
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@ToString
public enum CommonResult implements Result {


	/*
	* 00000 ~ 09999 까지는 공통모듈에서 예약한 코드이므로 사용 금지
	* 10000 ~ 19999 까지는 Java Server
	*
	* 콩통 응답 코드 분류
	* 01000 ~ 01999 : Success 코드
	* 02000 ~ 02999 : Fail 코드
	* 03000 ~ 03999 : Error 코드
	*
	* 기능별 코드 분류 (세번째 자리로 분류함)
	*  0 : Base
	*  1 : Request
	*  2 : File Upload
	*  3 : Storage
	*  4 : API Call
	*  5 : Authentication
	*/

	// Root
	ROOT("ROOT", "", "Welcome to Cazzle"),

	// Base
	SUCCESS("01000", "success.msg", "성공하였습니다."),
	FAIL("02000", "fail.msg", "실패하였습니다."),
	ERROR("03000", "error.msg", "오류가 발생하였습니다."),
	INTERNAL_ERROR("03010", "internal.error.msg", "내부 오류가 발생하였습니다."),
	SERVICE_ERROR("03020", "service.error.msg", "서비스 로직을 처리하는 중에 오류가 발생하였습니다."),
	SERVICE_UNAVAILABLE("03030", "service.unavailable.msg", "서비스 불가능 상태입니다."),

	// Request
	REQUEST_SUCCESS("01100", "request.success.msg", "요청이 성공하였습니다."),
	REQUEST_FAIL("02100", "request.fail.msg", "요청이 실패하였습니다."),
	REQUEST_NOTFOUND_FAIL("02110", "request.not-found.fail.msg", "해당 정보를 찾을 수 없어서 요청이 실패하였습니다."),
	REQUEST_ERROR("03100", "request.error.msg", "요청을 처리하는 중에 오류가 발생하였습니다."),
	REQUEST_PARAMETER_VALID_422_ERROR("03110", "request.parameter.valid.422.error.msg", "파라미터 검증 시 오류가 발생하였습니다."),

	// File Upload
	FILE_UPLOAD_SUCCESS("01200", "file.upload.success.msg", "파일 업로드에 성공하였습니다."),
	FILE_UPLOAD_FAIL("02200", "file.upload.fail.msg", "파일 업로드에 실패하였습니다."),
	FILE_UPLOAD_ERROR("03200", "file.upload.error.msg", "파일 업로드 중 오류가 발생하였습니다."),
	FILE_UPLOAD_MIMETYPE_VALID_ERROR("03210", "file.upload.mimetype.valid.error.msg", "허용되지 않는 파일 형식 입니다."),
	FILE_UPLOAD_MAXSIZE_VALID_ERROR("03220", "file.upload.max-size.valid.error.msg", "필드 파일의 최대 허용 크기인 {0}바이트를 초과합니다."),

	// Storage
	STORAGE_SUCCESS("01300", "storage.success.msg", "스토리지 작업에 성공하였습니다."),
	STORAGE_FAIL("02300", "storage.fail.msg", "스토리지 작업에 실패하였습니다."),
	STORAGE_NOTFOUND_FAIL("02310", "storage.not-found.fail.msg", "해당 오브젝트를 찾을 수 없습니다."),
	STORAGE_ERROR("03300", "storage.error.msg", "스토리지 작업을 처리하는 중에 오류가 발생하였습니다."),
	STORAGE_NOTFOUND_ERROR("03310", "storage.not-found.error.msg", "해당 오브젝트를 찾을 수 없어 오류가 발생했습니다."),

	// API Call
	API_CALL_SUCCESS("01400","api-call.success.msg", "API 호출에 성공하였습니다."),
	API_CALL_FAIL("02400","api-call.fail.msg", "API 호출에 실패하였습니다."),
	API_CALL_ERROR("03400","api-call.error.msg", "API 호출 중 오류가 발생하였습니다."),
	API_CALL_500_ERROR("03410","api-call.500.error.msg", "[500] API 호출 중 내부 오류를 리턴 받았습니다."),
	API_CALL_400_ERROR("03420","api-call.400.error.msg", "[400] API 호출 중 잘못된 요청 구문 또는 유효하지 않은 요청 메시지 오류를 리턴 받았습니다. "),
	API_CALL_404_ERROR("03421","api-call.404.error.msg", "[404] API를 호출하였으나 해당 주소에 리소스가 존재하지 않습니다."),
	API_CALL_TIMEOUT_ERROR("03430", "api-call.timeout.error.msg", "API 호출 중 Connection Timeout이 발생 하였습니다."),

	// Authentication & Authorization
	AUTHENTICATION_FAIL("02510", "authentication.fail.msg", "인증에 실패했습니다."),
	AUTHORIZATION_FAIL("02520", "authorization.fail.msg", "해당 리소스 또는 화면에 권한이 없습니다."),
	BAD_CREDENTIAL_FAIL("02530", "authentication,bad-credential.fail.msg", "username 또는 password 정보가 잘못되었습니다."),
	USERNAME_NOT_FOUND_FAIL("02540", "authentication.username-not-found.fail.msg", "유효한 사용자 또는 토큰 정보가 존재하지 않습니다."),
	AUTHENTICATION_ERROR("03510", "authentication.error.msg", "인증 과정에서 오류가 발생했습니다.");

	@Getter
	private String code;

	@Getter
	private String messageId;

	@Getter
	private String message;


	CommonResult(String code, String messageId, String message) {
		this.code = code;
		this.messageId = messageId;
		this.message = message;
	}

	/**
	 * operator의 실행결과로 받은 메시지가 존재할 경우 그 메시지를 리턴하며 존재하지 않을 경우 message의 값을 리턴함
	 *
	 * @param operator
	 * @param id
	 * @return message
	 */
	@Override
	public String getMessage(UnaryOperator<String> operator, String id) {
		String bundleMessage = operator.apply(id);
		if (bundleMessage == null || "".equals(bundleMessage)) {
			return getMessage();
		}
		return bundleMessage;
	}

}
