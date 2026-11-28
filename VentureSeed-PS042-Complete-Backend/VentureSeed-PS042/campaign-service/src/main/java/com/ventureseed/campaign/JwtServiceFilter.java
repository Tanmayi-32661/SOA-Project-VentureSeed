package com.ventureseed.campaign;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;

@Component
public class JwtServiceFilter extends OncePerRequestFilter {
 private final SecretKey key; private final String internalToken;
 public JwtServiceFilter(@Value("${jwt.secret}") String secret,@Value("${internal.service-token:}") String internalToken){
  if(secret==null||secret.length()<32)throw new IllegalArgumentException("JWT_SECRET must contain at least 32 characters");
  key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.internalToken=internalToken;
 }
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  String path=request.getServletPath();
  if(isPublic(request.getMethod(),path)){chain.doFilter(request,response);return;}
  if(isInternalOnly(path)){
   String supplied=request.getHeader("X-Internal-Service-Token");
   if(internalToken==null||internalToken.isBlank()||supplied==null||!java.security.MessageDigest.isEqual(internalToken.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8))){response.sendError(401,"Internal service authentication required");return;}
   chain.doFilter(new ClaimsRequest(request,"internal","INTERNAL","internal"),response);return;
  }
  String header=request.getHeader("Authorization");
  final Claims claims;
  try{
   if(header==null||!header.startsWith("Bearer "))throw new IllegalArgumentException("Missing bearer token");
   claims=Jwts.parser().verifyWith(key).build().parseSignedClaims(header.substring(7)).getPayload();
  }catch(Exception e){response.sendError(401,"Invalid or missing bearer token");return;}
  chain.doFilter(new ClaimsRequest(request,claims.getSubject(),String.valueOf(claims.get("role")),String.valueOf(claims.get("email"))),response);
 }
 private boolean isPublic(String method,String path){
  if("GET".equals(method)&&path.equals("/campaigns"))return true;
  if("GET".equals(method)&&(path.matches("/campaigns/[0-9]+")||path.matches("/campaigns/[0-9]+/(trust|evidence|verification-history|updates)")))return true;
  return path.equals("/actuator/health");
 }
 private boolean isInternalOnly(String path){return path.matches("/campaigns/[0-9]+/contribution");}
 private static final class ClaimsRequest extends HttpServletRequestWrapper{
  private final String id,role,email;
  ClaimsRequest(HttpServletRequest request,String id,String role,String email){super(request);this.id=id;this.role=role;this.email=email;}
  @Override public String getHeader(String name){if("X-User-Id".equalsIgnoreCase(name))return id;if("X-User-Role".equalsIgnoreCase(name))return role;if("X-User-Email".equalsIgnoreCase(name))return email;return super.getHeader(name);}
  @Override public Enumeration<String> getHeaders(String name){String value=getHeader(name);return value==null?super.getHeaders(name):Collections.enumeration(Collections.singletonList(value));}
}
}
