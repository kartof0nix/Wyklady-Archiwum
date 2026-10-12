import React, { useState, useEffect, useContext, useRef } from "react";
import { useNavigate } from "react-router-dom";
import { fetchApi, postApi, deleteApi } from "./util/connection";
import { JwtTokenContext } from "@app/util/sessionContext.jsx";
import '@css/search.css';

function FavoriteConnections() {
  const navigate = useNavigate();
  const [jwtToken] = useContext(JwtTokenContext);

  const [favorites, setFavorites] = useState([]);
  const [fromStation, setFromStation] = useState("");
  const [toStation, setToStation] = useState("");

  // --- PODPIĘCIE MECHANIZMU PODPOWIEDZI ---
  const [fromSuggestions, setFromSuggestions] = useState([]);
  const [toSuggestions, setToSuggestions] = useState([]);

  const isSelectingFromRef = useRef(false);
  const isSelectingToRef = useRef(false);
  const toStationInputRef = useRef(null);

  const stationUrl = "/stations/search?name=";

  const loadFavorites = () => {
    fetchApi("/pkp-connections/favorites", setFavorites, jwtToken);
  };

  useEffect(() => {
    if (!jwtToken || jwtToken === "undefined" || jwtToken === "null") {
      console.warn("Próba pobrania ulubionych bez ważnego tokenu JWT.");
      return;
    }
    loadFavorites();
  }, [jwtToken]);

  // --- DEBOUNCE DLA STACJI POCZĄTKOWEJ ---
  useEffect(() => {
    if (fromStation.trim() === "") {
      setFromSuggestions([]);
      return;
    }
    if (isSelectingFromRef.current) {
      isSelectingFromRef.current = false;
      return;
    }

    const delayDebounce = setTimeout(() => {
      fetchApi(stationUrl + encodeURIComponent(fromStation), setFromSuggestions, jwtToken);
    }, 300);

    return () => clearTimeout(delayDebounce);
  }, [fromStation, jwtToken]);

  // --- DEBOUNCE DLA STACJI DOCELOWEJ ---
  useEffect(() => {
    if (toStation.trim() === "") {
      setToSuggestions([]);
      return;
    }
    if (isSelectingToRef.current) {
      isSelectingToRef.current = false;
      return;
    }

    const delayDebounce = setTimeout(() => {
      fetchApi(stationUrl + encodeURIComponent(toStation), setToSuggestions, jwtToken);
    }, 300);

    return () => clearTimeout(delayDebounce);
  }, [toStation, jwtToken]);

  // --- OBSŁUGA KLIKNIĘĆ ENTER W POLACH INPUT ---
  const handleFromKeyDown = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      if (fromSuggestions.length > 0) {
        const firstSuggestion = fromSuggestions[0];
        isSelectingFromRef.current = true;
        setFromStation(firstSuggestion.name);
        setFromSuggestions([]);
      }
      if (toStationInputRef.current) {
        toStationInputRef.current.focus();
      }
    }
  };

  const handleToKeyDown = (e) => {
    if (e.key === "Enter") {
      if (toSuggestions.length > 0) {
        e.preventDefault();
        const firstSuggestion = toSuggestions[0];
        isSelectingToRef.current = true;
        setToStation(firstSuggestion.name);
        setToSuggestions([]);
      }
    }
  };

  // --- FUNKCJA POMOCNICZA: Pobieranie ID stacji ze słownika ---
  const fetchStationIdAsync = (stationName) => {
    return new Promise((resolve) => {
      fetchApi(`${stationUrl}${encodeURIComponent(stationName)}`, (data) => {
        if (Array.isArray(data) && data.length > 0) {
          const exactMatch = data.find(st => st.name.toLowerCase() === stationName.toLowerCase()) || data[0];
          resolve({ id: exactMatch.localId || exactMatch.id, name: exactMatch.name });
        } else {
          resolve(null);
        }
      }, jwtToken);
    });
  };

  // --- OBSŁUGA DODAWANIA ULUBIONEGO POŁĄCZENIA Z WALIDACJĄ RELACJI ---
  const handleAddConnection = async (e) => {
    e.preventDefault();

    const trimmedFrom = fromStation.trim();
    const trimmedTo = toStation.trim();

    // 1. Podstawowa walidacja pustych pól
    if (!trimmedFrom || !trimmedTo) return;

    // 2. Walidacja: Czy stacja początkowa i końcowa nie są takie same
    if (trimmedFrom.toLowerCase() === trimmedTo.toLowerCase()) {
      alert("Stacja początkowa i docelowa nie mogą być takie same!");
      return;
    }

    // 3. Walidacja istnienia fizycznych stacji w słowniku bazy danych
    const startResult = await fetchStationIdAsync(trimmedFrom);
    if (!startResult) {
      alert(`Stacja początkowa "${trimmedFrom}" nie została znaleziona w bazie danych!`);
      return;
    }

    const endResult = await fetchStationIdAsync(trimmedTo);
    if (!endResult) {
      alert(`Stacja docelowa "${trimmedTo}" nie została znaleziona w bazie danych!`);
      return;
    }

    // Oficjalne poprawne nazwy ze słownika (z wielkich liter, pełne nazwy)
    const validatedStartName = startResult.name;
    const validatedEndName = endResult.name;

    // 4. Sprawdzenie duplikatu w pamięci lokalnej komponentu
    const isDuplicate = favorites.some(
      (conn) =>
        conn.fromStation.toLowerCase() === validatedStartName.toLowerCase() &&
        conn.toStation.toLowerCase() === validatedEndName.toLowerCase()
    );

    if (isDuplicate) {
      alert("To połączenie znajduje się już na liście Twoich ulubionych!");
      return;
    }

    // 5. TEST ROZKŁADU JAZDY: Sprawdzenie, czy między stacjami istnieją jakiekolwiek pociągi
    const now = new Date();
    const currentTime = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:00.0000`;
    const checkUrl = `/connections/search?fromStationId=${startResult.id}&toStationId=${endResult.id}&time=${currentTime}`;

    fetchApi(checkUrl, (availableConnections) => {
      if (!Array.isArray(availableConnections) || availableConnections.length === 0) {
        alert(`Nie można zapisać: Brak bezpośrednich połączeń kolejowych pomiędzy stacjami ${validatedStartName} a ${validatedEndName}!`);
        return;
      }

      const bodyData = {
        fromStation: validatedStartName,
        toStation: validatedEndName,
      };

      postApi("/pkp-connections/favorites", bodyData, jwtToken)
        .then(() => {
          loadFavorites();
          setFromStation("");
          setToStation("");
          setFromSuggestions([]);
          setToSuggestions([]);
          alert("⭐ Połączenie zostało pomyślnie dodane!");
        })
        .catch((err) => {
          console.error("Błąd sieci lub bazy podczas dodawania:", err);
          alert("Wystąpił problem z serwerem podczas ostatecznego zapisu.");
        });

    }, jwtToken);
  };

  const handleRemoveConnection = (id) => {
    deleteApi(`/pkp-connections/favorites/${id}`, jwtToken)
      .then(() => loadFavorites())
      .catch((err) => console.error("Błąd podczas usuwania:", err));
  };

  const handleSearchFavorite = (from, to) => {
    const now = new Date();
    const hours = String(now.getHours()).padStart(2, '0');
    const minutes = String(now.getMinutes()).padStart(2, '0');
    const currentTime = `${hours}:${minutes}`;

    navigate(
      `/routes?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}&time=${currentTime}`,
      { state: { fromFavorite: true, from, to, time: currentTime } }
    );
  };
  const handleSearchFavoriteMulti = (from, to) => {
    const now = new Date();
    const hours = String(now.getHours()).padStart(2, "0");
    const minutes = String(now.getMinutes()).padStart(2, "0");
    const currentTime = `${hours}:${minutes}`;

    navigate(
      `/routes-multi?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}&time=${currentTime}`,
      {
        state: {
          fromFavorite: true,
          from,
          to,
          time: currentTime,
          mode: "multi"
        }
      }
    );
  };
  return (
    <div className="favorites-container">
      <h2>⭐ Twoje Ulubione Połączenia</h2>

      <form onSubmit={handleAddConnection} className="favorites-form" style={{ display: 'flex', flexDirection: 'column', gap: '10px', alignItems: 'center' }}>

        {/* Stacja początkowa */}
        <div className="input-group" style={{ position: "relative" }}>
          <input
            type="text"
            placeholder="Stacja początkowa..."
            value={fromStation}
            onChange={(e) => setFromStation(e.target.value)}
            onKeyDown={handleFromKeyDown}
            autoComplete="off"
          />
          {fromSuggestions.length > 0 && (
            <ul className="suggestions-list-container">
              {fromSuggestions.map((st) => (
                <li key={st.localId || st.name || st.id}>
                  <button
                    type="button"
                    className="suggestion-btn"
                    onClick={() => {
                      isSelectingFromRef.current = true;
                      setFromStation(st.name);
                      setFromSuggestions([]);
                    }}
                  >
                    <span className="suggestion-icon">📍</span>
                    <span className="suggestion-text">{st.name}</span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Stacja docelowa */}
        <div className="input-group" style={{ position: "relative" }}>
          <input
            type="text"
            placeholder="Stacja docelowa..."
            value={toStation}
            onChange={(e) => setToStation(e.target.value)}
            onKeyDown={handleToKeyDown}
            ref={toStationInputRef}
            autoComplete="off"
          />
          {toSuggestions.length > 0 && (
            <ul className="suggestions-list-container">
              {toSuggestions.map((st) => (
                <li key={st.localId || st.name || st.id}>
                  <button
                    type="button"
                    className="suggestion-btn"
                    onClick={() => {
                      isSelectingToRef.current = true;
                      setToStation(st.name);
                      setToSuggestions([]);
                    }}
                  >
                    <span className="suggestion-icon">📍</span>
                    <span className="suggestion-text">{st.name}</span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>

        <button type="submit" style={{ padding: '8px 20px', cursor: 'pointer' }}>Zapisz</button>
      </form>

      {favorites.length === 0 ? (
        <p className="no-favorites">Wygląda na to, że nie masz jeszcze ulubionych połączeń.</p>
      ) : (
        <div className="favorites-list-container" style={{ width: "100%", maxWidth: "500px", margin: "20px auto 0" }}>
          {favorites.map((conn) => (
            <div key={conn.fid} className="connection-card" style={{ cursor: "default" }}>
              <div className="card-body">
                <div className="route-point">
                  <div className="route-main-info" style={{ display: 'flex', alignItems: 'baseline', gap: '8px' }}>
                    <span className="station" style={{ fontWeight: '500', fontSize: '1rem' }}>
                      {conn.fromStation}
                    </span>
                  </div>
                </div>

                <div className="route-arrow">➔</div>

                <div className="route-point">
                  <div className="route-main-info" style={{ display: 'flex', alignItems: 'baseline', gap: '8px' }}>
                    <span className="station" style={{ fontWeight: '500', fontSize: '1rem' }}>
                      {conn.toStation}
                    </span>
                  </div>
                </div>
              </div>

              <div className="card-actions" style={{
                display: 'flex',
                justifyContent: 'flex-end',
                gap: '15px',
                marginTop: '12px',
                paddingTop: '8px',
                borderTop: '1px solid rgba(255,255,255,0.1)'
              }}>
                <button
                  type="button"
                  onClick={() => handleSearchFavorite(conn.fromStation, conn.toStation)}
                  className="search-fav-button"
                  title="Szukaj połączenia od teraz"
                  style={{ background: 'none', border: 'none', cursor: 'pointer', fontSize: '1.2rem', padding: '4px' }}
                >
                  🔍 Szukaj bezpośrednie
                </button>
                <button
                  type="button"
                  onClick={() => handleSearchFavoriteMulti(conn.fromStation, conn.toStation)}
                  className="search-fav-button"
                  title="Szukaj połączeń z przesiadkami"
                  style={{ background: "none", border: "none", cursor: "pointer", fontSize: "1.2rem", padding: "4px" }}
                >
                  🔍 Szukaj pośrednie
                </button>

                <button
                  type="button"
                  onClick={() => handleRemoveConnection(conn.fid)}
                  className="delete-button"
                  title="Usuń połączenie"
                  style={{ background: 'none', border: 'none', cursor: 'pointer', fontSize: '1rem', padding: '4px', color: '#e74c3c' }}
                >
                  ❌ Usuń z ulubionych
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default FavoriteConnections;