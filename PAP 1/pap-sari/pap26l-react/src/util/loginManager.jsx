import { jwtDecode } from 'jwt-decode' // import dependency


function getLoginFromJwt(jwtToken){
    try{
        var u = jwtDecode(jwtToken);
        // console.log(u.sub);
        return u.sub;

    } catch{
        return null;
    }
}

function getExpieryFromJwt(jwtToken){
    try{
        var u = jwtDecode(jwtToken);
        // console.log(u.exp);
        return u.exp;

    } catch{
        return null;
    }
}

function getUserIdFromJwt(jwtToken){
    try{
        var u = jwtDecode(jwtToken);
        // console.log(u.exp);
        return u.userId;

    } catch{
        return null;
    }
}

export {getLoginFromJwt, getExpieryFromJwt, getUserIdFromJwt}