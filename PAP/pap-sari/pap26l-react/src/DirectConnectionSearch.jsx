import React, { useState, useEffect, useContext, useRef } from "react";
import { fetchApi, postApi } from "./util/connection";
import { JwtTokenContext } from "@app/util/sessionContext.jsx";
import { useNavigate, useLocation } from 'react-router-dom';
import StationSearch from "./components/StationSearch.jsx";
import "@css/search.css";

function ConnectionSearch() {
  const navigate = useNavigate();
  const location = useLocation();
  const startStationInputRef = useRef(null);
  const endStationInputRef = useRef(null);
  const [jwtToken] = useContext(JwtTokenContext);
  const [searchDate, setSearchDate] = useState(getCurrentDate());
  const [startStationText, setStartStationText] = useState("");
  const [endStationText, setEndStationText] = useState("");

  const [startStationId, setStartStationId] = useState(null);
  const [endStationId, setEndStationId] = useState(null);

  const [routes, setRoutes] = useState([]);

  // --- Zapamiętują nazwy stacji dla AKTUALNIE WYŚWIETLONYCH wyników ---
  const [displayedStartStation, setDisplayedStartStation] = useState("");
  const [displayedEndStation, setDisplayedEndStation] = useState("");

  const [searchTime, setSearchTime] = useState(() => {
    const now = new Date();
    const hours = String(now.getHours()).padStart(2, '0');
    const minutes = String(now.getMinutes()).padStart(2, '0');
    return `${hours}:${minutes}`;
  });

  const [connections, setConnections] = useState([]);
  const [limit, setLimit] = useState(5);
  const [isLoading, setIsLoading] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");
  const [suppressSuggestionsKey, setSuppressSuggestionsKey] = useState(0);

  const stationUrl = "/stations/search?name=";
  const trainUrl = "/train/";

  const formatTime = (timeData) => {
    if (!timeData) return "";
    if (Array.isArray(timeData)) {
      const hours = String(timeData[0]).padStart(2, '0');
      const minutes = String(timeData[1]).padStart(2, '0');
      return `${hours}:${minutes}`;
    }
    if (typeof timeData === "string") return timeData.substring(0, 5);
    return String(timeData);
  };

  // --- 1. ODBIERANIE PARAMETRÓW Z ADRESU URL LUB Z ULUBIONYCH ---
  useEffect(() => {
    const queryParams = new URLSearchParams(window.location.search);
    const fromParam = queryParams.get("from");
    const toParam = queryParams.get("to");
    const timeParam = queryParams.get("time");

    if (location.state?.fromFavorite) {
      if (location.state.from) setStartStationText(location.state.from);
      if (location.state.to) setEndStationText(location.state.to);
      if (location.state.time) setSearchTime(location.state.time);
      setSuppressSuggestionsKey((k) => k + 1);
    } else {
      if (fromParam) setStartStationText(fromParam);
      if (toParam) setEndStationText(toParam);
      if (timeParam) setSearchTime(timeParam);
    }

    if (fromParam || toParam || timeParam || location.state?.fromFavorite) {
      window.history.replaceState({}, document.title, window.location.pathname);
    }
  }, [location.state]);
  function getCurrentDate(){
    const now = new Date();
    return now.toISOString().split('T')[0];
  }
  // --- 2. AUTOMATYCZNE MAPOWANIE TEKSTU Z URL NA ID ---
  useEffect(() => {
    if (startStationText && !startStationId) {
      fetchApi(`${stationUrl}${encodeURIComponent(startStationText)}`, (data) => {
        if (Array.isArray(data) && data.length > 0) {
          const exactMatch = data.find(st => st.name.toLowerCase() === startStationText.toLowerCase()) || data[0];
          setStartStationId(exactMatch.localId || exactMatch.id);
        }
      }, jwtToken);
    }

    if (endStationText && !endStationId) {
      fetchApi(`${stationUrl}${encodeURIComponent(endStationText)}`, (data) => {
        if (Array.isArray(data) && data.length > 0) {
          const exactMatch = data.find(st => st.name.toLowerCase() === endStationText.toLowerCase()) || data[0];
          setEndStationId(exactMatch.localId || exactMatch.id);
        }
      }, jwtToken);
    }
  }, [startStationText, endStationText, startStationId, endStationId, jwtToken]);

  // --- 3. AUTOMATYCZNE WYWOŁANIE WYSZUKIWANIA PO WYKRYCIU OBU ID ---
  useEffect(() => {
    if (startStationId && endStationId && !hasSearched && !isLoading) {
<<<<<<< HEAD
      triggerSearch(startStationId, endStationId, searchTime, searchDate, startStationText, endStationText);
=======
      triggerSearch(startStationId, endStationId, searchTime, startStationText, endStationText, limit);
>>>>>>> 32f2633f3259e82186f138316be07dbba4ebd802
    }
  }, [startStationId, endStationId, hasSearched, isLoading, searchTime, startStationText, endStationText, limit]);

<<<<<<< HEAD
  // // --- RDZEŃ WYSZUKIWANIA POŁĄCZEŃ ---
  const triggerSearch = (fromId, toId, timeValue, dateValue, startName, endName) => {
=======
  // --- RDZEŃ WYSZUKIWANIA POŁĄCZEŃ ---
  const triggerSearch = (fromId, toId, timeValue, startName, endName, currentLimit = 5) => {
>>>>>>> 32f2633f3259e82186f138316be07dbba4ebd802
    setIsLoading(true);
    setHasSearched(true);
    setErrorMessage("");

    if (currentLimit === 5) {
      setConnections([]);
      setRoutes([]);
    }

    const formattedTime = timeValue.length === 5 ? `${timeValue}:00.0000` : timeValue;
<<<<<<< HEAD
    const relativeUrl =`/connections/search?fromStationId=${fromId}&toStationId=${toId}&time=${formattedTime}&date=${dateValue}`;
=======
    const relativeUrl = `/connections/search?fromStationId=${fromId}&toStationId=${toId}&time=${formattedTime}&limit=${currentLimit}`;
>>>>>>> 32f2633f3259e82186f138316be07dbba4ebd802

    try {
      fetchApi(
        relativeUrl,
        (data) => {
          setIsLoading(false);
          if (Array.isArray(data)) {
            setConnections(data);
            setDisplayedStartStation(startName);
            setDisplayedEndStation(endName);
          } else {
            console.error("Backend zwrócił błąd zamiast tablicy połączeń:", data);
            setErrorMessage("Wystąpił problem po stronie serwera przy przetwarzaniu wyników.");
          }
        },
        jwtToken, navigate
      );
    } catch (error) {
      console.error("Błąd krytyczny podczas wyszukiwania:", error);
      setIsLoading(false);
      setErrorMessage("Błąd połączenia. Upewnij się, że serwer działa prawidłowo.");
    }
  };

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

  function toggleRoute(routeId) {
    const existingRoute = routes.find(r => r.id === routeId);

    if (existingRoute) {
      setRoutes(prevRoutes =>
        prevRoutes.map(r => r.id === routeId ? { ...r, showStations: !r.showStations } : r)
      );
    } else {
      setRoutes(prevRoutes => [...prevRoutes, { id: routeId, stations: [], showStations: true, isLoading: true }]);

      fetchApi(`${trainUrl}${routeId}`, (response) => {
        Promise.resolve(
          response && typeof response.json === 'function' ? response.json() : response
        ).then((dataJson) => {
          let mappedStations = [];
          const routeArray = dataJson && Array.isArray(dataJson.route) ? dataJson.route : dataJson;

          if (Array.isArray(routeArray) && routeArray.length > 0) {
            mappedStations = routeArray.map(st => {
              if (st.station && st.station.name) return st.station.name;
              if (st.stationName) return st.stationName;
              if (st.name) return st.name;
              if (st.station && typeof st.station === 'string') return st.station;
              return st.station?.name || st.stop?.name || "Nieznana stacja";
            });
          } else {
            console.warn(`Nie znaleziono tablicy trasy dla ID ${routeId}:`, dataJson);
          }

          setRoutes(prevRoutes =>
            prevRoutes.map(r => r.id === routeId ? { ...r, stations: mappedStations, isLoading: false } : r)
          );
        }).catch(err => {
          console.error("Błąd podczas przetwarzania JSON stacji:", err);
          setRoutes(prevRoutes =>
            prevRoutes.map(r => r.id === routeId ? { ...r, isLoading: false, stations: ["Błąd ładowania stacji"] } : r)
          );
        });
      }, jwtToken);
    }
  }

  // -- OBSŁUGA FORMULARZA ---
  const handleSearchSubmit = async (e) => {
    e.preventDefault();

    if (!startStationText.trim() || !endStationText.trim()) {
      alert("Proszę wpisać nazwę stacji początkowej i docelowej!");
      return;
    }

    setIsLoading(true);
    setErrorMessage("");

    let currentStartId = startStationId;
    let currentEndId = endStationId;
    let finalStartName = startStationText;
    let finalEndName = endStationText;

    if (!currentStartId) {
      const result = await fetchStationIdAsync(startStationText);
      if (result) {
        currentStartId = result.id;
        finalStartName = result.name;
        setStartStationId(result.id);
        setStartStationText(result.name);
      } else {
        setIsLoading(false);
        setErrorMessage(`Nie znaleziono stacji: "${startStationText}"`);
        return;
      }
    }

    if (!currentEndId) {
      const result = await fetchStationIdAsync(endStationText);
      if (result) {
        currentEndId = result.id;
        finalEndName = result.name;
        setEndStationId(result.id);
        setEndStationText(result.name);
      } else {
        setIsLoading(false);
        setErrorMessage(`Nie znaleziono stacji: "${endStationText}"`);
        return;
      }
    }

<<<<<<< HEAD
    // Przekazujemy nazwy stacji do funkcji wykonawczej
    triggerSearch(currentStartId, currentEndId, searchTime, searchDate, finalStartName, finalEndName);
=======
    setLimit(5);
    triggerSearch(currentStartId, currentEndId, searchTime, finalStartName, finalEndName, 5);
>>>>>>> 32f2633f3259e82186f138316be07dbba4ebd802
  };

  const handleAddToFavorites = async (fromStationName, toStationName) => {
    if (typeof fromStationName !== "string" || typeof toStationName !== "string" || !fromStationName.trim() || !toStationName.trim()) {
      alert("Proszę wpisać poprawną nazwę stacji początkowej i docelowej przed dodaniem do ulubionych!");
      return;
    }

    const trimmedFrom = fromStationName.trim();
    const trimmedTo = toStationName.trim();

    if (trimmedFrom.toLowerCase() === trimmedTo.toLowerCase()) {
      alert("Stacja początkowa i docelowa nie mogą być takie same!");
      return;
    }

    let currentStartId = startStationId;
    let currentEndId = endStationId;
    let validatedStartName = trimmedFrom;
    let validatedEndName = trimmedTo;

    if (!currentStartId) {
      const result = await fetchStationIdAsync(trimmedFrom);
      if (result) {
        currentStartId = result.id;
        validatedStartName = result.name;
      } else {
        alert(`Nie można dodać do ulubionych: Stacja początkowa "${trimmedFrom}" nie istnieje w bazie danych!`);
        return;
      }
    }

    if (!currentEndId) {
      const result = await fetchStationIdAsync(trimmedTo);
      if (result) {
        currentEndId = result.id;
        validatedEndName = result.name;
      } else {
        alert(`Nie można dodać do ulubionych: Stacja docelowa "${trimmedTo}" nie istnieje w bazie danych!`);
        return;
      }
    }

    fetchApi("/pkp-connections/favorites", (currentFavorites) => {
      const isDuplicate = currentFavorites.some(
        (conn) =>
          conn.fromStation.toLowerCase() === validatedStartName.toLowerCase() &&
          conn.toStation.toLowerCase() === validatedEndName.toLowerCase()
      );

      if (isDuplicate) {
        alert("To połączenie znajduje się już w Twoich ulubionych!");
        return;
      }

      const bodyData = { fromStation: validatedStartName, toStation: validatedEndName };

      postApi("/pkp-connections/favorites", bodyData, jwtToken)
        .then(() => alert("⭐ Połączenie zostało dodane do ulubionych!"))
        .catch((err) => {
          console.warn("Błąd podczas dodawania do ulubionych:", err);
          alert("Nie można zapisać. Bezpośrednie połączenie nie istnieje");
        });
    }, jwtToken);
  };

  return (
    <div className="search-container">
      <h2>🔍 Wyszukiwarka Połączeń</h2>

      <form onSubmit={handleSearchSubmit} className="search-form">
        <StationSearch
          stationText={startStationText}
          setStationText={setStartStationText}
          setStationId={setStartStationId}
          inputRef={startStationInputRef}
          nextInputRef={endStationInputRef}
          label="Stacja początkowa:"
          placeholder="np. Warszawa Centralna"
          suppressKey={suppressSuggestionsKey}
        />

        <StationSearch
          stationText={endStationText}
          setStationText={setEndStationText}
          setStationId={setEndStationId}
          inputRef={endStationInputRef}
          nextInputRef={null}
          label="Stacja docelowa:"
          placeholder="np. Kraków Główny"
          suppressKey={suppressSuggestionsKey}
        />

        <div className="input-group">
          <label>Godzina odjazdu:</label>
          <input
            type="time"
            value={searchTime}
            onChange={(e) => setSearchTime(e.target.value)}
          />
        </div>

        <div className="input-group">
          <label>Data odjazdu:</label>
          <input
            type="date"
            value={searchDate}
            onChange={(e) => setSearchDate(e.target.value)}
          />
        </div>

        <div className="form-actions" style={{ display: "flex", gap: "10px", justifyContent: "center" }}>
          <button type="submit" className="search-btn" disabled={isLoading} style={{ padding: "0 20px" }}>
            {isLoading && connections.length === 0 ? "Pobieranie..." : "Szukaj połączeń"}
          </button>

          <button
            type="button"
            className="fav-add-btn"
            onClick={() => handleAddToFavorites(startStationText, endStationText)}
            title="Dodaj tę trasę do ulubionych"
            style={{
              padding: "0 15px",
              fontSize: "1.2rem",
              cursor: "pointer",
              backgroundColor: "#f39c12",
              border: "none",
              borderRadius: "4px",
              color: "white"
            }}
          >
            ⭐
          </button>
        </div>
      </form>

      {/* --- SEKCJA WYNIKÓW --- */}
      <div className="results-container">
        {isLoading && connections.length === 0 && (
          <div className="loading-state">
            <p>⏳ Trwa wyszukiwanie najlepszych połączeń... Proszę czekać.</p>
          </div>
        )}

        {errorMessage && !isLoading && (
          <div className="error-state">
            <p>❌ {errorMessage}</p>
          </div>
        )}

        {!isLoading && !errorMessage && hasSearched && connections.length === 0 && (
          <div className="no-results-state">
            <p>ℹ️ Nie znaleziono żadnych połączeń dla wybranych stacji i godziny.</p>
          </div>
        )}

        {!hasSearched && (
          <p className="no-results">Wyszukaj / Wybierz stacje z listy i kliknij Szukaj.</p>
        )}

        {/* Zmieniono niedziałające visibleCount na poprawne limit */}
        {connections.slice(0, limit).map((route, index) => {
          const cardKey = route.routeId || `${route.trainNumber}-${index}`;
          const rId = route.routeId;

          const currentRouteData = routes.find(r => r.id === rId);
          const isExpanded = currentRouteData ? currentRouteData.showStations : false;

          return (
            <div key={cardKey} className="connection-card">
              <div className="card-header">
                <span className="train-category">
                  {route.commercialCategory} {route.trainNumber}
                </span>
                <span className="carrier">{route.carrierCode}</span>
              </div>

              <div className="card-body">
                <div className="route-point">
                  <span className="time">{formatTime(route.departureTime)}</span>
                  <span className="station">{displayedStartStation}</span>
                  <small className="platform">
                    Peron: {route.departurePlatform} / Tor: {route.departureTrack}
                    </small>
                </div>

                <div className="route-arrow">➔</div>

                <div className="route-point">
                  <span className="time">{formatTime(route.arrivalTime)}</span>
                  <span className="station">{displayedEndStation}</span>
                  <small className="platform">&nbsp;</small>
                </div>
              </div>

              {rId && (
                <div className="multi-route-details" style={{ margin: "10px 0", textAlign: "center" }}>
                  <button
                    type="button"
                    className="toggle-route-btn"
                    onClick={() => toggleRoute(rId)}
                    style={{
                      background: "none",
                      border: "none",
                      color: "#aa3bff",
                      cursor: "pointer",
                      textDecoration: "underline",
                      fontSize: "0.85rem",
                      display: "inline-flex",
                      alignItems: "center",
                      gap: "5px"
                    }}
                  >
                    {isExpanded ? "▲ Ukryj trasę" : "▼ Pokaż trasę"}
                  </button>

                  {isExpanded && currentRouteData && (
                    <div className="stations-list" style={{ textAlign: "left", marginTop: "5px", paddingLeft: "15px" }}>
                      {currentRouteData.isLoading ? (
                        <p>Ładowanie stacji pośrednich...</p>
                      ) : currentRouteData.stations && currentRouteData.stations.length > 0 ? (
                        <ul style={{ margin: 0, paddingLeft: "15px", listStyleType: "circle" }}>
                          {currentRouteData.stations.map((station, stIdx) => (
                            <li key={stIdx}>{station}</li>
                          ))}
                        </ul>
                      ) : (
                        <p>Brak stacji pośrednich dla tej trasy</p>
                      )}
                    </div>
                  )}
                </div>
              )}
            </div>
          );
        })}

        {/* Zmieniono visibleCount na limit oraz zabezpieczono przed pokazywaniem przycisku w trakcie ładowania */}
        {!isLoading && connections.length >= limit && (
          <div className="load-more-container" style={{ textAlign: "center", margin: "20px 0" }}>
            <button
              type="button"
              className="load-more-btn"
              onClick={() => {
                const nextLimit = limit + 5;
                setLimit(nextLimit);
                triggerSearch(startStationId, endStationId, searchTime, startStationText, endStationText, nextLimit);
              }}
              style={{
                padding: "10px 20px",
                fontSize: "1rem",
                border: "none",
                borderRadius: "4px",
                cursor: "pointer",
                fontWeight: "bold"
              }}
            >
              🔄 Pokaż więcej
            </button>
          </div>
        )}

        {isLoading && connections.length > 0 && (
          <div className="loading-state" style={{ textAlign: "center", margin: "10px 0" }}>
            <p>⏳ Doczytywanie kolejnych połączeń...</p>
          </div>
        )}
      </div>
    </div>
  );
}

export default ConnectionSearch;