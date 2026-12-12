package com.portfolio.messaging;

import com.portfolio.entity.StoredFile;
import com.portfolio.entity.User;
import com.portfolio.repository.StoredFileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PrivateFileStorage {
    private static final long MAX_FILE_SIZE=10L*1024*1024;
    private final Path storageRoot;
    private final StoredFileRepository files;

    public PrivateFileStorage(@Value("${app.file-storage-dir:uploads/private}") String storageDir,StoredFileRepository files) {
        this.storageRoot=Paths.get(storageDir).toAbsolutePath().normalize(); this.files=files;
    }

    public StoredFile store(MultipartFile upload,User owner) {
        if(upload==null || upload.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Tệp trống");
        if(upload.getSize()>MAX_FILE_SIZE) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Mỗi tệp tối đa 10 MB");
        String original=cleanName(upload.getOriginalFilename());
        String ext=extension(original);
        String mime=allowedMime(ext);
        byte[] bytes;
        try { bytes=upload.getBytes(); }
        catch(IOException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Không đọc được tệp");}
        validateContent(ext,bytes);
        String key=UUID.randomUUID().toString();
        Path target=resolve(key);
        try {
            Files.createDirectories(storageRoot);
            Files.write(target,bytes);
            return files.saveAndFlush(new StoredFile(owner,key,original,mime,bytes.length));
        } catch(IOException ex) {
            deleteQuietly(key);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Không thể lưu tệp");
        } catch(RuntimeException ex) {
            deleteQuietly(key);
            throw ex;
        }
    }

    public Path resolve(String storageKey) {
        Path target=storageRoot.resolve(storageKey).normalize();
        if(!target.startsWith(storageRoot)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy tệp");
        return target;
    }

    public void deleteQuietly(String storageKey) {
        try { Files.deleteIfExists(resolve(storageKey)); } catch(IOException ignored) { }
    }

    private String cleanName(String name) {
        if(name==null || name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Tên tệp không hợp lệ");
        String leaf=name.replace('\\','/'); leaf=leaf.substring(leaf.lastIndexOf('/')+1);
        leaf=leaf.replaceAll("[^\\p{L}\\p{N}._ -]","_");
        if(leaf.length()>180) leaf=leaf.substring(leaf.length()-180);
        return leaf;
    }
    private String extension(String name) {
        int dot=name.lastIndexOf('.');
        if(dot<0) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Chỉ nhận PDF, TXT, PNG, JPG hoặc ZIP");
        return name.substring(dot+1).toLowerCase(Locale.ROOT);
    }
    private String allowedMime(String ext) {
        return switch(ext) {
            case "pdf" -> "application/pdf";
            case "txt" -> "text/plain";
            case "png" -> "image/png";
            case "jpg","jpeg" -> "image/jpeg";
            case "zip" -> "application/zip";
            default -> throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Chỉ nhận PDF, TXT, PNG, JPG hoặc ZIP");
        };
    }
    private void validateContent(String ext,byte[] bytes) {
        boolean valid=switch(ext) {
            case "pdf" -> starts(bytes,new byte[]{'%','P','D','F','-'});
            case "png" -> starts(bytes,new byte[]{(byte)137,80,78,71,13,10,26,10});
            case "jpg","jpeg" -> starts(bytes,new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff});
            case "zip" -> bytes.length>=4 && bytes[0]=='P' && bytes[1]=='K' && (bytes[2]==3 || bytes[2]==5 || bytes[2]==7);
            case "txt" -> !containsNull(bytes);
            default -> false;
        };
        if(!valid) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Nội dung tệp không khớp định dạng");
    }
    private boolean starts(byte[] source,byte[] prefix) {
        if(source.length<prefix.length) return false;
        for(int i=0;i<prefix.length;i++) if(source[i]!=prefix[i]) return false;
        return true;
    }
    private boolean containsNull(byte[] bytes) { for(byte value:bytes) if(value==0) return true; return false; }
}
