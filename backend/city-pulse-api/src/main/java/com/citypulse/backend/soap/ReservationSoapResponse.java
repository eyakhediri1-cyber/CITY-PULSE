package com.citypulse.backend.soap;
import java.math.BigDecimal;

 import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
@XmlRootElement(name="ReservationResponse",namespace="http://soap.backend.citypulse.com/") @XmlAccessorType(XmlAccessType.FIELD)
public class ReservationSoapResponse { private String reservationReference; private String status; private int numberOfPlaces; private BigDecimal totalPrice; private String activityTitle;
 public ReservationSoapResponse(){} public ReservationSoapResponse(String r,String s,int n,BigDecimal p,String t){reservationReference=r;status=s;numberOfPlaces=n;totalPrice=p;activityTitle=t;} public String getReservationReference(){return reservationReference;} public void setReservationReference(String v){reservationReference=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public int getNumberOfPlaces(){return numberOfPlaces;} public void setNumberOfPlaces(int v){numberOfPlaces=v;} public BigDecimal getTotalPrice(){return totalPrice;} public void setTotalPrice(BigDecimal v){totalPrice=v;} public String getActivityTitle(){return activityTitle;} public void setActivityTitle(String v){activityTitle=v;}
}
