package com.citypulse.backend.soap;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
@WebService(name="ReservationSoapService",targetNamespace="http://soap.backend.citypulse.com/")
public interface ReservationSoapService {
 @WebMethod AvailabilityResponse checkAvailability(@WebParam(name="activityId")Long activityId,@WebParam(name="numberOfPlaces")int numberOfPlaces);
 @WebMethod boolean validateReservation(@WebParam(name="reservationReference")String reservationReference);
 @WebMethod ReservationSoapResponse getReservationDetails(@WebParam(name="reservationReference")String reservationReference);
 @WebMethod ReservationSoapResponse cancelReservation(@WebParam(name="reservationReference")String reservationReference);
}
