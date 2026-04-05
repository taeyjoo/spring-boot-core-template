package com.github.teey.corelib.mybatis.plugins;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.mapping.ResultMapping;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import com.github.teey.corelib.web.context.RequestParameterPlaceHolder;
import com.github.teey.corelib.mybatis.utils.MybatisUtil;
import com.github.teey.corelib.mybatis.wrappers.PageResult;
import com.github.teey.corelib.mybatis.wrappers.RowBoundsWrapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Mybatis query 실행 시 Paging 처리 Interceptor
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Slf4j
@Intercepts({
		@Signature(type = Executor.class, method = "query", args = { MappedStatement.class, Object.class,
				RowBounds.class, ResultHandler.class }),
		@Signature(type = Executor.class, method = "query", args = { MappedStatement.class, Object.class,
				RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class }) })
public class PagingQueryExecuteInterceptor implements Interceptor {

	private static final String COUNT_SUFFIX = "_count";
	private static final List<ResultMapping> EMPTY_RESULTMAPPING = new ArrayList<>(0);

	@SuppressWarnings("unchecked")
	@Override
	public Object intercept(Invocation invocation) throws Throwable {

		Object[] args = invocation.getArgs();
		MappedStatement originappedStatement = (MappedStatement) args[0];
		Object originParameter = args[1];
		RowBounds rowBounds = (RowBounds) args[2];
		ResultHandler<?> resultHandler = (ResultHandler<?>) args[3];
		Executor executor = (Executor) invocation.getTarget();
		CacheKey originCacheKey = null;
		BoundSql originBoundSql = null;
		RowBoundsWrapper rowBoundsWrapper = null;

		if (args.length == 4) {
			originBoundSql = originappedStatement.getBoundSql(originParameter);
			originCacheKey = executor.createCacheKey(originappedStatement, originParameter, rowBounds, originBoundSql);
		} else {
			originCacheKey = (CacheKey) args[4];
			originBoundSql = (BoundSql) args[5];
		}

		if (rowBounds == null || rowBounds == RowBounds.DEFAULT) {
			return invocation.proceed();
		}

		Map<String, Object> globalParameterMap = RequestParameterPlaceHolder.get();

		int pageNum = 0;
		int pageRows = 0;
		if (globalParameterMap != null) {
			pageNum = (Integer) globalParameterMap.get(RequestParameterPlaceHolder.PAGE_NUM);
			pageRows = (Integer) globalParameterMap.get(RequestParameterPlaceHolder.PAGE_ROWS);
		}

		if (rowBounds.getClass() == RowBoundsWrapper.class) {
			rowBoundsWrapper = (RowBoundsWrapper) rowBounds;
			if (rowBoundsWrapper == RowBoundsWrapper.DEPEND_ON_REQUEST) {
				int limit = 0;
				int offset = 0;
				if (pageNum <= 0 || pageRows <= 0) {
					pageNum = 1;
					pageRows = 10;
				}
				limit = pageRows;
				offset = ((pageNum == 1) ? 0 : pageNum - 1) * pageRows;

				rowBounds = new RowBoundsWrapper(offset, limit);
			}
		}

		// Get totalCount
		Long totalCnt = getTotalCount(executor, originappedStatement, originParameter, resultHandler, originBoundSql);

		// Execute Paging Query
		@SuppressWarnings("rawtypes")
		List resultSet = executePagingQuery(executor, originappedStatement, originParameter, rowBounds, resultHandler, originCacheKey, originBoundSql);

		PageResult<?> pageResult = new PageResult<>();
		pageResult.setTotalCnt(totalCnt);
		pageResult.setPageNum(pageNum);
		pageResult.setPageRows(pageRows);
		pageResult.addAll(resultSet);

		return pageResult;
	}

