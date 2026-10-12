package com.pdk.session;

import com.pdk.data.user.User;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@RestController
public class SessionController {

    private static Logger LOG = LoggerFactory.getLogger(SessionController.class);

     @Autowired
    // JdbcUserDetailsManager userDetailsService;
    private JwtUserDetailService userDetailsService;

    // private final UserService userService;

    @Autowired
    private JwtService jwtService;




    @PostMapping(value = "/auth/register",
        consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE}
    )
    public String registerUser(@RequestBody AuthRequest authRequest, HttpServletResponse response, Model model) {
        String uname = authRequest.username;
        String psw = authRequest.password;
        if(psw.length() < 8) {
            model.addAttribute("error", "Password must be at least 8 characters long!");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "Password too short";
        }
        try{
            if(userDetailsService.userExists(uname)) {
            // Jeśli użytkownik już istnieje, wyświetlamy błąd
                model.addAttribute("error", "Użytkownik o tej nazwie już istnieje!");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return "User already exists";
            }
            
            LOG.info("Registering user: " + uname);
            // userDetailsService.
            userDetailsService.addUser(new User(
                uname, psw
            ));
            return "Registration Successful"; // Po zarejestrowaniu użytkownika, przekieruj na stronę logowania
        }
        catch(Exception e) {
            LOG.error("Error during registration for user: " + uname, e);
            model.addAttribute("error", "Error occurred during registration!");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return "Registration Failed";
        }
    }

    @PostMapping(value = "/auth/login",
        consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE}
    )
    @Transactional
    public String authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
        try{
        var user = userDetailsService.getUserByLogin(authRequest.username);
        LOG.info("Authenticating " + user);
        if(! (new BCryptPasswordEncoder().matches(authRequest.password, user.get().getPassword()))){
            throw new UsernameNotFoundException("Invalid user/password!");
        }
        return jwtService.generateToken(authRequest.getUsername(), Long.valueOf(user.get().getUid()));
        } catch (UsernameNotFoundException e) {
            LOG.error("Authentication failed for user: " + authRequest.username, e);
            return "Authentication Failed: " + e.getMessage();
        }
    }
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static public class AuthRequest {
        private String username;
        private String password;
    }
}