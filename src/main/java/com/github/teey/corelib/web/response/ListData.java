package com.github.taey.web.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * List 형태의 정보
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 * @param <E>
 */
@Builder
@Getter
@ToString
public class ListData<E> {

	private PageData pageData;

	private List<E> list;

}
