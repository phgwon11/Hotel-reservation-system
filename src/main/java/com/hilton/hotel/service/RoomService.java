package com.hilton.hotel.service;

import com.hilton.hotel.domain.Room;
import com.hilton.hotel.exception.ResourceNotFoundException;
import com.hilton.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Service
public class RoomService {

    private final RoomRepository roomRepository;


    @Transactional(readOnly = true) // Indicates that this method should be run within a read-only transaction
    public List<Room> getAllRooms() { // Method signature to get all rooms
        return roomRepository.findAll(); // Returns all records from the room repository
    }


    @Transactional(readOnly = true)
    public Room getById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id - " + id));
    }


}