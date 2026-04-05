package com.github.teey.corelib.web.context;

import java.util.Map;

/**
 * 동일 쓰레드에서 공유되는 파라미터 데이터 홀더
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
public class RequestParameterPlaceHolder {

	public static final String PAGE_NUM = "pageNum";
	public static final String PAGE_ROWS = "pageRows";
	public static final String CLIENT_IP = "clientIp";

	private static ThreadLocal<Map<String, Object>> threadLocal = new ThreadLocal<>();

	private RequestParameterPlaceHolder() {
		throw new IllegalStateException("Utility class");
	}

	public static void set(Map<String, Object> obj) {
		threadLocal.set(obj);
	}

	public static Map<String, Object> get() {
		return threadLocal.get();
	}

	public static void remove() {
		threadLocal.remove();
	}
}
