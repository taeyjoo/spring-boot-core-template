package com.github.taey.web.response;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

/**
 * Validation Error의  정보
 *
 * @author ty.joo
 * @since 2022. 10. 31.
 */
@Builder
@Getter
@ToString
public class ValidErrorData {

	private String field;

	private String cause;

}
