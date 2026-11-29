package com.citypulse.backend.service;
import java.util.LinkedHashMap;
 import java.util.Map;

 import org.springframework.stereotype.Service;
 import org.springframework.web.client.RestClient;

import com.citypulse.backend.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
@Service
public class WeatherService {
 private final RestClient client;
 public WeatherService(RestClient.Builder b){this.client=b.build();}
 public Map<String,Object> getWeather(String city){try{JsonNode geo=client.get().uri("https://geocoding-api.open-meteo.com/v1/search?name={city}&count=1&language=fr&format=json",city).retrieve().body(JsonNode.class);if(geo==null||!geo.has("results")||geo.get("results").isEmpty())throw new BusinessException("Ville introuvable");JsonNode place=geo.get("results").get(0);double lat=place.get("latitude").asDouble(),lon=place.get("longitude").asDouble();JsonNode forecast=client.get().uri("https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min,weather_code&timezone=auto",lat,lon).retrieve().body(JsonNode.class);Map<String,Object> r=new LinkedHashMap<>();r.put("city",place.get("name").asText());r.put("country",place.has("country")?place.get("country").asText():"");r.put("latitude",lat);r.put("longitude",lon);r.put("current",forecast.get("current"));r.put("daily",forecast.get("daily"));r.put("condition",weatherCondition(forecast.get("current").get("weather_code").asInt()));return r;}catch(BusinessException e){throw e;}catch(Exception e){throw new BusinessException("Service météo temporairement indisponible");}}
 private String weatherCondition(int code){if(code==0)return "Ensoleillé";if(code<=3)return "Partiellement nuageux";if(code<=48)return "Brouillard";if(code<=67)return "Pluie";if(code<=77)return "Neige";if(code<=82)return "Averses";return "Orage";}
}
