package com.liverpool.fourpl.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {
    @RequestMapping(value = "healthcheck", method = RequestMethod.GET)
    public ResponseEntity<Boolean> healthCheck() {

        return new ResponseEntity<>(true, HttpStatus.OK);

    }
}
