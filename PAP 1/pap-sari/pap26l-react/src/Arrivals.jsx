import '@css/index.css'
import "@css/search.css";
import '@css/departureForm.css'
import React, { useState, useEffect, useContext} from "react";
import {fetchApi} from "./util/connection"
import { JwtTokenContext } from "@app/util/sessionContext.jsx"
import { useNavigate } from 'react-router-dom';

function Arrivals() {
  const navigate = useNavigate();

  const [jwtToken, setJwtToken] = useContext(JwtTokenContext);
  const [searchTime, setSearchTime] = useState(getCurrentTime());
  const [searchDate, setSearchDate] = useState(getCurrentDate());


  const [items, setItems] = useState([]);
  const [arrival, setArrival] = useState({
    id: "",
    name: ""
  })

  const [isLoading, setIsLoading] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const [stop, setStop] = useState({
    stopId: "",
    trainId: "",
    arrivalTime: "",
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
    if (!timeArray || !Array.isArray(timeArray)) return "00:00";
    const hours = String(timeArray[0]).padStart(2, '0');
    const minutes = String(timeArray[1]).padStart(2, '0');
    return `${hours}:${minutes}`;
  }

  function handleSearchId(currentDep = arrival, currentTime = searchTime, currentDate = searchDate){
    if (!currentDep.name) return;
    console.log("Weszło w handle")
    setIsLoading(true);
    setErrorMessage("");
    setItems([]);

    fetchApi(urlSt + currentDep.name, (json) =>{
          console.log("Weszło w pętlę")
        let stopId = null;
        if(Array.isArray(json)){
            if(json.length > 0){
                stopId = json[0].pkpId;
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
        const destination = json.route.at(-1).station.name;

        setItems(preItems =>{
        const newItem = [...preItems];
        if(newItem[index]){
          newItem[index].stop.destination = destination;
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
      setIsLoading(false);
      if(Array.isArray(json)){
        console.log("Weszło w pętle")
        const mappedStops = json
          .map(item => ({
            stop:
                {stopId: stopId,
                trainId: item.trainId,
                arrivalTime: formatTime(item.arrivalTime),
                destination: "Loading..."
                }
          }));
          console.log("Mapuje obiekt z czasem: ", mappedStops)
          const sortedByTime = mappedStops.sort((a, b) => 
          a.stop.arrivalTime.localeCompare(b.stop.arrivalTime)
          );
          setItems(sortedByTime);

          sortedByTime.forEach((item, index) =>{
            if(item.stop.trainId)
              addDestination(item.stop.trainId, index);
          });
        }
    }, jwtToken);
  }

  function handleStationChange(e){
    setArrival({
        id: "",
        name: e.target.value
    });
  }

  return (
    <>
    <h1> Lista przyjazdów </h1>
      <input name='arrival_station' value={arrival.name} onChange={handleStationChange}></input>
      
      <div className="input-group">
          <label>Godzina przyjazdu:</label>
          <input
            type="time"
            value={searchTime}
            onChange={(e) => setSearchTime(e.target.value)}
          />
        </div>
      <div className="input-group">
          <label>Data przyjazdu:</label>
          <input
            type="date"
            value={searchDate}
            onChange={(e) => setSearchDate(e.target.value)}
          />
        </div>

      <button onClick={() =>{
        handleSearchId(arrival, searchTime, searchDate);
        }}>Search</button>

    <div className='list-contener'>
        {items.map((item, index) => {
          return (
          <div key={index} className='frame'>
            <div className='data'>
              <span className='time'>Godzina przyjazdu: {item.stop.arrivalTime}</span>
              <span className='number'>Stacja docelowa: {item.stop.destination}</span>
            </div>
          </div>)
        })}
    </div>
    </>
  );
}
export default Arrivals;
