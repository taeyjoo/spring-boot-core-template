package com.github.taey.web.response;

import com.github.taey.enums.Result;
import com.github.taey.utils.MessageUtil;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Error 시의 Response Wrapper
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@ToString
@Builder
public class ErrorViewWrapper<T> {

	private Result result;

	private String message;

	private String code;

	@Getter
	private int status;

	@Getter
	private Date timestamp;

	@Getter
	@NonNull
	private String error;

	@Getter
	private String path;

	@Builder.Default
	@Getter
	private List<T> data = new ArrayList<>();

	public String getCode() {
		return (code == null || code.isEmpty())? result.getCode() : code;
	}

	public String getMessage() {
		return (message == null || message.isEmpty())?
				result.getMessage(MessageUtil::getMessage, result.getMessageId()) : message;
	}

}
