import '@css/TopBar.css'
import { FaRegUser } from "react-icons/fa";
import {IconContext} from "react-icons";
import { Link } from 'react-router-dom';
import { createPortal } from 'react-dom';
import { useContext, useState } from 'react';
import { JwtTokenContext } from '@app/util/sessionContext';
import { getLoginFromJwt, getExpieryFromJwt , getUserIdFromJwt} from '@app/util/loginManager';

function Modal({ isOpen, onClose, children }) {
  if (!isOpen) return null;

  return createPortal(
    <div style={{
      position: 'fixed',
      top: 0,
      left: 0,
      right: 0,
      bottom: 0,
      backgroundColor: 'rgba(0, 0, 0, 0.2)',
      display: 'flex',
      alignItems: 'flex-start',
      justifyContent: 'flex-end'
    }}>
      <div className='userModal'>
        <button onClick={onClose}>x</button>
        {children}
      </div>
    </div>,
    document.body
  );
}

function TopBar() {

  const [isOpen, setIsOpen] = useState(false);
  const [jwtToken, setJwtToken] = useContext(JwtTokenContext);

  function close(){
    setIsOpen(false);
  }

  function handleLogout(){
    setJwtToken("");
  }
  var raw_username = getLoginFromJwt(jwtToken);
  var raw_expiration = getExpieryFromJwt(jwtToken);
  var raw_userId = getUserIdFromJwt(jwtToken);
  var uname = (raw_username != null ? raw_username : "logged out") ;
  var exp = (raw_expiration != null ? new Date(raw_expiration * 1000) : null) ;
  var userId = (raw_userId != null ? raw_userId : null) ;

  return (
    <>
    <div id="topbar-main">
        <div className='topbar' id='topbar-left'></div>

        <div className="topbar" id='topbar-center' name="top menu">
          <Link to="/" className="topEntry"> Home </Link>
          <Link to="/stations" className="topEntry"> Stations </Link>
          <Link to="/routes" className="topEntry"> Direct Routes </Link>
          <Link to="/multi-routes" className="topEntry"> Multi Routes </Link>
          <Link to="/departures" className="topEntry"> Departures </Link>
          {/* <Link to="/arrivals" className="topEntry"> Arrivals </Link> */}
        </div>

        <div className='topbar' id='topbar-right'>
          <p> {uname}</p>
            <div onClick={() => setIsOpen(!isOpen)}>
              <IconContext.Provider value={{ size: "2em" }}>
                <FaRegUser className="topEntry" />
              </IconContext.Provider>
            </div>
        </div>
        <Modal isOpen={isOpen} onClose={() => setIsOpen(false)}>
          <div className='userMenu'>
            <Link onClick={close} className="topEntry" to="/login"> Login </Link>
            <Link onClick={close} className="topEntry" to="/register"> Register </Link>
            <button onClick={() => {handleLogout(); close();}} className="topEntry"> Logout </button>
            <Link onClick={close} className="topEntry" to="/favorites"> Favorites </Link>
            <p> {exp != null ? "expires at: " + exp.toLocaleTimeString() : ""} </p>
            <p> Current user: { userId } </p>
          </div>
        </Modal>


    </div>
    </>
  );
}
export default TopBar;