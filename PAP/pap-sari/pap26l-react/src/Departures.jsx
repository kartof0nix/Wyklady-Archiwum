import '@css/index.css'
import '@css/departureForm.css'
import React, { useState, useEffect, useContext, useRef } from "react";
import {fetchApi} from "./util/connection"
import { JwtTokenContext } from "@app/util/sessionContext.jsx"
import { useNavigate } from 'react-router-dom';
import StationSearch from "./components/StationSearch.jsx";

function Departures() {

  const navigate = useNavigate();
  const [jwtToken, setJwtToken] = useContext(JwtTokenContext);
  const [searchTime, setSearchTime] = useState(getCurrentTime());
  const [searchDate, setSearchDate] = useState(getCurrentDate());

  const [items, setItems] = useState([]);
  const [departureName, setDepartureName] = useState("");
  const [departureId, setDepartureId] = useState("");
  const departureInputRef = useRef(null);

  const [train, setTrain] = useState({
    trainId: "",
    platform: "",
    track: "",
    name: ""
  });

  const [stop, setStop] = useState({
    stopId: "",
    trainId: "",
    departureTime: "",
    destination: ""
  });
  
  var url = "/stops/station/";
  var urlSt = "/stations/search?name=";
  var urlTr = "/train/";

  function getCurrentDate(){
    const now = new Date();
    return now.toISOString().split('T')[0];
  }

  function getCurrentTime() {
    const now = new Date();
    const hours = String(now.getHours()).padStart(2, '0');
    const minutes = String(now.getMinutes()).padStart(2, '0');
    return `${hours}:${minutes}`;
  }

  function formatTime(timeArray) {
    // If timeArray is a string split by ":" and convert to numbers
    if (typeof timeArray === 'string') {
      const parts = timeArray.split(':');
      if (parts.length >= 2) {
        timeArray = [parseInt(parts[0], 10), parseInt(parts[1], 10)];
      } else {
        console.error("Nie można sformatować czasu, nieprawidłowy format string: ", timeArray);
        return timeArray; // Return the original string if it cannot be parsed
      }
    }
    console.log("Formatowanie czasu z tablicy: ", timeArray);
    const hours = String(timeArray[0]).padStart(2, '0');
    const minutes = String(timeArray[1]).padStart(2, '0');
    return `${hours}:${minutes}`;
  }

  function handleSearchId(currentDepName = departureName, currentTime = searchTime, currentDate = searchDate){
    if (!currentDepName) return;
    fetchApi(urlSt + currentDepName, (json) =>{
        let stopId = null;
        if(Array.isArray(json)){
            if(json.length > 0){
                stopId = json[0].localId;
                console.log("Uzyskano id:", stopId)
            }
        }
        else if(json && json.id){
            stopId = json.id;
            console.log("Uzyskano id:", stopId)
        }
        if(stopId != null){
          console.log("Wychwytuje czas")
          handleSearch(stopId, currentTime, currentDate);}
    }, jwtToken, navigate);
    
// DO KOLEJNEGO WARUNKU STOP.ISONDATE

  }
  function addDestination(trainId, index){
    console.log("Szukanie stacji końcowej po id:", trainId)
    fetchApi(urlTr + trainId, (json) =>{
      if(json && json.route && json.route.length > 0){
        console.log("Weszło w pętle")
        const allStatons = json.route.map(st => st.station.name);
        const destination = allStatons.at(-1);
        setItems(preItems =>{
        const newItem = [...preItems];
        if(newItem[index]){
          newItem[index].stop.destination = destination;
          newItem[index].stop.stations = allStatons.slice(0, -1);
        }
        return newItem;
      });
      }
      
    }, jwtToken);
  }

  function handleSearch(stopId, targetTime, targetDate){
    console.log("Szukanie po id:", stopId)
    const fullUrl = `${url}${stopId}?time=${targetTime}:00&date=${targetDate}`;
    fetchApi(fullUrl, (json) =>{
      if(Array.isArray(json)){
        console.log("Weszło w pętle z stacjami :" , json, "czas " , targetTime)
        const mappedStops = json
        .filter(item => {
          if(item.departureTime != null){
            if(item.departureTime[0] > targetTime[0]) return true;
            if(item.departureTime[0] == targetTime[0] && item.departureTime[1] >= targetTime[1]) return true;
            return true;
          }
          return false;
        })
        .map(item => ({
          stop:
              {stopId: stopId,
              trainId: item.trainId,
              departureTime: formatTime(item.departureTime),
              platform: item.platform,
              track: item.track,
              destination: "Loading...",
              stations: "Loading...",
              showStations: false
          }
        }));
            console.log("Mapuje obiekt z czasem: ", mappedStops)
            const sortedByTime = mappedStops.sort((a, b) => 
            a.stop.departureTime.localeCompare(b.stop.departureTime)
            );
            setItems(sortedByTime);

            sortedByTime.forEach((item, index) =>{
              if(item.stop.trainId)
                addDestination(item.stop.trainId, index);
            });
        }
    }, jwtToken);
  }

  // function loadTime(){
  //   // const now = new Date().toLocaleTimeString();
  //   const time  = new Date(2026, 0, 1, 15, 30, 0); // Przykładowa data: 1 stycznia 2026, godzina 15:30:00
  //   const now = time.toLocaleTimeString();
  //   return now;
  // }
  function handleStationChange(e){
    setDeparture({
        id: "",
        name: e.target.value});
  }

  function toggleStations(stopId){
    setItems(preItems =>{

        return preItems.map(item => {
          if (item.stop.stopId === stopId){
              return{
                ...item,
                stop:{...item.stop, showStations: !item.stop.showStations}
              };
          }
          return item;
        })
    });
    // console.log("Wyjście " + JSON.stringify(items[0], null, 2));
  }

  return (
    <>
    <h1> Lista odjazdów </h1>
      <StationSearch
        stationText={departureName}
        setStationText={setDepartureName}
        setStationId={setDepartureId}
        inputRef={departureInputRef}
        nextInputRef={null}
        label="Stacja:"
        placeholder="np. Warszawa Centralna"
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

      <button onClick={() =>{
        handleSearchId(departureName, searchTime, searchDate);
        }}>Search</button>

      <div className='list-contener'>
          {items.map((item, index) => {
            return (
            <div key={index} className='frame'>
              <div className='data'>
                <span className='time'>Godzina odjazdu: {item.stop.departureTime}</span>
                <span className='number'>Stacja docelowa: {item.stop.destination}</span>
                <button onClick={() => toggleStations(item.stop.stopId)}>
                  {item.stop.showStations ? 'Ukryj trasę' : 'Pokaż trasę'}</button>
                {item.stop.showStations && (
                  <ul>
                    {item.stop.stations.map((station, idx)=>{
                      return <li key={idx}>{station}</li>
                    })}
                  </ul>
                )}
              </div>
            </div>)
          })}
      </div>
    </>
  );
}
export default Departures;