	/*
	 * Oringin SQL 실행에 대한 Total count를 구하여 리턴함
	 */
	private long getTotalCount(Executor executor, MappedStatement mappedStatement, Object parameter,
			ResultHandler<?> resultHandler, BoundSql boundSql) throws SQLException {

		StringBuilder sb = new StringBuilder();
		sb.append("select count(1) from (")
		.append(boundSql.getSql())
		.append(") A");

		String countSql = sb.toString();
		BoundSql countBoundSql = new BoundSql(mappedStatement.getConfiguration(), countSql, boundSql.getParameterMappings(), parameter);
		MybatisUtil.copyAdditionalParameter(boundSql, countBoundSql);

		MappedStatement countMappedStatement = createGetCountMappedStatement(mappedStatement);
		Long count = 0L;

		if (countMappedStatement != null) {
			CacheKey cacheKey = executor.createCacheKey(countMappedStatement, parameter, RowBounds.DEFAULT, countBoundSql);
	        Object countResultList = executor.query(countMappedStatement, parameter, RowBounds.DEFAULT, resultHandler, cacheKey, countBoundSql);
	        count = ((Number) ((List<?>) countResultList).get(0)).longValue();
		}
		return count;
	}

	/*
	 * Total count를 구하는 MappedStatement를 생성하여 리턴함
	 */
    public MappedStatement createGetCountMappedStatement(MappedStatement mappedStatement) {

    	String newMsId = mappedStatement.getId() + COUNT_SUFFIX;

        MappedStatement.Builder builder = new MappedStatement.Builder(mappedStatement.getConfiguration(), newMsId, mappedStatement.getSqlSource(), mappedStatement.getSqlCommandType());
        builder.resource(mappedStatement.getResource());
        builder.fetchSize(mappedStatement.getFetchSize());
        builder.statementType(mappedStatement.getStatementType());
        builder.keyGenerator(mappedStatement.getKeyGenerator());
        if (mappedStatement.getKeyProperties() != null && mappedStatement.getKeyProperties().length != 0) {
            StringBuilder keyProperties = new StringBuilder();
            for (String keyProperty : mappedStatement.getKeyProperties()) {
                keyProperties.append(keyProperty).append(",");
            }
            keyProperties.delete(keyProperties.length() - 1, keyProperties.length());
            builder.keyProperty(keyProperties.toString());
        }
        builder.timeout(mappedStatement.getTimeout());
        builder.parameterMap(mappedStatement.getParameterMap());

        List<ResultMap> resultMaps = new ArrayList<>();
        ResultMap resultMap = new ResultMap.Builder(mappedStatement.getConfiguration(), mappedStatement.getId(), Long.class, EMPTY_RESULTMAPPING).build();
        resultMaps.add(resultMap);
        builder.resultMaps(resultMaps);
        builder.resultSetType(mappedStatement.getResultSetType());
        builder.cache(mappedStatement.getCache());
        builder.flushCacheRequired(mappedStatement.isFlushCacheRequired());
        builder.useCache(mappedStatement.isUseCache());

        return builder.build();
    }

	/*
	 * Paging Query를 실행함
	 */
	private <E> List<E> executePagingQuery(Executor executor, MappedStatement mappedStatement, Object parameter, RowBounds rowBounds,
			ResultHandler<?> resultHandler, CacheKey cacheKey, BoundSql boundSql) throws SQLException {

		String originSql = boundSql.getSql();
		int limit = rowBounds.getLimit();
		int offset = rowBounds.getOffset();

		StringBuilder sb2 = new StringBuilder();
		sb2.append(originSql).append(" limit ").append(limit).append(" offset ").append(offset);

		String pagingSql = sb2.toString();

		BoundSql pageBoundSql = new BoundSql(mappedStatement.getConfiguration(), pagingSql, boundSql.getParameterMappings(), parameter);
		MybatisUtil.copyAdditionalParameter(boundSql, pageBoundSql);
		rowBounds = RowBounds.DEFAULT;
		return executor.query(mappedStatement, parameter, rowBounds, resultHandler, cacheKey, pageBoundSql);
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
