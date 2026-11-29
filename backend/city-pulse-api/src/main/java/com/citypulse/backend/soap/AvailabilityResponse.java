package com.citypulse.backend.soap;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
@XmlRootElement(name="AvailabilityResponse",namespace="http://soap.backend.citypulse.com/") @XmlAccessorType(XmlAccessType.FIELD)
public class AvailabilityResponse { private boolean available; private String message;
 public AvailabilityResponse(){} public AvailabilityResponse(boolean available,String message){this.available=available;this.message=message;} public boolean isAvailable(){return available;} public void setAvailable(boolean v){available=v;} public String getMessage(){return message;} public void setMessage(String v){message=v;}
}
