import '@css/index.css'

import { useState, useRef} from "react";
import {register} from "@app/util/connection"
import { getLoginFromJwt } from '@app/util/loginManager';
import { Link } from 'react-router-dom';


export default function RegisterForm()  {

  const [registerStatus, setRegisterStatus] = useState("");
  const [loginFailed, setLoginFailed] = useState("");
  const [failedMsg, setFailedMsg] = useState("");

  const loginRef = useRef(null);
  const passRef = useRef(null);
  const confirm_passRef = useRef(null);


  var decoded_username = getLoginFromJwt(registerStatus);
  

  function handleRegister(){
    if(passRef.current.value != confirm_passRef.current.value){
        setFailedMsg("The password don't match!");
        return;
    } if (passRef.current.value.length < 8){
        setFailedMsg("The password must be at least 8 characters!");
        return;
    }
    setFailedMsg("");

    register(loginRef.current.value, passRef.current.value, setRegisterStatus, setLoginFailed);
    // setJwtToken(loginRef.current.value);
  }

  function LoginFailedDiv(){
    if(loginFailed){
      return (<div> <h5> Login Failed - invalid username/password! Try again!! </h5></div>)
    }
    return <div />
  }
  function MismatchDiv(){
      return (<div> <h5> {failedMsg} </h5></div>)
  }
    const handleKeyDown = (event) => {
      if (event.key == 'Enter') {
        const originElement = event.target;
        if(originElement.id == "login"){
          passRef.current.focus();
        }
        else if(originElement.id == "pass"){
          confirm_passRef.current.focus();
        } else if(originElement.id == "confirm_pass"){
          handleRegister();
        }
      }
  };
  return(
    <>
    <h1> Register to use PDK APP </h1>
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
      <label>
        <p>Confirm Password</p>
        <input 
          ref = {confirm_passRef}
          id="confirm_pass"
          type="password" 
          onKeyDown={handleKeyDown}
        />
      </label>
      <div>
        <button type="submit" onClick={handleRegister}>Register</button>
      </div>
      <p> Logged in as '{decoded_username}' </p>
      <p>
      Already have an account?
        <Link to="/login"> Log in </Link>
      </p>
      <p> {registerStatus} </p>
      {/* <p> Current token: '{jwtToken}' </p> */}
      <LoginFailedDiv />
      <MismatchDiv />
    </>
  )
}
