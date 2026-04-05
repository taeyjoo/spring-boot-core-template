package com.github.teey.corelib.feign.decoder;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.exceptions.ServiceException;

import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

	@Override
	public Exception decode(String methodKey, Response response) {
		switch (response.status()){
	        case 400:
                 log.error("Status code={}, methodKey={}", response.status(), methodKey);
                 return new ServiceException(CommonResult.API_CALL_400_ERROR);
	        case 404:
	        	log.error("Status code={}, methodKey={}", response.status(), methodKey);
                return new ServiceException(CommonResult.API_CALL_404_ERROR);
	        case 500:
	        	log.error("Status code={}, methodKey={}", response.status(), methodKey);
                return new ServiceException(CommonResult.API_CALL_500_ERROR);
	        default:
	            return new ServiceException(response.reason());
		}
	}
}
