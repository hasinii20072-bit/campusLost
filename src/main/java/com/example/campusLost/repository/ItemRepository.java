package com.example.campusLost.repository;

import com.example.campusLost.Entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByStatusNot(String status);
}