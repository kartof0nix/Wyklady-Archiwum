//  const baseUrl = "http://localhost:8081";
const baseUrl = "http://bonat.ovh:2024";

import { redirect } from "react-router";

// Pomocnicza funkcja do budowania pełnego adresu URL (unikamy powtarzania kodu)
function buildUrl(relativeUrl) {
    let url = baseUrl;
    if (relativeUrl[0] !== "/") url += '/';
    return url + relativeUrl;
}

/**
 * @param {String} relativeUrl relative api endpoint
 * @param {Function} setItems  function to be called when the async api call completes
 * @param {String} jwtToken    JWT authorization token
 */
function fetchApi(relativeUrl, setItems, jwtToken){
    const url = buildUrl(relativeUrl);
    fetch(url, {
        headers: {
            "Authorization": "Bearer " + jwtToken
        }
    }).then((res) => {
            if(res.status == 403 || res.status == 401){
                console.log("Unauthorized, redirecting to login");
                navigateMethod("/login");
            } else if(res.status == 500){
                console.log("Server error");
                navigateMethod("/error");
            }
        return res.json()
    }).then((json) => {
        setItems(json);
    });
}

/**
 * Funkcja do wysyłania żądań POST
 */
function postApi(relativeUrl, bodyData, jwtToken) {
    const url = buildUrl(relativeUrl);
    return fetch(url, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + jwtToken
        },
        body: JSON.stringify(bodyData)
    }).then((res) => {
        if (res.status === 403) throw redirect("/login");
        if (!res.ok) throw new Error("Błąd podczas dodawania (POST)");
        return res; // zwracamy response, żeby obsłużyć .then() w komponencie
    });
}

/**
 * Funkcja do wysyłania żądań DELETE
 */
function deleteApi(relativeUrl, jwtToken) {
    const url = buildUrl(relativeUrl);
    return fetch(url, {
        method: "DELETE",
        headers: {
            "Authorization": "Bearer " + jwtToken
        }
    }).then((res) => {
        if (res.status === 403) throw redirect("/login");
        if (!res.ok) throw new Error("Błąd podczas usuwania (DELETE)");
        return res;
    });
}


function login(request_username, request_password, setJWT, setFailed){
    var url = baseUrl + "/auth/login";
    fetch(url,
        {
            method: "POST",
            body: JSON.stringify({
                username: request_username,
                password: request_password
            }),
            headers: {
            "Content-type": "application/json",
            }
        }
    ).then((res) => {
        if(res.status != 200){
            setFailed(true);
            throw new Error("Invalid login/password");
        }
        console.log(res);
        return res.text()
    }).then(
        (jwt) => {
            setFailed(false);
            console.log(jwt);
            setJWT(jwt);
        }
    );
}


function register(request_username, request_password, setRes, setFailed){
    var url = baseUrl + "/auth/register";
    fetch(url,
        {
            method: "POST",
            body: JSON.stringify({
                username: request_username,
                password: request_password
            }),
            headers: {
            "Content-type": "application/json",
            }
        }
    ).then((res) => {
        if(res.status != 200){
            setFailed(true);
        }
        console.log(res);
        return res.text()
    }).then(
        (jwt) => {
            setFailed(false);
            console.log(jwt);
            setRes(jwt);
        }
    );
}


function authHeader() {
    const user = JSON.parse(localStorage.getItem('user'));

    if (user && user.accessToken) {
    return { 'x-access-token': user.accessToken };
} else {
    return {};
}
}

// Eksportujemy nowe funkcje
export { fetchApi, postApi, deleteApi, login, authHeader, register };