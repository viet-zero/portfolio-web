package com.portfolio.messaging;

import com.portfolio.entity.User;
import java.io.IOException;
import java.nio.file.Files;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/orders/{orderId}")
public class OrderMessagingController {
    private final OrderMessagingService messaging;
    public OrderMessagingController(OrderMessagingService messaging){this.messaging=messaging;}

    @GetMapping("/messages")
    public java.util.List<MessageView> messages(@PathVariable Long orderId,@AuthenticationPrincipal User user) {
        return messaging.list(orderId,user);
    }

    @PostMapping(value="/messages",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageView send(@PathVariable Long orderId,@AuthenticationPrincipal User user,
                            @RequestParam(value="body",required=false) String body,
                            @RequestParam(value="file",required=false) MultipartFile file) {
        return messaging.send(orderId,user,body,file);
    }

    @GetMapping("/files/{fileId}")
    public ResponseEntity<Resource> download(@PathVariable Long orderId,@PathVariable Long fileId,
                                             @AuthenticationPrincipal User user) {
        FileDownload result=messaging.download(orderId,fileId,user);
        try {
            Resource resource=new UrlResource(result.path().toUri());
            if(!resource.exists() || !resource.isReadable()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy tệp");
            String filename=result.file().getOriginalName().replace("\"", "_");
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(result.file().getMimeType()))
                .contentLength(result.file().getSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(filename,java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .body(resource);
        } catch(IOException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy tệp");
        }
    }
}
