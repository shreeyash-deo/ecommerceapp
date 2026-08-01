package com.ecommerce.project.security.jwt;

import com.ecommerce.project.security.services.UserDetailImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    @Value("${spring.app.jwtExpirationMs}")
    private int jwtExpirationMs;
    @Value("${spring.app.jwtSecret}")
    private String jwtSecret;
    private static final Logger logger= LoggerFactory.getLogger(JwtUtils.class);
    @Value("${spring.app.jwtCookieName}")
    private String jwtCookie;
//    public String getJwtFromHeader(HttpServletRequest request){
//         String bearerToken=request.getHeader("Authorization");
//         logger.debug("Authorization Header: {} ",bearerToken);
//         if(bearerToken!=null && bearerToken.startsWith("Bearer ")){
//             return bearerToken.substring(7);
//         }
//         return null;
//    }
    public String getJwtFromCookies(HttpServletRequest request){
        Cookie cookie = WebUtils.getCookie(request,jwtCookie);
        if(cookie!=null){
            return cookie.getValue();
        }
        else {
            return null;
        }
    }
    public ResponseCookie genrateJwtCookie(UserDetailImpl userDetail){
        String jwt=genrateTokenFromUserName(userDetail.getUsername());
        ResponseCookie responseCookie=ResponseCookie.from(jwtCookie,jwt)
                .path("/api")
                .maxAge(24*60*60)
                .httpOnly(false)
                .build();
        return responseCookie;
    }
    public ResponseCookie getCleanJwtCookie(){
        ResponseCookie responseCookie=ResponseCookie.from(jwtCookie,null)
                .path("/api")
                .build();
        return responseCookie;
    }
    public String genrateTokenFromUserName(String username){
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime()+ jwtExpirationMs))
                .signWith(Key())
                .compact();
    }
    public String getUserNameFromToken(String token){
        return Jwts.parser()
                .verifyWith((SecretKey) Key())
                .build().parseSignedClaims(token)
                .getPayload().getSubject();
    }
    private Key Key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

     public boolean validateJwtToken(String authToken){
        try {
            System.out.println("Validate");
            Jwts.parser().verifyWith((SecretKey) Key()).build().parseSignedClaims(authToken);
            return true;
        }
        catch (MalformedJwtException e){
            logger.error("Invalid Jwt Token : {}",e.getMessage());
        }
        catch (ExpiredJwtException e){
            logger.error("Jwt Token is expired: {}",e.getMessage());
        }
        catch (UnsupportedJwtException e){
            logger.error("Jwt Token is unsuported: {}",e.getMessage());
        }
        catch (IllegalArgumentException e){
            logger.error("Jwt claims String is empty: {}",e.getMessage());
        }
        return false;
    }
}
