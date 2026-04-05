package com.github.teey.corelib.exceptions;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.enums.Result;
import com.github.teey.corelib.utils.MessageUtil;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * Mimetype 검증 실패 시 throw
 *
 * @author ty.joo
 * @since 2022. 11. 01.
 */
public class MimetypeException extends BaseException {

	private static final long serialVersionUID = -1307983301049117678L;

	@Getter
	private final Result result;

	@Getter
	private final String message;

	@Getter
	private final Map<String, Object> errors = new HashMap<>();

	public MimetypeException() {
		super(CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR);
		this.result = CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

	public MimetypeException(String message) {
		super(message);
		this.result = CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR;
		this.message = message;
	}

	public MimetypeException(String message, Throwable cause) {
		super(message, cause);
		this.result = CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR;
		this.message = message;
	}

	public MimetypeException(Throwable cause) {
		super(cause);
		this.result = CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR;
		this.message = CommonResult.FILE_UPLOAD_MIMETYPE_VALID_ERROR.getMessage();
	}

	public MimetypeException(Result result) {
		super(result);
		this.result = result;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

	public MimetypeException(Result result, String message) {
		super(result, message);
		this.result = result;
		this.message = message;
	}

	public MimetypeException(Result result, Throwable cause) {
		super(result, cause);
		this.result = result;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

    protected MimetypeException(Result result, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    	super(result, cause, enableSuppression, writableStackTrace);
    	this.result = result;
    	this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
    }
}
