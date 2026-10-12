package com.pdk.data.user;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pkp-connections/favorites")
public class FavoriteController {
    private final UserFavouriteRepository favouriteRepository;
    private final FavouriteConnectionService favouriteConnectionService;

    public FavoriteController(UserFavouriteRepository favouriteRepository, FavouriteConnectionService favouriteConnectionService) {
        this.favouriteRepository = favouriteRepository;
        this.favouriteConnectionService = favouriteConnectionService;
    }

   @GetMapping
    public List<Favorite> getUserFavorites(@RequestAttribute("currentUserId") Long userId) {
        return favouriteRepository.findByUid(userId);
    }

    @PostMapping
    public ResponseEntity<Favorite> addFavorite(@RequestAttribute("currentUserId") Long userId,
                                                @RequestBody Map<String, String> payload) {
        String fromStation = payload.get("fromStation");
        String toStation = payload.get("toStation");

        Favorite saved = favouriteConnectionService.addFavorite(userId, fromStation, toStation);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFavorite(@RequestAttribute("currentUserId") Long userId,
                                               @PathVariable Long id) {
        favouriteRepository.findById(id).ifPresent(fav -> {
            if (fav.getUid().equals(userId)) {
                favouriteRepository.deleteById(id);
            }
        });
        return ResponseEntity.ok().build();
    }
}
