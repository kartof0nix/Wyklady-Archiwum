package com.pdk.data.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserFavouriteRepository  extends JpaRepository<Favorite, Long>{
    List<Favorite> findByUid(Long uid);
    // to chwilowo nie zadziala bo nie ma autentykacji na branchu
    boolean existsByUidAndFromStationAndToStation(Long uid, String fromStation, String toStation);
}
