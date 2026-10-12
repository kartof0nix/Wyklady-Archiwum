import '@css/index.css'
import { useState, useEffect, useContext} from "react";
import {fetchApi} from "./util/connection"
import { JwtTokenContext } from "@app/util/sessionContext.jsx"

import { useNavigate } from 'react-router-dom';
function Stations() {
  

  const [jwtToken, setJwtToken] = useContext(JwtTokenContext);
  const navigate = useNavigate();
  const [items, setItems] = useState([]);
  const [dataIsLoaded, setDataIsLoaded] = useState(false);
  const [station, setStation] = useState("");
  
  var url = "/stations/search?name=";

  useEffect(() => handleSearch());

  function handleSearch(){
    console.log(station);
    fetchApi(url + station, setItems, jwtToken, navigate);
    
  }
  function handleStationChange(e){
    setStation(e.target.value);
    handleSearch();
  }

  return (
    <>
    <h1> Lista stacji </h1>
      <input name='station' value={station} onChange={handleStationChange}></input>
      <button onClick={handleSearch}>Search</button>
    <div className='flex-column'>
      {/* {stationList} */}
        {/* {stationList} */}
        <ul>
            {items.map((st) => <li> { st.name } <a href='/departures/stationId= { st.id } ' className='emoji-button'> 🚆 </a></li>)}
        </ul>
    </div>


    </>
  );
}
export default Stations;