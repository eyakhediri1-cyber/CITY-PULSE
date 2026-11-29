package com.citypulse.backend.rest;
import com.citypulse.backend.service.WeatherService; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/weather") @CrossOrigin(origins="*")
public class WeatherController{private final WeatherService s;public WeatherController(WeatherService s){this.s=s;}@GetMapping public Map<String,Object> one(@RequestParam String city){return s.getWeather(city);}}
