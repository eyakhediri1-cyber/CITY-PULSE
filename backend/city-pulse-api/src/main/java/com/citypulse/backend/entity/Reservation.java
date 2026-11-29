package com.citypulse.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="reservations")
public class Reservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, nullable=false)
    private String reservationReference;
    @ManyToOne(optional=false)
    private User user;
    @ManyToOne(optional=false)
    private Activity activity;
    @Min(1) private int numberOfPlaces;
    private BigDecimal totalPrice;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private Status status = Status.CONFIRMED;
    private LocalDateTime reservationDate = LocalDateTime.now();

    public enum Status { CONFIRMED, CANCELLED }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getReservationReference(){return reservationReference;} public void setReservationReference(String v){reservationReference=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public Activity getActivity(){return activity;} public void setActivity(Activity v){activity=v;}
    public int getNumberOfPlaces(){return numberOfPlaces;} public void setNumberOfPlaces(int v){numberOfPlaces=v;}
    public BigDecimal getTotalPrice(){return totalPrice;} public void setTotalPrice(BigDecimal v){totalPrice=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    public LocalDateTime getReservationDate(){return reservationDate;} public void setReservationDate(LocalDateTime v){reservationDate=v;}
}
