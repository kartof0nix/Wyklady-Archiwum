import '@css/index.css'
import '@css/Footer.css'
import { Link } from 'react-router-dom';


function Footer() {

  return (
    <>
        <div className="Footer" name="footer">
          <p>
            <Link to="/credits"> Credits </Link>
          </p>
          
          <p>
            <a href='https://www.spojenka.cz/jrdata'>Source of Czechia data</a>
          </p>
          <p>
            <a href='https://www.intercity.pl/pl/'>PKP Intercity</a>
          </p>
          <p>
            <a href='https://gitlab-stud.elka.pw.edu.pl/air/pap-sari'>Git repositiory</a>
          </p>
        </div>
    </>
  );
}

export default Footer;