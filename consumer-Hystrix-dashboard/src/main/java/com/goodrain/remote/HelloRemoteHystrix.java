package com.goodrain.remote;

import com.goodrain.remote.HelloRemote;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Created by summer on 2017/5/15.
 */
@Component
public class HelloRemoteHystrix implements HelloRemote{

    @Override
    @CircuitBreaker(name = "helloService", fallbackMethod = "fallback")
    public String hello(@RequestParam(value = "name") String name) {
        return "hello " +name+", this messge send failed ";
    }

    public String fallback(String name, Exception e) {
        return "hello " +name+", this messge send failed due to: " + e.getMessage();
    }
}
