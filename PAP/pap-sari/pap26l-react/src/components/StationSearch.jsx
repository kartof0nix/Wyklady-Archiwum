import React, { useState, useEffect, useRef, useContext } from "react";
// import PropTypes from "prop-types";
import { fetchApi } from "../util/connection";
import { JwtTokenContext } from "../util/sessionContext.jsx";

function StationSearch({
  stationText,
  setStationText,
  setStationId,
  inputRef,
  nextInputRef,
  placeholder = "",
  label = "",
  suppressKey = null,
}) {
  const [jwtToken] = useContext(JwtTokenContext);
  const [suggestions, setSuggestions] = useState([]);
  const selectingRef = useRef(false);

  const stationUrl = "/stations/search?name=";

  // When `suppressKey` changes it means parent populated the field
  // (e.g. from favorites). Temporarily mark selectingRef to prevent
  // firing the suggestions fetch for that initial programmatic value.
  useEffect(() => {
    if (suppressKey !== null) {
      selectingRef.current = true;
    }
  }, [suppressKey]);

  useEffect(() => {
    if (!stationText || stationText.trim() === "") {
      setSuggestions([]);
      return;
    }

    if (selectingRef.current) {
      selectingRef.current = false;
      return;
    }

    const t = setTimeout(() => {
      fetchApi(stationUrl + encodeURIComponent(stationText), setSuggestions, jwtToken);
    }, 300);

    return () => clearTimeout(t);
  }, [stationText, jwtToken]);

  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      if (suggestions.length > 0) {
        const first = suggestions[0];
        selectingRef.current = true;
        setStationText(first.name);
        setStationId(first.localId || first.id);
        setSuggestions([]);
      }
      if (nextInputRef && nextInputRef.current) nextInputRef.current.focus();
    }
  };

  const handleSelect = (st) => {
    selectingRef.current = true;
    setStationText(st.name);
    setStationId(st.localId || st.id);
    setSuggestions([]);
    if (nextInputRef && nextInputRef.current) nextInputRef.current.focus();
  };

  return (
    <div className="input-group" style={{ position: "relative" }}>
      {label ? <label>{label}</label> : null}
      <input
        type="text"
        placeholder={placeholder}
        value={stationText}
        onChange={(e) => {
          setStationText(e.target.value);
          setStationId(null);
        }}
        onKeyDown={handleKeyDown}
        autoComplete="off"
        ref={inputRef}
      />

      {suggestions && suggestions.length > 0 && (
        <ul className="suggestions-list-container">
          {suggestions.map((st) => (
            <li key={st.localId || st.name || st.id}>
              <button type="button" className="suggestion-btn" onClick={() => handleSelect(st)}>
                <span className="suggestion-icon">📍</span>
                <span className="suggestion-text">{st.name}</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

// StationSearch.propTypes = {
//   stationText: PropTypes.string.isRequired,
//   setStationText: PropTypes.func.isRequired,
//   setStationId: PropTypes.func.isRequired,
//   inputRef: PropTypes.object,
//   nextInputRef: PropTypes.object,
//   placeholder: PropTypes.string,
//   label: PropTypes.string,
// };

export default StationSearch;
