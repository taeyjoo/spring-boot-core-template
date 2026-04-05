package com.github.taey.web.response;

import com.github.taey.enums.CommonResult;
import com.github.taey.enums.Result;
import com.github.taey.utils.MessageUtil;
import lombok.Builder;
import lombok.ToString;

import jakarta.annotation.PostConstruct;

/**
 * Data가 없는 Response Wrapper
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@ToString
@Builder
public class NoDataViewWrapper {

	private Result result;

	private String code;

	private String message;

	@PostConstruct
	private void setupResult() {
		if (result == null) {
			result = CommonResult.REQUEST_SUCCESS;
		}
	}

	public String getCode() {
		return (code == null || code.isEmpty())? result.getCode() : code;
	}

	public String getMessage() {
		return (message == null || message.isEmpty())?
				result.getMessage(MessageUtil::getMessage, result.getMessageId()) : message;
	}

}
