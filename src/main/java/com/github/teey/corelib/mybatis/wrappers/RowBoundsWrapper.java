package com.github.teey.corelib.mybatis.wrappers;

import org.apache.ibatis.session.RowBounds;

/**
 * org.apache.ibatis.session.RowBounds Wrapper Class
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
public class RowBoundsWrapper extends RowBounds {

	public static final RowBoundsWrapper BASE = new RowBoundsWrapper();
	public static final RowBoundsWrapper DEPEND_ON_REQUEST = new RowBoundsWrapper(0, 0);

	private RowBoundsWrapper () {
		super(0, 10);
	}

	public RowBoundsWrapper (int offset, int limit) {
		super(offset, limit);
	}
}
