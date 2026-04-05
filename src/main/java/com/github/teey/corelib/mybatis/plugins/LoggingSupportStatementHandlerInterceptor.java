package com.github.teey.corelib.mybatis.plugins;

import java.lang.reflect.Field;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.DefaultReflectorFactory;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.ReflectorFactory;
import org.apache.ibatis.reflection.factory.DefaultObjectFactory;
import org.apache.ibatis.reflection.factory.ObjectFactory;
import org.apache.ibatis.reflection.wrapper.DefaultObjectWrapperFactory;
import org.apache.ibatis.reflection.wrapper.ObjectWrapperFactory;
import org.apache.ibatis.session.ResultHandler;

import com.github.teey.corelib.mybatis.utils.MybatisUtil;
import com.github.teey.corelib.utils.FavoriteUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * Mybatis prepare 실행 시 Interceptor
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Slf4j
@Intercepts({
		@Signature(type = StatementHandler.class, method = "query", args = { Statement.class, ResultHandler.class }),
		@Signature(type = StatementHandler.class, method = "update", args = { Statement.class }),
		@Signature(type = StatementHandler.class, method = "batch", args = { Statement.class })})
public class LoggingSupportStatementHandlerInterceptor implements Interceptor {

	private static final ObjectFactory DEFAULT_OBJECT_FACTORY = new DefaultObjectFactory();
	private static final ObjectWrapperFactory DEFAULT_OBJECT_WRAPPER_FACTORY = new DefaultObjectWrapperFactory();
	private static final ReflectorFactory DEFAULT_REFLECTOR_FACTORY = new DefaultReflectorFactory();
	private static final String COUNT_SUFFIX = "_count";

	private boolean isBindLogging;

	public LoggingSupportStatementHandlerInterceptor(boolean isBindLogging) {
		super();
		this.isBindLogging = isBindLogging;
	}

	@Override
	public Object intercept(Invocation invocation) throws Throwable {

		if (!isBindLogging) {
			return invocation.proceed();
		}

		StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
		MetaObject metaStatementHandler = MetaObject.forObject(statementHandler, DEFAULT_OBJECT_FACTORY,
				DEFAULT_OBJECT_WRAPPER_FACTORY, DEFAULT_REFLECTOR_FACTORY);
		MappedStatement mappedStatement = (MappedStatement) metaStatementHandler.getValue("delegate.mappedStatement");
		if (mappedStatement.getId().endsWith(COUNT_SUFFIX)) {
			return invocation.proceed();
		}

		BoundSql boundSql = statementHandler.getBoundSql();
		String sql   = boundSql.getSql();
		Object paramObject = statementHandler.getParameterHandler().getParameterObject();

		Map<String, Object> additionalParamMap = MybatisUtil.getAdditionalParamMap(boundSql);

		if(paramObject == null) {
			sql = sql.replaceFirst("\\?", "''");
		} else {
			if (paramObject instanceof Integer || paramObject instanceof Long ||
					paramObject instanceof Float || paramObject instanceof Double) {
				sql = sql.replaceFirst("\\?", FavoriteUtil.ifNotNumericToZeroString(paramObject.toString()));
			} else if (paramObject instanceof String) {
				sql = sql.replaceFirst("\\?", "'" + Matcher.quoteReplacement((String) paramObject) + "'");
			} else if (paramObject instanceof Map) {
				List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
				for (ParameterMapping parameterMapping : parameterMappings) {
					String propertyName = parameterMapping.getProperty();
					Object value;
					if (propertyName.contains("__frch")) {
						value = additionalParamMap.get(propertyName);
					} else {
						value = ((Map<?, ?>) paramObject).get(propertyName);
					}
					if (value instanceof String) {
						sql = sql.replaceFirst("\\?", "'" + Matcher.quoteReplacement((String) value) + "'");
					} else {
						sql = sql.replaceFirst("\\?", Matcher.quoteReplacement(value.toString()));
					}
				}
			} else {
				List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
				Class<? extends Object> paramClass = paramObject.getClass();
				for (ParameterMapping parameterMapping : parameterMappings) {
					String propertyName = parameterMapping.getProperty();
					if (propertyName.contains("__frch")) {
						String[] propertyNameArr = propertyName.split("\\.");
						if (propertyNameArr.length > 1) {
							String subPropertyName = propertyNameArr[0];
							Object subParamObject = additionalParamMap.get(subPropertyName);
							Class<? extends Object> subParamClass = subParamObject.getClass();
							Field subField = subParamClass.getDeclaredField(propertyNameArr[1]);
							subField.setAccessible(true);
							Class<?> javaType = subField.getType();
							if (String.class == javaType) {
								String fieldValue =  subField.get(subParamObject) == null? "" : Matcher.quoteReplacement((String) subField.get(subParamObject));
								sql = sql.replaceFirst("\\?", "'" + fieldValue + "'");
							} else if (Integer.class== javaType || Long.class== javaType ||
									Float.class== javaType || Double.class== javaType) {
								sql = sql.replaceFirst("\\?", FavoriteUtil.ifNotNumericToZeroString(subField.get(subParamObject)));
							} else {
								String fieldValue =  subField.get(subParamObject) == null? "" : Matcher.quoteReplacement(subField.get(subParamObject).toString());
								sql = sql.replaceFirst("\\?", fieldValue);
							}
						} else {
							Object value = additionalParamMap.get(propertyName);
							if (value instanceof String) {
								sql = sql.replaceFirst("\\?", "'" + Matcher.quoteReplacement((String) value) + "'");
							} else if (value instanceof Integer || value instanceof Long ||
									value instanceof Float || value instanceof Double) {
								sql = sql.replaceFirst("\\?", FavoriteUtil.ifNotNumericToZeroString(value));
							} else {
								String checkValue =  value == null? "" : Matcher.quoteReplacement(value.toString());
								sql = sql.replaceFirst("\\?", checkValue);
							}
						}

					} else {
						Field field = paramClass.getDeclaredField(propertyName);
						field.setAccessible(true);
						Class<?> javaType = field.getType();
						if (String.class == javaType) {
							String fieldValue =  field.get(paramObject) == null? "" : Matcher.quoteReplacement((String) field.get(paramObject));
							sql = sql.replaceFirst("\\?", "'" + fieldValue + "'");
						} else if (Integer.class== javaType || Long.class== javaType ||
								Float.class== javaType || Double.class== javaType) {
							sql = sql.replaceFirst("\\?", FavoriteUtil.ifNotNumericToZeroString(field.get(paramObject)));
						} else {
							String fieldValue =  field.get(paramObject) == null? "" : Matcher.quoteReplacement(field.get(paramObject).toString());
							sql = sql.replaceFirst("\\?", fieldValue);
						}
					}
				}
			}
		}
		log.debug("boundSql : {}", sql);
		return invocation.proceed();
	}

	@Override
	public Object plugin(Object target) {
		return Plugin.wrap(target, this);
	}

	@Override
	public void setProperties(Properties properties) {
		log.debug("properties : {}", properties);
	}

}
