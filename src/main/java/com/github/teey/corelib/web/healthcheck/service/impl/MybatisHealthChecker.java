package com.github.teey.corelib.web.healthcheck.service.impl;

import com.github.teey.corelib.exceptions.ServiceUnavailableException;
import com.github.teey.corelib.web.healthcheck.mapper.HealthCheckQuery;
import com.github.teey.corelib.web.healthcheck.service.HealthChecker;
import lombok.AllArgsConstructor;

import java.sql.SQLException;

@AllArgsConstructor
public class MybatisHealthChecker implements HealthChecker {

    private static final String ALIVE = "ALIVE";

    private HealthCheckQuery query;

    @Override
    public boolean check() {
        try {
            if (query != null) {
                return ALIVE.equals(query.selectAlive());
            }
            return true;
        } catch (SQLException e) {
            throw new ServiceUnavailableException(e);
        }
    }
}
