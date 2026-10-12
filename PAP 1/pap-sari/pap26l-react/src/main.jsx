import { StrictMode, useContext} from 'react'
import { createRoot } from 'react-dom/client'
import '@css/index.css'
import { BrowserRouter, Routes, Route, Navigate, Outlet } from 'react-router-dom';



import App from './App.jsx'
import TopBar from "@components/TopBar.jsx"
import Stations from "./Stations.jsx"
import Footer from "@components/Footer.jsx"
import Credits from './credits.jsx';
import Login from '@components/Login.jsx';
import { useLocalStorage } from './util/hooks.jsx';
import { JwtTokenContext } from "@app/util/sessionContext.jsx"
import FavoriteConnections from './Favourites.jsx';
import ConnectionSearch from './DirectConnectionSearch.jsx';
import MultiConnectionSearch from './SwitchConnectionSearch copy.jsx';
import Departures from './Departures.jsx';
import Arrivals from './Arrivals.jsx';

import RegisterForm from './components/Register.jsx';
import ErrorPage from './components/error.jsx';


function ProtectedRoute() {
  const [jwtToken] = useContext(JwtTokenContext);

  if (!jwtToken) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet />;
}

function Content(){
  return (<BrowserRouter>
      <div className='AppRoot'>
        <StrictMode>
          <div className='AppRoot-Header'>
              <TopBar />
          </div>
          <div className='AppRoot-Menu'></div>
          <div className='AppRoot-Content'>
            <Routes>
                <Route path="/" element={<App />} />
                <Route path="/about" element={<App />} />
                <Route path="/credits" element={<Credits />} />
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<RegisterForm />} />
                <Route path="/error" element={<ErrorPage />} />

                <Route element={<ProtectedRoute />}>
                    <Route path="/routes-multi" element={<MultiConnectionSearch />} />
                    <Route path="/stations" element={<Stations />} />
                    <Route path="/favorites" element={<FavoriteConnections />} />
                    <Route path="/routes" element={<ConnectionSearch />} />
                    <Route path="/multi-routes" element={<MultiConnectionSearch />} />
                    <Route path="/departures" element={<Departures />}/>
                    <Route path="/arrivals" element={<Arrivals />}/>
                </Route>
            </Routes>
          </div>
          <div className='AppRoot-Footer'>
            <Footer />
          </div>

        </StrictMode>
      </div>
    </BrowserRouter>
  );
}

function MainElement(){
  const [jwtToken, setJwtToken] = useLocalStorage("jwt-token", "");
  return (
    <JwtTokenContext.Provider value={[jwtToken, setJwtToken]}>
      <Content />
    </JwtTokenContext.Provider>
  )
}

createRoot(document.getElementById('root')).render(
  <MainElement />,
)

