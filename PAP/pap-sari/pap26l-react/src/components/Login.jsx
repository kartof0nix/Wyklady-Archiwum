import '@css/index.css'

import { useState, useRef, useContext} from "react";
import {login} from "@app/util/connection"
import { JwtTokenContext } from "@app/util/sessionContext.jsx"
import { getLoginFromJwt } from '@app/util/loginManager';
import { Link } from 'react-router-dom';


export default function Login() {

  const [jwtToken, setJwtToken] = useContext(JwtTokenContext);
  const [loginFailed, setLoginFailed] = useState("");
  const loginRef = useRef(null);
  const passRef = useRef(null);

  var decoded_username = getLoginFromJwt(jwtToken);
  

  function handleLogin(){
    login(loginRef.current.value, passRef.current.value, setJwtToken, setLoginFailed);
    // setJwtToken(loginRef.current.value);
  }

  function LoginFailedDiv(){
    if(loginFailed){
      return (<div> <h5> Login Failed - invalid username/password! Try again!! </h5></div>)
    }
    return <div />
  }
    const handleKeyDown = (event) => {
      if (event.key == 'Enter') {
        const originElement = event.target;
        if(originElement.id == "login"){
          passRef.current.focus();
        }
        else if(originElement.id == "pass"){
          handleLogin();
        }
      }
  };
  return(
    <>
    <h1> Login to use PDK APP </h1>
    <h3> Enter your details </h3>
      <label>
        <p>Username</p>
        <input 
          id="login"
          ref = {loginRef} 
          type="text" 
          onKeyDown={handleKeyDown}
        />
      </label>
      <label>
        <p>Password</p>
        <input 
          ref = {passRef}
          id="pass"
          type="password" 
          onKeyDown={handleKeyDown}
        />
      </label>
      <div>
        <button type="submit" onClick={handleLogin}>Submit</button>
      </div>
      {/* <p> Current token: '{jwtToken}' </p> */}
      <LoginFailedDiv />
      <p> Logged in as '{decoded_username}' </p>
      <p>
      Don't have an account? 
        <Link  to="/register"> Create one </Link>
      </p>
    </>
  )
}
