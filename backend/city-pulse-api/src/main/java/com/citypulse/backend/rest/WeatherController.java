package com.citypulse.backend.rest;
import java.util.Map;

 import org.springframework.web.bind.annotation.CrossOrigin;
 import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.citypulse.backend.service.WeatherService;
@RestController @RequestMapping("/api/weather") @CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
public class WeatherController{private final WeatherService s;public WeatherController(WeatherService s){this.s=s;}@GetMapping public Map<String,Object> one(@RequestParam String city){return s.getWeather(city);}}
