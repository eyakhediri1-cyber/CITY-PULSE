package com.citypulse.backend.mapper;

import org.springframework.stereotype.Component;

import com.citypulse.backend.dto.ActivityDto;
import com.citypulse.backend.dto.CategoryDto;
import com.citypulse.backend.dto.ReservationDto;
import com.citypulse.backend.dto.UserDto;
import com.citypulse.backend.entity.Activity;
import com.citypulse.backend.entity.Category;
import com.citypulse.backend.entity.Reservation;
import com.citypulse.backend.entity.User;

@Component
public class Mappers {
    public CategoryDto category(Category c){ return new CategoryDto(c.getId(),c.getName(),c.getDescription(),c.getIcon()); }
    public ActivityDto activity(Activity a){ return new ActivityDto(a.getId(),a.getTitle(),a.getDescription(),a.getLocation(),a.getAddress(),a.getLatitude(),a.getLongitude(),a.getStartDate(),a.getEndDate(),a.getPrice(),a.getCapacity(),a.getAvailablePlaces(),a.getImageUrl(),category(a.getCategory()),a.getCreatedAt()); }
    public UserDto user(User u){ return new UserDto(u.getId(),u.getFirstName(),u.getLastName(),u.getEmail(),u.getRole().name(),u.getCreatedAt()); }
    public ReservationDto reservation(Reservation r){ return new ReservationDto(r.getId(),r.getReservationReference(),r.getUser().getId(),r.getActivity().getId(),r.getActivity().getTitle(),r.getNumberOfPlaces(),r.getTotalPrice(),r.getStatus().name(),r.getReservationDate()); }
}
