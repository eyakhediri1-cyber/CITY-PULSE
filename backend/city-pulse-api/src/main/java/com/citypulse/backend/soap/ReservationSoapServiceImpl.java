package com.citypulse.backend.soap;
import org.springframework.stereotype.Component;

 import com.citypulse.backend.entity.Reservation;
 import com.citypulse.backend.service.ReservationService;

 import jakarta.jws.WebService;
@Component
@WebService(endpointInterface="com.citypulse.backend.soap.ReservationSoapService",serviceName="ReservationSoapService",portName="ReservationSoapPort",targetNamespace="http://soap.backend.citypulse.com/")
public class ReservationSoapServiceImpl implements ReservationSoapService {
 private final ReservationService reservations;
 public ReservationSoapServiceImpl(ReservationService reservations){this.reservations=reservations;}
 @Override
 public AvailabilityResponse checkAvailability(Long activityId,int numberOfPlaces){boolean ok=reservations.checkAvailability(activityId,numberOfPlaces);return new AvailabilityResponse(ok,ok?"Places disponibles":"Places insuffisantes");}
 @Override
 public boolean validateReservation(String reference){Reservation r=reservations.findEntityByReference(reference);return r.getStatus()==Reservation.Status.CONFIRMED;}
 @Override
 public ReservationSoapResponse getReservationDetails(String reference){return response(reservations.findEntityByReference(reference));}
 @Override
 public ReservationSoapResponse cancelReservation(String reference){reservations.cancelByReference(reference);return response(reservations.findEntityByReference(reference));}
 private ReservationSoapResponse response(Reservation r){return new ReservationSoapResponse(r.getReservationReference(),r.getStatus().name(),r.getNumberOfPlaces(),r.getTotalPrice(),r.getActivity().getTitle());}
}
