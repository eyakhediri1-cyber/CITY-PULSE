package com.citypulse.backend.config;
import com.citypulse.backend.soap.ReservationSoapServiceImpl; import jakarta.xml.ws.Endpoint; import org.apache.cxf.Bus; import org.apache.cxf.jaxws.EndpointImpl; import org.apache.cxf.transport.servlet.CXFServlet; import org.springframework.boot.web.servlet.ServletRegistrationBean; import org.springframework.context.annotation.*;
@Configuration
public class CxfConfig {
 @Bean public ServletRegistrationBean<CXFServlet> cxfServlet(){return new ServletRegistrationBean<>(new CXFServlet(),"/services/*");}
 @Bean public Endpoint reservationEndpoint(Bus bus,ReservationSoapServiceImpl implementation){EndpointImpl endpoint=new EndpointImpl(bus,implementation);endpoint.publish("/reservations");return endpoint;}
}
