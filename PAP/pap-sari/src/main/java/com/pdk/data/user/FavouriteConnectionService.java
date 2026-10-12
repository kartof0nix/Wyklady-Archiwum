package com.pdk.data.user;

import lombok.RequiredArgsConstructor;

import com.pdk.data.PKP.PkpRouteRepository;
import com.pdk.data.CZ.CzRouteRepository;
import org.springframework.stereotype.Service;



@Service
@RequiredArgsConstructor
public class FavouriteConnectionService {

    private final PkpRouteRepository pkpRouteRepository;
    private final CzRouteRepository czRouteRepository;

    private final UserFavouriteRepository favoritesRepository;

    public Favorite addFavorite(Long userId, String startStation, String endStation) {
        boolean existsPKP = pkpRouteRepository.existsByStationNames(startStation, endStation);
        boolean existsCz = czRouteRepository.existsByStationNames(startStation, endStation);

        if (!existsPKP && !existsCz) {
            throw new IllegalArgumentException("Nie znaleziono takiego połączenia w rozkładzie jazdy!");
        }

        // Zapis do bazy ulubionych (tabela user_favorites)
        Favorite favorite = new Favorite(userId, startStation, endStation);
        return favoritesRepository.save(favorite);
    }
}