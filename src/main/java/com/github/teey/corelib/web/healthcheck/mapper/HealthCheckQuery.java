package com.github.teey.corelib.web.healthcheck.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.sql.SQLException;

@Mapper
public interface HealthCheckQuery {

    @Select("SELECT 'ALIVE' FROM DUAL")
    String selectAlive() throws SQLException;
}
