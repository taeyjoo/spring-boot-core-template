package com.github.taey.web.response;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * Page에 대한 메타 정보
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Builder
@Getter
@ToString
public class PageData {

	private long totalCnt;

	private int pageRows;

	private int pageNum;

}
