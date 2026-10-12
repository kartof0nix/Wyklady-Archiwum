package com.pdk.data.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserFavouriteRepositoryTest {

    @Autowired
    private UserFavouriteRepository favouriteRepository;

    @Test
    @DisplayName("Create Favorite")
    void testCreateFavorite() {
        Favorite favorite = new Favorite(1L, "Warszawa", "Krakow");
        favouriteRepository.save(favorite);

        assertTrue(favorite.getFid() > 0, "FID powinien być wygenerowany");

        Optional<Favorite> found = favouriteRepository.findById(favorite.getFid());

        assertTrue(found.isPresent(), "Ulubione połączenie powinno istnieć w repozytorium");
        assertEquals(1L, found.get().getUid());
        assertEquals("Warszawa", found.get().getFromStation());
        assertEquals("Krakow", found.get().getToStation());
    }

    @Test
    @DisplayName("Find Favorites by User ID")
    void testFindByUid() {
        Favorite favorite1 = new Favorite(1L, "Poznan", "Gdansk");
        Favorite favorite2 = new Favorite(1L, "Wroclaw", "Katowice");
        Favorite favorite3 = new Favorite(2L, "Lublin", "Rzeszow");

        favouriteRepository.save(favorite1);
        favouriteRepository.save(favorite2);
        favouriteRepository.save(favorite3);

        List<Favorite> favorites = favouriteRepository.findByUid(1L);

        assertEquals(
                2,
                favorites.size(),
                "Powinny zostać zwrócone dwa ulubione połączenia dla użytkownika 1"
        );

        assertTrue(
                favorites.stream()
                        .anyMatch(f -> f.getFromStation().equals("Poznan")
                                && f.getToStation().equals("Gdansk"))
        );

        assertTrue(
                favorites.stream()
                        .anyMatch(f -> f.getFromStation().equals("Wroclaw")
                                && f.getToStation().equals("Katowice"))
        );
    }

    @Test
    @DisplayName("Check Favorite Exists by UID and Stations")
    void testExistsByUidAndFromStationAndToStation() {
        Favorite favorite = new Favorite(3L, "Sopot", "Gdynia");
        favouriteRepository.save(favorite);

        assertTrue(
                favouriteRepository.existsByUidAndFromStationAndToStation(
                        3L,
                        "Sopot",
                        "Gdynia"
                ),
                "Ulubione połączenie powinno istnieć"
        );

        assertFalse(
                favouriteRepository.existsByUidAndFromStationAndToStation(
                        3L,
                        "Sopot",
                        "Warszawa"
                ),
                "Inne połączenie nie powinno istnieć"
        );
    }

    @Test
    @DisplayName("Delete Favorite")
    void testDeleteFavorite() {
        Favorite favorite = new Favorite(4L, "Zakopane", "Warszawa");
        favouriteRepository.save(favorite);

        Long fid = favorite.getFid();

        favouriteRepository.delete(favorite);

        assertTrue(
                favouriteRepository.findById(fid).isEmpty(),
                "Ulubione połączenie powinno zostać usunięte"
        );
    }
}