package com.citypulse.backend.soap;
import jakarta.xml.bind.*; import java.io.*;
import org.springframework.stereotype.Component;
@Component
public class JaxbXmlService {
 public String marshal(ReservationSoapResponse response){try{StringWriter writer=new StringWriter();JAXBContext.newInstance(ReservationSoapResponse.class).createMarshaller().marshal(response,writer);return writer.toString();}catch(JAXBException e){throw new IllegalStateException("Erreur JAXB marshalling",e);}}
 public ReservationSoapResponse unmarshal(String xml){try{Unmarshaller u=JAXBContext.newInstance(ReservationSoapResponse.class).createUnmarshaller();return (ReservationSoapResponse)u.unmarshal(new StringReader(xml));}catch(JAXBException e){throw new IllegalStateException("Erreur JAXB unmarshalling",e);}}
}
