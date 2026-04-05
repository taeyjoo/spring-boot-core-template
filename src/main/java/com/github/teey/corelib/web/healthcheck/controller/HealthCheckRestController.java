package com.github.teey.corelib.web.healthcheck.controller;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.exceptions.ServiceUnavailableException;
import com.github.teey.corelib.web.healthcheck.service.HealthChecker;
import com.github.teey.corelib.web.response.NoDataViewWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckRestController {

    @Autowired(required = false)
    private HealthChecker healthChecker;

    /**
     * Health-check
     *
     * @return 체크 응답
     */
    @GetMapping(value = "/health-check")
    public NoDataViewWrapper checkServiceHealth() {

        if (healthChecker == null) {
            return NoDataViewWrapper.builder().result(CommonResult.REQUEST_SUCCESS).build();
        }

        if (healthChecker.check()) {
            return NoDataViewWrapper.builder().result(CommonResult.REQUEST_SUCCESS).build();
        } else {
            throw new ServiceUnavailableException();
        }
    }
}
