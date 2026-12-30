package com.riksdo.upi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins={"https://krrish12.github.io","http://localhost:3000"})
public class ApiController {
 private final OrderRepository repo;
 @Value("${riksdo.admin-token}") private String adminToken;
 @Value("${riksdo.download-token-hours:72}") private long tokenHours;
 @Value("${riksdo.product-file-url:}") private String productFileUrl;
 @Value("${riksdo.upi-id}") private String upiId;
 @Value("${riksdo.product-price-paise:19900}") private int pricePaise;
 public ApiController(OrderRepository repo){this.repo=repo;}
 public record CreateOrder(@NotBlank @Size(max=100) String name,@Email @NotBlank @Size(max=180) String email,@NotBlank @Size(max=30) String whatsapp){}
 public record SubmitUtr(@NotBlank @Size(max=80) String utr,@NotNull LocalDate paymentDate){}
 private String code(){return "RIK-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();}
 private String hash(String value){
  try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
  catch(Exception e){throw new IllegalStateException(e);}
 }
 private void admin(String token){if(token==null||!MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),adminToken.getBytes(StandardCharsets.UTF_8)))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED);}
 private Map<String,Object> view(Order o){return Map.of("orderId",o.orderCode,"name",o.customerName,"email",o.email,"whatsapp",o.whatsapp,"amount","199.00","currency","INR","status",o.status,"utr",o.utr==null?"":o.utr,"createdAt",o.createdAt.toString());}
 @PostMapping("/orders")
 public Map<String,Object> create(@Valid @RequestBody CreateOrder req){
  Order o=new Order();o.orderCode=code();o.customerName=req.name().trim();o.email=req.email().trim().toLowerCase();o.whatsapp=req.whatsapp().trim();o.amountPaise=pricePaise;o.upiId=upiId;o.status="AWAITING_PAYMENT";repo.save(o);
  return Map.of("orderId",o.orderCode,"amount","199.00","currency","INR","upiId",upiId,"status",o.status,"note",o.orderCode);
 }
 @PostMapping("/orders/{code}/utr")
 @Transactional
 public Map<String,Object> submit(@PathVariable String code,@Valid @RequestBody SubmitUtr req){
  Order o=repo.findByOrderCode(code).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!Set.of("AWAITING_PAYMENT","PAYMENT_SUBMITTED","REJECTED").contains(o.status))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"Order cannot accept UTR in current status");
  String utr=req.utr().trim();
  if(repo.existsByUtr(utr))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"UTR already submitted");
  o.utr=utr;o.paymentDate=req.paymentDate();o.status="PAYMENT_SUBMITTED";repo.save(o);
  return Map.of("orderId",o.orderCode,"status",o.status,"message","Payment details submitted. Delivery waits for manual bank verification.");
 }
 @GetMapping("/admin/orders")
 public List<Map<String,Object>> list(@RequestHeader(value="X-Admin-Token",required=false) String token){admin(token);return repo.findAllByOrderByCreatedAtDesc().stream().map(this::view).toList();}
 @PostMapping("/admin/orders/{code}/verify")
 @Transactional
 public Map<String,Object> verify(@PathVariable String code,@RequestHeader(value="X-Admin-Token",required=false) String token){
  admin(token);Order o=repo.findByOrderCode(code).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!"PAYMENT_SUBMITTED".equals(o.status))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"Order must have submitted UTR");
  if(productFileUrl.isBlank())throw new org.springframework.web.server.ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Set PRODUCT_FILE_URL before approving delivery");
  String raw=UUID.randomUUID().toString()+UUID.randomUUID();
  o.downloadTokenHash=hash(raw);o.downloadTokenExpiresAt=OffsetDateTime.now().plusHours(tokenHours);o.verifiedAt=OffsetDateTime.now();o.status="VERIFIED";repo.save(o);
  return Map.of("orderId",o.orderCode,"status",o.status,"downloadUrl","/api/download/"+o.orderCode+"?token="+raw,"expiresAt",o.downloadTokenExpiresAt.toString());
 }
 @PostMapping("/admin/orders/{code}/reject")
 @Transactional
 public Map<String,Object> reject(@PathVariable String code,@RequestHeader(value="X-Admin-Token",required=false) String token){
  admin(token);Order o=repo.findByOrderCode(code).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!"PAYMENT_SUBMITTED".equals(o.status))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT);
  o.status="REJECTED";repo.save(o);return Map.of("orderId",o.orderCode,"status",o.status);
 }
 @GetMapping("/download/{code}")
 public ResponseEntity<Void> download(@PathVariable String code,@RequestParam String token){
  Order o=repo.findByOrderCode(code).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!"VERIFIED".equals(o.status)||o.downloadTokenHash==null||o.downloadTokenExpiresAt.isBefore(OffsetDateTime.now())||!MessageDigest.isEqual(hash(token).getBytes(StandardCharsets.UTF_8),o.downloadTokenHash.getBytes(StandardCharsets.UTF_8)))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);
  if(productFileUrl.isBlank())throw new org.springframework.web.server.ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
  o.status="DELIVERED";o.deliveredAt=OffsetDateTime.now();repo.save(o);
  return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(productFileUrl)).build();
 }
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","ok","service","riksdo-upi-api");}
}